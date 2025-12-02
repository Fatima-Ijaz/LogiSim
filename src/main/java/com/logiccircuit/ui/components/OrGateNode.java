// ui/components/OrGateNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.business.entities.OrGate;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

public class OrGateNode extends Pane {
    private final OrGate gate;
    private Line input1, input2, output;
    private CubicCurve backCurve, frontCurve1, frontCurve2;

    public OrGateNode(OrGate gate) {
        this.gate = gate;
        initializeVisuals();
        setupInteractivity();
    }

    private void initializeVisuals() {
        setPrefSize(200, 150);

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

        // Create OR gate curve using CubicCurve
        double[] curvePoints = gate.getBackCurvePoints();
        backCurve = new CubicCurve();
        backCurve.setStartX(curvePoints[0]);
        backCurve.setStartY(curvePoints[1]);
        backCurve.setControlX1(curvePoints[2]);
        backCurve.setControlY1(curvePoints[3]);
        backCurve.setControlX2(curvePoints[4]);
        backCurve.setControlY2(curvePoints[5]);
        backCurve.setEndX(curvePoints[6]);
        backCurve.setEndY(curvePoints[7]);

        // Create front curve (OR shape)
        int x = (int) curvePoints[6];
        int y = (int) curvePoints[7];
        int w = 140, h = 90;

        frontCurve1 = new CubicCurve();
        frontCurve1.setStartX(x);
        frontCurve1.setStartY(y + h);
        frontCurve1.setControlX1(x + w * 0.20);
        frontCurve1.setControlY1(y + h);
        frontCurve1.setControlX2(x + w * 0.92);
        frontCurve1.setControlY2(y + h * 0.83);
        frontCurve1.setEndX(x + w);
        frontCurve1.setEndY(y + h / 2);

        frontCurve2 = new CubicCurve();
        frontCurve2.setStartX(x + w);
        frontCurve2.setStartY(y + h / 2);
        frontCurve2.setControlX1(x + w * 0.92);
        frontCurve2.setControlY1(y + h * 0.17);
        frontCurve2.setControlX2(x + w * 0.20);
        frontCurve2.setControlY2(y);
        frontCurve2.setEndX(x);
        frontCurve2.setEndY(y);

        // Style all shapes
        Color strokeColor = Color.BLACK;
        double strokeWidth = 2.0;

        styleShape(input1, strokeColor, strokeWidth);
        styleShape(input2, strokeColor, strokeWidth);
        styleShape(output, strokeColor, strokeWidth);
        styleShape(backCurve, strokeColor, strokeWidth);
        styleShape(frontCurve1, strokeColor, strokeWidth);
        styleShape(frontCurve2, strokeColor, strokeWidth);

        // Add centered label inside front semicircle area
        double cx = x + w * 0.5;
        double cy = y + h * 0.5;
        javafx.scene.text.Text label = new javafx.scene.text.Text(cx - 14, cy + 5, "OR");
        label.setFill(Color.BLACK);

        getChildren().addAll(backCurve, frontCurve1, frontCurve2, input1, input2, output, label);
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



