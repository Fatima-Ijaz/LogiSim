// business/services/SimulationService.java
package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.Circuit;
import com.logiccircuit.business.entities.Component;
import com.logiccircuit.business.entities.Switch;
import com.logiccircuit.business.entities.LED;
import com.logiccircuit.business.entities.Connector;
import com.logiccircuit.business.entities.GateComponent;
import java.util.List;
import java.util.ArrayList;

/**
 * Service coordinating simulation of logic circuits. Provides methods to run
 * one-shot simulations, live simulation mode, truth table generation and
 * utility helpers to inspect component and connector states. This class
 * operates on the business entities and delegates no persistence.
 */
public class SimulationService {
    private boolean isRunning = false;
    private Circuit currentCircuit;

    /**
     * Runs a single simulation pass for the supplied circuit. Performs basic
     * validation before invoking the circuit's simulation logic and updates
     * component states afterwards.
     *
     * @param circuit circuit to simulate. If null or invalid no simulation
     *                will be performed.
     */
    public void runSimulation(Circuit circuit) {
        if (isRunning) {
            System.out.println("Simulation is already running");
            return;
        }

        if (circuit == null) {
            System.err.println("Cannot run simulation: Circuit is null");
            return;
        }

        if (circuit.getComponents().isEmpty()) {
            System.err.println("Cannot run simulation: Circuit has no components");
            return;
        }

        isRunning = true;
        currentCircuit = circuit;
        System.out.println("Starting simulation for circuit: " + circuit.getName());

        try {
            // Validate circuit before simulation
            if (validateCircuit(circuit)) {
                circuit.simulate();
                updateComponentStates();
                System.out.println("Simulation completed successfully");
            } else {
                System.err.println("Circuit validation failed. Simulation aborted.");
            }
        } catch (Exception e) {
            System.err.println("Error during simulation: " + e.getMessage());
            e.printStackTrace();
        } finally {
            isRunning = false;
        }
    }

    /**
     * Start live simulation mode: don't perform a single-run simulation,
     * just mark simulation running so UI may enable live behavior.
     */
    public void startLiveSimulation(Circuit circuit) {
        if (circuit == null)
            return;
        isRunning = true;
        currentCircuit = circuit;
        // run an initial simulation so component outputs are up to date
        try {
            circuit.simulate();
            updateComponentStates();
        } catch (Exception ex) {
        }
    }

    /**
     * Stop live simulation mode.
     */
    public void stopLiveSimulation() {
        isRunning = false;
        currentCircuit = null;
    }

    /**
     * Stops any currently running simulation and clears the current circuit
     * reference. If no simulation is running this is a no-op (but logs an
     * informational message).
     */
    public void stopSimulation() {
        if (isRunning) {
            isRunning = false;
            currentCircuit = null;
            System.out.println("Simulation stopped");
        } else {
            System.out.println("No simulation is currently running");
        }
    }

