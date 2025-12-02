// business/services/ProjectService.java
package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.Project;
import com.logiccircuit.business.entities.Circuit;
import com.logiccircuit.data.dao.IProjectDAO;
import java.util.List;

/**
 * Service responsible for managing projects and delegating persistence to a
 * project DAO. Typical operations include creating, saving, loading and
 * deleting projects, as well as adding circuits to an existing project.
 */
public class ProjectService {
    private IProjectDAO projectDAO;
    
    /**
     * Constructs the service with a {@link IProjectDAO} implementation.
     *
     * @param projectDAO DAO used to persist projects
     */
    public ProjectService(IProjectDAO projectDAO) {
        this.projectDAO = projectDAO;
    }
    
    /**
     * Creates a new project with a default name "New Project" and persists it.
     *
     * @return the newly created {@link Project}
     */
    public Project createNewProject() {
        Project project = new Project("New Project");
        projectDAO.saveProject(project);
        return project;
    }
    
    /**
     * Creates a new project with the supplied name and persists it.
     *
     * @param name project display name
     * @return the newly created {@link Project}
     */
    public Project createProject(String name) {
        Project project = new Project(name);
        projectDAO.saveProject(project);
        return project;
    }
    
    /**
     * Persists the provided project instance.
     *
     * @param project project to save
     */
    public void saveProject(Project project) {
        projectDAO.saveProject(project);
    }
    
    /**
     * Loads a project by its identifier.
     *
     * @param projectId identifier of the project
     * @return the loaded {@link Project} or null if not found
     */
    public Project loadProject(String projectId) {
        return projectDAO.loadProject(projectId);
    }
    
    /**
     * Deletes the project identified by the provided id.
     *
     * @param projectId identifier of the project to delete
     */
    public void deleteProject(String projectId) {
        projectDAO.deleteProject(projectId);
    }
    
    /**
     * Returns all persisted projects.
     *
     * @return list of all projects
     */
    public List<Project> getAllProjects() {
        return projectDAO.getAllProjects();
    }
    
    /**
     * Adds a circuit to the given project and persists the updated project.
     *
     * @param project project to which the circuit will be added
     * @param circuit circuit to add
     */
    public void addCircuitToProject(Project project, Circuit circuit) {
        project.addCircuit(circuit);
        projectDAO.saveProject(project);
    }
}



