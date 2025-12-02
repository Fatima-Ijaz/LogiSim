package com.logiccircuit.ui.dialogs;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

/**
 * Dialog for exporting circuits to image formats (PNG or JPEG)
 */
public class ExportDialog extends Dialog<File> {
    private ComboBox<String> formatCombo;
    private TextField filenameField;
    private File selectedFile;

    public ExportDialog(Stage owner) {
        setTitle("Export Circuit");
        setHeaderText("Export your circuit diagram as an image");

        // Create content pane
        VBox content = new VBox(15);
        content.setPadding(new Insets(15));

        // Format selection
        HBox formatBox = new HBox(10);
        Label formatLabel = new Label("Format:");
        formatLabel.setPrefWidth(80);
        formatCombo = new ComboBox<>();
        formatCombo.getItems().addAll("PNG", "JPEG");
        formatCombo.setValue("PNG");
        formatCombo.setPrefWidth(150);
        formatBox.getChildren().addAll(formatLabel, formatCombo);

        // Filename input
        HBox filenameBox = new HBox(10);
        Label filenameLabel = new Label("Filename:");
        filenameLabel.setPrefWidth(80);
        filenameField = new TextField();
        filenameField.setText("circuit_diagram");
        filenameField.setPrefWidth(150);
        filenameBox.getChildren().addAll(filenameLabel, filenameField);

        content.getChildren().addAll(
            new Label("Configure export settings:"),
            formatBox,
            filenameBox
        );

        getDialogPane().setContent(content);

        // Add buttons
        ButtonType exportButton = new ButtonType("Export", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(exportButton, cancelButton);

        // Handle export action
        setResultConverter(dialogButton -> {
            if (dialogButton == exportButton) {
                String format = formatCombo.getValue().toLowerCase();
                String filename = filenameField.getText().trim();
                
                if (filename.isEmpty()) {
                    showAlert("Invalid Input", "Please enter a filename");
                    return null;
                }

                // Add extension if not already present
                if (!filename.toLowerCase().endsWith("." + format)) {
                    filename += "." + format;
                }

                // Open file chooser with pre-filled filename
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Save Export As");
                chooser.setInitialFileName(filename);
                
                if (format.equals("jpeg")) {
                    chooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("JPEG Image", "*.jpg", "*.jpeg"));
                } else {
                    chooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("PNG Image", "*.png"));
                }

                selectedFile = chooser.showSaveDialog(owner);
                return selectedFile;
            }
            return null;
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public File getSelectedFile() {
        return selectedFile;
    }

    public String getFormat() {
        return formatCombo.getValue().toLowerCase();
    }
}