    /**
     * Generates a compact truth table for the given circuit. Each row in the
     * returned list contains input switch values followed by output LED
     * values for that combination. The method validates the circuit and
     * returns an empty list when validation fails.
     *
     * @param circuit circuit to analyze for truth table generation
     * @return a list of boolean arrays representing truth table rows
     */
    public List<boolean[]> generateTruthTable(Circuit circuit) {
        if (circuit == null) {
            System.err.println("Cannot generate truth table: Circuit is null");
            return new ArrayList<>();
        }

        System.out.println("Generating truth table for circuit: " + circuit.getName());

        // Gather components
        List<Component> components = circuit.getComponents();
        List<Connector> connectors = circuit.getConnectors();

        // Input switches and output LEDs
        List<Switch> inputSwitches = getInputSwitches(circuit);
        List<LED> outputLEDs = getOutputLEDs(circuit);

        if (inputSwitches.isEmpty()) {
            System.err.println("No input switches found in circuit");
            return new ArrayList<>();
        }

        if (outputLEDs.isEmpty()) {
            System.err.println("No output LEDs found in circuit");
            return new ArrayList<>();
        }

        // Build maps for quick lookup
        java.util.Map<String, Component> compById = new java.util.HashMap<>();
        for (Component c : components)
            compById.put(c.getId(), c);

        // Validate connectors and build adjacency for topo sort
        java.util.Map<String, java.util.List<Connector>> incoming = new java.util.HashMap<>();
        java.util.Map<String, java.util.List<Connector>> outgoing = new java.util.HashMap<>();

        List<String> errors = new ArrayList<>();

        for (Connector conn : connectors) {
            if (conn.getSource() == null || conn.getTarget() == null) {
                errors.add("Connector '" + conn.getId() + "' has null endpoints");
                continue;
            }
            if (!compById.containsKey(conn.getSource().getId())) {
                errors.add("Connector '" + conn.getId() + "' references unknown source: " + conn.getSource().getId());
                continue;
            }
            if (!compById.containsKey(conn.getTarget().getId())) {
                errors.add("Connector '" + conn.getId() + "' references unknown target: " + conn.getTarget().getId());
                continue;
            }

            // validate pins
            Component src = conn.getSource();
            Component tgt = conn.getTarget();
            if (conn.getSourcePin() < 0 || conn.getSourcePin() >= Math.max(1, src.getOutputCount())) {
                errors.add("Connector '" + conn.getId() + "' has invalid source pin for '" + src.getName() + "'");
            }
            if (conn.getTargetPin() < 0 || conn.getTargetPin() >= Math.max(1, tgt.getInputCount())) {
                errors.add("Connector '" + conn.getId() + "' has invalid target pin for '" + tgt.getName() + "'");
            }

            outgoing.computeIfAbsent(src.getId(), k -> new ArrayList<>()).add(conn);
            incoming.computeIfAbsent(tgt.getId(), k -> new ArrayList<>()).add(conn);
        }

        // Validate gate input counts (NOT must have 1, others 2)
        for (Component c : components) {
            if (c instanceof GateComponent) {
                GateComponent.GateType t = ((GateComponent) c).getType();
                int expected = (t == GateComponent.GateType.NOT) ? 1 : 2;
                if (c.getInputCount() != expected) {
                    errors.add("Gate '" + c.getName() + "' expected input count " + expected + " but has "
                            + c.getInputCount());
                }
            }
            if (c instanceof LED) {
                if (c.getInputCount() < 1)
                    errors.add("LED '" + c.getName() + "' must have at least 1 input");
            }
        }

        // Check for unconnected required inputs
        for (Component c : components) {
            int required = Math.max(0, c.getInputCount());
            java.util.List<Connector> ins = incoming.get(c.getId());
            int connectedPins = (ins == null) ? 0 : ins.size();
            if (!(c instanceof Switch) && connectedPins < required) {
                errors.add("Component '" + c.getName() + "' has unconnected inputs (required=" + required
                        + ", connected=" + connectedPins + ")");
            }
        }

        if (!errors.isEmpty()) {
            System.err.println("Validation errors detected:");
            for (String er : errors)
                System.err.println(" - " + er);
            return new ArrayList<>();
        }

        // Topological sort to detect cycles and get evaluation order
        java.util.Map<String, Integer> indeg = new java.util.HashMap<>();
        for (Component c : components)
            indeg.put(c.getId(), 0);
        for (Connector conn : connectors) {
            indeg.put(conn.getTarget().getId(), indeg.getOrDefault(conn.getTarget().getId(), 0) + 1);
        }

        java.util.Queue<String> q = new java.util.ArrayDeque<>();
        for (java.util.Map.Entry<String, Integer> e : indeg.entrySet())
            if (e.getValue() == 0)
                q.add(e.getKey());

        List<String> topo = new ArrayList<>();
        while (!q.isEmpty()) {
            String id = q.poll();
            topo.add(id);
            for (Connector outc : outgoing.getOrDefault(id, new ArrayList<>())) {
                String tgtId = outc.getTarget().getId();
                indeg.put(tgtId, indeg.get(tgtId) - 1);
                if (indeg.get(tgtId) == 0)
                    q.add(tgtId);
            }
        }

        if (topo.size() != components.size()) {
            System.err.println("Cycle detected in circuit (topological sort failed). Truth table generation aborted.");
            return new ArrayList<>();
        }

        // Evaluation order: process components in topo order (switches will be first)
        int inputCount = inputSwitches.size();
        int totalCombinations = 1 << inputCount;
        List<boolean[]> truthTable = new ArrayList<>();

        // Preserve original switch states so we can restore them after
        boolean[] originalSwitchStates = new boolean[inputCount];
        for (int i = 0; i < inputCount; i++)
            originalSwitchStates[i] = inputSwitches.get(i).getState();

        for (int mask = 0; mask < totalCombinations; mask++) {
            // set switches. Use MSB-first ordering so truth table rows appear
            // in the conventional binary counting order (e.g. 00, 01, 10, 11).
            for (int i = 0; i < inputCount; i++) {
                int bitIndex = inputCount - 1 - i; // MSB at index 0
                boolean val = ((mask >> bitIndex) & 1) == 1;
                inputSwitches.get(i).setState(val);
            }

            // map to hold component outputs
            java.util.Map<String, boolean[]> outputs = new java.util.HashMap<>();

            // evaluate in topo order
            for (String cid : topo) {
                Component comp = compById.get(cid);
                if (comp instanceof Switch) {
                    outputs.put(cid, comp.execute(new boolean[0]));
                } else {
                    java.util.List<Connector> ins = incoming.getOrDefault(cid, new ArrayList<>());
                    boolean[] inVals = new boolean[Math.max(1, comp.getInputCount())];
                    // collect inputs by connector targetPin
                    for (Connector icn : ins) {
                        boolean[] srcOut = outputs.get(icn.getSource().getId());
                        if (srcOut != null && icn.getSourcePin() < srcOut.length) {
                            inVals[icn.getTargetPin()] = srcOut[icn.getSourcePin()];
                        }
                    }
                    boolean[] out = comp.execute(inVals);
                    outputs.put(cid, out);
                }
            }

            // collect input and LED outputs for truth table row
            boolean[] row = new boolean[inputCount + outputLEDs.size()];
            for (int i = 0; i < inputCount; i++)
                row[i] = inputSwitches.get(i).getState();
            for (int j = 0; j < outputLEDs.size(); j++)
                row[inputCount + j] = outputLEDs.get(j).getState();
            truthTable.add(row);
        }
        // restore original switch states and re-simulate so model/LED states
        // reflect what the user had before generating the table
        for (int i = 0; i < inputCount; i++)
            inputSwitches.get(i).setState(originalSwitchStates[i]);
        // re-run the circuit to propagate restored values
        try {
            circuit.simulate();
        } catch (Exception ex) {
        }

        System.out.println("Truth table generated with " + truthTable.size() + " rows");
        return truthTable;
    }

