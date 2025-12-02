package com.logiccircuit.ui;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.ui.components.*;
import javafx.scene.layout.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ScrollPane;
import javafx.scene.Node;
import java.io.File;

import com.logiccircuit.ui.components.WireComponent;
import com.logiccircuit.ui.components.Port;
import com.logiccircuit.ui.UndoManager;
import com.logiccircuit.ui.commands.AddComponentCommand;
import com.logiccircuit.ui.commands.AddConnectorCommand;
import javafx.scene.shape.Line;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Main canvas area for circuit design. Supports interactive placement and
 * connection of logic components, visual rendering of the circuit, undo/redo
 * operations, and simulation mode where the circuit is locked but switches
 * remain interactive.
 */
public class WorkspaceCanvas {
    private BorderPane root;
    private Pane drawingArea;
    private ScrollPane scrollPane;
    private com.logiccircuit.business.entities.Circuit circuit;
    // wiring mode state
    private boolean wireMode = false;
    private com.logiccircuit.ui.components.Port wireStartPort = null;
    private Line tempWireLine = null;
    // Delete mode state
    private boolean deleteMode = false;
    // Simulation mode - when true design is locked and switches remain interactive
    private boolean simulationMode = false;
    // Store original click handlers for switch nodes so we can restore them
    private java.util.Map<javafx.scene.Node, javafx.event.EventHandler<? super javafx.scene.input.MouseEvent>> originalSwitchClickHandlers = new java.util.HashMap<>();
    private com.logiccircuit.business.services.SimulationService simulationServiceRef;

    public void setDeleteMode(boolean enabled) {
        this.deleteMode = enabled;
        if (!enabled)
            clearSelection();
    }

    public boolean isDeleteMode() {
        return deleteMode;
    }

    // Selection state
    private java.util.List<javafx.scene.Node> selectedNodes = new java.util.ArrayList<>();
    private Rectangle selectionRect = null;
    private double selStartX, selStartY;
    private BooleanProperty hasSelection = new SimpleBooleanProperty(false);
    // callback invoked after a confirmed deletion occurs
    private Runnable onDeleteCallback;

    public WorkspaceCanvas() {
        initializeUI();
    }

