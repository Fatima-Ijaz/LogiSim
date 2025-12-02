package com.logiccircuit.business.entities;

import com.logiccircuit.business.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for LED component
 */
public class LEDTest {
    private LED ledComponent;

    @BeforeEach
    public void setUp() {
        ledComponent = new LED();
    }

    @Test
    public void testLEDInitialState() {
        // Initially, LED should be off (false)
        assertFalse(ledComponent.getState(), "LED should initialize with state false");
    }

    @Test
    public void testLEDExecuteWithFalseInput() {
        boolean[] inputs = {false};
        boolean[] result = ledComponent.execute(inputs);
        assertFalse(ledComponent.getState(), "LED state should be false after executing with false input");
        assertEquals(0, result.length, "LED should have no outputs");
    }

    @Test
    public void testLEDExecuteWithTrueInput() {
        boolean[] inputs = {true};
        boolean[] result = ledComponent.execute(inputs);
        assertTrue(ledComponent.getState(), "LED state should be true after executing with true input");
        assertEquals(0, result.length, "LED should have no outputs");
    }

    @Test
    public void testLEDInputOutputCount() {
        assertEquals(1, ledComponent.getInputCount(), "LED should have 1 input");
        assertEquals(0, ledComponent.getOutputCount(), "LED should have 0 outputs");
    }

    @Test
    public void testLEDWithPosition() {
        LED positionedLED = new LED(300.0, 400.0);
        assertEquals(300.0, positionedLED.getPositionX(), "X position should be 300");
        assertEquals(400.0, positionedLED.getPositionY(), "Y position should be 400");
        assertFalse(positionedLED.getState(), "New LED should have state false");
    }

    @Test
    public void testLEDNameAssignment() {
        ledComponent.setName("RedLED");
        assertEquals("RedLED", ledComponent.getName(), "LED name should be set correctly");
    }

    @Test
    public void testLEDIdGeneration() {
        assertNotNull(ledComponent.getId(), "LED should have a generated ID");
        assertFalse(ledComponent.getId().isEmpty(), "LED ID should not be empty");

        // Two LEDs should have different IDs
        LED anotherLED = new LED();
        assertNotEquals(ledComponent.getId(), anotherLED.getId(), 
            "Different LEDs should have different IDs");
    }

    @Test
    public void testLEDLoadFromDatabase() {
        LED loadedLED = new LED("led-id-456", "StatusLED", 75.0, 125.0);
        assertEquals("led-id-456", loadedLED.getId());
        assertEquals("StatusLED", loadedLED.getName());
        assertEquals(75.0, loadedLED.getPositionX());
        assertEquals(125.0, loadedLED.getPositionY());
        assertFalse(loadedLED.getState(), "Loaded LED should initialize with false state");
    }

    @Test
    public void testLEDExecuteMultipleSequences() {
        // Turn on
        boolean[] input1 = {true};
        ledComponent.execute(input1);
        assertTrue(ledComponent.getState(), "LED should be on after true input");

        // Turn off
        boolean[] input2 = {false};
        ledComponent.execute(input2);
        assertFalse(ledComponent.getState(), "LED should be off after false input");

        // Turn on again
        boolean[] input3 = {true};
        ledComponent.execute(input3);
        assertTrue(ledComponent.getState(), "LED should be on after true input");
    }

    @Test
    public void testLEDExecuteWithNoInputThrowsError() {
        boolean[] emptyInputs = {};
        assertThrows(IllegalArgumentException.class, () -> {
            ledComponent.execute(emptyInputs);
        }, "LED should throw error with no inputs");
    }

    @Test
    public void testLEDExecuteWithMultipleInputs() {
        // LED should consider first input (or first element)
        boolean[] multiInputs = {true, false, true};
        ledComponent.execute(multiInputs);
        assertTrue(ledComponent.getState(), "LED should use first input (true)");

        // Try with false as first
        boolean[] multiInputs2 = {false, true, true};
        ledComponent.execute(multiInputs2);
        assertFalse(ledComponent.getState(), "LED should use first input (false)");
    }

    @Test
    public void testLEDGetOutput() {
        // LED has no outputs
        boolean[] output = ledComponent.getOutput();
        assertEquals(0, output.length, "LED output array should be empty");
    }

    @Test
    public void testLEDStateToggleViaExecution() {
        // Execute with alternating inputs
        for (int i = 0; i < 5; i++) {
            boolean[] input = {(i % 2 == 0)};
            ledComponent.execute(input);
            assertEquals((i % 2 == 0), ledComponent.getState(), 
                "LED state should match input at iteration " + i);
        }
    }

    @Test
    public void testLEDPositionUpdate() {
        LED led = new LED(10.0, 20.0);
        assertEquals(10.0, led.getPositionX());
        assertEquals(20.0, led.getPositionY());

        led.setPositionX(50.0);
        led.setPositionY(100.0);
        assertEquals(50.0, led.getPositionX(), "Position X should update");
        assertEquals(100.0, led.getPositionY(), "Position Y should update");
    }
}



