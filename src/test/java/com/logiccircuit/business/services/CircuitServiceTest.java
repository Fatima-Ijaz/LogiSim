package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.business.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Test cases for CircuitService
 */
public class CircuitServiceTest {
    private CircuitService circuitService;
    private Project project;
    private Circuit circuit;

    @BeforeEach
    public void setUp() {
        circuitService = new CircuitService();
        project = new Project("TestProject");
        circuit = new Circuit("TestCircuit");
    }

    @Test
    public void testCircuitServiceCreation() {
        assertNotNull(circuitService);
    }

    @Test
    public void testCreateCircuit() {
        Circuit created = circuitService.createCircuit(project, "NewCircuit");
        
        assertNotNull(created);
        assertEquals("NewCircuit", created.getName());
    }

    @Test
    public void testGetCircuitsByProject() {
        circuitService.createCircuit(project, "Circuit1");
        circuitService.createCircuit(project, "Circuit2");

        List<Circuit> circuits = circuitService.getCircuitsByProject(project);
        
        assertNotNull(circuits);
        assertTrue(circuits.size() >= 2, "Should have at least 2 circuits");
    }

    @Test
    public void testGetCircuitById() {
        Circuit created = circuitService.createCircuit(project, "TestCirc");
        Circuit retrieved = circuitService.getCircuitById(created.getId(), project);

        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
    }

    @Test
    public void testUpdateCircuit() {
        Circuit created = circuitService.createCircuit(project, "Circuit");
        
        circuit.addComponent(new Switch(0, 0));
        circuitService.updateCircuit(circuit, project);
    }

    @Test
    public void testDeleteCircuit() {
        Circuit created = circuitService.createCircuit(project, "ToDelete");
        circuitService.deleteCircuit(created.getId(), project);

        Circuit deleted = circuitService.getCircuitById(created.getId(), project);
        assertNull(deleted, "Deleted circuit should not be found");
    }

    @Test
    public void testGetNonexistentCircuit() {
        Circuit notFound = circuitService.getCircuitById("non-existent-id", project);
        assertNull(notFound);
    }

    @Test
    public void testCircuitWithComponents() {
        Circuit circ = circuitService.createCircuit(project, "ComponentCircuit");
        
        Switch sw = new Switch(0, 0);
        LED led = new LED(100, 0);

        circ.addComponent(sw);
        circ.addComponent(led);

        circuitService.updateCircuit(circ, project);

        Circuit retrieved = circuitService.getCircuitById(circ.getId(), project);
        assertNotNull(retrieved);
    }

    @Test
    public void testCircuitServiceGetAllCircuitsNotNull() {
        List<Circuit> all = circuitService.getCircuitsByProject(project);
        assertNotNull(all);
    }

    @Test
    public void testCreateMultipleCircuits() {
        Circuit c1 = circuitService.createCircuit(project, "Circuit1");
        Circuit c2 = circuitService.createCircuit(project, "Circuit2");
        Circuit c3 = circuitService.createCircuit(project, "Circuit3");

        assertNotNull(c1);
        assertNotNull(c2);
        assertNotNull(c3);
        
        assertNotEquals(c1.getId(), c2.getId());
        assertNotEquals(c2.getId(), c3.getId());
    }

