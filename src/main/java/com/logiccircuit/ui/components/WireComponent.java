package com.logiccircuit.ui.components;

import javafx.beans.InvalidationListener;
import javafx.scene.Node;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;

/**
 * A simple wire UI component that visually connects two UI nodes. The
 * WorkspaceCanvas should register model connectors when a wire is created.
 */
public class WireComponent extends Line {
    private Node sourceNode;
    private Node targetNode;
    private boolean isActive = false;
    private final InvalidationListener positionListener = obs -> updatePosition();

    public WireComponent(double startX, double startY, double endX, double endY) {
        super(startX, startY, endX, endY);
        initializeWire();
    }

    private void initializeWire() {
        setStroke(Color.BLACK);
        setStrokeWidth(2);
        setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        // Make wire interactive
        setOnMouseClicked(e -> {
            setActive(!isActive);
            e.consume();
        });

        // Visual feedback
        setOnMouseEntered(e -> {
            setStrokeWidth(3);
        });

        setOnMouseExited(e -> {
            if (!isActive) {
                setStrokeWidth(2);
            }
        });
    }

    public void setActive(boolean active) {
        this.isActive = active;
        setStroke(active ? Color.GREEN : Color.BLACK);
        setStrokeWidth(active ? 4 : 2);
    }

    /**
     * Set the signal value on this wire during simulation.
     * true -> GREEN, false -> RED, null -> default (black)
     */
    public void setSignal(Boolean value) {
        if (value == null) {
            setStroke(Color.BLACK);
            setStrokeWidth(2);
        } else if (value) {
            setStroke(Color.GREEN);
            setStrokeWidth(3);
        } else {
            setStroke(Color.RED);
            setStrokeWidth(2);
        }
    }

    /**
     * Connect this wire to two UI nodes and start listening for their layout
     * changes.
     */
    public void connect(Node source, Node target) {
        disconnect();
        this.sourceNode = source;
        this.targetNode = target;

        if (sourceNode != null) {
            sourceNode.layoutXProperty().addListener(positionListener);
            sourceNode.layoutYProperty().addListener(positionListener);
            sourceNode.boundsInParentProperty().addListener(positionListener);
        }
        if (targetNode != null) {
            targetNode.layoutXProperty().addListener(positionListener);
            targetNode.layoutYProperty().addListener(positionListener);
            targetNode.boundsInParentProperty().addListener(positionListener);
        }
        updatePosition();
    }

    public Node getSourceNode() {
        return sourceNode;
    }

    public Node getTargetNode() {
        return targetNode;
    }

    /** Remove existing listeners to avoid leaks. */
    public void disconnect() {
        if (sourceNode != null) {
            try {
                sourceNode.layoutXProperty().removeListener(positionListener);
                sourceNode.layoutYProperty().removeListener(positionListener);
                sourceNode.boundsInParentProperty().removeListener(positionListener);
            } catch (Exception ignored) {
            }
        }
        if (targetNode != null) {
            try {
                targetNode.layoutXProperty().removeListener(positionListener);
                targetNode.layoutYProperty().removeListener(positionListener);
                targetNode.boundsInParentProperty().removeListener(positionListener);
            } catch (Exception ignored) {
            }
        }
        sourceNode = null;
        targetNode = null;
    }

    public void updatePosition() {
        if (sourceNode != null && targetNode != null) {
            try {
                double sx, sy, tx, ty;

                if (sourceNode instanceof Port) {
                    Port p = (Port) sourceNode;
                    sx = p.getLayoutX();
                    sy = p.getLayoutY();
                } else {
                    // center of node
                    sx = sourceNode.getLayoutX() + sourceNode.getBoundsInParent().getWidth() / 2.0;
                    sy = sourceNode.getLayoutY() + sourceNode.getBoundsInParent().getHeight() / 2.0;
                }

                if (targetNode instanceof Port) {
                    Port p = (Port) targetNode;
                    tx = p.getLayoutX();
                    ty = p.getLayoutY();
                } else {
                    tx = targetNode.getLayoutX() + targetNode.getBoundsInParent().getWidth() / 2.0;
                    ty = targetNode.getLayoutY() + targetNode.getBoundsInParent().getHeight() / 2.0;
                }

                setStartX(sx);
                setStartY(sy);
                setEndX(tx);
                setEndY(ty);
            } catch (Exception e) {
                System.err.println("Error updating wire position: " + e.getMessage());
            }
        }
    }
}