    /**
     * Generate a detailed truth table with labeled columns and boolean
     * expressions for intermediate and output components.
     */
    public com.logiccircuit.business.services.TruthTableResult generateTruthTableDetailed(Circuit circuit) {
        if (circuit == null)
            return null;

        List<Component> components = circuit.getComponents();
        List<Connector> connectors = circuit.getConnectors();
        List<Switch> inputSwitches = getInputSwitches(circuit);
        List<LED> outputLEDs = getOutputLEDs(circuit);

        java.util.Map<String, Component> compById = new java.util.HashMap<>();
        for (Component c : components)
            compById.put(c.getId(), c);

        java.util.Map<String, java.util.List<Connector>> incoming = new java.util.HashMap<>();
        java.util.Map<String, java.util.List<Connector>> outgoing = new java.util.HashMap<>();
        for (Connector conn : connectors) {
            outgoing.computeIfAbsent(conn.getSource().getId(), k -> new ArrayList<>()).add(conn);
            incoming.computeIfAbsent(conn.getTarget().getId(), k -> new ArrayList<>()).add(conn);
        }

        // Topo sort
        java.util.Map<String, Integer> indeg = new java.util.HashMap<>();
        for (Component c : components)
            indeg.put(c.getId(), 0);
        for (Connector conn : connectors)
            indeg.put(conn.getTarget().getId(), indeg.getOrDefault(conn.getTarget().getId(), 0) + 1);
        java.util.Queue<String> q = new java.util.ArrayDeque<>();
        for (java.util.Map.Entry<String, Integer> e : indeg.entrySet())
            if (e.getValue() == 0)
                q.add(e.getKey());
        List<String> topo = new ArrayList<>();
        while (!q.isEmpty()) {
            String id = q.poll();
            topo.add(id);
            for (Connector outc : outgoing.getOrDefault(id, new ArrayList<>())) {
                String tgtId = outc.getTarget().getId();
                indeg.put(tgtId, indeg.get(tgtId) - 1);
                if (indeg.get(tgtId) == 0)
                    q.add(tgtId);
            }
        }

        // Label assignment: inputs first (A..), then gates in topo order, then outputs
        List<String> inputLabels = new ArrayList<>();
        List<String> intermediateLabels = new ArrayList<>();
        List<String> outputLabels = new ArrayList<>();
        java.util.Map<String, String> compLabel = new java.util.HashMap<>();
        int letterIdx = 0;
        char[] letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
        for (Switch s : inputSwitches) {
            String lab = String.valueOf(letters[letterIdx++ % letters.length]);
            inputLabels.add(lab);
            compLabel.put(s.getId(), lab);
        }

        // assign labels to gates encountered in topo (skip switches/LEDs)
        for (String cid : topo) {
            Component c = compById.get(cid);
            if (c instanceof Switch || c instanceof LED)
                continue;
            String lab = String.valueOf(letters[letterIdx++ % letters.length]);
            intermediateLabels.add(lab);
            compLabel.put(cid, lab);
        }

        // outputs (LEDs) labels
        for (LED led : outputLEDs) {
            String lab = String.valueOf(letters[letterIdx++ % letters.length]);
            outputLabels.add(lab);
            compLabel.put(led.getId(), lab);
        }

        // compute symbolic expressions for gates and outputs
        java.util.Map<String, String> expressions = new java.util.HashMap<>();
        for (String cid : topo) {
            Component c = compById.get(cid);
            if (c instanceof Switch)
                continue;
            if (c instanceof LED)
                continue;
            java.util.List<Connector> ins = incoming.getOrDefault(cid, new ArrayList<>());
            ins.sort((a, b) -> Integer.compare(a.getTargetPin(), b.getTargetPin()));
            List<String> parts = new ArrayList<>();
            for (Connector icn : ins) {
                String srcId = icn.getSource().getId();
                String srcLabel = compLabel.getOrDefault(srcId, compById.get(srcId).getName());
                parts.add(srcLabel);
            }
            String expr = "";
            if (c instanceof GateComponent) {
                GateComponent gc = (GateComponent) c;
                switch (gc.getType()) {
                    case AND:
                        expr = "(" + String.join(" ∧ ", parts) + ")";
                        break;
                    case OR:
                        expr = "(" + String.join(" ∨ ", parts) + ")";
                        break;
                    case NOT:
                        expr = "(¬" + (parts.isEmpty() ? "?" : parts.get(0)) + ")";
                        break;
                    case NAND:
                        expr = "¬(" + String.join(" ∧ ", parts) + ")";
                        break;
                    case NOR:
                        expr = "¬(" + String.join(" ∨ ", parts) + ")";
                        break;
                    case XOR:
                        expr = "(" + String.join(" ⊕ ", parts) + ")";
                        break;
                    case XNOR:
                        expr = "(" + String.join(" ⊙ ", parts) + ")";
                        break;
                    default:
                        expr = "(" + String.join(",", parts) + ")";
                }
            }
            if (!expr.isEmpty())
                expressions.put(compLabel.get(cid), expr);
        }

        // expressions for outputs (LEDs)
        for (LED led : outputLEDs) {
            java.util.List<Connector> ins = incoming.getOrDefault(led.getId(), new ArrayList<>());
            ins.sort((a, b) -> Integer.compare(a.getTargetPin(), b.getTargetPin()));
            if (!ins.isEmpty()) {
                Connector src = ins.get(0);
                String srcLab = compLabel.getOrDefault(src.getSource().getId(), src.getSource().getName());
                expressions.put(compLabel.get(led.getId()), srcLab);
            }
        }

        // Now generate rows and compute intermediate values per combination
        int inputCount = inputSwitches.size();
        int totalCombinations = 1 << inputCount;
        List<boolean[]> rows = new ArrayList<>();

        // Preserve original switch states so we don't permanently change user settings
        boolean[] originalSwitchStates = new boolean[inputCount];
        for (int i = 0; i < inputCount; i++)
            originalSwitchStates[i] = inputSwitches.get(i).getState();

        for (int mask = 0; mask < totalCombinations; mask++) {
            // MSB-first assignment
            for (int i = 0; i < inputCount; i++) {
                int bitIndex = inputCount - 1 - i;
                boolean val = ((mask >> bitIndex) & 1) == 1;
                inputSwitches.get(i).setState(val);
            }

            // evaluate components in topo order and record outputs
            java.util.Map<String, boolean[]> outputs = new java.util.HashMap<>();
            for (String cid : topo) {
                Component comp = compById.get(cid);
                if (comp instanceof Switch) {
                    outputs.put(cid, comp.execute(new boolean[0]));
                } else {
                    java.util.List<Connector> ins = incoming.getOrDefault(cid, new ArrayList<>());
                    boolean[] inVals = new boolean[Math.max(1, comp.getInputCount())];
                    for (Connector icn : ins) {
                        boolean[] sOut = outputs.get(icn.getSource().getId());
                        if (sOut != null && icn.getSourcePin() < sOut.length) {
                            inVals[icn.getTargetPin()] = sOut[icn.getSourcePin()];
                        }
                    }
                    boolean[] out = comp.execute(inVals);
                    outputs.put(cid, out);
                }
            }

            // build row: inputs, intermediate (first output), outputs (LED input)
            int colCount = inputLabels.size() + intermediateLabels.size() + outputLabels.size();
            boolean[] row = new boolean[colCount];
            int pos = 0;
            for (int i = 0; i < inputSwitches.size(); i++)
                row[pos++] = inputSwitches.get(i).getState();
            // intermediate
            for (String lab : intermediateLabels) {
                String foundId = null;
                for (java.util.Map.Entry<String, String> e : compLabel.entrySet())
                    if (e.getValue().equals(lab)) {
                        foundId = e.getKey();
                        break;
                    }
                boolean val = false;
                if (foundId != null) {
                    boolean[] out = outputs.get(foundId);
                    if (out != null && out.length > 0)
                        val = out[0];
                }
                row[pos++] = val;
            }
            // outputs
            for (String lab : outputLabels) {
                String foundId = null;
                for (java.util.Map.Entry<String, String> e : compLabel.entrySet())
                    if (e.getValue().equals(lab)) {
                        foundId = e.getKey();
                        break;
                    }
                boolean val = false;
                if (foundId != null) {
                    java.util.List<Connector> ins = incoming.getOrDefault(foundId, new ArrayList<>());
                    if (!ins.isEmpty()) {
                        Connector src = ins.get(0);
                        boolean[] sOut = outputs.get(src.getSource().getId());
                        if (sOut != null && src.getSourcePin() < sOut.length)
                            val = sOut[src.getSourcePin()];
                    }
                }
                row[pos++] = val;
            }

            rows.add(row);
        }

        // restore original switch states and re-simulate so model/LED states reflect
        // what the user had before generating the table
        for (int i = 0; i < inputCount; i++)
            inputSwitches.get(i).setState(originalSwitchStates[i]);
        try {
            circuit.simulate();
        } catch (Exception ex) {
        }

        // build label -> component name map from compLabel (which maps id -> label)
        java.util.Map<String, String> labelMap = new java.util.HashMap<>();
        for (java.util.Map.Entry<String, String> e : compLabel.entrySet()) {
            String compId = e.getKey();
            String lab = e.getValue();
            Component c = compById.get(compId);
            String name = (c != null) ? c.getName() : compId;
            labelMap.put(lab, name);
        }

        return new com.logiccircuit.business.services.TruthTableResult(inputLabels, intermediateLabels, outputLabels, rows, expressions,
                labelMap);
    }

