// ui/components/LEDNode.java
package com.logiccircuit.ui.components;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.Glow;

/**
 * Visual representation of an LED (Light-Emitting Diode) output component.
 * Displays a glowing circle that changes color based on its active state.
 */
public class LEDNode extends StackPane {
    private boolean isLit = false;
    private Circle led;
    private Glow glowEffect;
    
    /**
     * Constructs the LED visual node with initial appearance and interactivity.
     */
    public LEDNode() {
        initializeVisuals();
        setupDragHandlers();
    }
    
    private void initializeVisuals() {
        setPrefSize(40, 60);
        
        // Base
        Rectangle base = new Rectangle(30, 15, Color.DARKGRAY);
        base.setArcWidth(5);
        base.setArcHeight(5);
        base.setStroke(Color.BLACK);
        base.setStrokeWidth(1);
        
        // LED
        led = new Circle(15, 0, 10, Color.RED);
        led.setStroke(Color.BLACK);
        led.setStrokeWidth(1);
        
        // Glow effect
        glowEffect = new Glow();
        glowEffect.setLevel(0.7);
        
        getChildren().addAll(base, led);
        updateVisualState();
    }

    // Allow LED to be moved by dragging
    private void setupDragHandlers() {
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
    
    public void setLit(boolean lit) {
        this.isLit = lit;
        updateVisualState();
    }
    
    private void updateVisualState() {
        if (isLit) {
            led.setFill(Color.RED);
            led.setEffect(glowEffect);
        } else {
            led.setFill(Color.DARKRED);
            led.setEffect(null);
        }
    }
    
    public boolean isLit() {
        return isLit;
    }
}



