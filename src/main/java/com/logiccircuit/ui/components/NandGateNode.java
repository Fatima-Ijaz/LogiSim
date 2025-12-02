// ui/components/NandGateNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.business.entities.NandGate;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

public class NandGateNode extends Pane {
    private final NandGate gate;
    
    public NandGateNode(NandGate gate) {
        this.gate = gate;
        initializeVisuals();
        setupInteractivity();
    }
    
    private void initializeVisuals() {
        setPrefSize(240, 150);
        
        // Convert AWT shapes to JavaFX shapes
        
        // Top line
        Line topLine = new Line(
            gate.getTopLine().getX1(), gate.getTopLine().getY1(),
            gate.getTopLine().getX2(), gate.getTopLine().getY2()
        );
        
        // Bottom line
        Line bottomLine = new Line(
            gate.getBottomLine().getX1(), gate.getBottomLine().getY1(),
            gate.getBottomLine().getX2(), gate.getBottomLine().getY2()
        );
        
        // Left line
        Line leftLine = new Line(
            gate.getLeftLine().getX1(), gate.getLeftLine().getY1(),
            gate.getLeftLine().getX2(), gate.getLeftLine().getY2()
        );
        
        // Right arc (semicircle)
        Arc rightArc = new Arc();
        rightArc.setCenterX(gate.getRightArc().getX() + gate.getRightArc().getWidth()/2);
        rightArc.setCenterY(gate.getRightArc().getY() + gate.getRightArc().getHeight()/2);
        rightArc.setRadiusX(gate.getRightArc().getWidth()/2);
        rightArc.setRadiusY(gate.getRightArc().getHeight()/2);
        rightArc.setStartAngle(270);
        rightArc.setLength(180);
        rightArc.setType(ArcType.OPEN);
        
        // Input lines
        Line input1 = new Line(
            gate.getInput1().getX1(), gate.getInput1().getY1(),
            gate.getInput1().getX2(), gate.getInput1().getY2()
        );
        
        Line input2 = new Line(
            gate.getInput2().getX1(), gate.getInput2().getY1(),
            gate.getInput2().getX2(), gate.getInput2().getY2()
        );
        
        // Output bubble
        Circle bubble = new Circle(
            gate.getOutputBubble().getX() + gate.getOutputBubble().getWidth()/2,
            gate.getOutputBubble().getY() + gate.getOutputBubble().getHeight()/2,
            gate.getOutputBubble().getWidth()/2
        );
        
        // Output line
        Line output = new Line(
            gate.getOutput().getX1(), gate.getOutput().getY1(),
            gate.getOutput().getX2(), gate.getOutput().getY2()
        );
        
        // Style all shapes
        Color strokeColor = Color.BLACK;
        double strokeWidth = 2.0;
        
        styleShape(topLine, strokeColor, strokeWidth);
        styleShape(bottomLine, strokeColor, strokeWidth);
        styleShape(leftLine, strokeColor, strokeWidth);
        styleShape(rightArc, strokeColor, strokeWidth);
        styleShape(input1, strokeColor, strokeWidth);
        styleShape(input2, strokeColor, strokeWidth);
        styleShape(output, strokeColor, strokeWidth);
        
        // Style bubble (filled white with black border)
        bubble.setStroke(strokeColor);
        bubble.setStrokeWidth(strokeWidth);
        bubble.setFill(Color.WHITE);
        
        // Add centered label inside gate body
        double leftX = gate.getLeftLine().getX1();
        double topY = gate.getTopLine().getY1();
        double rightX = rightArc.getCenterX() + rightArc.getRadiusX();
        double bottomY = gate.getBottomLine().getY1();
        double cx = leftX + (rightX - leftX) * 0.5;
        double cy = topY + (bottomY - topY) * 0.5;

        javafx.scene.text.Text label = new javafx.scene.text.Text(cx - 14, cy + 5, "NAND");
        label.setFill(Color.BLACK);

        getChildren().addAll(topLine, bottomLine, leftLine, rightArc, input1, input2, bubble, output, label);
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



