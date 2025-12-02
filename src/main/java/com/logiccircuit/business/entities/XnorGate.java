package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Ellipse2D;

/**
 * Geometry model for XNOR gate (XOR with inversion bubble). Provides the
 * input/output anchors, bubble geometry and back curve control points for
 * rendering by the UI.
 */
public class XnorGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;
    private Line2D output;
    private Ellipse2D bubble;

    // XOR shift for the extra outer curve
    private double shift = 20;

    // Back curve control points
    private double cx1, cy1, cx2, cy2;

    public XnorGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        // XOR back curve points
        this.cx1 = x + 36 - shift;
        this.cy1 = y + height - 12;
        this.cx2 = x + 36 - shift;
        this.cy2 = y + 12;

        // Input Y positions
        double topY = y + 22;
        double botY = y + height - 22;

        double tTop = solveForY(topY);
        double tBot = solveForY(botY);

        Point2D.Double topPoint = bezier(tTop);
        Point2D.Double botPoint = bezier(tBot);

        // Input lines
        this.input1 = new Line2D.Double(x - 90, topY, topPoint.x, topPoint.y);
        this.input2 = new Line2D.Double(x - 90, botY, botPoint.x, botPoint.y);

        // Bubble (small circle at tip)
        int bubbleR = 12;
        // Place the bubble so it attaches directly to the visual front curve
        double bubbleX = x - shift + width; // align to front curve right edge
        double bubbleY = y + height / 2.0 - bubbleR / 2.0;
        this.bubble = new Ellipse2D.Double(bubbleX, bubbleY, bubbleR, bubbleR);

        // Output line starts at the bubble's rightmost edge
        this.output = new Line2D.Double(bubbleX + bubbleR, y + height / 2.0, bubbleX + bubbleR + 50, y + height / 2.0);
    }

    // Cubic Bezier point
    private Point2D.Double bezier(double t) {
        double mt = 1 - t;
        double x0 = x - shift;
        double y0 = y + height;
        double x3 = x - shift;
        double y3 = y;
        double bx = mt * mt * mt * x0 + 3 * mt * mt * t * cx1 + 3 * mt * t * t * cx2 + t * t * t * x3;
        double by = mt * mt * mt * y0 + 3 * mt * mt * t * cy1 + 3 * mt * t * t * cy2 + t * t * t * y3;
        return new Point2D.Double(bx, by);
    }

    private double solveForY(double targetY) {
        double bestT = 0;
        double bestDiff = Double.MAX_VALUE;
        for (double t = 0; t <= 1; t += 0.0005) {
            double mt = 1 - t;
            double y0 = y + height;
            double y3 = y;
            double by = mt * mt * mt * y0 + 3 * mt * mt * t * cy1 + 3 * mt * t * t * cy2 + t * t * t * y3;
            double diff = Math.abs(by - targetY);
            if (diff < bestDiff) {
                bestDiff = diff;
                bestT = t;
            }
        }
        return bestT;
    }

    /** @return first input anchor line */
    public Line2D getInput1() {
        return input1;
    }

    /** @return second input anchor line */
    public Line2D getInput2() {
        return input2;
    }

    /** @return output anchor line */
    public Line2D getOutput() {
        return output;
    }

    /** @return inversion bubble */
    public Ellipse2D getBubble() {
        return bubble;
    }

    /** @return back curve control points for rendering */
    public double[] getBackCurvePoints() {
        return new double[] { x - shift, y + height, cx1, cy1, cx2, cy2, x - shift, y };
    }
}



