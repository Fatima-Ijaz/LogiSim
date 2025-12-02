package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.business.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for SimulationService
 */
public class SimulationServiceTest {
    private SimulationService simulationService;
    private Circuit circuit;
    private Switch switch1;
    private Switch switch2;
    private GateComponent andGate;
    private GateComponent orGate;
    private LED led;

    @BeforeEach
    public void setUp() {
        simulationService = new SimulationService();
        circuit = new Circuit("TestCircuit");
        switch1 = new Switch(0, 0);
        switch1.setName("Switch1");
        switch2 = new Switch(50, 0);
        switch2.setName("Switch2");
        andGate = new GateComponent(GateComponent.GateType.AND, 100, 0);
        orGate = new GateComponent(GateComponent.GateType.OR, 150, 0);
        led = new LED(200, 0);
        led.setName("LED1");
    }

    @Test
    public void testSimulationServiceCreation() {
        assertNotNull(simulationService);
    }

    @Test
    public void testSimulateSimpleCircuit() {
        circuit.addComponent(switch1);
        circuit.addComponent(led);
        circuit.addConnector(switch1, 0, led, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "LED should be on");
    }

    @Test
    public void testSimulateWithTrueSwitch() {
        circuit.addComponent(switch1);
        circuit.addComponent(led);
        circuit.addConnector(switch1, 0, led, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState());
    }

    @Test
    public void testSimulateWithFalseSwitch() {
        circuit.addComponent(switch1);
        circuit.addComponent(led);
        circuit.addConnector(switch1, 0, led, 0);

        switch1.setState(false);
        simulationService.simulate(circuit);

        assertFalse(led.getState(), "LED should be off when switch is false");
    }

    @Test
    public void testSimulateANDGateTrue() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(switch2, 0, andGate, 1);
        circuit.addConnector(andGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "LED should be on for AND(true, true)");
    }

    @Test
    public void testSimulateANDGateFalse() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(switch2, 0, andGate, 1);
        circuit.addConnector(andGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertFalse(led.getState(), "LED should be off for AND(true, false)");
    }

    @Test
    public void testSimulateORGateTrue() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(orGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, orGate, 0);
        circuit.addConnector(switch2, 0, orGate, 1);
        circuit.addConnector(orGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "LED should be on for OR(true, false)");
    }

    @Test
    public void testSimulateORGateFalse() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(orGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, orGate, 0);
        circuit.addConnector(switch2, 0, orGate, 1);
        circuit.addConnector(orGate, 0, led, 0);

        switch1.setState(false);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertFalse(led.getState(), "LED should be off for OR(false, false)");
    }

    @Test
    public void testSimulateNOTGate() {
        GateComponent notGate = new GateComponent(GateComponent.GateType.NOT, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(notGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, notGate, 0);
        circuit.addConnector(notGate, 0, led, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);

        assertFalse(led.getState(), "LED should be off for NOT(true)");
    }

    @Test
    public void testSimulateNOTGateReverse() {
        GateComponent notGate = new GateComponent(GateComponent.GateType.NOT, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(notGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, notGate, 0);
        circuit.addConnector(notGate, 0, led, 0);

        switch1.setState(false);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "LED should be on for NOT(false)");
    }

    @Test
    public void testSimulateComplexCircuit() {
        // (Switch1 AND Switch2) OR NOT(Switch1) -> LED
        GateComponent notGate = new GateComponent(GateComponent.GateType.NOT, 50, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate);
        circuit.addComponent(notGate);
        circuit.addComponent(orGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(switch2, 0, andGate, 1);
        circuit.addConnector(switch1, 0, notGate, 0);
        circuit.addConnector(andGate, 0, orGate, 0);
        circuit.addConnector(notGate, 0, orGate, 1);
        circuit.addConnector(orGate, 0, led, 0);

        switch1.setState(false);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "Complex logic should evaluate correctly");
    }

    @Test
    public void testSimulateWithMultipleLEDs() {
        LED led2 = new LED(250, 0);
        LED led3 = new LED(300, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(led);
        circuit.addComponent(led2);
        circuit.addComponent(led3);

        circuit.addConnector(switch1, 0, led, 0);
        circuit.addConnector(switch1, 0, led2, 0);
        circuit.addConnector(switch1, 0, led3, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState());
        assertTrue(led2.getState());
        assertTrue(led3.getState(), "All LEDs should be on");
    }

    @Test
    public void testSimulateNANDGate() {
        GateComponent nandGate = new GateComponent(GateComponent.GateType.NAND, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(nandGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, nandGate, 0);
        circuit.addConnector(switch2, 0, nandGate, 1);
        circuit.addConnector(nandGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(true);
        simulationService.simulate(circuit);

        assertFalse(led.getState(), "NAND(true, true) should be false");
    }

    @Test
    public void testSimulateNORGate() {
        GateComponent norGate = new GateComponent(GateComponent.GateType.NOR, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(norGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, norGate, 0);
        circuit.addConnector(switch2, 0, norGate, 1);
        circuit.addConnector(norGate, 0, led, 0);

        switch1.setState(false);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "NOR(false, false) should be true");
    }

    @Test
    public void testSimulateXORGate() {
        GateComponent xorGate = new GateComponent(GateComponent.GateType.XOR, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(xorGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, xorGate, 0);
        circuit.addConnector(switch2, 0, xorGate, 1);
        circuit.addConnector(xorGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(false);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "XOR(true, false) should be true");
    }

    @Test
    public void testSimulateXNORGate() {
        GateComponent xnorGate = new GateComponent(GateComponent.GateType.XNOR, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(xnorGate);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, xnorGate, 0);
        circuit.addConnector(switch2, 0, xnorGate, 1);
        circuit.addConnector(xnorGate, 0, led, 0);

        switch1.setState(true);
        switch2.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "XNOR(true, true) should be true");
    }

    @Test
    public void testSimulateMultipleSimulationCycles() {
        circuit.addComponent(switch1);
        circuit.addComponent(led);
        circuit.addConnector(switch1, 0, led, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);
        assertTrue(led.getState());

        switch1.setState(false);
        simulationService.simulate(circuit);
        assertFalse(led.getState());

        switch1.setState(true);
        simulationService.simulate(circuit);
        assertTrue(led.getState());
    }

    @Test
    public void testSimulateEmptyCircuit() {
        // Should not throw error
        simulationService.simulate(circuit);
    }

    @Test
    public void testSimulateCircuitWithOnlyGates() {
        circuit.addComponent(andGate);
        circuit.addComponent(orGate);

        // Should not throw error
        simulationService.simulate(circuit);
    }

    @Test
    public void testSimulateWithChainedNOTGates() {
        GateComponent not1 = new GateComponent(GateComponent.GateType.NOT, 50, 0);
        GateComponent not2 = new GateComponent(GateComponent.GateType.NOT, 100, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(not1);
        circuit.addComponent(not2);
        circuit.addComponent(led);

        circuit.addConnector(switch1, 0, not1, 0);
        circuit.addConnector(not1, 0, not2, 0);
        circuit.addConnector(not2, 0, led, 0);

        switch1.setState(true);
        simulationService.simulate(circuit);

        assertTrue(led.getState(), "Double NOT should preserve value");
    }
}



