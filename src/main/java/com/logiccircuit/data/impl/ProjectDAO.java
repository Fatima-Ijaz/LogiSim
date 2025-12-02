// data/impl/ProjectDAO.java
package com.logiccircuit.data.impl;

import com.logiccircuit.data.dao.IProjectDAO;
import com.logiccircuit.business.entities.Project;
import com.logiccircuit.data.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO implements IProjectDAO {
    
    @Override
    public void saveProject(Project project) {
        String sql = "INSERT INTO projects (id, name, created_date, modified_date) " +
                    "VALUES (?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "name = EXCLUDED.name, modified_date = EXCLUDED.modified_date";
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getId());
            stmt.setString(2, project.getName());
            stmt.setTimestamp(3, new Timestamp(project.getCreatedDate().getTime()));
            stmt.setTimestamp(4, new Timestamp(project.getModifiedDate().getTime()));
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Project saved successfully: " + project.getName() + " (ID: " + project.getId() + ")");
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving project: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public Project loadProject(String projectId) {
        String sql = "SELECT * FROM projects WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                // Use the constructor that preserves all fields
                Project project = new Project(
                    rs.getString("id"),
                    rs.getString("name"),
                    new Date(rs.getTimestamp("created_date").getTime()),
                    new Date(rs.getTimestamp("modified_date").getTime())
                );
                System.out.println("Project loaded: " + project.getName() + " (ID: " + project.getId() + ")");
                return project;
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading project: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("Project not found with ID: " + projectId);
        return null;
    }
    
    @Override
    public void deleteProject(String projectId) {
        String sql = "DELETE FROM projects WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Project deleted successfully: " + projectId);
            } else {
                System.out.println("No project found with ID: " + projectId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting project: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public List<Project> getAllProjects() {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY modified_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Project project = new Project(
                    rs.getString("id"),
                    rs.getString("name"),
                    new Date(rs.getTimestamp("created_date").getTime()),
                    new Date(rs.getTimestamp("modified_date").getTime())
                );
                projects.add(project);
            }
            
            System.out.println("Loaded " + projects.size() + " projects from database");
            
        } catch (SQLException e) {
            System.err.println("Error loading all projects: " + e.getMessage());
            e.printStackTrace();
        }
        
        return projects;
    }
    
    @Override
    public void updateProject(Project project) {
        saveProject(project); // Same implementation for save/update
    }
}



