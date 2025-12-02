// ui/components/SwitchNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.ui.UndoManager;
import com.logiccircuit.ui.commands.ToggleSwitchCommand;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

/**
 * Visual representation of a Switch (input) component on the canvas.
 * Displays a toggle switch that can be clicked to change state.
 */
public class SwitchNode extends StackPane {
    private boolean isOn = false;
    private Rectangle base;
    private Circle toggle;

    /**
     * Constructs the switch visual node with initial appearance and interaction.
     */
    public SwitchNode() {
        initializeVisuals();
        setupInteractivity();
    }

    private void initializeVisuals() {
        setPrefSize(60, 40);

        // Base
        base = new Rectangle(50, 20, Color.GRAY);
        base.setArcWidth(10);
        base.setArcHeight(10);
        base.setStroke(Color.BLACK);
        base.setStrokeWidth(2);

        // Toggle circle
        toggle = new Circle(15, 10, 8, Color.WHITE);
        toggle.setStroke(Color.BLACK);
        toggle.setStrokeWidth(1);

        // Label
        Text label = new Text("SW");
        label.setFill(Color.BLACK);

        getChildren().addAll(base, toggle, label);
        updateVisualState();
    }

    private void setupInteractivity() {
        setOnMouseClicked(e -> {
            Object model = getUserData();
            boolean next = !isOn;
            if (model instanceof com.logiccircuit.business.entities.Switch) {
                com.logiccircuit.business.entities.Switch sw = (com.logiccircuit.business.entities.Switch) model;
                // Use undoable toggle command
                UndoManager.getInstance().executeCommand(new ToggleSwitchCommand(sw, this, next));
            } else {
                // no model attached, just toggle visual
                toggle();
            }
            e.consume();
        });

        // Make switch movable by dragging
        setOnMousePressed(e -> {
            toFront();
            e.consume();
        });

        setOnMouseDragged(e -> {
            setLayoutX(getLayoutX() + e.getX() - getWidth() / 2);
            setLayoutY(getLayoutY() + e.getY() - getHeight() / 2);
            e.consume();
        });
    }

    public void toggle() {
        isOn = !isOn;
        updateVisualState();
    }

    private void updateVisualState() {
        if (isOn) {
            base.setFill(Color.LIMEGREEN);
            toggle.setCenterX(35); // Move to right
        } else {
            base.setFill(Color.GRAY);
            toggle.setCenterX(15); // Move to left
        }
    }

    public boolean isOn() {
        return isOn;
    }

    public void setOn(boolean on) {
        this.isOn = on;
        updateVisualState();
    }
}