    /**
     * Sets the provided switch component to the requested state and triggers
     * a simulation step so the change is propagated to dependent components.
     * When a live simulation is active this performs a full propagation so
     * UI and model remain in sync.
     *
     * @param switchComp switch component to toggle
     * @param state new boolean state for the switch
     */
    public void setSwitchState(Switch switchComp, boolean state) {
        if (switchComp != null) {
            switchComp.setState(state);
            System.out.println("Switch '" + switchComp.getName() + "' state set to: " + state);

            // If simulation is running, propagate the change
            if (currentCircuit != null) {
                // Always simulate the current circuit when a switch changes
                // while live simulation is active; if not active, still run
                // a short propagation so UI can reflect immediate change.
                try {
                    if (isRunning) {
                        currentCircuit.simulate();
                        updateComponentStates();
                    } else {
                        // not running continuous simulation, still perform a step
                        currentCircuit.simulate();
                    }
                } catch (Exception ex) {
                    System.err.println("Error while simulating after switch toggle: " + ex.getMessage());
                }

                // Debug: print LED states and connector signals to help trace UI mismatch
                try {
                    java.util.List<LED> leds = getOutputLEDs(currentCircuit);
                    System.out.println("[Debug] LED states after toggle:");
                    for (LED ld : leds) {
                        System.out.println("  LED " + ld.getId() + " (" + ld.getName() + ") = " + ld.getState());
                    }
                    java.util.Map<String, Boolean> sigs = evaluateConnectorSignals(currentCircuit);
                    System.out.println("[Debug] Connector signals:");
                    for (java.util.Map.Entry<String, Boolean> e : sigs.entrySet()) {
                        System.out.println("  conn " + e.getKey() + " -> " + e.getValue());
                    }
                } catch (Exception ex) {
                    System.err.println("Debug logging failed: " + ex.getMessage());
                }
            }
        } else {
            System.err.println("Cannot set state: Switch component is null");
        }
    }

