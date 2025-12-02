// data/dao/IProjectDAO.java
package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.Project;
import java.util.List;

/**
 * Data Access Object interface for managing persistence of Project objects.
 * Provides methods to create, read, update, and delete projects from storage.
 */
public interface IProjectDAO {
    /**
     * Persists the provided project to storage.
     *
     * @param project project to save
     */
    void saveProject(Project project);
    
    /**
     * Loads a project from storage by its identifier.
     *
     * @param projectId identifier of the project to retrieve
     * @return the loaded {@link Project} or null if not found
     */
    Project loadProject(String projectId);
    
    /**
     * Deletes a project from storage by its identifier.
     *
     * @param projectId identifier of the project to delete
     */
    void deleteProject(String projectId);
    
    /**
     * Retrieves all projects from storage.
     *
     * @return list of all persisted projects
     */
    List<Project> getAllProjects();
    
    /**
     * Updates an existing project in storage.
     *
     * @param project project with updated state
     */
    void updateProject(Project project);
}



