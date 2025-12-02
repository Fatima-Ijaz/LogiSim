package com.logiccircuit.ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

/**
 * Side panel UI component containing buttons for adding logic gates, switches,
 * and LEDs to the workspace. Organized into sections for easy access and
 * includes hover animations.
 */
public class ToolboxPanel extends VBox {
    private WorkspaceCanvas workspace;

    /**
     * Constructs the toolbox panel.
     *
     * @param workspace the canvas to which components will be added
     */
    public ToolboxPanel(WorkspaceCanvas workspace) {
        this.workspace = workspace;
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(10);
        setPadding(new Insets(15));
        setPrefWidth(200);
        getStyleClass().add("toolbox-panel");

        // Logic Gates Section
        Label gatesLabel = createSectionLabel("Logic Gates");

        VBox gatesBox = new VBox(8);
        gatesBox.getStyleClass().add("toolbox-section");

        String[] gates = { "AND", "OR", "NOT", "NAND", "NOR", "XOR", "XNOR" };
        for (String gate : gates) {
            Button gateBtn = createToolboxButton(gate);
            // attach action to add corresponding gate to workspace
            gateBtn.setOnAction(e -> handleGateAction(gate));
            gatesBox.getChildren().add(gateBtn);
        }

        // Input/Output Section
        Label ioLabel = createSectionLabel("Input / Output");

        VBox ioBox = new VBox(8);
        ioBox.getStyleClass().add("toolbox-section");

        Button switchBtn = createToolboxButton("Switch");
        Button ledBtn = createToolboxButton("LED");
        switchBtn.setOnAction(e -> {
            if (workspace != null)
                workspace.addSwitch();
        });
        ledBtn.setOnAction(e -> {
            if (workspace != null)
                workspace.addLED();
        });

        ioBox.getChildren().addAll(switchBtn, ledBtn);

        // Wiring
        Label wireLabel = createSectionLabel("Wiring");
        javafx.scene.control.ToggleButton wireBtn = new javafx.scene.control.ToggleButton("Add Wire");
        wireBtn.setMaxWidth(Double.MAX_VALUE);
        wireBtn.setPrefHeight(35);
        wireBtn.getStyleClass().add("toolbox-button");
        wireBtn.setOnAction(e -> {
            if (workspace != null) {
                workspace.enterWireMode(wireBtn.isSelected());
            }
        });

        // Delete mode button
        ToggleButton selectDeleteBtn = new ToggleButton("Select Area To Delete");
        selectDeleteBtn.setMaxWidth(Double.MAX_VALUE);
        selectDeleteBtn.setPrefHeight(35);
        selectDeleteBtn.getStyleClass().add("toolbox-button");

        // Delete button (enabled only in delete mode and when selection exists)
        Button deleteBtn = createToolboxButton("Delete");
        deleteBtn.setDisable(true);
        deleteBtn.setOnAction(e -> {
            if (workspace == null)
                return;
            if (!workspace.hasSelectionProperty().get())
                return;
            // Build a centered confirmation message with the exact requested text
            javafx.scene.control.Alert confirm = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.CONFIRMATION,
                    "",
                    javafx.scene.control.ButtonType.YES, javafx.scene.control.ButtonType.NO);
            confirm.setTitle("Are You Sure?");
            confirm.setHeaderText(null);
            javafx.scene.control.Label msg = new javafx.scene.control.Label("Are you Sure You Want To Delete?");
            msg.setWrapText(true);
            msg.setAlignment(Pos.CENTER);
            msg.setStyle("-fx-font-weight: bold; -fx-padding: 8px;");
            confirm.getDialogPane().setContent(msg);
            java.util.Optional<javafx.scene.control.ButtonType> res = confirm.showAndWait();
            if (res.isPresent() && res.get() == javafx.scene.control.ButtonType.YES) {
                workspace.deleteSelected();
                selectDeleteBtn.setSelected(false);
                workspace.setDeleteMode(false);
                deleteBtn.setDisable(true);
            } else {
                // user cancelled - clear selection
                workspace.clearSelection();
            }
        });

        selectDeleteBtn.setOnAction(e -> {
            boolean enabled = selectDeleteBtn.isSelected();
            if (workspace != null)
                workspace.setDeleteMode(enabled);
            deleteBtn.setDisable(!enabled || !workspace.hasSelectionProperty().get());
        });

        // Listen for selection changes to enable/disable delete button
        if (workspace != null) {
            workspace.hasSelectionProperty().addListener((obs, oldVal, newVal) -> {
                deleteBtn.setDisable(!selectDeleteBtn.isSelected() || !newVal);
            });
        }

        // Add all sections to toolbox
        getChildren().addAll(
                gatesLabel, gatesBox,
                ioLabel, ioBox,
                wireLabel, wireBtn,
                selectDeleteBtn);

        // Put delete button at the bottom of the toolbox
        HBox bottom = new HBox(8);
        bottom.setFillHeight(false);
        deleteBtn.setPrefWidth(150);
        bottom.getChildren().add(deleteBtn);
        getChildren().add(bottom);
    }

    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 14));
        label.setPadding(new Insets(5, 0, 5, 0));
        label.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 13px;");
        return label;
    }

    private Button createToolboxButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(35);
        button.getStyleClass().add("toolbox-button");
        
        // Add hover animations
        button.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });
        
        button.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
        
        return button;
    }

    private void handleGateAction(String gate) {
        if (workspace == null)
            return;
        switch (gate.toUpperCase()) {
            case "AND":
                workspace.addAndGate();
                break;
            case "OR":
                workspace.addOrGate();
                break;
            case "NOT":
                workspace.addNotGate();
                break;
            case "NAND":
                workspace.addNandGate();
                break;
            case "NOR":
                workspace.addNorGate();
                break;
            case "XOR":
                workspace.addXorGate();
                break;
            case "XNOR":
                workspace.addXnorGate();
                break;
            default:
                break;
        }
    }
}



