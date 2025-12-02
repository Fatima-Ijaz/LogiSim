package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;

/**
 * Geometry model for an OR gate used by the UI. Computes control points
 * for the curved back and provides input/output anchor lines for rendering
 * and connection placement.
 *
 * Important fields:
 * - x,y,width,height: bounding box
 * - input1,input2: input anchor lines
 * - output: output anchor line
 *
 * Usage: Construct with bounds and use getters when drawing the gate.
 */
public class OrGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;
    private Line2D output;

    // Control points for back concave curve
    private double cx1, cy1, cx2, cy2;

    public OrGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        // Back curve control points
        this.cx1 = x + width * 0.25;
        this.cy1 = y + height - 12;
        this.cx2 = x + width * 0.25;
        this.cy2 = y + 12;

        // Compute input positions along curve
        double topY = y + 22;
        double botY = y + height - 22;

        double tTop = solveForY(topY);
        double tBot = solveForY(botY);

        Point2D.Double topPoint = bezier(tTop);
        Point2D.Double botPoint = bezier(tBot);

        // Initialize inputs/outputs
        this.input1 = new Line2D.Double(x - 60, topY, topPoint.x, topPoint.y);
        this.input2 = new Line2D.Double(x - 60, botY, botPoint.x, botPoint.y);
        this.output = new Line2D.Double(x + width, y + height / 2, x + width + 60, y + height / 2);
    }

    // Cubic Bezier formula
    private Point2D.Double bezier(double t) {
        double mt = 1 - t;
        double x0 = x;
        double y0 = y + height;
        double x3 = x;
        double y3 = y;
        double bx = mt * mt * mt * x0 + 3 * mt * mt * t * cx1 + 3 * mt * t * t * cx2 + t * t * t * x3;
        double by = mt * mt * mt * y0 + 3 * mt * mt * t * cy1 + 3 * mt * t * t * cy2 + t * t * t * y3;
        return new Point2D.Double(bx, by);
    }

    private double solveForY(double targetY) {
        double bestT = 0;
        double bestDiff = 99999;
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
     * Returns the output anchor line.
     * @return output line
     */
    public Line2D getOutput() {
        return output;
    }

    // Optional: get curve points for drawing
    /**
     * Returns control points describing the back curve for rendering.
     * @return array of doubles representing curve control points
     */
    public double[] getBackCurvePoints() {
        return new double[] { x, y + height, cx1, cy1, cx2, cy2, x, y };
    }
}



