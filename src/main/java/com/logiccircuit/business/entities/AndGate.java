package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Arc2D;

/**
 * Represents a visual/geometry model of an AND gate used by the UI and
 * layout code. This class calculates the rectangle lines and right-side arc
 * that visually represent an AND gate and exposes the input/output connection
 * lines.
 *
 * Important fields:
 * - x,y,width,height: position and size of the gate's bounding box
 * - input1,input2: geometric lines for the two input connectors
 * - output: geometric line for the output connector
 *
 * Usage: Created by UI components that render gate shapes; callers use the
 * getters to draw the gate and to position connector anchors.
 */
public class AndGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;
    private Line2D output;

    public AndGate(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width; // rectangle width
        this.height = height; // rectangle height

        // Inputs
        this.input1 = new Line2D.Double(x - 40, y + 20, x, y + 20);
        this.input2 = new Line2D.Double(x - 40, y + height - 20, x, y + height - 20);

        // Output
        int r = height / 2;
        int outX = x + width + r;
        this.output = new Line2D.Double(outX, y + r, outX + 40, y + r);
    }

    /**
     * Returns the top horizontal edge of the gate's bounding rectangle.
     *
     * Example usage:
     * <pre>{@code
     * Line2D top = andGate.getTopLine();
     * }</pre>
     *
     * @return a {@link Line2D} representing the top edge.
     */
    public Line2D getTopLine() {
        return new Line2D.Double(x, y, x + width, y);
    }

    /**
     * Returns the bottom horizontal edge of the gate's bounding rectangle.
     *
     * @return a {@link Line2D} representing the bottom edge.
     */
    public Line2D getBottomLine() {
        return new Line2D.Double(x, y + height, x + width, y + height);
    }

    /**
     * Returns the left vertical edge of the gate's bounding rectangle.
     *
     * @return a {@link Line2D} representing the left edge.
     */
    public Line2D getLeftLine() {
        return new Line2D.Double(x, y, x, y + height);
    }

    /**
     * Returns the right-side arc used to draw the curved portion of the AND
     * gate.
     *
     * @return an {@link Arc2D} describing the right arc of the gate.
     */
    public Arc2D getRightArc() {
        int r = height / 2;
        return new Arc2D.Double(x + width - r, y, height, height, 270, 180, Arc2D.OPEN);
    }

    /**
     * Gets the geometric line representing the first input connector.
     *
     * @return a {@link Line2D} for input 1.
     */
    public Line2D getInput1() {
        return input1;
    }

    /**
     * Gets the geometric line representing the second input connector.
     *
     * @return a {@link Line2D} for input 2.
     */
    public Line2D getInput2() {
        return input2;
    }

    /**
     * Gets the geometric line representing the output connector.
     *
     * @return a {@link Line2D} for the output.
     */
    public Line2D getOutput() {
        return output;
    }
}



