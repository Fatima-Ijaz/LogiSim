package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Ellipse2D;

public class NorGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;
    private Line2D output;

    private Ellipse2D bubble;

    private double cx1, cy1, cx2, cy2;

    public NorGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        // SAME CURVE AS OR GATE
        this.cx1 = x + width * 0.25;
        this.cy1 = y + height - 12;
        this.cx2 = x + width * 0.25;
        this.cy2 = y + 12;

        double topY = y + 22;
        double botY = y + height - 22;

        double tTop = solveForY(topY);
        double tBot = solveForY(botY);

        Point2D.Double topPoint = bezier(tTop);
        Point2D.Double botPoint = bezier(tBot);

        this.input1 = new Line2D.Double(x - 60, topY, topPoint.x, topPoint.y);
        this.input2 = new Line2D.Double(x - 60, botY, botPoint.x, botPoint.y);

        // Place NOR bubble so its left edge touches the front curve tip
        double tipX = x + width; // visual front curve right edge
        double tipY = y + height / 2.0; // center

        int bubbleR = 12;
        // set bubble's left X to tipX so it sits just outside and touches the semicircle
        double bubbleX = tipX;
        double bubbleY = tipY - bubbleR / 2.0;
        this.bubble = new Ellipse2D.Double(bubbleX, bubbleY, bubbleR, bubbleR);

        // Output starts at bubble's rightmost edge
        this.output = new Line2D.Double(bubbleX + bubbleR, tipY, bubbleX + bubbleR + 60, tipY);
    }

    private Point2D.Double bezier(double t) {
        double mt = 1 - t;
        double x0 = x;
        double y0 = y + height;
        double x3 = x;
        double y3 = y;

        double bx = mt * mt * mt * x0 + 3 * mt * mt * t * cx1 +
                3 * mt * t * t * cx2 + t * t * t * x3;

        double by = mt * mt * mt * y0 + 3 * mt * mt * t * cy1 +
                3 * mt * t * t * cy2 + t * t * t * y3;

        return new Point2D.Double(bx, by);
    }

    private double solveForY(double targetY) {
        double bestT = 0;
        double bestDiff = 999999;

        for (double t = 0; t <= 1; t += 0.0005) {
            double mt = 1 - t;
            double y0 = y + height;
            double y3 = y;

            double by = mt * mt * mt * y0 +
                    3 * mt * mt * t * cy1 +
                    3 * mt * t * t * cy2 +
                    t * t * t * y3;

            double diff = Math.abs(by - targetY);
            if (diff < bestDiff) {
                bestDiff = diff;
                bestT = t;
            }
        }
        return bestT;
    }

    public Line2D getInput1() {
        return input1;
    }

    public Line2D getInput2() {
        return input2;
    }

    public Line2D getOutput() {
        return output;
    }

    public Ellipse2D getBubble() {
        return bubble;
    }

    public double[] getBackCurvePoints() {
        return new double[] {
                x, y + height,
                cx1, cy1,
                cx2, cy2,
                x, y
        };
    }
}