    /**
     * Returns the current state of the provided LED component.
     *
     * @param led LED component to inspect
     * @return boolean state of the LED or false if the parameter is null
     */
    public boolean getLEDState(LED led) {
        if (led != null) {
            boolean state = led.getState();
            System.out.println("LED '" + led.getName() + "' state: " + state);
            return state;
        } else {
            System.err.println("Cannot get state: LED component is null");
            return false;
        }
    }

    /**
     * Resets the supplied circuit to an initial state: switches are set to
     * false and LEDs are reset. Also clears simulation running state.
     *
     * @param circuit circuit to reset
     */
    public void resetCircuit(Circuit circuit) {
        if (circuit == null) {
            System.err.println("Cannot reset circuit: Circuit is null");
            return;
        }

        System.out.println("Resetting circuit: " + circuit.getName());

        // Reset all components to initial state
        for (Component comp : circuit.getComponents()) {
            if (comp instanceof Switch) {
                ((Switch) comp).setState(false);
            } else if (comp instanceof LED) {
                // LEDs will be reset during next simulation
                ((LED) comp).execute(new boolean[] { false });
            }
        }

        // Reset simulation state
        isRunning = false;
        currentCircuit = null;

        System.out.println("Circuit reset completed");
    }

    /**
     * Returns whether a simulation is currently active.
     *
     * @return true when simulation is running, false otherwise
     */
    public boolean isSimulationRunning() {
        return isRunning;
    }

