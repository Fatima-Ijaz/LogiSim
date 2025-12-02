package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

/**
 * Geometry model for an XOR gate. Provides the extra shifted outer curve
 * specific to XOR visuals as well as input/output anchor lines.
 */
public class XorGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;
    private Line2D output;

    // XOR-specific curve shift for the extra outer curve
    private double shift = 20;

    // Back curve control points
    private double cx1, cy1, cx2, cy2;

    public XorGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        // Shifted back curve control points
        this.cx1 = x + 36 - shift;
        this.cy1 = y + height - 12;
        this.cx2 = x + 36 - shift;
        this.cy2 = y + 12;

        // Input Y positions
        double topY = y + 22;
        double botY = y + height - 22;

        // Solve for t to get exact points on XOR curve
        double tTop = solveForY(topY);
        double tBot = solveForY(botY);

        Point2D.Double topPoint = bezier(tTop);
        Point2D.Double botPoint = bezier(tBot);

        // Initialize input/output lines
        this.input1 = new Line2D.Double(x - 90, topY, topPoint.x, topPoint.y);
        this.input2 = new Line2D.Double(x - 90, botY, botPoint.x, botPoint.y);
        // Move the logical output start to align with the visual front curve (account for shift)
        double outStartX = x - shift + width;
        this.output = new Line2D.Double(outStartX, y + height / 2, outStartX + 60, y + height / 2);
    }

    // Cubic Bezier formula for XOR outer curve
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

    /**
     * Returns the first input anchor line.
     * @return input1 line
     */
    public Line2D getInput1() {
        return input1;
    }

    /**
     * Returns the second input anchor line.
     * @return input2 line
     */
    public Line2D getInput2() {
        return input2;
    }

    /**
     * Returns the logical output anchor line.
     * @return output line
     */
    public Line2D getOutput() {
        return output;
    }

    /**
     * Returns back curve control points for rendering.
     * @return array of control point doubles
     */
    public double[] getBackCurvePoints() {
        return new double[] { x - shift, y + height, cx1, cy1, cx2, cy2, x - shift, y };
    }
}



