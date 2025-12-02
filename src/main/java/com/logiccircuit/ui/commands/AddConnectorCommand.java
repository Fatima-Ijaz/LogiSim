package com.logiccircuit.ui.commands;

import com.logiccircuit.ui.UndoableCommand;
import com.logiccircuit.ui.components.WireComponent;
import com.logiccircuit.business.entities.Connector;
import com.logiccircuit.ui.WorkspaceCanvas;
import javafx.scene.Node;

/**
 * Command to add a connector (wire/connection) between two components.
 * Manages both the visual wire representation and the business model connector.
 * Supports undo by removing both wire and connector.
 */
public class AddConnectorCommand implements UndoableCommand {
    private WorkspaceCanvas workspace;
    private WireComponent wire;
    private Connector connector;

    /**
     * Constructs a command to add a connector.
     *
     * @param workspace the canvas to which the connector is added
     * @param wire the visual wire representation
     * @param connector the business entity connector
     */
    public AddConnectorCommand(WorkspaceCanvas workspace, WireComponent wire, Connector connector) {
        this.workspace = workspace;
        this.wire = wire;
        this.connector = connector;
    }

    @Override
    public void execute() {
        if (wire != null)
            workspace.getDrawingArea().getChildren().add(0, wire);
        if (workspace.getCircuit() != null && connector != null)
            workspace.getCircuit().addConnector(connector);
    }

    @Override
    public void undo() {
        if (wire != null)
            workspace.getDrawingArea().getChildren().remove(wire);
        if (workspace.getCircuit() != null && connector != null)
            workspace.getCircuit().removeConnector(connector);
    }
}



