// business/entities/Circuit.java
package com.logiccircuit.business.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a logical circuit composed of components and connectors.
 * The class holds the list of components and connectors and provides
 * methods to add/remove components/connectors and to simulate the
 * circuit's behavior.
 *
 * Important fields:
 * - id: unique circuit identifier
 * - name: human readable name
 * - components: list of components in the circuit
 * - connectors: list of connectors wiring components together
 *
 * Usage: Created by the application or loaded from persistence. Callers
 * manipulate components/connectors and call {@link #simulate()} to
 * propagate signals through the circuit.
 */
public class Circuit {
    private String id;
    private String name;
    private List<Component> components;
    private List<Connector> connectors;

    /**
     * Creates a new circuit with a generated unique id.
     *
     * @param name human-friendly name for the circuit
     */
    public Circuit(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.components = new ArrayList<>();
        this.connectors = new ArrayList<>();
    }

    // Constructor for loading from database
    /**
     * Constructs a Circuit instance with an existing id (used when
     * rehydrating from storage).
     *
     * @param id   persisted identifier
     * @param name persisted name
     */
    public Circuit(String id, String name) {
        this.id = id;
        this.name = name;
        this.components = new ArrayList<>();
        this.connectors = new ArrayList<>();
    }

    /**
     * Adds a component to this circuit.
     *
     * @param component the component to add
     */
    public void addComponent(Component component) {
        components.add(component);
    }

    /**
     * Removes a component and any connectors attached to it.
     *
     * @param component the component to remove
     */
    public void removeComponent(Component component) {
        components.remove(component);
        // Also remove any connectors connected to this component
        connectors.removeIf(connector -> connector.getSource().getId().equals(component.getId()) ||
                connector.getTarget().getId().equals(component.getId()));
    }

    /**
     * Convenience overload that creates and adds a connector between two
     * components.
     *
     * @param source    source component
     * @param sourcePin source pin index
     * @param target    target component
     * @param targetPin target pin index
     */
    public void addConnector(Component source, int sourcePin, Component target, int targetPin) {
        Connector connector = new Connector(source, sourcePin, target, targetPin);
        connectors.add(connector);
    }

    /**
     * Adds an already constructed connector to the circuit.
     *
     * @param connector connector instance
     */
    public void addConnector(Connector connector) {
        connectors.add(connector);
    }

    /**
     * Removes a connector from this circuit.
     *
     * @param connector connector to remove (may be null)
     */
    public void removeConnector(Connector connector) {
        if (connector == null)
            return;
        connectors.remove(connector);
    }

    /**
     * Simulates the circuit by propagating signals from source components
     * (e.g. {@link Switch}) through connectors and executing components
     * when their inputs are available. This method performs a breadth-first
     * propagation and attempts to avoid infinite loops with a simple safety
     * counter.
     *
     * Note: This is a simplistic simulation used for UI previews and testing.
     */
    public void simulate() {
        System.out.println("Simulating circuit: " + name);
        // Simple propagation algorithm:
        // 1) Compute outputs for all switches (source components)
        // 2) Propagate through connectors to targets; when all inputs for a
        // target are available, execute the target and continue.

        // Build maps for quick lookup
        java.util.Map<String, Component> compById = new java.util.HashMap<>();
        for (Component c : components)
            compById.put(c.getId(), c);

        // incoming connectors grouped by target id
        java.util.Map<String, java.util.List<Connector>> incoming = new java.util.HashMap<>();
        java.util.Map<String, java.util.List<Connector>> outgoing = new java.util.HashMap<>();
        for (Connector conn : connectors) {
            outgoing.computeIfAbsent(conn.getSource().getId(), k -> new java.util.ArrayList<>()).add(conn);
            incoming.computeIfAbsent(conn.getTarget().getId(), k -> new java.util.ArrayList<>()).add(conn);
        }

        // record computed outputs
        java.util.Map<String, boolean[]> outputs = new java.util.HashMap<>();

        java.util.Queue<Component> queue = new java.util.ArrayDeque<>();

        // Initialize with switches
        for (Component c : components) {
            if (c instanceof Switch) {
                boolean[] out = c.getOutput();
                outputs.put(c.getId(), out);
                queue.add(c);
            }
        }

        int safety = components.size() * 5; // prevent infinite loops
        while (!queue.isEmpty() && safety-- > 0) {
            Component src = queue.poll();
            java.util.List<Connector> outs = outgoing.get(src.getId());
            if (outs == null)
                continue;
            for (Connector conn : outs) {
                Component tgt = conn.getTarget();
                // build input array for target based on its input count
                int ic = Math.max(1, tgt.getInputCount());
                boolean[] inputs = new boolean[ic];
                boolean[] present = new boolean[ic];

                // gather from all incoming connectors to this target
                java.util.List<Connector> inConns = incoming.get(tgt.getId());
                if (inConns != null) {
                    for (Connector icn : inConns) {
                        boolean[] srcOut = outputs.get(icn.getSource().getId());
                        if (srcOut != null && icn.getSourcePin() < srcOut.length) {
                            inputs[icn.getTargetPin()] = srcOut[icn.getSourcePin()];
                            present[icn.getTargetPin()] = true;
                        }
                    }
                }

                // if at least one input present, run the target
                boolean anyPresent = false;
                for (boolean b : present)
                    if (b) {
                        anyPresent = true;
                        break;
                    }
                if (anyPresent) {
                    boolean[] tgtOut = tgt.execute(inputs);
                    outputs.put(tgt.getId(), tgtOut);
                    // enqueue target so its outgoing connectors propagate
                    queue.add(tgt);
                }
            }
        }

        // Finalize LEDs state by calling execute with collected inputs
        for (Component c : components) {
            if (c instanceof LED) {
                // collect inputs
                java.util.List<Connector> inConns = incoming.get(c.getId());
                boolean[] inputs = new boolean[Math.max(1, c.getInputCount())];
                if (inConns != null) {
                    for (Connector icn : inConns) {
                        boolean[] srcOut = outputs.get(icn.getSource().getId());
                        if (srcOut != null && icn.getSourcePin() < srcOut.length) {
                            inputs[icn.getTargetPin()] = srcOut[icn.getSourcePin()];
                        }
                    }
                }
                try {
                    c.execute(inputs);
                } catch (Exception ex) {
                }
            }
        }
    }

    /**
     * Generates a truth table for the circuit. The current implementation
     * returns an empty list as a placeholder — a full implementation would
     * enumerate all input combinations and record outputs.
     *
     * @return list of boolean arrays representing output vectors for each
     * truth table row
     */
    public List<boolean[]> generateTruthTable() {
        System.out.println("Generating truth table for circuit: " + name);
        // This would generate a complete truth table for the circuit
        // Implementation depends on circuit complexity
        return new ArrayList<>();
    }

    // Getters
    /**
     * Gets the circuit identifier.
     *
     * @return the unique id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the circuit identifier (used when loading from persistence).
     *
     * @param id the identifier to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the circuit name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the circuit name.
     *
     * @param name the new human-friendly name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a defensive copy of the components list.
     *
     * @return list of components
     */
    public List<Component> getComponents() {
        return new ArrayList<>(components);
    }

    /**
     * Returns a defensive copy of the connectors list.
     *
     * @return list of connectors
     */
    public List<Connector> getConnectors() {
        return new ArrayList<>(connectors);
    }
}



