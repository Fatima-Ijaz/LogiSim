// business/entities/LED.java
package com.logiccircuit.business.entities;

/**
 * Simple LED component that reflects a single boolean input as its
 * on/off state. LEDs do not produce outputs.
 *
 * Important fields:
 * - state: current on/off state
 *
 * Usage: Typically used at the end of a connection chain to visualize
 * a signal value. Call {@link #getState()} to read its current state and
 * {@link #execute(boolean[])} is invoked by the simulation engine.
 */
public class LED extends Component {
    private boolean state;
    
    /**
     * Creates a new LED with default position (0,0).
     */
    public LED() {
        super("LED", 1, 0);
        this.state = false;
    }
    
    /**
     * Creates a new LED positioned at the given coordinates.
     *
     * @param x X position
     * @param y Y position
     */
    public LED(double x, double y) {
        this();
        this.positionX = x;
        this.positionY = y;
    }
    
    /**
     * Constructor used when loading from persistence.
     *
     * @param id persisted id
     * @param name persisted name
     * @param positionX X coordinate
     * @param positionY Y coordinate
     */
    public LED(String id, String name, double positionX, double positionY) {
        super(id, name, 1, 0);
        this.positionX = positionX;
        this.positionY = positionY;
        this.state = false;
    }
    
    @Override
    public boolean[] execute(boolean[] inputs) {
        if (inputs.length < 1) {
            throw new IllegalArgumentException("LED requires at least 1 input");
        }
        
        this.state = inputs[0];
        return new boolean[0]; // LEDs have no output
    }
    
    /**
     * Returns whether the LED is currently lit.
     *
     * @return true if lit, false otherwise
     */
    public boolean getState() {
        return state;
    }
}



