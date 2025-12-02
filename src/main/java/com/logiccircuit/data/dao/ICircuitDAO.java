// data/dao/ICircuitDAO.java
package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.Circuit;
import java.util.List;

/**
 * Data Access Object interface for managing persistence of Circuit objects.
 * Provides methods to create, read, update, and delete circuits from storage.
 */
public interface ICircuitDAO {
    /**
     * Persists the provided circuit to storage.
     *
     * @param circuit circuit to save
     */
    void saveCircuit(Circuit circuit);
    
    /**
     * Loads a circuit from storage by its identifier.
     *
     * @param circuitId identifier of the circuit to retrieve
     * @return the loaded {@link Circuit} or null if not found
     */
    Circuit loadCircuit(String circuitId);
    
    /**
     * Deletes a circuit from storage by its identifier.
     *
     * @param circuitId identifier of the circuit to delete
     */
    void deleteCircuit(String circuitId);
    
    /**
     * Retrieves all circuits from storage.
     *
     * @return list of all persisted circuits
     */
    List<Circuit> getAllCircuits();
    
    /**
     * Retrieves all circuits belonging to a specific project.
     *
     * @param projectId identifier of the project
     * @return list of circuits for that project
     */
    List<Circuit> getCircuitsByProject(String projectId);
}



