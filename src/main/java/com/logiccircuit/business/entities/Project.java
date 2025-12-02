// business/entities/Project.java
package com.logiccircuit.business.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import java.util.UUID;

/**
 * Represents a project which can contain multiple circuits. Tracks
 * creation and modification timestamps and provides convenience methods
 * for managing contained circuits.
 */
public class Project {
    private String id;
    private String name;
    private List<Circuit> circuits;
    private Date createdDate;
    private Date modifiedDate;
    
    /**
     * Creates a new project with a generated id and current timestamps.
     *
     * @param name project name
     */
    public Project(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.circuits = new ArrayList<>();
        this.createdDate = new Date();
        this.modifiedDate = new Date();
    }
    
    /**
     * Constructor used when loading from persistence.
     */
    public Project(String id, String name, Date createdDate, Date modifiedDate) {
        this.id = id;
        this.name = name;
        this.circuits = new ArrayList<>();
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
    }
    
    /**
     * Adds a circuit to the project and updates modification timestamp.
     * @param circuit circuit to add
     */
    public void addCircuit(Circuit circuit) {
        circuits.add(circuit);
        modifiedDate = new Date();
    }
    
    /**
     * Removes a circuit from the project and updates modification timestamp.
     * @param circuit circuit to remove
     */
    public void removeCircuit(Circuit circuit) {
        circuits.remove(circuit);
        modifiedDate = new Date();
    }
    
    /**
     * Finds a circuit by name.
     * @param name name to search
     * @return matching circuit or null
     */
    public Circuit getCircuit(String name) {
        return circuits.stream()
            .filter(circuit -> circuit.getName().equals(name))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Finds a circuit by id.
     * @param id identifier to search
     * @return matching circuit or null
     */
    public Circuit getCircuitById(String id) {
        return circuits.stream()
            .filter(circuit -> circuit.getId().equals(id))
            .findFirst()
            .orElse(null);
    }
    
    // Getters and setters
    /** @return project id */
    public String getId() { return id; }
    /** @param id set project id */
    public void setId(String id) { this.id = id; }
    
    /** @return project name */
    public String getName() { return name; }
    /** @param name set project name */
    public void setName(String name) { 
        this.name = name; 
        modifiedDate = new Date();
    }
    
    /** @return defensive copy of circuits list */
    public List<Circuit> getCircuits() { return new ArrayList<>(circuits); }
    /** @param circuits set circuits list */
    public void setCircuits(List<Circuit> circuits) { 
        this.circuits = new ArrayList<>(circuits); 
        modifiedDate = new Date();
    }
    
    /** @return created date */
    public Date getCreatedDate() { return createdDate; }
    /** @param createdDate set created date */
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    
    /** @return modified date */
    public Date getModifiedDate() { return modifiedDate; }
    /** @param modifiedDate set modified date */
    public void setModifiedDate(Date modifiedDate) { this.modifiedDate = modifiedDate; }
}



