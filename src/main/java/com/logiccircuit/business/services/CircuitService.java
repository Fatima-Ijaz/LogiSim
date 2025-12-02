// business/services/CircuitService.java
package com.logiccircuit.business.services;

import com.logiccircuit.business.entities.Circuit;
import com.logiccircuit.business.entities.Component;
import com.logiccircuit.business.entities.Connector;
import com.logiccircuit.data.dao.ICircuitDAO;
import com.logiccircuit.data.dao.IConnectorDAO;
import java.util.List;

/**
 * Service responsible for high-level operations on circuits such as creating,
 * saving, loading and deleting. This class delegates persistence to DAO
 * implementations provided at construction time and additionally ensures
 * connectors are persisted when saving a circuit.
 */
public class CircuitService {
    private ICircuitDAO circuitDAO;
    private IConnectorDAO connectorDAO;
    
    /**
     * Constructs the service with concrete DAO implementations.
     *
     * @param circuitDAO DAO used to persist circuits
     * @param connectorDAO DAO used to persist connectors
     */
    public CircuitService(ICircuitDAO circuitDAO, IConnectorDAO connectorDAO) {
        this.circuitDAO = circuitDAO;
        this.connectorDAO = connectorDAO;
    }
    
    /**
     * Creates a new circuit with the given name and persists it.
     *
     * @param name human-friendly name for the circuit
     * @return the newly created and persisted {@link Circuit}
     */
    public Circuit createCircuit(String name) {
        Circuit circuit = new Circuit(name);
        circuitDAO.saveCircuit(circuit);
        return circuit;
    }
    
    /**
     * Persists the provided circuit and all of its connectors.
     *
     * @param circuit circuit instance to save
     */
    public void saveCircuit(Circuit circuit) {
        circuitDAO.saveCircuit(circuit);
        
        // Save all connectors for this circuit
        for (Connector connector : circuit.getConnectors()) {
            connectorDAO.saveConnector(connector, circuit.getId());
        }
    }
    
    /**
     * Loads a circuit by id.
     *
     * @param circuitId id of the circuit to load
     * @return the loaded {@link Circuit} or null if not found
     */
    public Circuit loadCircuit(String circuitId) {
        return circuitDAO.loadCircuit(circuitId);
    }
    
    /**
     * Deletes a circuit and associated resources by id.
     *
     * @param circuitId id of the circuit to delete
     */
    public void deleteCircuit(String circuitId) {
        circuitDAO.deleteCircuit(circuitId);
    }
    
    /**
     * Retrieves all circuits available in persistence.
     *
     * @return list of all persisted circuits
     */
    public List<Circuit> getAllCircuits() {
        return circuitDAO.getAllCircuits();
    }
}



