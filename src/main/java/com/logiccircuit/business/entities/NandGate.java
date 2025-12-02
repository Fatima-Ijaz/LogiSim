package com.logiccircuit.business.entities;

import java.awt.geom.Line2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/**
 * Geometry model for a NAND gate (AND gate with inversion bubble). Exposes
 * the primitive lines, arcs and bubble shape used for rendering and for
 * placing connection anchors.
 */
public class NandGate {

    private int x, y, width, height;

    private Line2D input1;
    private Line2D input2;

    private Line2D topLine;
    private Line2D bottomLine;
    private Line2D leftLine;

    private Arc2D rightArc;

    private Ellipse2D outputBubble;
    private Line2D output;

    public NandGate(int x, int y, int width, int height) {

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        int r = height / 2; // semicircle radius
        int centerY = y + r;

        // ==========================
        // RECTANGLE (exact as demo)
        // ==========================
        topLine = new Line2D.Double(x, y, x + width, y);
        bottomLine = new Line2D.Double(x, y + height, x + width, y + height);
        leftLine = new Line2D.Double(x, y, x, y + height);

        // ==========================
        // RIGHT ARC (perfect shape)
        // ==========================
        rightArc = new Arc2D.Double(
                x + width - r, // identical to your demo
                y,
                height, // height = width (perfect semicircle)
                height,
                270,
                180,
                Arc2D.OPEN);

        // ==========================
        // INPUTS (same as demo)
        // ==========================
        input1 = new Line2D.Double(x - 40, y + 20, x, y + 20);
        input2 = new Line2D.Double(x - 40, y + height - 20, x, y + height - 20);

        int bubbleRadius = 12;

        // push bubble slightly forward (your image shows ~6px gap)
        int bubbleOffset = 8;

        double bubbleX = x + width + r - bubbleRadius / 2.0 + bubbleOffset;
        double bubbleY = centerY - bubbleRadius / 2.0;

        outputBubble = new Ellipse2D.Double(
                bubbleX,
                bubbleY,
                bubbleRadius,
                bubbleRadius);

        // OUTPUT line starts after bubble
        output = new Line2D.Double(
                bubbleX + bubbleRadius,
                centerY,
                bubbleX + bubbleRadius + 40,
                centerY);

    }

    // ===== GETTERS =====
    /** @return top horizontal line */
    public Line2D getTopLine() {
        return topLine;
    }

    /** @return bottom horizontal line */
    public Line2D getBottomLine() {
        return bottomLine;
    }

    /** @return left vertical line */
    public Line2D getLeftLine() {
        return leftLine;
    }

    /** @return right side arc */
    public Arc2D getRightArc() {
        return rightArc;
    }

    /** @return first input anchor line */
    public Line2D getInput1() {
        return input1;
    }

    /** @return second input anchor line */
    public Line2D getInput2() {
        return input2;
    }

    /** @return inversion bubble shape */
    public Ellipse2D getOutputBubble() {
        return outputBubble;
    }

    /** @return output anchor line */
    public Line2D getOutput() {
        return output;
    }
}



