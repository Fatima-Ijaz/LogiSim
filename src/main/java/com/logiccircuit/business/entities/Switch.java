// business/entities/Switch.java
package com.logiccircuit.business.entities;

/**
 * Represents a manual switch component which produces a single output
 * representing its on/off state. Useful as an input source in simulations.
 *
 * Usage: Toggle the switch via {@link #toggle()} or {@link #setState(boolean)}
 * and call simulation routines to observe downstream behavior.
 */
public class Switch extends Component {
    private boolean state;
    
    /**
     * Creates a default switch at (0,0) with off state.
     */
    public Switch() {
        super("Switch", 0, 1);
        this.state = false;
    }
    
    /**
     * Creates a switch positioned at the given coordinates.
     * @param x X coordinate
     * @param y Y coordinate
     */
    public Switch(double x, double y) {
        this();
        this.positionX = x;
        this.positionY = y;
    }
    
    /**
     * Constructor used when loading from persistence.
     */
    public Switch(String id, String name, double positionX, double positionY) {
        super(id, name, 0, 1);
        this.positionX = positionX;
        this.positionY = positionY;
        this.state = false;
    }
    
    @Override
    public boolean[] execute(boolean[] inputs) {
        return new boolean[]{state};
    }
    
    /**
     * Sets the switch state.
     * @param state true for ON, false for OFF
     */
    public void setState(boolean state) {
        this.state = state;
    }
    
    /**
     * Returns the current state.
     * @return true if ON
     */
    public boolean getState() {
        return state;
    }
    
    /**
     * Toggles the switch state.
     */
    public void toggle() {
        this.state = !this.state;
    }
}



