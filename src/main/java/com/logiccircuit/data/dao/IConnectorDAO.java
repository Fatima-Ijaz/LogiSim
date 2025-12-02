// data/dao/IConnectorDAO.java
package com.logiccircuit.data.dao;

import com.logiccircuit.business.entities.Connector;
import java.util.List;

/**
 * Data Access Object interface for managing persistence of Connector objects.
 * Provides methods to persist, retrieve, and remove connections between components.
 */
public interface IConnectorDAO {
    /**
     * Persists a connector to storage.
     *
     * @param connector connector to save
     * @param circuitId identifier of the circuit that owns this connector
     */
    void saveConnector(Connector connector, String circuitId);
    
    /**
     * Loads all connectors for a given circuit.
     *
     * @param circuitId identifier of the circuit
     * @return list of connectors for that circuit
     */
    List<Connector> loadConnectors(String circuitId);
    
    /**
     * Deletes a single connector from storage.
     *
     * @param connectorId identifier of the connector to delete
     */
    void deleteConnector(String connectorId);
    
    /**
     * Deletes all connectors associated with a circuit.
     *
     * @param circuitId identifier of the circuit
     */
    void deleteConnectorsByCircuit(String circuitId);
}