    /**
     * Performs a single simulation step for the provided circuit. This is
     * intended for manual stepping when continuous live simulation is not
     * active.
     *
     * @param circuit circuit to step once
     */
    public void stepSimulation(Circuit circuit) {
        if (circuit == null) {
            System.err.println("Cannot step simulation: Circuit is null");
            return;
        }

        if (isRunning) {
            System.err.println("Cannot step: Simulation is already running continuously");
            return;
        }

        System.out.println("Stepping simulation for circuit: " + circuit.getName());

        // Run one simulation step
        circuit.simulate();
        updateComponentStates();

        System.out.println("Simulation step completed");
    }

    /**
     * Evaluate the circuit and return a map of connector id -> boolean
     * indicating the signal on that connector (true=1, false=0).
     */
    public java.util.Map<String, Boolean> evaluateConnectorSignals(Circuit circuit) {
        java.util.Map<String, Boolean> res = new java.util.HashMap<>();
        if (circuit == null)
            return res;

        // Build maps like in other simulation helpers
        java.util.List<Component> components = circuit.getComponents();
        java.util.List<Connector> connectors = circuit.getConnectors();
        java.util.Map<String, Component> compById = new java.util.HashMap<>();
        for (Component c : components)
            compById.put(c.getId(), c);

        java.util.Map<String, java.util.List<Connector>> incoming = new java.util.HashMap<>();
        java.util.Map<String, java.util.List<Connector>> outgoing = new java.util.HashMap<>();
        for (Connector conn : connectors) {
            outgoing.computeIfAbsent(conn.getSource().getId(), k -> new java.util.ArrayList<>()).add(conn);
            incoming.computeIfAbsent(conn.getTarget().getId(), k -> new java.util.ArrayList<>()).add(conn);
        }

        // Topo sort
        java.util.Map<String, Integer> indeg = new java.util.HashMap<>();
        for (Component c : components)
            indeg.put(c.getId(), 0);
        for (Connector conn : connectors)
            indeg.put(conn.getTarget().getId(), indeg.getOrDefault(conn.getTarget().getId(), 0) + 1);
        java.util.Queue<String> q = new java.util.ArrayDeque<>();
        for (java.util.Map.Entry<String, Integer> e : indeg.entrySet())
            if (e.getValue() == 0)
                q.add(e.getKey());
        java.util.List<String> topo = new java.util.ArrayList<>();
        while (!q.isEmpty()) {
            String id = q.poll();
            topo.add(id);
            for (Connector outc : outgoing.getOrDefault(id, new java.util.ArrayList<>())) {
                String tgtId = outc.getTarget().getId();
                indeg.put(tgtId, indeg.get(tgtId) - 1);
                if (indeg.get(tgtId) == 0)
                    q.add(tgtId);
            }
        }

        // Evaluate in topo order using current switch states
        java.util.Map<String, boolean[]> outputs = new java.util.HashMap<>();
        for (String cid : topo) {
            Component comp = compById.get(cid);
            if (comp instanceof Switch) {
                outputs.put(cid, comp.execute(new boolean[0]));
            } else {
                java.util.List<Connector> ins = incoming.getOrDefault(cid, new java.util.ArrayList<>());
                boolean[] inVals = new boolean[Math.max(1, comp.getInputCount())];
                for (Connector icn : ins) {
                    boolean[] srcOut = outputs.get(icn.getSource().getId());
                    if (srcOut != null && icn.getSourcePin() < srcOut.length)
                        inVals[icn.getTargetPin()] = srcOut[icn.getSourcePin()];
                }
                boolean[] out = comp.execute(inVals);
                outputs.put(cid, out != null ? out : new boolean[0]);
            }
        }

        // build connector signals
        for (Connector conn : connectors) {
            boolean val = false;
            Component src = conn.getSource();
            if (src != null) {
                boolean[] out = outputs.get(src.getId());
                if (out != null && conn.getSourcePin() < out.length)
                    val = out[conn.getSourcePin()];
            }
            res.put(conn.getId(), val);
        }

        return res;
    }

