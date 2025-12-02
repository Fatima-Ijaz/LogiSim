package com.logiccircuit.business.entities;

import com.logiccircuit.business.entities.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for Circuit
 */
public class CircuitTest {
    private Circuit circuit;
    private Switch switch1;
    private Switch switch2;
    private GateComponent andGate;
    private GateComponent orGate;
    private LED led1;
    private LED led2;

    @BeforeEach
    public void setUp() {
        circuit = new Circuit("TestCircuit");
        switch1 = new Switch(0, 0);
        switch1.setName("Switch1");
        switch2 = new Switch(50, 0);
        switch2.setName("Switch2");
        andGate = new GateComponent(GateComponent.GateType.AND, 100, 0);
        orGate = new GateComponent(GateComponent.GateType.OR, 150, 0);
        led1 = new LED(200, 0);
        led1.setName("LED1");
        led2 = new LED(250, 0);
        led2.setName("LED2");
    }

    @Test
    public void testCircuitCreation() {
        assertNotNull(circuit);
        assertEquals("TestCircuit", circuit.getName());
        assertNotNull(circuit.getId());
    }

    @Test
    public void testCircuitAddComponent() {
        circuit.addComponent(switch1);
        assertEquals(1, circuit.getComponents().size(), "Circuit should have 1 component");
        assertTrue(circuit.getComponents().contains(switch1), "Component should be in circuit");
    }

