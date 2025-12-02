
package com.logiccircuit.ui;

import com.logiccircuit.business.entities.Circuit;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;

import com.logiccircuit.business.services.TruthTableResult;

/**
 * Control panel for circuit simulation. Provides buttons to run simulations,
 * generate truth tables, display circuit properties, and manage simulation modes.
 * Displays truth table results and gate analysis in expandable views.
 */
public class SimulationPanel extends VBox {
    private com.logiccircuit.business.services.SimulationService simulationService;
    private com.logiccircuit.business.entities.Circuit circuit;
    private Button runBtn;
    private Button stopBtn;
    private Button truthTableBtn;
    private TextArea propertiesArea;
    private Button expandBtn;
    private com.logiccircuit.business.services.TruthTableResult lastTruthResult;
    private Consumer<Boolean> simulationModeCallback;
    private Runnable clearSelectionCallback;
    private WorkspaceCanvas workspaceRef;
    private ComboBox<String> gateCombo;
    private Button gateDetailBtn;

    /**
     * Constructs the simulation panel with default initialization.
     */
    public SimulationPanel() {
        initializeUI();
    }

    private void initializeUI() {
        setSpacing(15);
        setPadding(new Insets(15));
        setPrefWidth(250);
        getStyleClass().add("simulation-panel");

        // Simulation Controls
        Label simLabel = new Label("Simulation Controls");
        simLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        simLabel.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 14px;");

        runBtn = new Button("Run Simulation");
        runBtn.setMaxWidth(Double.MAX_VALUE);
        runBtn.getStyleClass().add("simulation-button");
        addButtonAnimation(runBtn);

        stopBtn = new Button("Stop Simulation");
        stopBtn.setMaxWidth(Double.MAX_VALUE);
        stopBtn.getStyleClass().add("simulation-button");
        addButtonAnimation(stopBtn);

        truthTableBtn = new Button("Generate Truth Table");
        truthTableBtn.setMaxWidth(Double.MAX_VALUE);
        truthTableBtn.getStyleClass().add("simulation-button");
        addButtonAnimation(truthTableBtn);

        Button undoBtn = new Button("Undo");
        undoBtn.setMaxWidth(Double.MAX_VALUE);
        undoBtn.getStyleClass().add("simulation-button");
        addButtonAnimation(undoBtn);

        Button redoBtn = new Button("Redo");
        redoBtn.setMaxWidth(Double.MAX_VALUE);
        redoBtn.getStyleClass().add("simulation-button");
        addButtonAnimation(redoBtn);

        // Properties Section
        Label propLabel = new Label("Properties");
        propLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        propLabel.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 13px;");

        VBox propertiesBox = new VBox(8);
        propertiesBox.getStyleClass().add("simulation-section");

        Label selectedComp = new Label("No component selected");
        selectedComp.setStyle("-fx-text-fill: #ffffff;");
        propertiesArea = new TextArea();
        propertiesArea.setPrefRowCount(8);
        propertiesArea.setEditable(false);

        propertiesBox.getChildren().addAll(selectedComp, propertiesArea);

        // Expand button to open a richer truth table view
        expandBtn = new Button("Expand to View");
        expandBtn.setMaxWidth(Double.MAX_VALUE);
        expandBtn.getStyleClass().add("simulation-button");
        expandBtn.setDisable(true);
        addButtonAnimation(expandBtn);
        propertiesBox.getChildren().add(expandBtn);

        // Gate detail selector
        Label gateLabel = new Label("Select Gate:");
        gateLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12px;");
        gateCombo = new ComboBox<>();
        // populate with standard gate types immediately
        gateCombo.getItems().addAll("AND", "OR", "NOT", "NAND", "NOR", "XOR", "XNOR");
        gateCombo.setMaxWidth(Double.MAX_VALUE);
        gateCombo.setStyle("-fx-control-inner-background: #1e293b; -fx-text-fill: #ffffff;");
        gateDetailBtn = new Button("Show Gate Details");
        gateDetailBtn.setMaxWidth(Double.MAX_VALUE);
        gateDetailBtn.setDisable(true);
        addButtonAnimation(gateDetailBtn);
        propertiesBox.getChildren().addAll(new Separator(), gateLabel, gateCombo, gateDetailBtn);

        getChildren().addAll(
                simLabel, runBtn, stopBtn, undoBtn, redoBtn, truthTableBtn,
                new Separator(),
                propLabel, propertiesBox);

        // Wire default no-op actions; real actions are set when circuit/service are
        // provided
        runBtn.setOnAction(e -> {
            if (simulationService != null && circuit != null) {
                // enter live simulation mode
                simulationService.startLiveSimulation(circuit);
                if (workspaceRef != null)
                    workspaceRef.enterSimulationMode(simulationService);
                runBtn.setDisable(true);
                stopBtn.setDisable(false);
                if (simulationModeCallback != null)
                    simulationModeCallback.accept(true);
            }
        });
        stopBtn.setOnAction(e -> {
            if (simulationService != null) {
                simulationService.stopLiveSimulation();
            }
            if (workspaceRef != null)
                workspaceRef.exitSimulationMode();
            runBtn.setDisable(false);
            stopBtn.setDisable(true);
            if (simulationModeCallback != null)
                simulationModeCallback.accept(false);
        });
        undoBtn.setOnAction(e -> {
            UndoManager.getInstance().undo();
            if (workspaceRef != null)
                workspaceRef.refreshFromModel();
            // Clear selection after undo
            if (clearSelectionCallback != null)
                clearSelectionCallback.run();
        });
        redoBtn.setOnAction(e -> {
            UndoManager.getInstance().redo();
            if (workspaceRef != null)
                workspaceRef.refreshFromModel();
        });
        truthTableBtn.setOnAction(e -> {
            if (simulationService != null && circuit != null) {
                // Only generate the truth table and show it — do not modify UI state
                com.logiccircuit.business.services.TruthTableResult result = simulationService.generateTruthTableDetailed(circuit);
                lastTruthResult = result;
                showTruthTable(result);
            }
        });

        expandBtn.setOnAction(e -> {
            if (lastTruthResult != null) {
                showExpandedTruthTable(lastTruthResult);
            }
        });

        gateCombo.setOnAction(e -> {
            gateDetailBtn.setDisable(gateCombo.getSelectionModel().isEmpty());
        });

        gateDetailBtn.setOnAction(e -> {
            String sel = gateCombo.getSelectionModel().getSelectedItem();
            if (sel == null || sel.isEmpty())
                return;
            try {
                // If selection is a standard gate type, build canonical truth table
                String type = sel.trim().toUpperCase();
                java.util.Set<String> known = new java.util.HashSet<>();
                known.add("AND");
                known.add("OR");
                known.add("NOT");
                known.add("NAND");
                known.add("NOR");
                known.add("XOR");
                known.add("XNOR");
                com.logiccircuit.business.services.GateDetailResult detail = null;
                if (known.contains(type)) {
                    detail = buildDetailForType(type);
                } else {
                    // fallback: try to treat selection as instance (Name (id))
                    int l = sel.lastIndexOf('(');
                    int r = sel.lastIndexOf(')');
                    if (l > 0 && r > l) {
                        String id = sel.substring(l + 1, r);
                        if (simulationService != null && circuit != null) {
                            detail = simulationService.generateGateDetail(circuit, id);
                        } else {
                            com.logiccircuit.business.services.SimulationService tmp = new com.logiccircuit.business.services.SimulationService();
                            detail = tmp.generateGateDetail(circuit, id);
                        }
                    }
                }

                if (detail != null) {
                    javafx.stage.Window owner = null;
                    if (getScene() != null)
                        owner = getScene().getWindow();
                    com.logiccircuit.ui.dialogs.GateDetailWindow.show((javafx.stage.Stage) owner, detail,
                            type + " Details");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // helper to construct canonical gate detail for a basic gate type
    }

    private com.logiccircuit.business.services.GateDetailResult buildDetailForType(String type) {
        if (type == null)
            return null;
        type = type.trim().toUpperCase();
        if (type.equals("NOT")) {
            java.util.List<String> inputs = java.util.Arrays.asList("A");
            java.util.List<boolean[]> rows = new java.util.ArrayList<>();
            rows.add(new boolean[] { false, true });
            rows.add(new boolean[] { true, false });
            String expr = "¬A";
            return new com.logiccircuit.business.services.GateDetailResult(inputs, rows, expr);
        }

        // Binary gates
        java.util.List<String> inputs = java.util.Arrays.asList("A", "B");
        java.util.List<boolean[]> rows = new java.util.ArrayList<>();
        // combinations: 00,01,10,11
        for (int i = 0; i < 4; i++) {
            boolean a = ((i >> 1) & 1) == 1;
            boolean b = (i & 1) == 1;
            boolean out = false;
            switch (type) {
                case "AND":
                    out = a && b;
                    break;
                case "OR":
                    out = a || b;
                    break;
                case "NAND":
                    out = !(a && b);
                    break;
                case "NOR":
                    out = !(a || b);
                    break;
                case "XOR":
                    out = a ^ b;
                    break;
                case "XNOR":
                    out = !(a ^ b);
                    break;
                default:
                    out = false;
            }
            rows.add(new boolean[] { a, b, out });
        }

        String expr;
        switch (type) {
            case "AND":
                expr = "A ∧ B";
                break;
            case "OR":
                expr = "A ∨ B";
                break;
            case "NAND":
                expr = "¬(A ∧ B)";
                break;
            case "NOR":
                expr = "¬(A ∨ B)";
                break;
            case "XOR":
                expr = "A ⊕ B";
                break;
            case "XNOR":
                expr = "A ⊙ B";
                break;
            default:
                expr = "";
        }
        return new com.logiccircuit.business.services.GateDetailResult(inputs, rows, expr);
    }

    public void setCircuitAndService(com.logiccircuit.business.entities.Circuit circuit, com.logiccircuit.business.services.SimulationService service) {
        this.circuit = circuit;
        this.simulationService = service;
        // Populate gate selector with standard gate types (always available)
        if (gateCombo != null) {
            gateCombo.getItems().clear();
            String[] types = { "AND", "OR", "NOT", "NAND", "NOR", "XOR", "XNOR" };
            for (String t : types)
                gateCombo.getItems().add(t);
            gateCombo.getSelectionModel().clearSelection();
            gateDetailBtn.setDisable(true);
        }
    }

    public void setWorkspace(com.logiccircuit.ui.WorkspaceCanvas workspace) {
        this.workspaceRef = workspace;
    }

    public void setSimulationModeChangeCallback(Consumer<Boolean> cb) {
        this.simulationModeCallback = cb;
    }

    public void clearTruthTable() {
        propertiesArea.clear();
        lastTruthResult = null;
        expandBtn.setDisable(true);
    }

    public void setClearSelectionCallback(Runnable cb) {
        this.clearSelectionCallback = cb;
    }

    public void showTruthTable(com.logiccircuit.business.services.TruthTableResult result) {
        if (result == null) {
            propertiesArea.setText("No truth table available.");
            expandBtn.setDisable(true);
            return;
        }
        StringBuilder sb = new StringBuilder();
        // Title
        sb.append("Truth Table (");
        sb.append(String.join(", ", result.getInputLabels()));
        if (!result.getIntermediateLabels().isEmpty()) {
            sb.append(" → ");
            sb.append(String.join(", ", result.getIntermediateLabels()));
        }
        sb.append(" → ");
        sb.append(String.join(", ", result.getOutputLabels()));
        sb.append(")\n\n");

        // Header
        List<String> headers = new ArrayList<>();
        headers.addAll(result.getInputLabels());
        headers.addAll(result.getIntermediateLabels());
        headers.addAll(result.getOutputLabels());

        // compute column widths
        int cols = headers.size();
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++)
            widths[i] = Math.max(1, headers.get(i).length());
        for (boolean[] row : result.getRows()) {
            for (int i = 0; i < row.length; i++)
                widths[i] = Math.max(widths[i], 1);
        }

        // header line
        for (int i = 0; i < headers.size(); i++) {
            sb.append(String.format("%" + widths[i] + "s", headers.get(i)));
            if (i < headers.size() - 1)
                sb.append("   ");
        }
        sb.append('\n');

        // rows
        for (boolean[] row : result.getRows()) {
            for (int i = 0; i < row.length; i++) {
                String bit = row[i] ? "1" : "0";
                sb.append(String.format("%" + widths[i] + "s", bit));
                if (i < row.length - 1)
                    sb.append("   ");
            }
            sb.append('\n');
        }

        // expressions
        sb.append('\n');
        java.util.Map<String, String> exprs = result.getExpressions();
        if (exprs != null && !exprs.isEmpty()) {
            for (String lab : result.getIntermediateLabels()) {
                String ex = exprs.get(lab);
                if (ex != null)
                    sb.append(lab).append(" = ").append(ex).append('\n');
            }
            for (String lab : result.getOutputLabels()) {
                String ex = exprs.get(lab);
                if (ex != null)
                    sb.append(lab).append(" = ").append(ex).append('\n');
            }
        }

        propertiesArea.setText(sb.toString());
        // enable expand button when a table exists
        expandBtn.setDisable(false);
    }

    /**
     * Open a new window showing a colorful, tabular truth table with
     * labeled columns, boolean expressions and a legend mapping letters
     * to components.
     */
    private void showExpandedTruthTable(com.logiccircuit.business.services.TruthTableResult result) {
        javafx.application.Platform.runLater(() -> {
            Stage stage = new Stage();
            stage.setTitle("Truth Table - Expanded View");

            VBox root = new VBox(10);
            root.setPadding(new Insets(12));

            // Legend: mapping letters to component names
            Label legendLabel = new Label("Legend: Letter → Component");
            legendLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            legendLabel.setStyle("-fx-text-fill: white;");
            VBox legendBox = new VBox(4);
            for (java.util.Map.Entry<String, String> e : result.getLabelMap().entrySet()) {
                Label l = new Label(e.getKey() + " : " + e.getValue());
                l.setStyle("-fx-text-fill: white;");
                legendBox.getChildren().add(l);
            }

            // TableView for boolean rows
            TableView<java.util.List<String>> table = new TableView<>();
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            java.util.List<String> headers = new java.util.ArrayList<>();
            headers.addAll(result.getInputLabels());
            headers.addAll(result.getIntermediateLabels());
            headers.addAll(result.getOutputLabels());

            // create columns
            for (int c = 0; c < headers.size(); c++) {
                final int colIndex = c;
                TableColumn<java.util.List<String>, String> col = new TableColumn<>(headers.get(c));
                col.setCellValueFactory(cell -> {
                    java.util.List<String> row = cell.getValue();
                    String v = (colIndex < row.size()) ? row.get(colIndex) : "";
                    return new javafx.beans.property.SimpleStringProperty(v);
                });
                // colorful header style
                col.getStyleClass().add("truth-col");
                table.getColumns().add(col);
            }

            // populate rows
            for (boolean[] row : result.getRows()) {
                java.util.List<String> r = new java.util.ArrayList<>();
                for (boolean b : row)
                    r.add(b ? "1" : "0");
                table.getItems().add(r);
            }

            // Expressions area
            Label exprLabel = new Label("Boolean Expressions");
            exprLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            exprLabel.setStyle("-fx-text-fill: white;");
            VBox exprBox = new VBox(4);
            java.util.Map<String, String> exprs = result.getExpressions();
            if (exprs != null) {
                for (String lab : result.getIntermediateLabels()) {
                    String ex = exprs.get(lab);
                    if (ex != null) {
                        Label exprLabel2 = new Label(lab + " = " + ex);
                        exprLabel2.setStyle("-fx-text-fill: white;");
                        exprBox.getChildren().add(exprLabel2);
                    }
                }
                for (String lab : result.getOutputLabels()) {
                    String ex = exprs.get(lab);
                    if (ex != null) {
                        Label exprLabel2 = new Label(lab + " = " + ex);
                        exprLabel2.setStyle("-fx-text-fill: white;");
                        exprBox.getChildren().add(exprLabel2);
                    }
                }
            }

            // Layout
            root.getChildren().addAll(legendLabel, legendBox, new Separator(), table, new Separator(), exprLabel,
                    exprBox);

            Scene scene = new Scene(root, 800, 600);
            // add a small stylesheet for colors if available
            try {
                scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
            } catch (Exception ignored) {
            }

            stage.setScene(scene);
            stage.show();
        });
    }
    
    private void addButtonAnimation(Button button) {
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
    }
}



