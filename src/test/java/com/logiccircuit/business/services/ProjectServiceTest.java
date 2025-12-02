package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.*;
import com.logiccircuit.business.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Test cases for ProjectService
 */
public class ProjectServiceTest {
    private ProjectService projectService;
    private Project project;

    @BeforeEach
    public void setUp() {
        projectService = new ProjectService();
        project = new Project("TestProject");
    }

    @Test
    public void testProjectServiceCreation() {
        assertNotNull(projectService);
    }

    @Test
    public void testCreateProject() {
        Project created = projectService.createProject("NewProject");
        
        assertNotNull(created);
        assertEquals("NewProject", created.getName());
    }

    @Test
    public void testGetAllProjects() {
        projectService.createProject("Project1");
        projectService.createProject("Project2");

        List<Project> all = projectService.getAllProjects();
        
        assertNotNull(all);
        assertTrue(all.size() >= 2, "Should have at least 2 projects");
    }

    @Test
    public void testGetProjectById() {
        Project created = projectService.createProject("TestProj");
        Project retrieved = projectService.getProjectById(created.getId());

        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
    }

    @Test
    public void testUpdateProject() {
        Project created = projectService.createProject("OriginalName");
        
        Project retrieved = projectService.getProjectById(created.getId());
        assertNotNull(retrieved);

        projectService.updateProject(retrieved);
    }

    @Test
    public void testDeleteProject() {
        Project created = projectService.createProject("ToDelete");
        projectService.deleteProject(created.getId());

        Project deleted = projectService.getProjectById(created.getId());
        assertNull(deleted, "Deleted project should not be found");
    }

    @Test
    public void testGetNonexistentProject() {
        Project notFound = projectService.getProjectById("non-existent-id");
        assertNull(notFound);
    }

    @Test
    public void testProjectWithCircuits() {
        Project proj = projectService.createProject("ProjectWithCircuits");
        
        Circuit circuit1 = new Circuit("Circuit1");
        Circuit circuit2 = new Circuit("Circuit2");

        proj.addCircuit(circuit1);
        proj.addCircuit(circuit2);

        projectService.updateProject(proj);

        Project retrieved = projectService.getProjectById(proj.getId());
        assertNotNull(retrieved);
    }

    @Test
    public void testProjectServiceGetAllProjectsNotNull() {
        List<Project> all = projectService.getAllProjects();
        assertNotNull(all);
    }

    @Test
    public void testCreateMultipleProjects() {
        Project p1 = projectService.createProject("Project1");
        Project p2 = projectService.createProject("Project2");
        Project p3 = projectService.createProject("Project3");

        assertNotNull(p1);
        assertNotNull(p2);
        assertNotNull(p3);
        
        assertNotEquals(p1.getId(), p2.getId());
        assertNotEquals(p2.getId(), p3.getId());
    }

    @Test
    public void testProjectServiceIdUniqueness() {
        Project first = projectService.createProject("First");
        Project second = projectService.createProject("Second");
        Project third = projectService.createProject("Third");

        assertNotEquals(first.getId(), second.getId());
        assertNotEquals(second.getId(), third.getId());
        assertNotEquals(first.getId(), third.getId());
    }

    @Test
    public void testProjectNamePersistence() {
        Project proj = projectService.createProject("SpecialNameProject");
        Project retrieved = projectService.getProjectById(proj.getId());

        assertEquals("SpecialNameProject", retrieved.getName());
    }

    @Test
    public void testUpdateProjectNamePreservation() {
        Project created = projectService.createProject("Original");
        Project retrieved = projectService.getProjectById(created.getId());

        projectService.updateProject(retrieved);

        Project reRetrieved = projectService.getProjectById(created.getId());
        assertEquals("Original", reRetrieved.getName());
    }

    @Test
    public void testProjectServiceWithEmptyName() {
        Project emptyName = projectService.createProject("");
        assertNotNull(emptyName);
    }

    @Test
    public void testDeleteThenRecreateProject() {
        Project first = projectService.createProject("Project");
        String firstId = first.getId();

        projectService.deleteProject(firstId);
        Project afterDelete = projectService.getProjectById(firstId);
        assertNull(afterDelete);

        Project second = projectService.createProject("Project");
        assertNotNull(second);
        assertNotEquals(firstId, second.getId(), "New project should have different ID");
    }

    @Test
    public void testProjectServiceMultipleCalls() {
        projectService.createProject("Test1");
        projectService.createProject("Test2");
        projectService.createProject("Test3");

        List<Project> all = projectService.getAllProjects();
        assertTrue(all.size() >= 3);
    }
}