    /**
     * Builds a short status string describing the circuit contents and the
     * current simulation state. Useful for UI display and diagnostics.
     *
     * @param circuit circuit to summarize
     * @return a human readable status string
     */
    public String getCircuitStatus(Circuit circuit) {
        if (circuit == null) {
            return "No circuit loaded";
        }

        int switchCount = getInputSwitches(circuit).size();
        int ledCount = getOutputLEDs(circuit).size();
        int gateCount = getLogicGates(circuit).size();
        int connectorCount = circuit.getConnectors().size();

        return String.format(
                "Circuit: %s | Switches: %d | LEDs: %d | Gates: %d | Connectors: %d | Running: %s",
                circuit.getName(), switchCount, ledCount, gateCount, connectorCount, isRunning);
    }

    // Private helper methods
    private boolean validateCircuit(Circuit circuit) {
        if (circuit.getComponents().isEmpty()) {
            System.err.println("Validation failed: Circuit has no components");
            return false;
        }

        if (getInputSwitches(circuit).isEmpty()) {
            System.err.println("Validation failed: Circuit has no input switches");
            return false;
        }

        if (getOutputLEDs(circuit).isEmpty()) {
            System.err.println("Validation failed: Circuit has no output LEDs");
            return false;
        }

        if (circuit.getConnectors().isEmpty()) {
            System.err.println("Validation failed: Circuit has no connectors");
            return false;
        }

        System.out.println("Circuit validation passed");
        return true;
    }

    private void updateComponentStates() {
        // This method would update visual states if connected to UI
        // In pure business layer, we just ensure all components have current states
        if (currentCircuit != null) {
            for (Component comp : currentCircuit.getComponents()) {
                if (comp instanceof LED) {
                    // Ensure LED has current state
                    comp.getOutput();
                }
            }
        }
    }

    private List<Switch> getInputSwitches(Circuit circuit) {
        List<Switch> switches = new ArrayList<>();
        for (Component comp : circuit.getComponents()) {
            if (comp instanceof Switch) {
                switches.add((Switch) comp);
            }
        }
        return switches;
    }

    private List<LED> getOutputLEDs(Circuit circuit) {
        List<LED> leds = new ArrayList<>();
        for (Component comp : circuit.getComponents()) {
            if (comp instanceof LED) {
                leds.add((LED) comp);
            }
        }
        return leds;
    }

    private List<Component> getLogicGates(Circuit circuit) {
        List<Component> gates = new ArrayList<>();
        for (Component comp : circuit.getComponents()) {
            if (!(comp instanceof Switch) && !(comp instanceof LED)) {
                gates.add(comp);
            }
        }
        return gates;
    }

    /**
     * Returns the circuit currently associated with this service when a
     * simulation is active or the last circuit used.
     *
     * @return the current {@link Circuit} or null if none set
     */
    public Circuit getCurrentCircuit() {
        return currentCircuit;
    }