    /**
     * Export the current drawing area to an image file (PNG or JPEG).
     * The method shows a Save dialog using the provided owner window (may be null).
     */
    public void exportToFile(javafx.stage.Window ownerWindow) {
        try {
            javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
            chooser.setTitle("Export Diagram");
            chooser.getExtensionFilters().addAll(
                    new javafx.stage.FileChooser.ExtensionFilter("PNG Image", "*.png"),
                    new javafx.stage.FileChooser.ExtensionFilter("JPEG Image", "*.jpg", "*.jpeg"));

            File file = chooser.showSaveDialog(ownerWindow);
            if (file == null)
                return;

            String name = file.getName().toLowerCase();
            String ext;
            if (name.endsWith(".png")) {
                ext = "png";
            } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                ext = "jpg";
            } else {
                // determine from selected filter, default to png
                javafx.stage.FileChooser.ExtensionFilter sel = chooser.getSelectedExtensionFilter();
                if (sel != null && sel.getExtensions().stream().anyMatch(s -> s.contains("jpg")))
                    ext = "jpg";
                else
                    ext = "png";
                file = new File(file.getAbsolutePath() + "." + ext);
            }

            javafx.geometry.Bounds bounds = drawingArea.getBoundsInLocal();
            int w = (int) Math.ceil(bounds.getWidth());
            int h = (int) Math.ceil(bounds.getHeight());
            if (w <= 0 || h <= 0) {
                return;
            }

            javafx.scene.SnapshotParameters params = new javafx.scene.SnapshotParameters();
            params.setFill(javafx.scene.paint.Color.TRANSPARENT);
            javafx.scene.image.WritableImage image = new javafx.scene.image.WritableImage(w, h);
            drawingArea.snapshot(params, image);

            java.awt.image.BufferedImage bimg = javafx.embed.swing.SwingFXUtils.fromFXImage(image, null);
            javax.imageio.ImageIO.write(bimg, ext, file);
        } catch (Exception ex) {
            ex.printStackTrace();
            javafx.application.Platform.runLater(() -> {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR,
                        "Failed to export image: " + ex.getMessage(), javafx.scene.control.ButtonType.OK);
                a.showAndWait();
            });
        }
    }

    private void initializeUI() {
        drawingArea = new Pane();
        drawingArea.setPrefSize(2000, 2000);
        drawingArea.getStyleClass().add("workspace-area");

        // add a light cheque-sheet grid background
        addGridBackground();

        // Add global handler to cancel wiring if released outside a port
        drawingArea.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
            if (wireMode && wireStartPort != null) {
                cancelTempWire();
            }
        });

        // Area selection handlers (only when not in wire mode)
        drawingArea.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> {
            if (wireMode)
                return;
            if (!e.isPrimaryButtonDown())
                return;
            if (!deleteMode)
                return;

            // Determine the top-level child under the mouse. If it's a visual
            // component that represents a model Component (gate, switch, LED),
            // don't start the selection here so that the component's own
            // drag handlers can receive the events and move the component.
            javafx.scene.Node picked = e.getPickResult().getIntersectedNode();
            javafx.scene.Node top = getTopLevelChild(picked);
            boolean isModelComponent = false;
            if (top != null && top.getUserData() instanceof com.logiccircuit.business.entities.Component) {
                isModelComponent = true;
            }

            // Start selection only when the click is on the canvas background,
            // a wire, or a port. This preserves normal component drag behavior.
            if (isModelComponent) {
                return; // let component handle the press/drag
            }

            selStartX = e.getX();
            selStartY = e.getY();
            if (selectionRect == null) {
                selectionRect = new Rectangle();
                selectionRect.setStroke(Color.web("#2563EB"));
                selectionRect.setStrokeWidth(1.2);
                selectionRect.getStrokeDashArray().addAll(6.0, 4.0);
                selectionRect.setFill(new Color(0.15, 0.45, 0.85, 0.12));
                selectionRect.setMouseTransparent(true);
                drawingArea.getChildren().add(selectionRect);
            }
            selectionRect.setX(selStartX);
            selectionRect.setY(selStartY);
            selectionRect.setWidth(0);
            selectionRect.setHeight(0);
            e.consume();
        });

        drawingArea.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, e -> {
            if (wireMode || selectionRect == null)
                return;
            double x = Math.min(selStartX, e.getX());
            double y = Math.min(selStartY, e.getY());
            double w = Math.abs(e.getX() - selStartX);
            double h = Math.abs(e.getY() - selStartY);
            selectionRect.setX(x);
            selectionRect.setY(y);
            selectionRect.setWidth(w);
            selectionRect.setHeight(h);
            e.consume();
        });

        drawingArea.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_RELEASED, e -> {
            // if selection rect present, finalize selection
            if (selectionRect != null && !wireMode) {
                finalizeSelectionFromRect(selectionRect.getBoundsInParent());
                drawingArea.getChildren().remove(selectionRect);
                selectionRect = null;
                e.consume();
            }
        });

        scrollPane = new ScrollPane(drawingArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.getStyleClass().add("workspace-scroll");

        root = new BorderPane(scrollPane);
        root.getStyleClass().add("workspace-root");
    }

    public void setCircuit(com.logiccircuit.business.entities.Circuit circuit) {
        this.circuit = circuit;
    }

    // Expose some internals for commands/undo manager
    public com.logiccircuit.business.entities.Circuit getCircuit() {
        return this.circuit;
    }

    public javafx.scene.layout.Pane getDrawingArea() {
        return this.drawingArea;
    }

    public void enterWireMode(boolean enabled) {
        this.wireMode = enabled;

        if (enabled) {
            // Enable port interaction
            for (Node node : drawingArea.getChildren()) {
                if (node instanceof Port) {
                    node.setMouseTransparent(false);
                }
            }
        } else {
            // Disable port interaction and cancel temp wire
            // Do not enable ports while in simulation mode
            for (Node node : drawingArea.getChildren()) {
                if (node instanceof Port) {
                    node.setMouseTransparent(true);
                }
            }
            cancelTempWire();
        }
    }

    /**
     * Put the workspace into simulation mode: lock design interactions
     * (moving components, adding connectors, selecting/deleting) but allow
     * switches to be clicked to change state. Requires a SimulationService
     * instance to evaluate the circuit and update wire colors.
     */
    public void enterSimulationMode(com.logiccircuit.business.services.SimulationService simService) {
        if (simService == null || circuit == null)
            return;
        this.simulationMode = true;
        this.simulationServiceRef = simService;

        // disable selection, delete, wiring, and stop component dragging
        this.setDeleteMode(false);
        this.wireMode = false;

        for (Node n : drawingArea.getChildren()) {
            // ports should be non-interactive during simulation
            if (n instanceof Port) {
                n.setMouseTransparent(true);
            }
            // lock movement / dragging for non-switch nodes
            Object model = n.getUserData();
            if (model instanceof com.logiccircuit.business.entities.Switch) {
                // replace click handler to toggle and trigger simulation updates
                if (!originalSwitchClickHandlers.containsKey(n)) {
                    originalSwitchClickHandlers.put(n, n.getOnMouseClicked());
                }
                javafx.scene.Node node = n;
                n.setOnMouseClicked(evt -> {
                    Object m = node.getUserData();
                    if (m instanceof com.logiccircuit.business.entities.Switch) {
                        com.logiccircuit.business.entities.Switch sw = (com.logiccircuit.business.entities.Switch) m;
                        boolean next = !sw.getState();
                        // use SimulationService to set state so it re-simulates
                        simulationServiceRef.setSwitchState(sw, next);
                        // update visual switch immediately
                        if (node instanceof com.logiccircuit.ui.components.SwitchNode) {
                            ((com.logiccircuit.ui.components.SwitchNode) node).setOn(next);
                        }
                        // refresh UI from model (LED states updated by simulation)
                        refreshFromModel();
                        // update wire visuals using evaluated connector signals
                        updateWireColors();
                    }
                    evt.consume();
                });
                // Allow switches to remain mouse-enabled
                n.setMouseTransparent(false);
            } else {
                // non-switch components should not respond to mouse
                n.setMouseTransparent(true);
            }
        }

        // update initial wire colors based on current circuit state
        updateWireColors();
    }

    /** Exit simulation mode and restore design interactions. */
    public void exitSimulationMode() {
        this.simulationMode = false;
        this.simulationServiceRef = null;

        for (Node n : drawingArea.getChildren()) {
            // restore ports and nodes
            if (n instanceof Port) {
                n.setMouseTransparent(true); // ports remain non-interactive until wire mode
            }
            Object model = n.getUserData();
            if (model instanceof com.logiccircuit.business.entities.Switch) {
                // restore original click handler
                if (originalSwitchClickHandlers.containsKey(n)) {
                    n.setOnMouseClicked(originalSwitchClickHandlers.get(n));
                } else {
                    n.setOnMouseClicked(null);
                }
                n.setMouseTransparent(false);
            } else {
                n.setMouseTransparent(false);
            }
        }

        // reset wires to default appearance
        resetWireColors();
    }

    /**
     * Update wire colors by evaluating connector signals from the simulation
     * service.
     */
    public void updateWireColors() {
        if (simulationServiceRef == null || circuit == null)
            return;
        java.util.Map<String, Boolean> signals = simulationServiceRef.evaluateConnectorSignals(circuit);
        // for each wire component in the drawing area, match the model connector
        for (javafx.scene.Node n : drawingArea.getChildren()) {
            if (!(n instanceof com.logiccircuit.ui.components.WireComponent))
                continue;
            com.logiccircuit.ui.components.WireComponent w = (com.logiccircuit.ui.components.WireComponent) n;
            // attempt to find matching connector by matching source/target model
            java.util.List<com.logiccircuit.business.entities.Connector> conns = circuit.getConnectors();
            com.logiccircuit.business.entities.Connector match = null;
            for (com.logiccircuit.business.entities.Connector c : conns) {
                // find source/target nodes
                javafx.scene.Node s = w.getSourceNode();
                javafx.scene.Node t = w.getTargetNode();
                com.logiccircuit.business.entities.Component srcComp = null, tgtComp = null;
                Integer srcPin = null, tgtPin = null;
                if (s instanceof com.logiccircuit.ui.components.Port) {
                    com.logiccircuit.ui.components.Port ps = (com.logiccircuit.ui.components.Port) s;
                    srcComp = (com.logiccircuit.business.entities.Component) ps.getModelComponent();
                    srcPin = ps.getPinIndex();
                } else if (s != null && s.getUserData() instanceof com.logiccircuit.business.entities.Component) {
                    srcComp = (com.logiccircuit.business.entities.Component) s.getUserData();
                }
                if (t instanceof com.logiccircuit.ui.components.Port) {
                    com.logiccircuit.ui.components.Port pt = (com.logiccircuit.ui.components.Port) t;
                    tgtComp = (com.logiccircuit.business.entities.Component) pt.getModelComponent();
                    tgtPin = pt.getPinIndex();
                } else if (t != null && t.getUserData() instanceof com.logiccircuit.business.entities.Component) {
                    tgtComp = (com.logiccircuit.business.entities.Component) t.getUserData();
                }
                if (srcComp != null && tgtComp != null) {
                    if (c.getSource().getId().equals(srcComp.getId())
                            && c.getTarget().getId().equals(tgtComp.getId())) {
                        // optional pin match
                        if (srcPin != null && tgtPin != null) {
                            if (c.getSourcePin() == srcPin && c.getTargetPin() == tgtPin) {
                                match = c;
                                break;
                            }
                        } else {
                            match = c;
                            break;
                        }
                    }
                }
            }
            Boolean sig = null;
            if (match != null) {
                sig = signals.get(match.getId());
            }
            w.setSignal(sig);
        }
    }

    /** Reset all wires to default (black) appearance. */
    public void resetWireColors() {
        for (javafx.scene.Node n : drawingArea.getChildren()) {
            if (n instanceof com.logiccircuit.ui.components.WireComponent) {
                ((com.logiccircuit.ui.components.WireComponent) n).setSignal(null);
            }
        }
    }

    public void addAndGate() {
        AndGate gate = new AndGate(50, 50, 100, 100);
        AndGateNode gateNode = new AndGateNode(gate);
        // create logical component and register with circuit if available
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.AND, 300, 200);
        // populate model port metadata so ports persist with circuit
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        // Use undoable add command
        java.util.List<Node> ports = new java.util.ArrayList<>();
        // create ports for inputs and output
        // Place ports at the outer tips: input line START and output line END
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addOrGate() {
        OrGate gate = new OrGate(50, 50, 140, 90);
        OrGateNode gateNode = new OrGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.OR, 300, 200);
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addNotGate() {
        NotGate gate = new NotGate(50, 50, 110, 80);
        NotGateNode gateNode = new NotGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.NOT, 300, 200);
        comp.addInputPort("port-0", gate.getInput().getX1(), gate.getInput().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in = new Port(gateNode, gate.getInput().getX1(), gate.getInput().getY1(), Port.PortType.INPUT, 0);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in);
        setupPortHandlers(out);
        ports.add(in);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addNandGate() {
        NandGate gate = new NandGate(50, 50, 100, 100);
        NandGateNode gateNode = new NandGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.NAND, 300, 200);
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addNorGate() {
        NorGate gate = new NorGate(50, 50, 140, 90);
        NorGateNode gateNode = new NorGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.NOR, 300, 200);
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addXorGate() {
        XorGate gate = new XorGate(50, 50, 140, 90);
        XorGateNode gateNode = new XorGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.XOR, 300, 200);
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addXnorGate() {
        XnorGate gate = new XnorGate(50, 50, 140, 90);
        XnorGateNode gateNode = new XnorGateNode(gate);
        com.logiccircuit.business.entities.GateComponent comp = new com.logiccircuit.business.entities.GateComponent(
                com.logiccircuit.business.entities.GateComponent.GateType.XNOR, 300, 200);
        comp.addInputPort("port-0", gate.getInput1().getX1(), gate.getInput1().getY1());
        comp.addInputPort("port-1", gate.getInput2().getX1(), gate.getInput2().getY1());
        comp.addOutputPort("port-0", gate.getOutput().getX2(), gate.getOutput().getY2());
        gateNode.setUserData(comp);
        gateNode.setLayoutX(300);
        gateNode.setLayoutY(200);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        // Use same anchor convention as other gates: inputs use the gate input endpoint
        // and output uses the wire tip (X2) so ports appear at the tips consistently.
        Port in1 = new Port(gateNode, gate.getInput1().getX1(), gate.getInput1().getY1(), Port.PortType.INPUT, 0);
        Port in2 = new Port(gateNode, gate.getInput2().getX1(), gate.getInput2().getY1(), Port.PortType.INPUT, 1);
        Port out = new Port(gateNode, gate.getOutput().getX2(), gate.getOutput().getY2(), Port.PortType.OUTPUT, 0);
        in1.setModelComponent(comp);
        in2.setModelComponent(comp);
        out.setModelComponent(comp);
        setupPortHandlers(in1);
        setupPortHandlers(in2);
        setupPortHandlers(out);
        ports.add(in1);
        ports.add(in2);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, comp, gateNode, ports));
    }

    public void addSwitch() {
        com.logiccircuit.ui.components.SwitchNode node = new com.logiccircuit.ui.components.SwitchNode();
        node.setLayoutX(320);
        node.setLayoutY(250);
        // create logical switch and register
        com.logiccircuit.business.entities.Switch sw = new com.logiccircuit.business.entities.Switch(320, 250);
        node.setUserData(sw);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port out = new Port(node, 60, 20, Port.PortType.OUTPUT, 0);
        out.setModelComponent(sw);
        setupPortHandlers(out);
        ports.add(out);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, sw, node, ports));
        // create an output port on the right side of the switch
    }

    public void addLED() {
        com.logiccircuit.ui.components.LEDNode node = new com.logiccircuit.ui.components.LEDNode();
        node.setLayoutX(360);
        node.setLayoutY(250);
        com.logiccircuit.business.entities.LED led = new com.logiccircuit.business.entities.LED(360, 250);
        node.setUserData(led);
        java.util.List<Node> ports = new java.util.ArrayList<>();
        Port in = new Port(node, 0, 30, Port.PortType.INPUT, 0);
        in.setModelComponent(led);
        setupPortHandlers(in);
        ports.add(in);
        UndoManager.getInstance().executeCommand(new AddComponentCommand(this, led, node, ports));
    }

    public void clear() {
        // Clear all children except the grid (which is at index 0)
        if (drawingArea.getChildren().size() > 0 && drawingArea.getChildren().get(0) instanceof Canvas) {
            // Keep the grid, remove everything else
            drawingArea.getChildren().remove(1, drawingArea.getChildren().size());
        } else {
            drawingArea.getChildren().clear();
        }
    }

    public BorderPane getRoot() {
        return root;
    }

    /**
     * Create a visual wire between two UI nodes and register a Connector
     * in the circuit model if both nodes carry model components as userData.
     */
    public void connectNodes(Node sourceNode, Node targetNode, int sourcePin, int targetPin) {
        if (sourceNode == null || targetNode == null)
            return;

        // Create a wire and put it behind other components
        WireComponent wire = new WireComponent(sourceNode.getLayoutX(), sourceNode.getLayoutY(),
                targetNode.getLayoutX(), targetNode.getLayoutY());
        wire.connect(sourceNode, targetNode);

        // Build connector model if possible
        com.logiccircuit.business.entities.Connector connector = null;
        if (circuit != null) {
            Object s = sourceNode.getUserData();
            Object t = targetNode.getUserData();
            if (s instanceof com.logiccircuit.business.entities.Component && t instanceof com.logiccircuit.business.entities.Component) {
                com.logiccircuit.business.entities.Component srcComp = (com.logiccircuit.business.entities.Component) s;
                com.logiccircuit.business.entities.Component tgtComp = (com.logiccircuit.business.entities.Component) t;
                connector = new com.logiccircuit.business.entities.Connector(srcComp, sourcePin, tgtComp, targetPin);
            }
        }

        // Use undoable command to add visual wire and model connector together
        UndoManager.getInstance().executeCommand(new AddConnectorCommand(this, wire, connector));
    }

    /** Create a wire between two ports (visual + model connector) */
    public void connectPorts(Port sourcePort, Port targetPort) {
        if (sourcePort == null || targetPort == null)
            return;
        // Only allow OUTPUT -> INPUT
        if (sourcePort.getType() != Port.PortType.OUTPUT || targetPort.getType() != Port.PortType.INPUT)
            return;

        WireComponent wire = new WireComponent(sourcePort.getLayoutX(), sourcePort.getLayoutY(),
                targetPort.getLayoutX(), targetPort.getLayoutY());
        wire.connect(sourcePort, targetPort);

        com.logiccircuit.business.entities.Connector connector = null;
        if (circuit != null) {
            com.logiccircuit.business.entities.Component src = sourcePort.getModelComponent();
            com.logiccircuit.business.entities.Component tgt = targetPort.getModelComponent();
            if (src != null && tgt != null) {
                connector = new com.logiccircuit.business.entities.Connector(src, sourcePort.getPinIndex(), tgt,
                        targetPort.getPinIndex());
            }
        }

        UndoManager.getInstance().executeCommand(new AddConnectorCommand(this, wire, connector));
    }

    private void setupPortHandlers(Port p) {
        // candidate port while dragging (used for snapping)
        final Port[] snapCandidate = new Port[1];
        final double SNAP_RADIUS = 14.0;

        p.setOnMousePressed((MouseEvent e) -> {
            if (!wireMode)
                return;
            wireStartPort = p;
            // create a temporary dashed line to follow mouse
            tempWireLine = new Line(p.getLayoutX(), p.getLayoutY(), p.getLayoutX(), p.getLayoutY());
            tempWireLine.setStrokeWidth(2);
            tempWireLine.setStroke(javafx.scene.paint.Color.BLUE);
            tempWireLine.getStrokeDashArray().addAll(10.0, 6.0);
            drawingArea.getChildren().add(tempWireLine);
            e.consume();
        });

        p.setOnMouseReleased((MouseEvent e) -> {
            if (!wireMode || wireStartPort == null)
                return;

            // If we snapped to a candidate port during drag, prefer it
            Port endPort = snapCandidate[0];

            // If no snap candidate, check pick result
            if (endPort == null) {
                Node target = e.getPickResult().getIntersectedNode();
                if (target instanceof Port)
                    endPort = (Port) target;
            }

            // attempt connection only if we have a valid end port
            if (endPort != null && wireStartPort != endPort &&
                    wireStartPort.getType() == Port.PortType.OUTPUT &&
                    endPort.getType() == Port.PortType.INPUT) {
                connectPorts(wireStartPort, endPort);
            }

            cancelTempWire();
            snapCandidate[0] = null;
            e.consume();
        });

        // Mouse drag for temporary wire
        p.setOnMouseDragged((MouseEvent e) -> {
            if (tempWireLine != null) {
                // convert mouse position to drawingArea local coordinates so the
                // temporary line follows the cursor across the workspace
                javafx.geometry.Point2D local = drawingArea.sceneToLocal(e.getSceneX(), e.getSceneY());

                double mx = local.getX();
                double my = local.getY();

                // Find nearest port (except the start port) to snap to
                Port nearest = null;
                double bestDist = Double.MAX_VALUE;
                for (Node n : drawingArea.getChildren()) {
                    if (!(n instanceof Port))
                        continue;
                    Port other = (Port) n;
                    if (other == wireStartPort)
                        continue;
                    double dx = other.getLayoutX() - mx;
                    double dy = other.getLayoutY() - my;
                    double dist = Math.hypot(dx, dy);
                    if (dist < bestDist) {
                        bestDist = dist;
                        nearest = other;
                    }
                }

                if (nearest != null && bestDist <= SNAP_RADIUS) {
                    // snap to nearest port
                    tempWireLine.setEndX(nearest.getLayoutX());
                    tempWireLine.setEndY(nearest.getLayoutY());
                    snapCandidate[0] = nearest;
                } else {
                    tempWireLine.setEndX(mx);
                    tempWireLine.setEndY(my);
                    snapCandidate[0] = null;
                }

                // offset start so the line starts at the port edge, not center
                double sx = wireStartPort.getLayoutX();
                double sy = wireStartPort.getLayoutY();
                double ex = tempWireLine.getEndX();
                double ey = tempWireLine.getEndY();
                double dx = ex - sx;
                double dy = ey - sy;
                double len = Math.hypot(dx, dy);
                double pr = wireStartPort.getRadius();
                if (len > 0.1) {
                    double ux = dx / len;
                    double uy = dy / len;
                    tempWireLine.setStartX(sx + ux * pr);
                    tempWireLine.setStartY(sy + uy * pr);
                } else {
                    tempWireLine.setStartX(sx);
                    tempWireLine.setStartY(sy);
                }

                e.consume();
            }
        });
    }

    private void cancelTempWire() {
        if (tempWireLine != null) {
            drawingArea.getChildren().remove(tempWireLine);
            tempWireLine = null;
        }
        wireStartPort = null;
    }

    /**
     * Refresh UI nodes from the underlying model state.
     * This will update LEDs and Switch UI visuals to reflect model values.
     */
    public void refreshFromModel() {
        for (Node n : drawingArea.getChildren()) {
            Object model = n.getUserData();
            if (model instanceof com.logiccircuit.business.entities.LED && n instanceof com.logiccircuit.ui.components.LEDNode) {
                com.logiccircuit.business.entities.LED ledModel = (com.logiccircuit.business.entities.LED) model;
                com.logiccircuit.ui.components.LEDNode ledNode = (com.logiccircuit.ui.components.LEDNode) n;
                ledNode.setLit(ledModel.getState());
            } else if (model instanceof com.logiccircuit.business.entities.Switch && n instanceof com.logiccircuit.ui.components.SwitchNode) {
                com.logiccircuit.business.entities.Switch swModel = (com.logiccircuit.business.entities.Switch) model;
                com.logiccircuit.ui.components.SwitchNode swNode = (com.logiccircuit.ui.components.SwitchNode) n;
                swNode.setOn(swModel.getState());
            }
        }
    }

    /**
     * Attach listeners to a visual node so its associated model Component's
     * position fields are updated whenever the node is moved in the com.logiccircuit.ui.
     */
    public void attachModelPositionBinding(javafx.scene.Node node) {
        if (node == null)
            return;
        Object model = node.getUserData();
        if (!(model instanceof com.logiccircuit.business.entities.Component))
            return;
        com.logiccircuit.business.entities.Component comp = (com.logiccircuit.business.entities.Component) model;

        // update model when layout changes
        node.layoutXProperty().addListener((obs, oldVal, newVal) -> {
            try {
                comp.setPositionX(newVal.doubleValue());
            } catch (Throwable ignored) {
            }
        });
        node.layoutYProperty().addListener((obs, oldVal, newVal) -> {
            try {
                comp.setPositionY(newVal.doubleValue());
            } catch (Throwable ignored) {
            }
        });
    }

    /**
     * Walk up the pick-result node chain until we reach a direct child of
     * the drawingArea. Returns that top-level child or null if none.
     */
    private javafx.scene.Node getTopLevelChild(javafx.scene.Node n) {
        if (n == null)
            return null;
        javafx.scene.Node cur = n;
        while (cur != null && cur.getParent() != drawingArea) {
            cur = cur.getParent();
        }
        if (cur == drawingArea)
            return null;
        return cur;
    }

    /** Return a read-only property indicating whether any selection exists */
    public BooleanProperty hasSelectionProperty() {
        return hasSelection;
    }

    public void clearSelection() {
        for (javafx.scene.Node n : selectedNodes) {
            try {
                n.setEffect(null);
            } catch (Exception ignored) {
            }
        }
        selectedNodes.clear();
        hasSelection.set(false);
    }

    private void finalizeSelectionFromRect(javafx.geometry.Bounds rect) {
        clearSelection();
        for (javafx.scene.Node n : new java.util.ArrayList<>(drawingArea.getChildren())) {
            // If it's a wire and intersects selection, select it
            if (n instanceof com.logiccircuit.ui.components.WireComponent) {
                javafx.geometry.Bounds b = n.getBoundsInParent();
                if (rect.intersects(b)) {
                    javafx.scene.effect.DropShadow ds = new javafx.scene.effect.DropShadow(10,
                            javafx.scene.paint.Color.web("#2563EB"));
                    n.setEffect(ds);
                    selectedNodes.add(n);
                }
                continue;
            }

            // If it's a port and intersects, select its owner node instead
            if (n instanceof com.logiccircuit.ui.components.Port) {
                javafx.geometry.Bounds b = n.getBoundsInParent();
                if (rect.intersects(b)) {
                    com.logiccircuit.ui.components.Port p = (com.logiccircuit.ui.components.Port) n;
                    javafx.scene.Node owner = p.getOwnerNode();
                    if (owner != null && !selectedNodes.contains(owner)) {
                        javafx.scene.effect.DropShadow ds = new javafx.scene.effect.DropShadow(10,
                                javafx.scene.paint.Color.web("#2563EB"));
                        owner.setEffect(ds);
                        selectedNodes.add(owner);
                    }
                }
                continue;
            }

            // Otherwise, select any node with a model component (gates, switches, leds)
            Object model = n.getUserData();
            if (model instanceof com.logiccircuit.business.entities.Component) {
                javafx.geometry.Bounds b = n.getBoundsInParent();
                if (rect.intersects(b)) {
                    javafx.scene.effect.DropShadow ds = new javafx.scene.effect.DropShadow(10,
                            javafx.scene.paint.Color.web("#2563EB"));
                    n.setEffect(ds);
                    selectedNodes.add(n);
                }
            }
        }
        hasSelection.set(!selectedNodes.isEmpty());
    }

    /**
     * Delete currently selected components, their ports, wires and model
     * connectors.
     */
    public void deleteSelected() {
        if (selectedNodes.isEmpty())
            return;

        // collect nodes to remove
        java.util.Set<javafx.scene.Node> toRemove = new java.util.HashSet<>();
        java.util.Set<com.logiccircuit.ui.components.WireComponent> wiresToRemove = new java.util.HashSet<>();

        for (javafx.scene.Node compNode : selectedNodes) {
            Object model = compNode.getUserData();
            // if selected node is a wire, schedule for removal and also remove model
            // connector
            if (compNode instanceof com.logiccircuit.ui.components.WireComponent) {
                com.logiccircuit.ui.components.WireComponent w = (com.logiccircuit.ui.components.WireComponent) compNode;
                // schedule wire removal
                wiresToRemove.add(w);
                // try to find and remove corresponding connector from model
                if (circuit != null) {
                    javafx.scene.Node s = w.getSourceNode();
                    javafx.scene.Node t = w.getTargetNode();
                    com.logiccircuit.business.entities.Component srcComp = null, tgtComp = null;
                    Integer srcPin = null, tgtPin = null;
                    if (s instanceof com.logiccircuit.ui.components.Port) {
                        com.logiccircuit.ui.components.Port ps = (com.logiccircuit.ui.components.Port) s;
                        srcComp = (com.logiccircuit.business.entities.Component) ps.getModelComponent();
                        srcPin = ps.getPinIndex();
                    } else if (s != null && s.getUserData() instanceof com.logiccircuit.business.entities.Component) {
                        srcComp = (com.logiccircuit.business.entities.Component) s.getUserData();
                    }
                    if (t instanceof com.logiccircuit.ui.components.Port) {
                        com.logiccircuit.ui.components.Port pt = (com.logiccircuit.ui.components.Port) t;
                        tgtComp = (com.logiccircuit.business.entities.Component) pt.getModelComponent();
                        tgtPin = pt.getPinIndex();
                    } else if (t != null && t.getUserData() instanceof com.logiccircuit.business.entities.Component) {
                        tgtComp = (com.logiccircuit.business.entities.Component) t.getUserData();
                    }

                    if (srcComp != null && tgtComp != null) {
                        // iterate over a copy and remove matched connectors via Circuit API
                        for (com.logiccircuit.business.entities.Connector cc : new java.util.ArrayList<>(circuit.getConnectors())) {
                            boolean match = false;
                            if (cc.getSource() != null && cc.getTarget() != null) {
                                if (cc.getSource().getId().equals(srcComp.getId())
                                        && cc.getTarget().getId().equals(tgtComp.getId())) {
                                    if (srcPin != null && tgtPin != null) {
                                        if (cc.getSourcePin() == srcPin && cc.getTargetPin() == tgtPin)
                                            match = true;
                                    } else {
                                        match = true;
                                    }
                                }
                            }
                            if (match) {
                                circuit.removeConnector(cc);
                            }
                        }
                    }
                }
                continue;
            }
            // collect ports that belong to this node
            for (javafx.scene.Node n : new java.util.ArrayList<>(drawingArea.getChildren())) {
                if (n instanceof com.logiccircuit.ui.components.Port) {
                    com.logiccircuit.ui.components.Port p = (com.logiccircuit.ui.components.Port) n;
                    if (p.getOwnerNode() == compNode) {
                        toRemove.add(p);
                    }
                }
                if (n instanceof com.logiccircuit.ui.components.WireComponent) {
                    com.logiccircuit.ui.components.WireComponent w = (com.logiccircuit.ui.components.WireComponent) n;
                    javafx.scene.Node src = w.getSourceNode();
                    javafx.scene.Node tgt = w.getTargetNode();
                    if (src == compNode || tgt == compNode)
                        wiresToRemove.add(w);
                }
            }
            toRemove.add(compNode);

            // remove model connectors and component via Circuit API so the
            // actual internal lists are updated (Circuit.getConnectors()/getComponents
            // return copies).
            if (circuit != null && model instanceof com.logiccircuit.business.entities.Component) {
                com.logiccircuit.business.entities.Component comp = (com.logiccircuit.business.entities.Component) model;
                // remove connectors referencing this component
                for (com.logiccircuit.business.entities.Connector cc : new java.util.ArrayList<>(circuit.getConnectors())) {
                    if ((cc.getSource() != null && cc.getSource().getId().equals(comp.getId()))
                            || (cc.getTarget() != null && cc.getTarget().getId().equals(comp.getId()))) {
                        circuit.removeConnector(cc);
                    }
                }

                // remove component from model
                circuit.removeComponent(comp);
            }
        }

        // remove wires first
        for (com.logiccircuit.ui.components.WireComponent w : wiresToRemove) {
            drawingArea.getChildren().remove(w);
        }

        // remove other nodes
        for (javafx.scene.Node n : toRemove) {
            drawingArea.getChildren().remove(n);
        }

        clearSelection();
        // notify listeners (e.g., UI controller) that a deletion occurred so
        // they can clear dependent UI like truth tables
        if (onDeleteCallback != null)
            onDeleteCallback.run();
    }

    public void setOnDelete(Runnable cb) {
        this.onDeleteCallback = cb;
    }

    /**
     * Load a business Circuit into the workspace UI: clears current view and
     * recreates visual nodes, ports and wires to match the model.
     */
    public void loadCircuitToUI(com.logiccircuit.business.entities.Circuit circuitModel) {
        if (circuitModel == null)
            return;
        // replace model
        this.circuit = circuitModel;
        drawingArea.getChildren().clear();

        // Ensure grid background is added
        addGridBackground();

        java.util.Map<String, javafx.scene.Node> idToNode = new java.util.HashMap<>();

        // create UI nodes for components
        for (com.logiccircuit.business.entities.Component comp : circuitModel.getComponents()) {
            javafx.scene.Node node = null;
            if (comp instanceof com.logiccircuit.business.entities.GateComponent) {
                com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                switch (gc.getType()) {
                    case AND:
                        com.logiccircuit.ui.components.AndGateNode agn = new com.logiccircuit.ui.components.AndGateNode(new com.logiccircuit.business.entities.AndGate(50, 50, 100, 100));
                        node = agn;
                        break;
                    case OR:
                        com.logiccircuit.ui.components.OrGateNode ogn = new com.logiccircuit.ui.components.OrGateNode(new com.logiccircuit.business.entities.OrGate(50, 50, 140, 90));
                        node = ogn;
                        break;
                    case NOT:
                        com.logiccircuit.ui.components.NotGateNode ngn = new com.logiccircuit.ui.components.NotGateNode(new com.logiccircuit.business.entities.NotGate(50, 50, 110, 80));
                        node = ngn;
                        break;
                    case NAND:
                        com.logiccircuit.ui.components.NandGateNode nandn = new com.logiccircuit.ui.components.NandGateNode(new com.logiccircuit.business.entities.NandGate(50, 50, 100, 100));
                        node = nandn;
                        break;
                    case NOR:
                        com.logiccircuit.ui.components.NorGateNode norn = new com.logiccircuit.ui.components.NorGateNode(new com.logiccircuit.business.entities.NorGate(50, 50, 140, 90));
                        node = norn;
                        break;
                    case XOR:
                        com.logiccircuit.ui.components.XorGateNode xorn = new com.logiccircuit.ui.components.XorGateNode(new com.logiccircuit.business.entities.XorGate(50, 50, 140, 90));
                        node = xorn;
                        break;
                    case XNOR:
                        com.logiccircuit.ui.components.XnorGateNode xnr = new com.logiccircuit.ui.components.XnorGateNode(new com.logiccircuit.business.entities.XnorGate(50, 50, 140, 90));
                        node = xnr;
                        break;
                }
            } else if (comp instanceof com.logiccircuit.business.entities.Switch) {
                com.logiccircuit.ui.components.SwitchNode sn = new com.logiccircuit.ui.components.SwitchNode();
                node = sn;
            } else if (comp instanceof com.logiccircuit.business.entities.LED) {
                com.logiccircuit.ui.components.LEDNode ln = new com.logiccircuit.ui.components.LEDNode();
                node = ln;
            }

            if (node != null) {
                // Open gate detail on double-click for gate nodes
                final javafx.scene.Node nodeRef = node;
                final com.logiccircuit.business.entities.Component compRef = comp;
                nodeRef.setOnMouseClicked(evt -> {
                    try {
                        if (evt.getClickCount() == 2) {
                            // Use a short-lived SimulationService to compute gate detail
                            com.logiccircuit.business.services.SimulationService svc = new com.logiccircuit.business.services.SimulationService();
                            com.logiccircuit.business.services.GateDetailResult detail = svc.generateGateDetail(circuitModel,
                                    compRef.getId());
                            // show window
                            javafx.stage.Window owner = null;
                            if (nodeRef.getScene() != null)
                                owner = nodeRef.getScene().getWindow();
                            com.logiccircuit.ui.dialogs.GateDetailWindow.show((javafx.stage.Stage) owner, detail,
                                    compRef.getName() + " Details");
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
                node.setUserData(comp);
                node.setLayoutX(comp.getPositionX());
                node.setLayoutY(comp.getPositionY());
                // keep model positions in sync when user moves nodes
                attachModelPositionBinding(node);

                // create ports similar to addX methods
                java.util.List<javafx.scene.Node> ports = new java.util.ArrayList<>();
                if (node instanceof com.logiccircuit.ui.components.AndGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    // Create ports from saved port data
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.OrGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.NotGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.NandGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.NorGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.XorGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.XnorGateNode) {
                    com.logiccircuit.business.entities.GateComponent gc = (com.logiccircuit.business.entities.GateComponent) comp;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inputPorts = gc.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outputPorts = gc.getOutputPorts();
                    
                    for (int i = 0; i < inputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    
                    for (int i = 0; i < outputPorts.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outputPorts.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(node, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(comp);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.SwitchNode) {
                    com.logiccircuit.ui.components.Port out = new com.logiccircuit.ui.components.Port(node, 60, 20, com.logiccircuit.ui.components.Port.PortType.OUTPUT,
                            0);
                    out.setModelComponent(comp);
                    setupPortHandlers(out);
                    ports.add(out);
                } else if (node instanceof com.logiccircuit.ui.components.LEDNode) {
                    com.logiccircuit.ui.components.Port in = new com.logiccircuit.ui.components.Port(node, 0, 30, com.logiccircuit.ui.components.Port.PortType.INPUT, 0);
                    in.setModelComponent(comp);
                    setupPortHandlers(in);
                    ports.add(in);
                }

                drawingArea.getChildren().add(node);
                if (!ports.isEmpty())
                    drawingArea.getChildren().addAll(ports);
                idToNode.put(comp.getId(), node);
            }
        }

        // create wires for connectors
        for (com.logiccircuit.business.entities.Connector conn : circuitModel.getConnectors()) {
            // find source port (should be OUTPUT type)
            javafx.scene.Node srcPort = null;
            javafx.scene.Node tgtPort = null;
            for (javafx.scene.Node n : drawingArea.getChildren()) {
                if (n instanceof com.logiccircuit.ui.components.Port) {
                    com.logiccircuit.ui.components.Port p = (com.logiccircuit.ui.components.Port) n;
                    // Source port must be OUTPUT type
                    if (p.getModelComponent() != null && p.getModelComponent().getId().equals(conn.getSource().getId())
                            && p.getPinIndex() == conn.getSourcePin() && p.getType() == com.logiccircuit.ui.components.Port.PortType.OUTPUT) {
                        srcPort = p;
                    }
                    // Target port must be INPUT type
                    if (p.getModelComponent() != null && p.getModelComponent().getId().equals(conn.getTarget().getId())
                            && p.getPinIndex() == conn.getTargetPin() && p.getType() == com.logiccircuit.ui.components.Port.PortType.INPUT) {
                        tgtPort = p;
                    }
                }
            }

            if (srcPort != null && tgtPort != null) {
                com.logiccircuit.ui.components.WireComponent wire = new com.logiccircuit.ui.components.WireComponent(0, 0, 0, 0);
                // Insert wire just above the grid (so it's visible) but behind components.
                int insertIndex = 0;
                if (!drawingArea.getChildren().isEmpty() && drawingArea.getChildren().get(0) instanceof javafx.scene.canvas.Canvas) {
                    insertIndex = 1; // keep grid at 0, put wires above it
                }
                drawingArea.getChildren().add(insertIndex, wire);
                wire.connect(srcPort, tgtPort);
                System.out.println("Connected wire from " + conn.getSource().getName() + " (output " + conn.getSourcePin() 
                    + ") to " + conn.getTarget().getName() + " (input " + conn.getTargetPin() + ")");
            } else {
                System.out.println("Failed to find ports for connector: source=" + (srcPort != null) + ", target=" + (tgtPort != null));
            }
        }
    }    // Draw a light cheque-sheet grid on a Canvas and add it behind other children
    private void addGridBackground() {
        double w = drawingArea.getPrefWidth();
        double h = drawingArea.getPrefHeight();
        if (w <= 0) w = 2000;
        if (h <= 0) h = 2000;

        Canvas grid = new Canvas(w, h);
        GraphicsContext gc = grid.getGraphicsContext2D();

        // background fill
        gc.setFill(javafx.scene.paint.Color.web("#FFFFFF"));
        gc.fillRect(0, 0, w, h);

        // small box size (adjust for density)
        double cell = 20.0;
        gc.setStroke(javafx.scene.paint.Color.web("#F0F0F0"));
        gc.setLineWidth(1);

        // Draw vertical and horizontal lines to form boxes
        for (double x = 0; x <= w; x += cell) {
            gc.strokeLine(x, 0, x, h);
        }
        for (double y = 0; y <= h; y += cell) {
            gc.strokeLine(0, y, w, y);
        }

        // place grid at the back and ensure it doesn't cover wires/components
        grid.setMouseTransparent(true);
        // Set negative view order so grid is always at the back
        grid.setViewOrder(1000);

        // Add grid as the first child (index 0) so it's rendered behind everything
        drawingArea.getChildren().add(0, grid);
    }

    /**
     * Show a dialog to pick a saved circuit and import it into the current workspace
     * without clearing existing content. Components/connectors from the saved circuit
     * are duplicated (new component instances) and placed with a small offset.
     */
    public void loadCircuitIntoWorkspaceDialog() {
        try {
            com.logiccircuit.data.impl.CircuitDAO cdao = new com.logiccircuit.data.impl.CircuitDAO();
            java.util.List<com.logiccircuit.business.entities.Circuit> circuits = cdao.getAllCircuits();
            if (circuits == null || circuits.isEmpty()) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                a.setTitle("No Circuits");
                a.setHeaderText("No saved circuits found");
                a.setContentText("Save a circuit first before importing.");
                a.showAndWait();
                return;
            }

            java.util.List<String> names = new java.util.ArrayList<>();
            for (com.logiccircuit.business.entities.Circuit c : circuits) names.add(c.getName());

            javafx.scene.control.ChoiceDialog<String> dialog = new javafx.scene.control.ChoiceDialog<>(names.get(0), names);
            dialog.setTitle("Load Circuit");
            dialog.setHeaderText("Select a circuit to import into current workspace:");
            dialog.setContentText("Circuit:");
            java.util.Optional<String> res = dialog.showAndWait();
            if (!res.isPresent()) return;

            String sel = res.get();
            com.logiccircuit.business.entities.Circuit picked = circuits.stream().filter(c -> c.getName().equals(sel)).findFirst().orElse(null);
            if (picked == null) return;

            // Load full circuit data (components/connectors)
            com.logiccircuit.business.entities.Circuit loaded = cdao.loadCircuit(picked.getId());
            if (loaded == null) return;

            // Import into current workspace with an offset to avoid overlap
            importCircuitIntoCurrent(loaded, 20, 20);

        } catch (Exception ex) {
            ex.printStackTrace();
            javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            a.setTitle("Error");
            a.setHeaderText("Failed to load circuit");
            a.setContentText(ex.getMessage());
            a.showAndWait();
        }
    }

    /**
     * Import the provided circuit into the current circuit model and com.logiccircuit.ui.
     * Components and connectors are duplicated with new instances so there are
     * no id collisions with existing items in the current workspace.
     */
    private void importCircuitIntoCurrent(com.logiccircuit.business.entities.Circuit source, double offsetX, double offsetY) {
        if (source == null) return;
        if (this.circuit == null) this.circuit = new com.logiccircuit.business.entities.Circuit("Imported");

        java.util.Map<String, com.logiccircuit.business.entities.Component> idMap = new java.util.HashMap<>();

        // 1) Duplicate components and create UI nodes
        for (com.logiccircuit.business.entities.Component sc : source.getComponents()) {
            com.logiccircuit.business.entities.Component nc = null;
            javafx.scene.Node node = null;

            if (sc instanceof com.logiccircuit.business.entities.GateComponent) {
                com.logiccircuit.business.entities.GateComponent sg = (com.logiccircuit.business.entities.GateComponent) sc;
                com.logiccircuit.business.entities.GateComponent ng = new com.logiccircuit.business.entities.GateComponent(sg.getType(), sc.getPositionX() + offsetX, sc.getPositionY() + offsetY);
                ng.setName(sc.getName());
                // copy ports
                sg.getInputPorts().forEach(p -> ng.addInputPort(java.util.UUID.randomUUID().toString(), p.getX(), p.getY()));
                sg.getOutputPorts().forEach(p -> ng.addOutputPort(java.util.UUID.randomUUID().toString(), p.getX(), p.getY()));
                nc = ng;

                switch (ng.getType()) {
                    case AND:
                        node = new com.logiccircuit.ui.components.AndGateNode(new com.logiccircuit.business.entities.AndGate(50, 50, 100, 100));
                        break;
                    case OR:
                        node = new com.logiccircuit.ui.components.OrGateNode(new com.logiccircuit.business.entities.OrGate(50, 50, 140, 90));
                        break;
                    case NOT:
                        node = new com.logiccircuit.ui.components.NotGateNode(new com.logiccircuit.business.entities.NotGate(50, 50, 110, 80));
                        break;
                    case NAND:
                        node = new com.logiccircuit.ui.components.NandGateNode(new com.logiccircuit.business.entities.NandGate(50, 50, 100, 100));
                        break;
                    case NOR:
                        node = new com.logiccircuit.ui.components.NorGateNode(new com.logiccircuit.business.entities.NorGate(50, 50, 140, 90));
                        break;
                    case XOR:
                        node = new com.logiccircuit.ui.components.XorGateNode(new com.logiccircuit.business.entities.XorGate(50, 50, 140, 90));
                        break;
                    case XNOR:
                        node = new com.logiccircuit.ui.components.XnorGateNode(new com.logiccircuit.business.entities.XnorGate(50, 50, 140, 90));
                        break;
                }
            } else if (sc instanceof com.logiccircuit.business.entities.Switch) {
                com.logiccircuit.business.entities.Switch ss = (com.logiccircuit.business.entities.Switch) sc;
                com.logiccircuit.business.entities.Switch ns = new com.logiccircuit.business.entities.Switch(sc.getPositionX() + offsetX, sc.getPositionY() + offsetY);
                ns.setName(sc.getName());
                nc = ns;
                node = new com.logiccircuit.ui.components.SwitchNode();
            } else if (sc instanceof com.logiccircuit.business.entities.LED) {
                com.logiccircuit.business.entities.LED sl = (com.logiccircuit.business.entities.LED) sc;
                com.logiccircuit.business.entities.LED nl = new com.logiccircuit.business.entities.LED(sc.getPositionX() + offsetX, sc.getPositionY() + offsetY);
                nl.setName(sc.getName());
                nc = nl;
                node = new com.logiccircuit.ui.components.LEDNode();
            } else {
                // unsupported component type, skip
                continue;
            }

            // add to model
            this.circuit.addComponent(nc);
            idMap.put(sc.getId(), nc);

            // create UI node and set position
            if (node != null) {
                final javafx.scene.Node nodeRef = node;
                nodeRef.setUserData(nc);
                nodeRef.setLayoutX(nc.getPositionX());
                nodeRef.setLayoutY(nc.getPositionY());
                attachModelPositionBinding(nodeRef);

                // create ports for UI from the model ports
                java.util.List<javafx.scene.Node> ports = new java.util.ArrayList<>();
                if (nc instanceof com.logiccircuit.business.entities.GateComponent) {
                    com.logiccircuit.business.entities.GateComponent ngen = (com.logiccircuit.business.entities.GateComponent) nc;
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> inps = ngen.getInputPorts();
                    java.util.List<com.logiccircuit.business.entities.GateComponent.Port> outs = ngen.getOutputPorts();
                    for (int i = 0; i < inps.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = inps.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(nodeRef, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.INPUT, i);
                        port.setModelComponent(nc);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                    for (int i = 0; i < outs.size(); i++) {
                        com.logiccircuit.business.entities.GateComponent.Port p = outs.get(i);
                        com.logiccircuit.ui.components.Port port = new com.logiccircuit.ui.components.Port(nodeRef, p.getX(), p.getY(), com.logiccircuit.ui.components.Port.PortType.OUTPUT, i);
                        port.setModelComponent(nc);
                        setupPortHandlers(port);
                        ports.add(port);
                    }
                } else if (node instanceof com.logiccircuit.ui.components.SwitchNode) {
                    com.logiccircuit.ui.components.Port out = new com.logiccircuit.ui.components.Port(nodeRef, 60, 20, com.logiccircuit.ui.components.Port.PortType.OUTPUT, 0);
                    out.setModelComponent(nc);
                    setupPortHandlers(out);
                    ports.add(out);
                } else if (node instanceof com.logiccircuit.ui.components.LEDNode) {
                    com.logiccircuit.ui.components.Port in = new com.logiccircuit.ui.components.Port(nodeRef, 0, 30, com.logiccircuit.ui.components.Port.PortType.INPUT, 0);
                    in.setModelComponent(nc);
                    setupPortHandlers(in);
                    ports.add(in);
                }

                drawingArea.getChildren().add(nodeRef);
                if (!ports.isEmpty()) drawingArea.getChildren().addAll(ports);
            }
        }

        // 2) Duplicate connectors using id mapping
        for (com.logiccircuit.business.entities.Connector scn : source.getConnectors()) {
            com.logiccircuit.business.entities.Component oldSrc = scn.getSource();
            com.logiccircuit.business.entities.Component oldTgt = scn.getTarget();
            com.logiccircuit.business.entities.Component newSrc = idMap.get(oldSrc.getId());
            com.logiccircuit.business.entities.Component newTgt = idMap.get(oldTgt.getId());
            if (newSrc != null && newTgt != null) {
                com.logiccircuit.business.entities.Connector nc = new com.logiccircuit.business.entities.Connector(newSrc, scn.getSourcePin(), newTgt, scn.getTargetPin());
                this.circuit.addConnector(nc);

                // find UI ports
                javafx.scene.Node srcPort = findPortNode(newSrc.getId(), nc.getSourcePin(), com.logiccircuit.ui.components.Port.PortType.OUTPUT);
                javafx.scene.Node tgtPort = findPortNode(newTgt.getId(), nc.getTargetPin(), com.logiccircuit.ui.components.Port.PortType.INPUT);
                if (srcPort != null && tgtPort != null) {
                    com.logiccircuit.ui.components.WireComponent wire = new com.logiccircuit.ui.components.WireComponent(0,0,0,0);
                    int insertIndex = 0;
                    if (!drawingArea.getChildren().isEmpty() && drawingArea.getChildren().get(0) instanceof javafx.scene.canvas.Canvas) {
                        insertIndex = 1;
                    }
                    drawingArea.getChildren().add(insertIndex, wire);
                    wire.connect(srcPort, tgtPort);
                }
            }
        }
    }

    private javafx.scene.Node findPortNode(String modelCompId, int pinIndex, com.logiccircuit.ui.components.Port.PortType expectedType) {
        for (javafx.scene.Node n : drawingArea.getChildren()) {
            if (n instanceof com.logiccircuit.ui.components.Port) {
                com.logiccircuit.ui.components.Port p = (com.logiccircuit.ui.components.Port) n;
                if (p.getModelComponent() != null && p.getModelComponent().getId().equals(modelCompId)
                        && p.getPinIndex() == pinIndex && p.getType() == expectedType) {
                    return p;
                }
            }
        }
        return null;
    }
}



