package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.data.impl.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for ProjectDAO
 */
public class ProjectDAOTest {
    private ProjectDAO projectDAO;
    private Project project;

    @BeforeEach
    public void setUp() {
        projectDAO = new ProjectDAO();
        project = new Project("TestProject");
    }

    @Test
    public void testProjectDAOCreation() {
        assertNotNull(projectDAO);
    }

    @Test
    public void testSaveAndLoadProject() {
        projectDAO.save(project);

        Project loaded = projectDAO.getById(project.getId());
        
        assertNotNull(loaded);
        assertEquals(project.getId(), loaded.getId());
        assertEquals(project.getName(), loaded.getName());
    }

    @Test
    public void testProjectDAOGetAll() {
        Project proj1 = new Project("Project1");
        Project proj2 = new Project("Project2");
        Project proj3 = new Project("Project3");

        projectDAO.save(proj1);
        projectDAO.save(proj2);
        projectDAO.save(proj3);

        List<Project> all = projectDAO.getAll();
        
        assertNotNull(all);
        assertTrue(all.size() >= 3, "Should have at least 3 projects");
    }

    @Test
    public void testDeleteProject() {
        projectDAO.save(project);
        projectDAO.delete(project.getId());

        Project deleted = projectDAO.getById(project.getId());
        assertNull(deleted, "Project should be deleted");
    }

    @Test
    public void testProjectDAOUpdateProject() {
        projectDAO.save(project);

        Project retrieved = projectDAO.getById(project.getId());
        assertNotNull(retrieved);

        // Update and save again
        projectDAO.save(retrieved);
    }

    @Test
    public void testGetNonexistentProject() {
        Project notFound = projectDAO.getById("non-existent-id");
        assertNull(notFound, "Non-existent project should return null");
    }

    @Test
    public void testProjectDAONamePersistence() {
        Project namedProject = new Project("SpecialProjectName");
        projectDAO.save(namedProject);

        Project loaded = projectDAO.getById(namedProject.getId());
        assertEquals("SpecialProjectName", loaded.getName());
    }

    @Test
    public void testMultipleProjectsWithDifferentNames() {
        Project projectA = new Project("ProjectA");
        Project projectB = new Project("ProjectB");
        Project projectC = new Project("ProjectC");

        projectDAO.save(projectA);
        projectDAO.save(projectB);
        projectDAO.save(projectC);

        Project loadedA = projectDAO.getById(projectA.getId());
        Project loadedB = projectDAO.getById(projectB.getId());
        Project loadedC = projectDAO.getById(projectC.getId());

        assertEquals("ProjectA", loadedA.getName());
        assertEquals("ProjectB", loadedB.getName());
        assertEquals("ProjectC", loadedC.getName());
    }

    @Test
    public void testProjectDAOIdUniqueness() {
        Project p1 = new Project("Project1");
        Project p2 = new Project("Project2");

        projectDAO.save(p1);
        projectDAO.save(p2);

        assertNotEquals(p1.getId(), p2.getId(), "Different projects should have different IDs");
    }

    @Test
    public void testProjectDAOAllEmptyAfterDelete() {
        Project p = new Project("DeleteMe");
        projectDAO.save(p);
        
        Project loaded = projectDAO.getById(p.getId());
        assertNotNull(loaded);

        projectDAO.delete(p.getId());

        Project afterDelete = projectDAO.getById(p.getId());
        assertNull(afterDelete);
    }

    @Test
    public void testProjectDAOLoadConstructor() {
        // Simulate loading project from persistence
        Project loadedProj = new Project("proj-id-456", "LoadedProject");
        
        projectDAO.save(loadedProj);
        Project retrieved = projectDAO.getById("proj-id-456");

        assertNotNull(retrieved);
        assertEquals("proj-id-456", retrieved.getId());
        assertEquals("LoadedProject", retrieved.getName());
    }

    @Test
    public void testProjectDAOWithCircuits() {
        Circuit circuit1 = new Circuit("Circuit1");
        Circuit circuit2 = new Circuit("Circuit2");

        project.addCircuit(circuit1);
        project.addCircuit(circuit2);

        projectDAO.save(project);

        Project loaded = projectDAO.getById(project.getId());
        assertNotNull(loaded);
    }

    @Test
    public void testProjectDAOPersistenceMultipleTimes() {
        projectDAO.save(project);

        Project load1 = projectDAO.getById(project.getId());
        Project load2 = projectDAO.getById(project.getId());

        assertNotNull(load1);
        assertNotNull(load2);
        assertEquals(load1.getId(), load2.getId());
    }

    @Test
    public void testProjectDAOGetAllNotNull() {
        List<Project> allProjects = projectDAO.getAll();
        assertNotNull(allProjects);
    }

    @Test
    public void testProjectDAOSaveMultipleSameProject() {
        projectDAO.save(project);
        projectDAO.save(project);  // Save same project twice

        Project loaded = projectDAO.getById(project.getId());
        assertNotNull(loaded);
    }
}



