// ui/components/GateNode.java
package com.logiccircuit.ui.components;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

/**
 * Abstract base class for all logic gate visual nodes. Provides common
 * functionality for drag handling and interactivity shared by specific gate
 * implementations (AND, OR, NOT, NAND, NOR, XOR, XNOR).
 */
public abstract class GateNode extends Pane {
    protected Shape gateShape;
    protected boolean isActive = false;
    
    /**
     * Constructs an abstract gate node with default size and interaction handlers.
     */
    public GateNode() {
        setPrefSize(120, 80);
        setupDragHandlers();
        setupInteractivity();
    }
    
    protected void setupDragHandlers() {
        setOnMousePressed(e -> {
            toFront(); // Bring to front when dragging
            e.consume();
        });
        
        setOnMouseDragged(e -> {
            setLayoutX(getLayoutX() + e.getX() - getWidth()/2);
            setLayoutY(getLayoutY() + e.getY() - getHeight()/2);
            e.consume();
        });
    }
    
    protected void setupInteractivity() {
        setOnMouseEntered(e -> {
            if (gateShape != null) {
                gateShape.setStroke(Color.RED);
            }
        });
        
        setOnMouseExited(e -> {
            if (gateShape != null) {
                gateShape.setStroke(Color.BLACK);
            }
        });
    }
    
    public void setActive(boolean active) {
        this.isActive = active;
        updateVisualState();
    }
    
    protected abstract void updateVisualState();
}



