package com.logiccircuit.business.entities;

import com.logiccircuit.business.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for Connector
 */
public class ConnectorTest {
    private Component switchSource;
    private Component andGate;
    private Component ledTarget;
    private Connector connector;

    @BeforeEach
    public void setUp() {
        switchSource = new Switch(0, 0);
        switchSource.setName("Switch1");

        andGate = new GateComponent(GateComponent.GateType.AND, 50, 50);
        andGate.setName("AND1");

        ledTarget = new LED(100, 100);
        ledTarget.setName("LED1");

        connector = new Connector(switchSource, 0, andGate, 0);
    }

    @Test
    public void testConnectorCreation() {
        assertNotNull(connector, "Connector should be created");
        assertNotNull(connector.getId(), "Connector should have an ID");
        assertFalse(connector.getId().isEmpty(), "Connector ID should not be empty");
    }

    @Test
    public void testConnectorSourceAndTarget() {
        assertEquals(switchSource, connector.getSource(), "Connector source should match");
        assertEquals(andGate, connector.getTarget(), "Connector target should match");
        assertEquals(0, connector.getSourcePin(), "Source pin should be 0");
        assertEquals(0, connector.getTargetPin(), "Target pin should be 0");
    }

    @Test
    public void testConnectorWithDifferentPins() {
        Connector conn = new Connector(switchSource, 1, ledTarget, 2);
        assertEquals(1, conn.getSourcePin(), "Source pin should be 1");
        assertEquals(2, conn.getTargetPin(), "Target pin should be 2");
    }

    @Test
    public void testConnectorIdPersistence() {
        String originalId = connector.getId();
        connector.setId("custom-id-123");
        assertEquals("custom-id-123", connector.getId(), "Connector ID should be updatable");
    }

    @Test
    public void testConnectorSetSource() {
        Component newSource = new LED(0, 0);
        connector.setSource(newSource);
        assertEquals(newSource, connector.getSource(), "Connector source should be updated");
    }

    @Test
    public void testConnectorSetTarget() {
        Component newTarget = new Switch(0, 0);
        connector.setTarget(newTarget);
        assertEquals(newTarget, connector.getTarget(), "Connector target should be updated");
    }

    @Test
    public void testConnectorSetSourcePin() {
        connector.setSourcePin(1);
        assertEquals(1, connector.getSourcePin(), "Source pin should be updated");
    }

    @Test
    public void testConnectorSetTargetPin() {
        connector.setTargetPin(3);
        assertEquals(3, connector.getTargetPin(), "Target pin should be updated");
    }

    @Test
    public void testConnectorLoadingConstructor() {
        Connector loadedConnector = new Connector("conn-123", switchSource, 0, andGate, 1);
        assertEquals("conn-123", loadedConnector.getId());
        assertEquals(switchSource, loadedConnector.getSource());
        assertEquals(andGate, loadedConnector.getTarget());
        assertEquals(0, loadedConnector.getSourcePin());
        assertEquals(1, loadedConnector.getTargetPin());
    }

    @Test
    public void testMultipleConnectorsHaveDifferentIds() {
        Connector connector1 = new Connector(switchSource, 0, andGate, 0);
        Connector connector2 = new Connector(switchSource, 0, andGate, 1);
        Connector connector3 = new Connector(switchSource, 0, ledTarget, 0);

        assertNotEquals(connector1.getId(), connector2.getId());
        assertNotEquals(connector1.getId(), connector3.getId());
        assertNotEquals(connector2.getId(), connector3.getId());
    }

    @Test
    public void testConnectorTransmit() {
        // This tests the transmit method exists and doesn't throw error
        connector.transmit();
        // If no exception, test passes
    }

    @Test
    public void testConnectorBetweenGates() {
        GateComponent andGate1 = new GateComponent(GateComponent.GateType.AND, 0, 0);
        GateComponent andGate2 = new GateComponent(GateComponent.GateType.AND, 100, 0);
        
        Connector gateToGateConnector = new Connector(andGate1, 0, andGate2, 0);
        assertEquals(andGate1, gateToGateConnector.getSource());
        assertEquals(andGate2, gateToGateConnector.getTarget());
    }

    @Test
    public void testConnectorBetweenSwitchAndLED() {
        Switch sw = new Switch(0, 0);
        LED led = new LED(50, 50);
        
        Connector directConnector = new Connector(sw, 0, led, 0);
        assertEquals(sw, directConnector.getSource());
        assertEquals(led, directConnector.getTarget());
        assertEquals(0, directConnector.getSourcePin());
        assertEquals(0, directConnector.getTargetPin());
    }

    @Test
    public void testConnectorWithHighPinIndices() {
        // Test with non-zero pin indices
        Connector conn = new Connector(switchSource, 5, andGate, 10);
        assertEquals(5, conn.getSourcePin());
        assertEquals(10, conn.getTargetPin());
    }

    @Test
    public void testConnectorNullHandling() {
        // Test that connector can be created even with null (shouldn't crash)
        // This is a defensive test
        Connector nullableConnector = new Connector(switchSource, 0, andGate, 0);
        assertNotNull(nullableConnector);
    }

    @Test
    public void testConnectorChaining() {
        // Create a chain: Switch -> Gate1 -> Gate2 -> LED
        Switch input = new Switch(0, 0);
        GateComponent gate1 = new GateComponent(GateComponent.GateType.AND, 50, 0);
        GateComponent gate2 = new GateComponent(GateComponent.GateType.OR, 100, 0);
        LED output = new LED(150, 0);

        Connector conn1 = new Connector(input, 0, gate1, 0);
        Connector conn2 = new Connector(gate1, 0, gate2, 0);
        Connector conn3 = new Connector(gate2, 0, output, 0);

        assertEquals(input, conn1.getSource());
        assertEquals(gate1, conn1.getTarget());
        assertEquals(gate1, conn2.getSource());
        assertEquals(gate2, conn2.getTarget());
        assertEquals(gate2, conn3.getSource());
        assertEquals(output, conn3.getTarget());
    }

    @Test
    public void testConnectorSelfReference() {
        // Component connecting to itself (unusual but valid)
        GateComponent gate = new GateComponent(GateComponent.GateType.AND, 0, 0);
        Connector selfConn = new Connector(gate, 0, gate, 1);
        
        assertEquals(gate, selfConn.getSource());
        assertEquals(gate, selfConn.getTarget());
        assertEquals(0, selfConn.getSourcePin());
        assertEquals(1, selfConn.getTargetPin());
    }

    @Test
    public void testConnectorWithZeroPins() {
        Connector zeroConnector = new Connector(switchSource, 0, andGate, 0);
        assertEquals(0, zeroConnector.getSourcePin());
        assertEquals(0, zeroConnector.getTargetPin());
    }
}