    /**
     * Generate a truth table and boolean expression for a single gate component.
     * The method finds all upstream switches that can influence the gate,
     * enumerates
     * their combinations, simulates the circuit for each, and records the gate's
     * output. It then derives a sum-of-products boolean expression from the truth
     * table.
     */
    public com.logiccircuit.business.services.GateDetailResult generateGateDetail(Circuit circuit, String gateId) {
        if (circuit == null || gateId == null)
            return null;

        // Find gate component
        com.logiccircuit.business.entities.Component gateComp = null;
        for (com.logiccircuit.business.entities.Component c : circuit.getComponents())
            if (c.getId().equals(gateId)) {
                gateComp = c;
                break;
            }
        if (gateComp == null)
            return null;

        // Discover upstream switches that influence this gate via DFS
        java.util.Set<String> switches = new java.util.LinkedHashSet<>();
        java.util.Map<String, com.logiccircuit.business.entities.Component> compById = new java.util.HashMap<>();
        for (com.logiccircuit.business.entities.Component c : circuit.getComponents())
            compById.put(c.getId(), c);

        java.util.Map<String, java.util.List<com.logiccircuit.business.entities.Connector>> incoming = new java.util.HashMap<>();
        for (com.logiccircuit.business.entities.Connector conn : circuit.getConnectors())
            incoming.computeIfAbsent(conn.getTarget().getId(), k -> new java.util.ArrayList<>()).add(conn);

        java.util.function.Consumer<String> dfs = new java.util.function.Consumer<String>() {
            java.util.function.Consumer<String> self = this;

            @Override
            public void accept(String cid) {
                java.util.List<com.logiccircuit.business.entities.Connector> ins = incoming.get(cid);
                if (ins == null)
                    return;
                for (com.logiccircuit.business.entities.Connector icn : ins) {
                    com.logiccircuit.business.entities.Component src = icn.getSource();
                    if (src instanceof com.logiccircuit.business.entities.Switch) {
                        switches.add(src.getId());
                    } else {
                        // recurse upstream
                        if (!src.getId().equals(cid))
                            self.accept(src.getId());
                    }
                }
            }
        };

        dfs.accept(gateComp.getId());

        java.util.List<String> switchList = new java.util.ArrayList<>(switches);
        java.util.List<String> inputLabels = new java.util.ArrayList<>();
        char[] letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
        for (int i = 0; i < switchList.size(); i++)
            inputLabels.add(String.valueOf(letters[i % letters.length]));

        int n = switchList.size();
        int combos = (n == 0) ? 1 : (1 << n);
        java.util.List<boolean[]> rows = new java.util.ArrayList<>();

        // preserve original states
        java.util.List<Boolean> origStates = new java.util.ArrayList<>();
        for (String sid : switchList) {
            com.logiccircuit.business.entities.Switch s = (com.logiccircuit.business.entities.Switch) compById.get(sid);
            origStates.add(s.getState());
        }

        for (int mask = 0; mask < combos; mask++) {
            // set switch states according to mask (MSB-first)
            for (int i = 0; i < n; i++) {
                int bitIndex = n - 1 - i;
                boolean val = ((mask >> bitIndex) & 1) == 1;
                com.logiccircuit.business.entities.Switch s = (com.logiccircuit.business.entities.Switch) compById.get(switchList.get(i));
                s.setState(val);
            }

            // simulate circuit and evaluate connector signals
            try {
                circuit.simulate();
            } catch (Exception ex) {
            }
            java.util.Map<String, Boolean> sigs = evaluateConnectorSignals(circuit);

            // find an outgoing connector from gate to read its output (if any)
            Boolean outVal = Boolean.FALSE;
            for (com.logiccircuit.business.entities.Connector c : circuit.getConnectors()) {
                if (c.getSource() != null && c.getSource().getId().equals(gateComp.getId())) {
                    Boolean v = sigs.get(c.getId());
                    if (v != null) {
                        outVal = v;
                        break;
                    }
                }
            }

            // build row: inputs then output
            boolean[] row = new boolean[n + 1];
            for (int i = 0; i < n; i++) {
                com.logiccircuit.business.entities.Switch s = (com.logiccircuit.business.entities.Switch) compById.get(switchList.get(i));
                row[i] = s.getState();
            }
            row[n] = (outVal != null && outVal);
            rows.add(row);
        }

        // restore original switch states
        for (int i = 0; i < n; i++) {
            com.logiccircuit.business.entities.Switch s = (com.logiccircuit.business.entities.Switch) compById.get(switchList.get(i));
            s.setState(origStates.get(i));
        }
        try {
            circuit.simulate();
        } catch (Exception ex) {
        }

        // build sum-of-products expression from rows
        java.util.List<String> minterms = new java.util.ArrayList<>();
        for (boolean[] row : rows) {
            boolean out = row[n];
            if (!out)
                continue;
            java.util.List<String> literals = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                String lab = inputLabels.get(i);
                literals.add(row[i] ? lab : "¬" + lab);
            }
            if (literals.isEmpty())
                minterms.add("1");
            else
                minterms.add("(" + String.join(" ∧ ", literals) + ")");
        }
        String expression;
        if (minterms.isEmpty())
            expression = "0";
        else
            expression = String.join(" ∨ ", minterms);

        return new com.logiccircuit.business.services.GateDetailResult(inputLabels, rows, expression);
    }
}



