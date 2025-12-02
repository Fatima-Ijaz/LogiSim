// ui/components/NotGateNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.business.entities.NotGate;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

/**
 * Visual representation of a NOT gate component on the workspace canvas.
 * Renders the inverted triangle or circle symbol used for logical negation.
 */
public class NotGateNode extends Pane {
    private final NotGate gate;
    
    /**
     * Constructs the visual node for a NOT gate.
     *
     * @param gate the NOT gate business entity to visualize
     */
    public NotGateNode(NotGate gate) {
        this.gate = gate;
        initializeVisuals();
        setupInteractivity();
    }
    
    private void initializeVisuals() {
        setPrefSize(200, 150);
        
        // Input line
        Line input = new Line(
            gate.getInput().getX1(), gate.getInput().getY1(),
            gate.getInput().getX2(), gate.getInput().getY2()
        );
        
        // Triangle
        double[][] trianglePoints = gate.getTrianglePoints();
        Polygon triangle = new Polygon();
        triangle.getPoints().addAll(
            trianglePoints[0][0], trianglePoints[0][1], // top-left
            trianglePoints[1][0], trianglePoints[1][1], // bottom-left  
            trianglePoints[2][0], trianglePoints[2][1]  // apex
        );
        
        // Bubble
        Circle bubble = new Circle(
            gate.getBubble().getX() + gate.getBubble().getWidth()/2,
            gate.getBubble().getY() + gate.getBubble().getHeight()/2,
            gate.getBubble().getWidth()/2
        );
        
        // Output line
        Line output = new Line(
            gate.getOutput().getX1(), gate.getOutput().getY1(),
            gate.getOutput().getX2(), gate.getOutput().getY2()
        );
        
        // Style shapes
        Color strokeColor = Color.BLACK;
        double strokeWidth = 2.0;
        
        styleShape(input, strokeColor, strokeWidth);
        styleShape(triangle, strokeColor, strokeWidth);
        styleShape(output, strokeColor, strokeWidth);
        
        // Style bubble (filled white with black border)
        bubble.setStroke(strokeColor);
        bubble.setStrokeWidth(strokeWidth);
        bubble.setFill(Color.WHITE);
        
        // Add centered label inside triangle body
        double minX = Math.min(Math.min(trianglePoints[0][0], trianglePoints[1][0]), trianglePoints[2][0]);
        double maxX = Math.max(Math.max(trianglePoints[0][0], trianglePoints[1][0]), trianglePoints[2][0]);
        double minY = Math.min(Math.min(trianglePoints[0][1], trianglePoints[1][1]), trianglePoints[2][1]);
        double maxY = Math.max(Math.max(trianglePoints[0][1], trianglePoints[1][1]), trianglePoints[2][1]);
        double cx = minX + (maxX - minX) * 0.5;
        double cy = minY + (maxY - minY) * 0.5;

        javafx.scene.text.Text label = new javafx.scene.text.Text(cx - 12, cy + 5, "NOT");
        label.setFill(Color.BLACK);

        getChildren().addAll(input, triangle, bubble, output, label);
    }
    
    private void styleShape(Shape shape, Color color, double width) {
        shape.setStroke(color);
        shape.setStrokeWidth(width);
        shape.setFill(Color.TRANSPARENT);
    }
    
    private void setupInteractivity() {
        setOnMousePressed(e -> {
            toFront();
            e.consume();
        });
        
        setOnMouseDragged(e -> {
            setLayoutX(getLayoutX() + e.getX() - getWidth()/2);
            setLayoutY(getLayoutY() + e.getY() - getHeight()/2);
            e.consume();
        });
    }
}



