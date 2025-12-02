package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.data.impl.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for ConnectorDAO
 */
public class ConnectorDAOTest {
    private ConnectorDAO connectorDAO;
    private Connector connector1;
    private Connector connector2;
    private Switch sourceSwitch;
    private GateComponent targetGate;
    private LED targetLED;

    @BeforeEach
    public void setUp() {
        connectorDAO = new ConnectorDAO();
        sourceSwitch = new Switch(0, 0);
        targetGate = new GateComponent(GateComponent.GateType.AND, 100, 0);
        targetLED = new LED(200, 0);

        connector1 = new Connector(sourceSwitch, 0, targetGate, 0);
        connector2 = new Connector(targetGate, 0, targetLED, 0);
    }

    @Test
    public void testConnectorDAOCreation() {
        assertNotNull(connectorDAO);
    }

    @Test
    public void testSaveAndLoadConnector() {
        connectorDAO.save(connector1, "test-circuit");

        Connector loaded = connectorDAO.getById(connector1.getId(), "test-circuit");
        
        assertNotNull(loaded);
        assertEquals(connector1.getId(), loaded.getId());
    }

    @Test
    public void testGetAllConnectorsByCircuit() {
        connectorDAO.save(connector1, "test-circuit");
        connectorDAO.save(connector2, "test-circuit");

        List<Connector> connectors = connectorDAO.getAllByCircuit("test-circuit");
        
        assertNotNull(connectors);
        assertTrue(connectors.size() >= 2, "Should have at least 2 connectors");
    }

    @Test
    public void testDeleteConnector() {
        connectorDAO.save(connector1, "test-circuit");
        connectorDAO.delete(connector1.getId(), "test-circuit");

        Connector deleted = connectorDAO.getById(connector1.getId(), "test-circuit");
        assertNull(deleted, "Connector should be deleted");
    }

    @Test
    public void testConnectorDAOUpdateConnector() {
        connectorDAO.save(connector1, "test-circuit");

        Connector updated = connectorDAO.getById(connector1.getId(), "test-circuit");
        assertNotNull(updated);

        connectorDAO.save(updated, "test-circuit");
    }

    @Test
    public void testGetNonexistentConnector() {
        Connector notFound = connectorDAO.getById("non-existent-id", "test-circuit");
        assertNull(notFound, "Non-existent connector should return null");
    }

    @Test
    public void testSaveMultipleConnectors() {
        Connector conn3 = new Connector(sourceSwitch, 0, targetGate, 1);

        connectorDAO.save(connector1, "multi-circuit");
        connectorDAO.save(connector2, "multi-circuit");
        connectorDAO.save(conn3, "multi-circuit");

        List<Connector> all = connectorDAO.getAllByCircuit("multi-circuit");
        assertTrue(all.size() >= 3, "Should have at least 3 connectors");
    }

    @Test
    public void testConnectorWithDifferentPins() {
        Connector pin0 = new Connector(sourceSwitch, 0, targetGate, 0);
        Connector pin1 = new Connector(sourceSwitch, 0, targetGate, 1);

        connectorDAO.save(pin0, "pin-test");
        connectorDAO.save(pin1, "pin-test");

        List<Connector> all = connectorDAO.getAllByCircuit("pin-test");
        assertTrue(all.size() >= 2);
    }

    @Test
    public void testConnectorChaining() {
        // Switch -> AND -> OR -> LED
        GateComponent orGate = new GateComponent(GateComponent.GateType.OR, 150, 0);

        Connector c1 = new Connector(sourceSwitch, 0, targetGate, 0);
        Connector c2 = new Connector(targetGate, 0, orGate, 0);
        Connector c3 = new Connector(orGate, 0, targetLED, 0);

        connectorDAO.save(c1, "chain-circuit");
        connectorDAO.save(c2, "chain-circuit");
        connectorDAO.save(c3, "chain-circuit");

        List<Connector> chain = connectorDAO.getAllByCircuit("chain-circuit");
        assertTrue(chain.size() >= 3, "Should have connector chain");
    }

    @Test
    public void testConnectorDAOPersistenceCheck() {
        connectorDAO.save(connector1, "persistence-test");

        Connector load1 = connectorDAO.getById(connector1.getId(), "persistence-test");
        Connector load2 = connectorDAO.getById(connector1.getId(), "persistence-test");

        assertNotNull(load1);
        assertNotNull(load2);
        assertEquals(load1.getId(), load2.getId());
    }

    @Test
    public void testMultipleConnectorsWithSameSource() {
        Connector c1 = new Connector(sourceSwitch, 0, targetGate, 0);
        Connector c2 = new Connector(sourceSwitch, 0, targetGate, 1);
        Connector c3 = new Connector(sourceSwitch, 0, targetLED, 0);

        connectorDAO.save(c1, "same-source");
        connectorDAO.save(c2, "same-source");
        connectorDAO.save(c3, "same-source");

        List<Connector> allFromSource = connectorDAO.getAllByCircuit("same-source");
        assertTrue(allFromSource.size() >= 3);
    }

    @Test
    public void testConnectorLoadConstructorPersistence() {
        // Create with explicit ID (simulating load constructor)
        Connector loaded = new Connector("conn-id-123", sourceSwitch, 0, targetGate, 1);
        
        connectorDAO.save(loaded, "load-test");
        Connector retrieved = connectorDAO.getById("conn-id-123", "load-test");

        assertNotNull(retrieved);
        assertEquals("conn-id-123", retrieved.getId());
    }

    @Test
    public void testConnectorWithAllGateTypes() {
        GateComponent andGate = new GateComponent(GateComponent.GateType.AND, 0, 0);
        GateComponent orGate = new GateComponent(GateComponent.GateType.OR, 50, 0);
        GateComponent notGate = new GateComponent(GateComponent.GateType.NOT, 100, 0);
        GateComponent nandGate = new GateComponent(GateComponent.GateType.NAND, 150, 0);

        Connector c1 = new Connector(sourceSwitch, 0, andGate, 0);
        Connector c2 = new Connector(sourceSwitch, 0, orGate, 0);
        Connector c3 = new Connector(sourceSwitch, 0, notGate, 0);
        Connector c4 = new Connector(sourceSwitch, 0, nandGate, 0);

        connectorDAO.save(c1, "gate-test");
        connectorDAO.save(c2, "gate-test");
        connectorDAO.save(c3, "gate-test");
        connectorDAO.save(c4, "gate-test");

        List<Connector> all = connectorDAO.getAllByCircuit("gate-test");
        assertTrue(all.size() >= 4);
    }

    @Test
    public void testEmptyCircuitConnectors() {
        List<Connector> empty = connectorDAO.getAllByCircuit("non-existent-circuit");
        
        assertNotNull(empty);
        assertTrue(empty.isEmpty() || empty.size() == 0);
    }
}



