package com.logiccircuit;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import com.logiccircuit.ui.MainWindow;
import javafx.stage.Stage;
import com.logiccircuit.data.database.DatabaseConnection;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // Launch the full application main window instead of a test label
        try {
            // Initialize database (create tables) early so save/load works
            try {
                DatabaseConnection.initializeDatabase();
            } catch (Throwable dbInitEx) {
                System.err.println("Warning: database initialization failed: " + dbInitEx.getMessage());
            }
            MainWindow mainWindow = new MainWindow();
            Scene scene = new Scene(mainWindow.getRoot(), 1024, 768);
            // load styles if available
            try {
                scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
            } catch (Exception ignored) {
                // style optional
            }
            stage.setTitle("Logic Circuit Designer");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            // Fallback to simple test if MainWindow fails
            Label label = new Label("Failed to load main UI: " + e.getMessage());
            StackPane root = new StackPane(label);
            Scene scene = new Scene(root, 400, 200);
            stage.setTitle("Test App - Error");
            stage.setScene(scene);
            stage.show();
            e.printStackTrace();
        }
    }

    /**
     * Robust main entrypoint. Uses Application.launch and prints
     * a clear error message if JavaFX fails to initialize. This
     * helps diagnosing "Unable to initialize main" when running
     * from IDEs or incorrect runtime setups.
     */
    public static void main(String[] args) {
        try {
            // Prefer the explicit Application.launch(Class, args) form
            // to avoid reflective issues in some runtimes/IDEs.
            Application.launch(Main.class, args);
        } catch (Throwable t) {
            System.err.println("ERROR: Failed to launch JavaFX application.");
            t.printStackTrace();

            // Try to show a dialog so users see the error even if the IDE
            // console is hidden. Use Swing to avoid relying on JavaFX.
            try {
                final String msg = "Failed to start JavaFX application:\n" + t.toString();
                javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(null, msg,
                        "Startup Error", javax.swing.JOptionPane.ERROR_MESSAGE));
            } catch (Throwable ignored) {
                // If Swing isn't available, nothing else we can do here.
            }

            // Non-zero exit to indicate failure.
            System.exit(1);
        }
    }
}



