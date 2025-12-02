// data/impl/ConnectorDAO.java
package com.logiccircuit.data.impl;

import com.logiccircuit.data.dao.IConnectorDAO;
import com.logiccircuit.business.entities.Connector;
import com.logiccircuit.data.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConnectorDAO implements IConnectorDAO {
    
    @Override
    public void saveConnector(Connector connector, String circuitId) {
        String sql = "INSERT INTO connectors (id, circuit_id, source_component_id, source_pin, target_component_id, target_pin) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET " +
                    "source_component_id = EXCLUDED.source_component_id, " +
                    "source_pin = EXCLUDED.source_pin, " +
                    "target_component_id = EXCLUDED.target_component_id, " +
                    "target_pin = EXCLUDED.target_pin";
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, connector.getId());
            stmt.setString(2, circuitId);
            stmt.setString(3, connector.getSource().getId());
            stmt.setInt(4, connector.getSourcePin());
            stmt.setString(5, connector.getTarget().getId());
            stmt.setInt(6, connector.getTargetPin());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Connector saved successfully: " + connector.getId());
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving connector: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public List<Connector> loadConnectors(String circuitId) {
        List<Connector> connectors = new ArrayList<>();
        String sql = "SELECT * FROM connectors WHERE circuit_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, circuitId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                // Note: This is a simplified implementation
                // In a real scenario, you would need to load the source and target components first
                // For now, we'll return empty connectors or implement a more complex loading mechanism
                System.out.println("Found connector: " + rs.getString("id"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading connectors: " + e.getMessage());
            e.printStackTrace();
        }
        
        return connectors;
    }
    
    @Override
    public void deleteConnector(String connectorId) {
        String sql = "DELETE FROM connectors WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, connectorId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Connector deleted successfully: " + connectorId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting connector: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void deleteConnectorsByCircuit(String circuitId) {
        String sql = "DELETE FROM connectors WHERE circuit_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, circuitId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("All connectors deleted for circuit: " + circuitId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting connectors by circuit: " + e.getMessage());
            e.printStackTrace();
        }
    }
}



