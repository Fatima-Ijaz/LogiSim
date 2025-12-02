package com.logiccircuit.ui.components;

import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import com.logiccircuit.business.entities.Component;

/**
 * A small circular port that sits on the workspace and binds to a parent node's
 * layout so wires can visually connect to exact input/output terminals.
 */
public class Port extends Circle {
    public enum PortType { INPUT, OUTPUT }

    private final Node ownerNode; // the visual node this port belongs to
    private final double offsetX; // offset relative to owner's layoutX
    private final double offsetY; // offset relative to owner's layoutY
    private final PortType type;
    private final int pinIndex;
    private Component modelComponent; // logical component this port belongs to

    public Port(Node ownerNode, double offsetX, double offsetY, PortType type, int pinIndex) {
        super(6, Color.web("#FFD54F")); // amber/yellow so ports are visible
        this.ownerNode = ownerNode;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.type = type;
        this.pinIndex = pinIndex;

        setStroke(Color.BLACK);
        setStrokeWidth(1);
        setPickOnBounds(true);

        // Make sure ports are visible and clickable
        setMouseTransparent(false);

        // Port is added to the same parent as owner (workspace drawing area)
        // Bind its layout to owner's layout + offsets so it follows when owner moves
        layoutXProperty().bind(Bindings.createDoubleBinding(
            () -> ownerNode.getLayoutX() + offsetX,
            ownerNode.layoutXProperty()
        ));
        layoutYProperty().bind(Bindings.createDoubleBinding(
            () -> ownerNode.getLayoutY() + offsetY,
            ownerNode.layoutYProperty()
        ));

        // Add visual feedback for ports
        setOnMouseEntered(e -> {
            setRadius(8);
            setStrokeWidth(2);
        });
        
        setOnMouseExited(e -> {
            setRadius(6);
            setStrokeWidth(1);
        });
    }

    public PortType getType() { return type; }
    public int getPinIndex() { return pinIndex; }

    public void setModelComponent(Component comp) { this.modelComponent = comp; }
    public Component getModelComponent() { return this.modelComponent; }
    public Node getOwnerNode() { return ownerNode; }
    
    @Override
    public String toString() {
        return "Port{" + type + ", pin=" + pinIndex + ", owner=" + ownerNode + "}";
    }
}



