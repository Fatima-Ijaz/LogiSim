package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Ellipse2D;

/**
 * Geometry model for a NOT (inverter) gate. Provides the triangular body,
 * bubble (inversion circle) and input/output anchor lines for rendering.
 */
public class NotGate {

    private int x, y, width, height;

    private Line2D input;
    private Line2D output;
    private Ellipse2D bubble;

    public NotGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width; // triangle width
        this.height = height; // triangle height

        double apexX = x + width;
        double apexY = y + height / 2.0;

        // Input line ends at left base midpoint
        this.input = new Line2D.Double(x - 70, apexY, x, apexY);

        // Bubble circle (touches apex at left-most point)
        double bubbleR = 14;
        double bubbleCenterX = apexX + bubbleR;
        double bubbleCenterY = apexY;
        this.bubble = new Ellipse2D.Double(
                bubbleCenterX - bubbleR,
                bubbleCenterY - bubbleR,
                bubbleR * 2,
                bubbleR * 2);

        // Output line starts at bubble's rightmost point
        int outStartX = (int) Math.round(bubbleCenterX + bubbleR);
        this.output = new Line2D.Double(outStartX, bubbleCenterY, outStartX + 70, bubbleCenterY);
    }

    /**
     * Returns the input anchor line for the inverter.
     *
     * @return input {@link Line2D}
     */
    public Line2D getInput() {
        return input;
    }

    /**
     * Returns the output anchor line for the inverter.
     *
     * @return output {@link Line2D}
     */
    public Line2D getOutput() {
        return output;
    }

    /**
     * Returns the bubble circle representing inversion.
     *
     * @return {@link Ellipse2D} bubble
     */
    public Ellipse2D getBubble() {
        return bubble;
    }

    // Triangle coordinates (for drawing)
    /**
     * Returns the three triangle points (top-left, bottom-left, apex) used
     * for drawing the inverter body.
     *
     * @return 3x2 array of points [row][{x,y}]
     */
    public double[][] getTrianglePoints() {
        double[][] pts = new double[3][2];
        // top-left
        pts[0][0] = x;
        pts[0][1] = y;
        // bottom-left
        pts[1][0] = x;
        pts[1][1] = y + height;
        // apex
        pts[2][0] = x + width;
        pts[2][1] = y + height / 2.0;
        return pts;
    }
}



