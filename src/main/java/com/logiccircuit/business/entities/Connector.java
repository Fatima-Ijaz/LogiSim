// business/entities/Connector.java
package com.logiccircuit.business.entities;

import java.util.UUID;

/**
 * Represents a directed connection between a source component and a target
 * component. Carries pin indices for source and target to represent which
 * output pin is connected to which input pin.
 *
 * Important fields:
 * - id: unique connector id
 * - source/target: component endpoints
 * - sourcePin/targetPin: pin indices
 *
 * Usage: Created by the UI or by services to represent wiring between
 * components. Call {@link #transmit()} to propagate a value in simple
 * simulations.
 */
public class Connector {
    private String id;
    private Component source;
    private int sourcePin;
    private Component target;
    private int targetPin;
    
    /**
     * Creates a new connector between two components.
     *
     * @param source source component
     * @param sourcePin source pin index
     * @param target target component
     * @param targetPin target pin index
     */
    public Connector(Component source, int sourcePin, Component target, int targetPin) {
        this.id = UUID.randomUUID().toString();
        this.source = source;
        this.sourcePin = sourcePin;
        this.target = target;
        this.targetPin = targetPin;
    }
    
    /**
     * Constructor used when reloading a connector from storage.
     *
     * @param id persisted id
     * @param source source component
     * @param sourcePin source pin index
     * @param target target component
     * @param targetPin target pin index
     */
    public Connector(String id, Component source, int sourcePin, Component target, int targetPin) {
        this.id = id;
        this.source = source;
        this.sourcePin = sourcePin;
        this.target = target;
        this.targetPin = targetPin;
    }
    
    /**
     * Transmits the signal from the source component's output pin to the
     * target. This implementation prints a debug line; a fuller
     * implementation would set the input on the target component.
     */
    public void transmit() {
        if (source != null && target != null) {
            boolean[] sourceOutput = source.getOutput();
            if (sourcePin < sourceOutput.length) {
                boolean signal = sourceOutput[sourcePin];
                System.out.println("Transmitting signal: " + signal + " from " + source.getName() + " to " + target.getName());
                // In a real implementation, this would set the input on the target component
            }
        }
    }
    
    // Getters
    /** @return connector id */
    public String getId() { return id; }
    /** @param id set connector id */
    public void setId(String id) { this.id = id; }
    
    /** @return source component */
    public Component getSource() { return source; }
    /** @param source set source component */
    public void setSource(Component source) { this.source = source; }
    
    /** @return source pin index */
    public int getSourcePin() { return sourcePin; }
    /** @param sourcePin set source pin index */
    public void setSourcePin(int sourcePin) { this.sourcePin = sourcePin; }
    
    /** @return target component */
    public Component getTarget() { return target; }
    /** @param target set target component */
    public void setTarget(Component target) { this.target = target; }
    
    /** @return target pin index */
    public int getTargetPin() { return targetPin; }
    /** @param targetPin set target pin index */
    public void setTargetPin(int targetPin) { this.targetPin = targetPin; }
}



