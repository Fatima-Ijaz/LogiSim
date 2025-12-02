package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.data.impl.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for CircuitDAO
 */
public class CircuitDAOTest {
    private CircuitDAO circuitDAO;
    private Circuit circuit;
    private Switch switch1;
    private GateComponent andGate;
    private LED led1;

    @BeforeEach
    public void setUp() {
        circuitDAO = new CircuitDAO();
        circuit = new Circuit("TestCircuit");
        switch1 = new Switch(0, 0);
        switch1.setName("Switch1");
        andGate = new GateComponent(GateComponent.GateType.AND, 100, 0);
        led1 = new LED(200, 0);
        led1.setName("LED1");
    }

    @Test
    public void testCircuitDAOCreation() {
        assertNotNull(circuitDAO);
    }

    @Test
    public void testSaveAndLoadCircuit() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        circuit.addConnector(switch1, 0, andGate, 0);

        // Save circuit
        circuitDAO.save(circuit, "test-project");

        // Load circuit
        Circuit loadedCircuit = circuitDAO.getById(circuit.getId(), "test-project");
        
        assertNotNull(loadedCircuit);
        assertEquals(circuit.getId(), loadedCircuit.getId());
        assertEquals(circuit.getName(), loadedCircuit.getName());
    }

    @Test
    public void testSaveCircuitWithComponents() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);

        circuitDAO.save(circuit, "test-project");
        Circuit loaded = circuitDAO.getById(circuit.getId(), "test-project");

        assertNotNull(loaded);
        assertEquals(circuit.getName(), loaded.getName());
    }

    @Test
    public void testGetAllCircuits() {
        Circuit circuit1 = new Circuit("Circuit1");
        Circuit circuit2 = new Circuit("Circuit2");

        circuitDAO.save(circuit1, "project1");
        circuitDAO.save(circuit2, "project1");

        List<Circuit> circuits = circuitDAO.getAll("project1");
        
        assertNotNull(circuits);
        assertTrue(circuits.size() >= 2, "Should have at least 2 circuits");
    }

    @Test
    public void testDeleteCircuit() {
        circuitDAO.save(circuit, "test-project");
        circuitDAO.delete(circuit.getId(), "test-project");
        
        Circuit deleted = circuitDAO.getById(circuit.getId(), "test-project");
        assertNull(deleted, "Circuit should be deleted");
    }

    @Test
    public void testCircuitDAOUpdateCircuit() {
        circuit.addComponent(switch1);
        circuitDAO.save(circuit, "test-project");

        circuit.addComponent(andGate);
        circuitDAO.save(circuit, "test-project");

        Circuit updated = circuitDAO.getById(circuit.getId(), "test-project");
        assertNotNull(updated);
    }

    @Test
    public void testGetNonexistentCircuit() {
        Circuit notFound = circuitDAO.getById("non-existent-id", "test-project");
        assertNull(notFound, "Non-existent circuit should return null");
    }

    @Test
    public void testSaveCircuitWithConnectors() {
        circuit.addComponent(switch1);
        circuit.addComponent(andGate);
        circuit.addComponent(led1);

        Connector conn1 = new Connector(switch1, 0, andGate, 0);
        Connector conn2 = new Connector(andGate, 0, led1, 0);
        circuit.addConnector(conn1);
        circuit.addConnector(conn2);

        circuitDAO.save(circuit, "test-project");

        Circuit loaded = circuitDAO.getById(circuit.getId(), "test-project");
        assertNotNull(loaded);
        assertEquals(2, loaded.getConnectors().size());
    }

    @Test
    public void testMultipleCircuitsInProject() {
        Circuit circA = new Circuit("CircuitA");
        Circuit circB = new Circuit("CircuitB");
        Circuit circC = new Circuit("CircuitC");

        circuitDAO.save(circA, "multi-project");
        circuitDAO.save(circB, "multi-project");
        circuitDAO.save(circC, "multi-project");

        List<Circuit> all = circuitDAO.getAll("multi-project");
        assertTrue(all.size() >= 3, "Should have at least 3 circuits");
    }

    @Test
    public void testCircuitDAOWithDifferentGates() {
        circuit.addComponent(switch1);

        GateComponent orGate = new GateComponent(GateComponent.GateType.OR, 50, 50);
        GateComponent notGate = new GateComponent(GateComponent.GateType.NOT, 100, 100);
        GateComponent nandGate = new GateComponent(GateComponent.GateType.NAND, 150, 150);

        circuit.addComponent(orGate);
        circuit.addComponent(notGate);
        circuit.addComponent(nandGate);
        circuit.addComponent(led1);

        circuitDAO.save(circuit, "test-project");
        Circuit loaded = circuitDAO.getById(circuit.getId(), "test-project");

        assertNotNull(loaded);
        assertEquals(5, loaded.getComponents().size());
    }

    @Test
    public void testCircuitDAOPersistenceCheck() {
        circuit.addComponent(switch1);
        circuit.addComponent(led1);
        circuit.addConnector(switch1, 0, led1, 0);

        circuitDAO.save(circuit, "persistence-test");

        // Load multiple times to ensure consistency
        Circuit load1 = circuitDAO.getById(circuit.getId(), "persistence-test");
        Circuit load2 = circuitDAO.getById(circuit.getId(), "persistence-test");

        assertNotNull(load1);
        assertNotNull(load2);
        assertEquals(load1.getId(), load2.getId());
    }
}



