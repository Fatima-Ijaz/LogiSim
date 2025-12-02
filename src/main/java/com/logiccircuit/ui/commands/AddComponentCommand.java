package com.logiccircuit.ui.commands;

import com.logiccircuit.ui.UndoableCommand;
import com.logiccircuit.ui.UndoManager;
import com.logiccircuit.ui.WorkspaceCanvas;
import com.logiccircuit.business.entities.Component;
import javafx.scene.Node;
import java.util.List;

/**
 * Command to add a component to the circuit. Handles both the business model
 * and the visual representation (view nodes and ports). Supports undo by
 * removing the component from both model and view.
 */
public class AddComponentCommand implements UndoableCommand {
    private WorkspaceCanvas workspace;
    private Component model;
    private Node viewNode;
    private List<Node> ports;

    /**
     * Constructs a command to add a component.
     *
     * @param workspace the canvas to which the component is added
     * @param model the business entity component
     * @param viewNode the visual representation of the component
     * @param ports list of port nodes for the component
     */
    public AddComponentCommand(WorkspaceCanvas workspace, Component model, Node viewNode, List<Node> ports) {
        this.workspace = workspace;
        this.model = model;
        this.viewNode = viewNode;
        this.ports = ports;
    }

    @Override
    public void execute() {
        // add model and view
        if (workspace.getCircuit() != null && model != null)
            workspace.getCircuit().addComponent(model);
        if (viewNode != null)
            workspace.getDrawingArea().getChildren().add(viewNode);
        // attach position binding so moving the view updates model coordinates
        if (viewNode != null) {
            workspace.attachModelPositionBinding(viewNode);
        }
        if (ports != null && !ports.isEmpty())
            workspace.getDrawingArea().getChildren().addAll(ports);
    }

    @Override
    public void undo() {
        // remove view and model
        if (viewNode != null)
            workspace.getDrawingArea().getChildren().remove(viewNode);
        if (ports != null && !ports.isEmpty())
            workspace.getDrawingArea().getChildren().removeAll(ports);
        if (workspace.getCircuit() != null && model != null)
            workspace.getCircuit().removeComponent(model);
    }
}



