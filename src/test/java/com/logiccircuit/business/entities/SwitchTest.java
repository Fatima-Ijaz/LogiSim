package com.logiccircuit.business.entities;

import com.logiccircuit.business.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for Switch component
 */
public class SwitchTest {
    private Switch switchComponent;

    @BeforeEach
    public void setUp() {
        switchComponent = new Switch();
    }

    @Test
    public void testSwitchInitialState() {
        // Initially, switch should be off (false)
        assertFalse(switchComponent.getState(), "Switch should initialize with state false");
    }

    @Test
    public void testSwitchSetState() {
        // Set switch to true
        switchComponent.setState(true);
        assertTrue(switchComponent.getState(), "Switch state should be true after setState(true)");

        // Set switch to false
        switchComponent.setState(false);
        assertFalse(switchComponent.getState(), "Switch state should be false after setState(false)");
    }

    @Test
    public void testSwitchToggle() {
        // Initial state is false
        assertFalse(switchComponent.getState());

        // Toggle once
        switchComponent.toggle();
        assertTrue(switchComponent.getState(), "After first toggle, state should be true");

        // Toggle again
        switchComponent.toggle();
        assertFalse(switchComponent.getState(), "After second toggle, state should be false");

        // Toggle multiple times
        for (int i = 0; i < 5; i++) {
            switchComponent.toggle();
        }
        assertTrue(switchComponent.getState(), "After odd number of toggles, state should be true");
    }

    @Test
    public void testSwitchExecute() {
        // Switch with state false
        switchComponent.setState(false);
        boolean[] output = switchComponent.execute(new boolean[0]);
        assertNotNull(output);
        assertEquals(1, output.length, "Switch output should have length 1");
        assertFalse(output[0], "Switch output should be false when state is false");

        // Switch with state true
        switchComponent.setState(true);
        output = switchComponent.execute(new boolean[0]);
        assertTrue(output[0], "Switch output should be true when state is true");
    }

    @Test
    public void testSwitchOutputCount() {
        assertEquals(1, switchComponent.getOutputCount(), "Switch should have 1 output");
        assertEquals(0, switchComponent.getInputCount(), "Switch should have 0 inputs");
    }

    @Test
    public void testSwitchWithPosition() {
        Switch positionedSwitch = new Switch(100.0, 200.0);
        assertEquals(100.0, positionedSwitch.getPositionX(), "X position should be 100");
        assertEquals(200.0, positionedSwitch.getPositionY(), "Y position should be 200");
        assertFalse(positionedSwitch.getState(), "New switch should have state false");
    }

    @Test
    public void testSwitchNameAssignment() {
        switchComponent.setName("MySwitch");
        assertEquals("MySwitch", switchComponent.getName(), "Switch name should be set correctly");
    }

    @Test
    public void testSwitchIdGeneration() {
        assertNotNull(switchComponent.getId(), "Switch should have a generated ID");
        assertFalse(switchComponent.getId().isEmpty(), "Switch ID should not be empty");

        // Two switches should have different IDs
        Switch anotherSwitch = new Switch();
        assertNotEquals(switchComponent.getId(), anotherSwitch.getId(), 
            "Different switches should have different IDs");
    }

    @Test
    public void testSwitchLoadFromDatabase() {
        Switch loadedSwitch = new Switch("switch-id-123", "LoadedSwitch", 50.0, 150.0);
        assertEquals("switch-id-123", loadedSwitch.getId());
        assertEquals("LoadedSwitch", loadedSwitch.getName());
        assertEquals(50.0, loadedSwitch.getPositionX());
        assertEquals(150.0, loadedSwitch.getPositionY());
        assertFalse(loadedSwitch.getState(), "Loaded switch should initialize with false state");
    }

    @Test
    public void testSwitchMultipleStateChanges() {
        // Rapid state changes
        switchComponent.setState(true);
        assertTrue(switchComponent.getState());

        switchComponent.setState(false);
        assertFalse(switchComponent.getState());

        switchComponent.setState(true);
        assertTrue(switchComponent.getState());

        switchComponent.setState(true);  // Set to same state
        assertTrue(switchComponent.getState(), "State should remain true");
    }

    @Test
    public void testSwitchGetOutputArray() {
        switchComponent.setState(false);
        boolean[] output1 = switchComponent.getOutput();
        assertFalse(output1[0]);

        switchComponent.setState(true);
        boolean[] output2 = switchComponent.getOutput();
        assertTrue(output2[0]);
    }
}



