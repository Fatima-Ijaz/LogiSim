// ui/components/XnorGateNode.java
package com.logiccircuit.ui.components;

import com.logiccircuit.business.entities.XnorGate;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

public class XnorGateNode extends Pane {
    private final XnorGate gate;
    
    public XnorGateNode(XnorGate gate) {
        this.gate = gate;
        initializeVisuals();
        setupInteractivity();
    }
    
    private void initializeVisuals() {
        setPrefSize(200, 150);
        
        // Input lines
        Line input1 = new Line(
            gate.getInput1().getX1(), gate.getInput1().getY1(),
            gate.getInput1().getX2(), gate.getInput1().getY2()
        );
        
        Line input2 = new Line(
            gate.getInput2().getX1(), gate.getInput2().getY1(),
            gate.getInput2().getX2(), gate.getInput2().getY2()
        );
        
        // Output line
        Line output = new Line(
            gate.getOutput().getX1(), gate.getOutput().getY1(),
            gate.getOutput().getX2(), gate.getOutput().getY2()
        );
        
        // Bubble
        Circle bubble = new Circle(
            gate.getBubble().getX() + gate.getBubble().getWidth()/2,
            gate.getBubble().getY() + gate.getBubble().getHeight()/2,
            gate.getBubble().getWidth()/2
        );
        
        // Create XNOR back curves (double curve like XOR)
        double[] backCurvePoints = gate.getBackCurvePoints();
        CubicCurve outerBack = new CubicCurve();
        outerBack.setStartX(backCurvePoints[0]);
        outerBack.setStartY(backCurvePoints[1]);
        outerBack.setControlX1(backCurvePoints[2]);
        outerBack.setControlY1(backCurvePoints[3]);
        outerBack.setControlX2(backCurvePoints[4]);
        outerBack.setControlY2(backCurvePoints[5]);
        outerBack.setEndX(backCurvePoints[6]);
        outerBack.setEndY(backCurvePoints[7]);

        // inner curve should be to the LEFT of the outer curve so it appears on the left side
        final double INNER_SHIFT_LEFT = -20.0;
        CubicCurve innerBack = new CubicCurve();
        innerBack.setStartX(backCurvePoints[0] + INNER_SHIFT_LEFT);
        innerBack.setStartY(backCurvePoints[1]);
        innerBack.setControlX1(backCurvePoints[2] + INNER_SHIFT_LEFT);
        innerBack.setControlY1(backCurvePoints[3]);
        innerBack.setControlX2(backCurvePoints[4] + INNER_SHIFT_LEFT);
        innerBack.setControlY2(backCurvePoints[5]);
        innerBack.setEndX(backCurvePoints[6] + INNER_SHIFT_LEFT);
        innerBack.setEndY(backCurvePoints[7]);
        
        // Create front curves
        int x = (int) backCurvePoints[6];
        int y = (int) backCurvePoints[7];
        int w = 140, h = 90;
        
        CubicCurve frontCurve1 = new CubicCurve();
        frontCurve1.setStartX(x);
        frontCurve1.setStartY(y + h);
        frontCurve1.setControlX1(x + w * 0.20);
        frontCurve1.setControlY1(y + h);
        frontCurve1.setControlX2(x + w * 0.92);
        frontCurve1.setControlY2(y + h * 0.83);
        frontCurve1.setEndX(x + w);
        frontCurve1.setEndY(y + h / 2);
        
        CubicCurve frontCurve2 = new CubicCurve();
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
        styleShape(innerBack, strokeColor, strokeWidth);
        styleShape(outerBack, strokeColor, strokeWidth);
        styleShape(frontCurve1, strokeColor, strokeWidth);
        styleShape(frontCurve2, strokeColor, strokeWidth);
        
        // Style bubble
        bubble.setStroke(strokeColor);
        bubble.setStrokeWidth(strokeWidth);
        bubble.setFill(Color.WHITE);
        

        // Add centered label inside front semicircle area
        double cx = x + w * 0.5;
        double cy = y + h * 0.5;
        javafx.scene.text.Text label = new javafx.scene.text.Text(cx - 16, cy + 5, "XNOR");
        label.setFill(Color.BLACK);

        // Add curves and other shapes (inner first so outer sits on top)
        getChildren().addAll(innerBack, outerBack, frontCurve1, frontCurve2, input1, input2, bubble, output, label);

        // Align output start to bubble right edge so output touches the bubble/semi-circle
        double bubbleRight = gate.getBubble().getX() + gate.getBubble().getWidth();
        output.setStartX(bubbleRight);
        output.setStartY(y + h / 2);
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



