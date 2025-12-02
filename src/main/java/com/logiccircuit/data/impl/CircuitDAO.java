// data/impl/CircuitDAO.java
package com.logiccircuit.data.impl;

import com.logiccircuit.data.dao.ICircuitDAO;
import com.logiccircuit.business.entities.Circuit;
import com.logiccircuit.data.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.logiccircuit.business.entities.Component;
import com.logiccircuit.business.entities.GateComponent;
import com.logiccircuit.business.entities.Switch;
import com.logiccircuit.business.entities.LED;
import com.logiccircuit.business.entities.Connector;

public class CircuitDAO implements ICircuitDAO {
    
    @Override
    public void saveCircuit(Circuit circuit) {
        // Serialize circuit to JSON and store in `data` column
        Gson gson = new Gson();
        JsonObject root = new JsonObject();
        root.addProperty("id", circuit.getId());
        root.addProperty("name", circuit.getName());

        JsonArray comps = new JsonArray();
        for (Component c : circuit.getComponents()) {
            JsonObject o = new JsonObject();
            o.addProperty("id", c.getId());
            o.addProperty("type", c.getClass().getSimpleName());
            o.addProperty("name", c.getName());
            o.addProperty("x", c.getPositionX());
            o.addProperty("y", c.getPositionY());
            if (c instanceof GateComponent) {
                GateComponent gate = (GateComponent) c;
                o.addProperty("gateType", gate.getType().name());

                // Save input/output port details
                JsonArray inputPorts = new JsonArray();
                gate.getInputPorts().forEach(port -> {
                    JsonObject portObj = new JsonObject();
                    portObj.addProperty("id", port.getId());
                    portObj.addProperty("x", port.getX());
                    portObj.addProperty("y", port.getY());
                    inputPorts.add(portObj);
                });
                o.add("inputPorts", inputPorts);

                JsonArray outputPorts = new JsonArray();
                gate.getOutputPorts().forEach(port -> {
                    JsonObject portObj = new JsonObject();
                    portObj.addProperty("id", port.getId());
                    portObj.addProperty("x", port.getX());
                    portObj.addProperty("y", port.getY());
                    outputPorts.add(portObj);
                });
                o.add("outputPorts", outputPorts);
            }
            comps.add(o);
        }
        root.add("components", comps);

        JsonArray conns = new JsonArray();
        for (Connector conn : circuit.getConnectors()) {
            JsonObject o = new JsonObject();
            o.addProperty("id", conn.getId());
            o.addProperty("sourceId", conn.getSource().getId());
            o.addProperty("sourcePin", conn.getSourcePin());
            o.addProperty("targetId", conn.getTarget().getId());
            o.addProperty("targetPin", conn.getTargetPin());
            conns.add(o);
        }
        root.add("connectors", conns);

        String dataJson = gson.toJson(root);

        String sql = "INSERT INTO circuits (id, name, data) VALUES (?, ?, ?) " +
                    "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, data = EXCLUDED.data";
            
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, circuit.getId());
            stmt.setString(2, circuit.getName());
            stmt.setString(3, dataJson);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Circuit saved successfully: " + circuit.getName() + " (ID: " + circuit.getId() + ")");
            }
            
        } catch (SQLException e) {
            System.err.println("Error saving circuit: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public Circuit loadCircuit(String circuitId) {
        String sql = "SELECT * FROM circuits WHERE id = ?";
        Gson gson = new Gson();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, circuitId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Circuit circuit = new Circuit(rs.getString("id"), rs.getString("name"));
                String data = rs.getString("data");
                if (data != null && !data.isEmpty()) {
                    try {
                        JsonObject root = gson.fromJson(data, JsonObject.class);
                        JsonArray comps = root.getAsJsonArray("components");
                        if (comps != null) {
                            for (JsonElement je : comps) {
                                JsonObject o = je.getAsJsonObject();
                                String id = o.get("id").getAsString();
                                String type = o.get("type").getAsString();
                                String name = o.has("name") ? o.get("name").getAsString() : "";
                                double x = o.has("x") ? o.get("x").getAsDouble() : 0.0;
                                double y = o.has("y") ? o.get("y").getAsDouble() : 0.0;
                                Component c = null;
                                if (type.equals("GateComponent")) {
                                    String gt = o.has("gateType") ? o.get("gateType").getAsString() : "AND";
                                    GateComponent.GateType gtype = GateComponent.GateType.valueOf(gt);
                                    GateComponent gate = new GateComponent(gtype, x, y);
                                    gate.setId(id);

                                    // Recreate input/output ports
                                    JsonArray inputPorts = o.getAsJsonArray("inputPorts");
                                    if (inputPorts != null) {
                                        inputPorts.forEach(portElem -> {
                                            JsonObject portObj = portElem.getAsJsonObject();
                                            gate.addInputPort(
                                                portObj.get("id").getAsString(),
                                                portObj.get("x").getAsDouble(),
                                                portObj.get("y").getAsDouble()
                                            );
                                        });
                                    }

                                    JsonArray outputPorts = o.getAsJsonArray("outputPorts");
                                    if (outputPorts != null) {
                                        outputPorts.forEach(portElem -> {
                                            JsonObject portObj = portElem.getAsJsonObject();
                                            gate.addOutputPort(
                                                portObj.get("id").getAsString(),
                                                portObj.get("x").getAsDouble(),
                                                portObj.get("y").getAsDouble()
                                            );
                                        });
                                    }
                                    c = gate;
                                } else if (type.equals("Switch")) {
                                    c = new Switch(id, name, x, y);
                                } else if (type.equals("LED")) {
                                    c = new LED(id, name, x, y);
                                }
                                if (c != null) circuit.addComponent(c);
                            }
                        }

                        JsonArray conns = root.getAsJsonArray("connectors");
                        if (conns != null) {
                            for (JsonElement je : conns) {
                                JsonObject o = je.getAsJsonObject();
                                String id = o.get("id").getAsString();
                                String src = o.get("sourceId").getAsString();
                                int srcPin = o.get("sourcePin").getAsInt();
                                String tgt = o.get("targetId").getAsString();
                                int tgtPin = o.get("targetPin").getAsInt();

                                // Find source and target components by ID
                                Component source = circuit.getComponents().stream()
                                        .filter(c -> c.getId().equals(src))
                                        .findFirst()
                                        .orElse(null);
                                Component target = circuit.getComponents().stream()
                                        .filter(c -> c.getId().equals(tgt))
                                        .findFirst()
                                        .orElse(null);

                                if (source != null && target != null) {
                                    // Create connector regardless of component type
                                    // The connector just stores the source and target component IDs and pin indices
                                    Connector connObj = new Connector(id, source, srcPin, target, tgtPin);
                                    circuit.addConnector(connObj);
                                    System.out.println("Loaded connector: " + id + " from " + src + ":" + srcPin + " to " + tgt + ":" + tgtPin);
                                } else {
                                    System.out.println("Could not find source or target for connector: " + id + " (source: " + src + ", target: " + tgt + ")");
                                }
                            }
                        }
                    } catch (Exception ex) {
                        System.err.println("Error parsing circuit data JSON: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
                System.out.println("Circuit loaded: " + circuit.getName() + " (ID: " + circuit.getId() + ")");
                return circuit;
            }

        } catch (SQLException e) {
            System.err.println("Error loading circuit: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Circuit not found with ID: " + circuitId);
        return null;
    }
    
    @Override
    public void deleteCircuit(String circuitId) {
        String sql = "DELETE FROM circuits WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, circuitId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Circuit deleted successfully: " + circuitId);
            } else {
                System.out.println("No circuit found with ID: " + circuitId);
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting circuit: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public List<Circuit> getAllCircuits() {
        List<Circuit> circuits = new ArrayList<>();
        String sql = "SELECT * FROM circuits";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Circuit circuit = new Circuit(rs.getString("id"), rs.getString("name"));
                circuits.add(circuit);
            }
            
            System.out.println("Loaded " + circuits.size() + " circuits from database");
            
        } catch (SQLException e) {
            System.err.println("Error loading all circuits: " + e.getMessage());
            e.printStackTrace();
        }
        
        return circuits;
    }
    
    @Override
    public List<Circuit> getCircuitsByProject(String projectId) {
        List<Circuit> circuits = new ArrayList<>();
        String sql = "SELECT * FROM circuits WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Circuit circuit = new Circuit(rs.getString("id"), rs.getString("name"));
                circuits.add(circuit);
            }
            
            System.out.println("Loaded " + circuits.size() + " circuits for project: " + projectId);
            
        } catch (SQLException e) {
            System.err.println("Error loading circuits by project: " + e.getMessage());
            e.printStackTrace();
        }
        
        return circuits;
    }
}



