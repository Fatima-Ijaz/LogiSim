// data/database/DatabaseConnection.java
package com.logiccircuit.data.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for managing database connectivity. Provides static methods
 * to establish connections, close connections, initialize database schema,
 * and test connectivity to a PostgreSQL database hosted on Neon.
 */
public class DatabaseConnection {

    // --- Neon PostgreSQL connection details ---
    private static final String URL =
        "jdbc:postgresql://ep-orange-smoke-adx5isd9-pooler.c-2.us-east-1.aws.neon.tech/neondb?sslmode=require&channelBinding=require";

    private static final String USER = "neondb_owner";
    private static final String PASSWORD = "npg_X2ySjAW3BqkO";

    // Load PostgreSQL JDBC driver
    static {
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL JDBC Driver Registered!");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    /**
     * Establishes and returns a connection to the database.
     *
     * @return a new {@link Connection} to the PostgreSQL database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Closes the supplied database connection.
     *
     * @param connection the connection to close (safe if null)
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Initializes the database schema by creating all necessary tables if they
     * do not already exist. Tables include projects, circuits, components, and
     * connectors with appropriate foreign key relationships.
     */
    public static void initializeDatabase() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = getConnection();
            stmt = conn.createStatement();

            String createProjectsTable =
                "CREATE TABLE IF NOT EXISTS projects (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "created_date TIMESTAMP, " +
                "modified_date TIMESTAMP" +
                ")";

            String createCircuitsTable =
                "CREATE TABLE IF NOT EXISTS circuits (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "project_id VARCHAR(36), " +
                "name VARCHAR(255) NOT NULL, " +
                "data TEXT, " +
                "FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE" +
                ")";

            String createComponentsTable =
                "CREATE TABLE IF NOT EXISTS components (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "circuit_id VARCHAR(36), " +
                "type VARCHAR(50) NOT NULL, " +
                "name VARCHAR(255), " +
                "position_x DOUBLE PRECISION, " +
                "position_y DOUBLE PRECISION, " +
                "properties TEXT, " +
                "FOREIGN KEY (circuit_id) REFERENCES circuits(id) ON DELETE CASCADE" +
                ")";

            String createConnectorsTable =
                "CREATE TABLE IF NOT EXISTS connectors (" +
                "id VARCHAR(36) PRIMARY KEY, " +
                "circuit_id VARCHAR(36), " +
                "source_component_id VARCHAR(36), " +
                "source_pin INTEGER, " +
                "target_component_id VARCHAR(36), " +
                "target_pin INTEGER, " +
                "FOREIGN KEY (circuit_id) REFERENCES circuits(id) ON DELETE CASCADE" +
                ")";

            stmt.execute(createProjectsTable);
            stmt.execute(createCircuitsTable);
            stmt.execute(createComponentsTable);
            stmt.execute(createConnectorsTable);

            System.out.println("Database tables initialized successfully!");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    System.err.println("Error closing statement: " + e.getMessage());
                }
            }
            closeConnection(conn);
        }
    }

    /**
     * Tests the database connection by attempting to establish and verify a
     * connection to the database.
     *
     * @return true if connection is successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}



