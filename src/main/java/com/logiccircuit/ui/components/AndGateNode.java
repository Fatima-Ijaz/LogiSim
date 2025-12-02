// ui/components/AndGateNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.business.entities.AndGate;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

/**
 * Visual representation of an AND gate component on the workspace canvas.
 * Renders the gate shape and manages interaction behavior.
 */
public class AndGateNode extends Pane {
    private final AndGate gate;
    // keep references to key connection lines so ports can be positioned from
    // visuals
    private Line topLine, bottomLine, leftLine, input1, input2, output;
    private Arc rightArc;

    /**
     * Constructs the visual node for an AND gate.
     *
     * @param gate the AND gate business entity to visualize
     */
    public AndGateNode(AndGate gate) {
        this.gate = gate;
        initializeVisuals();
        setupInteractivity();
    }

    private void initializeVisuals() {
        setPrefSize(200, 150);

        // Convert AWT shapes to JavaFX shapes
        topLine = new Line(
                gate.getTopLine().getX1(), gate.getTopLine().getY1(),
                gate.getTopLine().getX2(), gate.getTopLine().getY2());

        bottomLine = new Line(
                gate.getBottomLine().getX1(), gate.getBottomLine().getY1(),
                gate.getBottomLine().getX2(), gate.getBottomLine().getY2());

        leftLine = new Line(
                gate.getLeftLine().getX1(), gate.getLeftLine().getY1(),
                gate.getLeftLine().getX2(), gate.getLeftLine().getY2());

        rightArc = new Arc();
        rightArc.setCenterX(gate.getRightArc().getX() + gate.getRightArc().getWidth() / 2);
        rightArc.setCenterY(gate.getRightArc().getY() + gate.getRightArc().getHeight() / 2);
        rightArc.setRadiusX(gate.getRightArc().getWidth() / 2);
        rightArc.setRadiusY(gate.getRightArc().getHeight() / 2);
        rightArc.setStartAngle(270);
        rightArc.setLength(180);
        rightArc.setType(ArcType.OPEN);

        // Input lines
        input1 = new Line(
                gate.getInput1().getX1(), gate.getInput1().getY1(),
                gate.getInput1().getX2(), gate.getInput1().getY2());

        input2 = new Line(
                gate.getInput2().getX1(), gate.getInput2().getY1(),
                gate.getInput2().getX2(), gate.getInput2().getY2());

        // Output line
        output = new Line(
                gate.getOutput().getX1(), gate.getOutput().getY1(),
                gate.getOutput().getX2(), gate.getOutput().getY2());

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

        // Add centered label inside gate body (avoid border overlap)
        double leftX = gate.getLeftLine().getX1();
        double topY = gate.getTopLine().getY1();
        double rightX = rightArc.getCenterX() + rightArc.getRadiusX();
        double bottomY = gate.getBottomLine().getY1();
        double cx = leftX + (rightX - leftX) * 0.5;
        double cy = topY + (bottomY - topY) * 0.5;

        javafx.scene.text.Text label = new javafx.scene.text.Text(cx - 12, cy + 5, "AND");
        label.setFill(Color.BLACK);

        getChildren().addAll(topLine, bottomLine, leftLine, rightArc, input1, input2, output, label);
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
            setLayoutX(getLayoutX() + e.getX() - getWidth() / 2);
            setLayoutY(getLayoutY() + e.getY() - getHeight() / 2);
            e.consume();
        });
    }

    // Port anchor getters (coordinates are in node-local space)
    public double getInput1AnchorX() {
        return input1.getStartX();
    }

    public double getInput1AnchorY() {
        return input1.getStartY();
    }

    public double getInput2AnchorX() {
        return input2.getStartX();
    }

    public double getInput2AnchorY() {
        return input2.getStartY();
    }

    public double getOutputAnchorX() {
        return output.getEndX();
    }

    public double getOutputAnchorY() {
        return output.getEndY();
    }
}



