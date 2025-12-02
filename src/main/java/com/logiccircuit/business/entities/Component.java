// business/entities/Component.java
package com.logiccircuit.business.entities;

import java.util.UUID;

/**
 * Base class for all circuit components (gates, switches, LEDs, etc.).
 * Provides common metadata like id, name, position, and input/output counts
 * and defines the abstract {@link #execute(boolean[])} method that concrete
 * components implement to produce outputs given inputs.
 *
 * Important fields:
 * - id: unique identifier
 * - name: display name
 * - positionX/Y: UI coordinates
 * - inputCount/outputCount: number of logical pins
 *
 * Usage: Subclass this type and implement {@link #execute(boolean[])} to
 * compute outputs from inputs.
 */
public abstract class Component {
    protected String id;
    protected String name;
    protected double positionX;
    protected double positionY;
    protected int inputCount;
    protected int outputCount;
    
    /**
     * Creates a new component with generated id.
     *
     * @param name name of the component
     * @param inputCount number of inputs
     * @param outputCount number of outputs
     */
    public Component(String name, int inputCount, int outputCount) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.inputCount = inputCount;
        this.outputCount = outputCount;
    }
    
    /**
     * Constructor used when loading a component from persistent storage.
     *
     * @param id persisted id
     * @param name persisted name
     * @param inputCount number of inputs
     * @param outputCount number of outputs
     */
    public Component(String id, String name, int inputCount, int outputCount) {
        this.id = id;
        this.name = name;
        this.inputCount = inputCount;
        this.outputCount = outputCount;
    }
    
    /**
     * Executes the component logic given input signals and returns the
     * resulting output signals.
     *
     * @param inputs input boolean array (length equals inputCount)
     * @return output boolean array
     */
    public abstract boolean[] execute(boolean[] inputs);
    
    // Getters and setters
    /**
     * @return unique identifier
     */
    public String getId() { return id; }
    /**
     * Set a specific id (used when restoring from storage).
     * @param id identifier to set
     */
    public void setId(String id) { this.id = id; }
    
    /**
     * @return component name
     */
    public String getName() { return name; }
    /**
     * @param name new name for the component
     */
    public void setName(String name) { this.name = name; }
    
    /**
     * @return X position for UI layout
     */
    public double getPositionX() { return positionX; }
    /**
     * @param positionX set X coordinate
     */
    public void setPositionX(double positionX) { this.positionX = positionX; }
    
    /**
     * @return Y position for UI layout
     */
    public double getPositionY() { return positionY; }
    /**
     * @param positionY set Y coordinate
     */
    public void setPositionY(double positionY) { this.positionY = positionY; }
    
    /**
     * @return number of input pins
     */
    public int getInputCount() { return inputCount; }
    /**
     * @return number of output pins
     */
    public int getOutputCount() { return outputCount; }
    
    /**
     * Convenience helper that returns the current output vector (by
     * invoking {@link #execute(boolean[])} with default inputs).
     *
     * @return output boolean array
     */
    public boolean[] getOutput() {
        return execute(new boolean[inputCount]);
    }
}