    @Test
    public void testCircuitAddMultipleComponents() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        assertEquals(4, circuit.getComponents().size(), "Circuit should have 4 components");
    }

    @Test
    public void testCircuitRemoveComponent() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        assertEquals(2, circuit.getComponents().size());

        circuit.removeComponent(switch1);
        assertEquals(1, circuit.getComponents().size(), "Circuit should have 1 component after removal");
        assertFalse(circuit.getComponents().contains(switch1));
    }

    @Test
    public void testCircuitRemoveNonexistentComponent() {
        circuit.addComponent(switch1);
        Component fakeComponent = new Switch(0, 0);
        circuit.removeComponent(fakeComponent);
        
        assertEquals(1, circuit.getComponents().size(), "Non-existent component removal should not affect circuit");
    }

    @Test
    public void testCircuitAddConnector() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(andGate, 0, led1, 0);

        assertEquals(2, circuit.getConnectors().size(), "Circuit should have 2 connectors");
    }

    @Test
    public void testCircuitGetConnectors() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        
        Connector conn = new Connector(switch1, 0, andGate, 0);
        circuit.addConnector(conn);

        List<Connector> connectors = circuit.getConnectors();
        assertEquals(1, connectors.size());
        assertEquals(conn, connectors.get(0));
    }

    @Test
    public void testCircuitRemoveConnector() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);

        Connector connector = new Connector(switch1, 0, andGate, 0);
        circuit.addConnector(connector);
        assertEquals(1, circuit.getConnectors().size());

        circuit.removeConnector(connector);
        assertEquals(0, circuit.getConnectors().size(), "Connector should be removed");
    }

    @Test
    public void testCircuitRemoveComponentRemovesConnectors() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        Connector conn1 = new Connector(switch1, 0, andGate, 0);
        Connector conn2 = new Connector(andGate, 0, led1, 0);
        circuit.addConnector(conn1);
        circuit.addConnector(conn2);

        assertEquals(2, circuit.getConnectors().size());

        // Remove switch1 should remove conn1
        circuit.removeComponent(switch1);
        assertEquals(1, circuit.getConnectors().size(), "Connector related to removed component should be removed");

        // Remove andGate should remove conn2
        circuit.removeComponent(andGate);
        assertEquals(0, circuit.getConnectors().size(), "All connectors should be removed");
    }

    @Test
    public void testCircuitGetComponents() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        List<Component> components = circuit.getComponents();
        assertEquals(3, components.size());
        assertTrue(components.contains(switch1));
        assertTrue(components.contains(andGate));
        assertTrue(components.contains(led1));
    }

    @Test
    public void testCircuitNameAndId() {
        Circuit namedCircuit = new Circuit("MyCircuit");
        assertEquals("MyCircuit", namedCircuit.getName());
        assertNotNull(namedCircuit.getId());
        assertFalse(namedCircuit.getId().isEmpty());
    }

    @Test
    public void testCircuitIdGeneration() {
        Circuit circuit1 = new Circuit("Circuit1");
        Circuit circuit2 = new Circuit("Circuit2");
        
        assertNotEquals(circuit1.getId(), circuit2.getId(), "Different circuits should have different IDs");
    }

    @Test
    public void testCircuitLoadingConstructor() {
        Circuit loadedCircuit = new Circuit("loaded-id-123", "LoadedCircuit");
        assertEquals("loaded-id-123", loadedCircuit.getId());
        assertEquals("LoadedCircuit", loadedCircuit.getName());
    }

    @Test
    public void testCircuitSimulate() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(switch2, 0, andGate, 1);
        circuit.addConnector(andGate, 0, led1, 0);

        // Set switches
        switch1.setState(true);
        switch2.setState(true);

        // Simulate should not throw error
        circuit.simulate();
    }

    @Test
    public void testCircuitComplexChain() {
        // Create: Switch1 AND Switch2 -> AND -> OR -> LED
        GateComponent andGate1 = new GateComponent(GateComponent.GateType.AND, 100, 0);
        GateComponent orGate1 = new GateComponent(GateComponent.GateType.OR, 200, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(switch2);
        circuit.addComponent(andGate1);
        circuit.addComponent(orGate1);
        circuit.addComponent(led1);

        circuit.addConnector(switch1, 0, andGate1, 0);
        circuit.addConnector(switch2, 0, andGate1, 1);
        circuit.addConnector(andGate1, 0, orGate1, 0);
        circuit.addConnector(orGate1, 0, led1, 0);

        assertEquals(5, circuit.getComponents().size());
        assertEquals(4, circuit.getConnectors().size());
    }

    @Test
    public void testCircuitWithMultipleConnectorsPerGate() {
        GateComponent gate1 = new GateComponent(GateComponent.GateType.AND, 100, 0);
        GateComponent gate2 = new GateComponent(GateComponent.GateType.OR, 200, 0);

        circuit.addComponent(switch1);
        circuit.addComponent(gate1);
        circuit.addComponent(gate2);
        circuit.addComponent(led1);

        // One switch to both input pins of AND gate
        circuit.addConnector(switch1, 0, gate1, 0);
        circuit.addConnector(switch1, 0, gate1, 1);
        circuit.addConnector(gate1, 0, gate2, 0);
        circuit.addConnector(gate2, 0, led1, 0);

        assertEquals(4, circuit.getConnectors().size());
    }

    @Test
    public void testCircuitWithNullConnector() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);

        circuit.removeConnector(null);
        // Should not throw error

        assertEquals(0, circuit.getConnectors().size());
    }

    @Test
    public void testCircuitEmptyRemove() {
        circuit.removeComponent(switch1);
        assertEquals(0, circuit.getComponents().size());
    }

    @Test
    public void testCircuitAddSameComponentTwice() {
        circuit.addComponent(switch1);
        circuit.addComponent(switch1);  // Add same reference again

        // Depending on implementation, might have 1 or 2
        assertTrue(circuit.getComponents().size() > 0);
    }

    @Test
    public void testCircuitConnectorWithDifferentPinIndices() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        // Test with different pin indices
        circuit.addConnector(switch1, 0, andGate, 0);
        circuit.addConnector(switch1, 0, andGate, 1);

        assertEquals(2, circuit.getConnectors().size());
        assertEquals(0, circuit.getConnectors().get(0).getTargetPin());
        assertEquals(1, circuit.getConnectors().get(1).getTargetPin());
    }

    @Test
    public void testCircuitSimulateWithTrueSwitch() {
        circuit.addComponent(switch1);
        circuit.addComponent(led1);
        circuit.addConnector(switch1, 0, led1, 0);

        switch1.setState(true);
        circuit.simulate();
        // LED should be lit after simulation
        assertTrue(led1.getState(), "LED should be lit when switch is true");
    }

    @Test
    public void testCircuitSimulateWithFalseSwitch() {
        circuit.addComponent(switch1);
        circuit.addComponent(led1);
        circuit.addConnector(switch1, 0, led1, 0);

        switch1.setState(false);
        circuit.simulate();
        // LED should be off
        assertFalse(led1.getState(), "LED should be off when switch is false");
    }

    @Test
    public void testCircuitGetComponentsList() {
        assertNotNull(circuit.getComponents());
        assertTrue(circuit.getComponents().isEmpty(), "New circuit should have empty components");

        circuit.addComponent(switch1);
        assertFalse(circuit.getComponents().isEmpty());
    }

    @Test
    public void testCircuitGetConnectorsList() {
        assertNotNull(circuit.getConnectors());
        assertTrue(circuit.getConnectors().isEmpty(), "New circuit should have empty connectors");

        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addConnector(switch1, 0, andGate, 0);

        assertFalse(circuit.getConnectors().isEmpty());
    }
}