    @Test
    public void testCircuitServiceIdUniqueness() {
        Circuit first = circuitService.createCircuit(project, "First");
        Circuit second = circuitService.createCircuit(project, "Second");

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    public void testCircuitNamePersistence() {
        Circuit circ = circuitService.createCircuit(project, "SpecialCircuit");
        Circuit retrieved = circuitService.getCircuitById(circ.getId(), project);

        assertEquals("SpecialCircuit", retrieved.getName());
    }

    @Test
    public void testUpdateCircuitWithConnectors() {
        Circuit circ = circuitService.createCircuit(project, "ConnectorCircuit");
        
        Switch source = new Switch(0, 0);
        LED target = new LED(100, 0);

        circ.addComponent(source);
        circ.addComponent(target);
        circ.addConnector(source, 0, target, 0);

        circuitService.updateCircuit(circ, project);

        Circuit retrieved = circuitService.getCircuitById(circ.getId(), project);
        assertNotNull(retrieved);
    }

    @Test
    public void testCircuitWithMultipleGates() {
        Circuit circ = circuitService.createCircuit(project, "GateCircuit");
        
        Switch sw = new Switch(0, 0);
        GateComponent and = new GateComponent(GateComponent.GateType.AND, 50, 0);
        GateComponent or = new GateComponent(GateComponent.GateType.OR, 100, 0);
        LED led = new LED(150, 0);

        circ.addComponent(sw);
        circ.addComponent(and);
        circ.addComponent(or);
        circ.addComponent(led);

        circuitService.updateCircuit(circ, project);

        Circuit retrieved = circuitService.getCircuitById(circ.getId(), project);
        assertNotNull(retrieved);
    }

    @Test
    public void testDeleteThenRecreateCircuit() {
        Circuit first = circuitService.createCircuit(project, "Circuit");
        String firstId = first.getId();

        circuitService.deleteCircuit(firstId, project);
        Circuit afterDelete = circuitService.getCircuitById(firstId, project);
        assertNull(afterDelete);

        Circuit second = circuitService.createCircuit(project, "Circuit");
        assertNotNull(second);
        assertNotEquals(firstId, second.getId(), "New circuit should have different ID");
    }

    @Test
    public void testCircuitServiceMultipleCalls() {
        circuitService.createCircuit(project, "Test1");
        circuitService.createCircuit(project, "Test2");
        circuitService.createCircuit(project, "Test3");

        List<Circuit> all = circuitService.getCircuitsByProject(project);
        assertTrue(all.size() >= 3);
    }

    @Test
    public void testCircuitServiceWithDifferentProjects() {
        Project proj1 = new Project("Project1");
        Project proj2 = new Project("Project2");

        Circuit c1 = circuitService.createCircuit(proj1, "Circuit1");
        Circuit c2 = circuitService.createCircuit(proj2, "Circuit2");

        assertNotNull(c1);
        assertNotNull(c2);
        assertNotEquals(c1.getId(), c2.getId());
    }

    @Test
    public void testCircuitServiceGetByIdReturnsSameCircuit() {
        Circuit created = circuitService.createCircuit(project, "TestGet");
        Circuit retrieved1 = circuitService.getCircuitById(created.getId(), project);
        Circuit retrieved2 = circuitService.getCircuitById(created.getId(), project);

        assertEquals(retrieved1.getId(), retrieved2.getId());
    }

    @Test
    public void testCircuitServiceEmptyName() {
        Circuit emptyNameCirc = circuitService.createCircuit(project, "");
        assertNotNull(emptyNameCirc);
    }

    @Test
    public void testCircuitWithComplexLogic() {
        Circuit circ = circuitService.createCircuit(project, "ComplexLogic");
        
        Switch s1 = new Switch(0, 0);
        Switch s2 = new Switch(50, 0);
        GateComponent and = new GateComponent(GateComponent.GateType.AND, 100, 0);
        GateComponent not = new GateComponent(GateComponent.GateType.NOT, 150, 0);
        GateComponent or = new GateComponent(GateComponent.GateType.OR, 200, 0);
        LED led = new LED(250, 0);

        circ.addComponent(s1);
        circ.addComponent(s2);
        circ.addComponent(and);
        circ.addComponent(not);
        circ.addComponent(or);
        circ.addComponent(led);

        circ.addConnector(s1, 0, and, 0);
        circ.addConnector(s2, 0, and, 1);
        circ.addConnector(s1, 0, not, 0);
        circ.addConnector(and, 0, or, 0);
        circ.addConnector(not, 0, or, 1);
        circ.addConnector(or, 0, led, 0);

        circuitService.updateCircuit(circ, project);

        Circuit retrieved = circuitService.getCircuitById(circ.getId(), project);
        assertNotNull(retrieved);
        assertEquals(6, retrieved.getComponents().size());
        assertEquals(6, retrieved.getConnectors().size());
    }
}



