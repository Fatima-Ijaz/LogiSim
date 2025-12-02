// ui/MainWindow.java
package com.logiccircuit.ui;

import com.logiccircuit.business.services.CircuitService;
import com.logiccircuit.business.services.ProjectService;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.animation.ScaleTransition;
import javafx.util.Duration;

/**
 * Main application window for the Logic Circuit Designer. Integrates the home
 * screen, workspace canvas, toolbox, and simulation controls into a cohesive
 * UI. Manages transitions between project/circuit selection and design modes.
 */
public class MainWindow {
    private StackPane root;
    private BorderPane editorPane;
    private HomeScreen homeScreen;
    private WorkspaceCanvas workspace;
    private ToolboxPanel toolbox;
    private SimulationPanel simulationPanel;
    private MenuBar menuBar;
    private com.logiccircuit.business.entities.Circuit currentCircuit;
    private com.logiccircuit.business.services.SimulationService simulationService;
    private Button homeButton;
    private ToolBar toolbar;
    private BorderPane rootLayout;
    private com.logiccircuit.business.entities.Project currentProject;

    /**
     * Constructs the main window and initializes the UI.
     */
    public MainWindow() {
        root = new StackPane(); // Initialize root before calling initializeUI
        initializeUI();
    }

    /**
     * Initializes the user interface by constructing the home screen,
     * editor pane, toolbox, workspace, and simulation panels.
     */
    private void initializeUI() {
        rootLayout = new BorderPane();

        // Create home screen with callbacks
        homeScreen = new HomeScreen(
            this::handleNewProject,
            this::handleOpenProject
        );
        
        // Create editor pane (initially hidden)
        editorPane = new BorderPane();
        editorPane.getStyleClass().add("main-root");
        editorPane.setVisible(false);

        // Create main circuit and simulation service
        currentCircuit = new com.logiccircuit.business.entities.Circuit("Untitled");
        simulationService = new com.logiccircuit.business.services.SimulationService();
        // ensure simulation state is reset for the starting circuit
        simulationService.resetCircuit(currentCircuit);

        // Create components (workspace must be created before toolbox so toolbox
        // receives a valid workspace reference)
        createMenuBar();
        createWorkspace();
        // pass circuit to workspace so new nodes register themselves
        workspace.setCircuit(currentCircuit);
        createToolbox();
        createSimulationPanel();
        // pass circuit and simulation service to simulation panel
        simulationPanel.setCircuitAndService(currentCircuit, simulationService);
        // allow simulation panel to refresh workspace visuals after simulation
        simulationPanel.setWorkspace(workspace);
        // when simulation mode starts/stops, disable/enable the toolbox palette
        simulationPanel.setSimulationModeChangeCallback(running -> {
            if (toolbox != null)
                toolbox.setDisable(running);
        });
        // allow undo to clear any selection (area or components)
        simulationPanel.setClearSelectionCallback(() -> {
            if (workspace != null)
                workspace.clearSelection();
        });
        // register deletion callback so truth table is cleared after deletions
        workspace.setOnDelete(() -> {
            if (simulationPanel != null)
                simulationPanel.clearTruthTable();
            if (simulationService != null) {
                // reset simulation state for current workspace circuit
                simulationService.resetCircuit(workspace.getCircuit());
            }
        });

        // Layout for editor pane
        createTopBar();
        editorPane.setTop(createTopBar());
        editorPane.setLeft(toolbox);
        editorPane.setCenter(workspace.getRoot());
        editorPane.setRight(simulationPanel);
        
        // Add both screens to root stack pane
        root.getChildren().addAll(homeScreen.getRoot(), editorPane);
    }

    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #111827, #1e293b); -fx-padding: 10; -fx-border-color: #1f2937; -fx-border-width: 0 0 2 0;");
        topBar.setSpacing(10);
        topBar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        // Home button
        homeButton = new Button("← HOME");
        homeButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #ef4444, #dc2626); " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 16; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(239,68,68,0.3), 8, 0, 0, 2);");
        homeButton.setOnAction(e -> goHome());
        addButtonAnimation(homeButton);

        // Save button
        Button saveButton = new Button("💾 SAVE");
        saveButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #10b981, #059669); " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 16; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(16,185,129,0.3), 8, 0, 0, 2);");
        saveButton.setOnAction(event -> {
            try {
                com.logiccircuit.business.entities.Circuit toSave = workspace.getCircuit();
                if (toSave == null) {
                    showAlert("Warning", "No circuit to save");
                    return;
                }

                // Ask for circuit name
                javafx.scene.control.TextInputDialog circuitNameDialog = new javafx.scene.control.TextInputDialog("Circuit");
                circuitNameDialog.setTitle("Save Circuit");
                circuitNameDialog.setHeaderText("Enter circuit name:");
                java.util.Optional<String> circuitNameOpt = circuitNameDialog.showAndWait();
                if (!circuitNameOpt.isPresent())
                    return;
                String circuitName = circuitNameOpt.get().trim();
                if (circuitName.isEmpty())
                    return;
                
                toSave.setName(circuitName);

                // Ask for project name
                javafx.scene.control.TextInputDialog projectNameDialog = new javafx.scene.control.TextInputDialog("My Project");
                projectNameDialog.setTitle("Save to Project");
                projectNameDialog.setHeaderText("Enter project name to save this circuit:");
                java.util.Optional<String> projectNameOpt = projectNameDialog.showAndWait();
                if (!projectNameOpt.isPresent())
                    return;
                String projectName = projectNameOpt.get().trim();
                if (projectName.isEmpty())
                    return;

                // Create or find project
                com.logiccircuit.data.impl.ProjectDAO pdao = new com.logiccircuit.data.impl.ProjectDAO();
                com.logiccircuit.business.services.ProjectService psvc = new com.logiccircuit.business.services.ProjectService(pdao);
                com.logiccircuit.business.entities.Project project = null;
                for (com.logiccircuit.business.entities.Project p : psvc.getAllProjects()) {
                    if (p.getName().equalsIgnoreCase(projectName)) {
                        project = p;
                        break;
                    }
                }
                if (project == null)
                    project = psvc.createProject(projectName);

                // Save circuit to database
                com.logiccircuit.data.impl.CircuitDAO cdao = new com.logiccircuit.data.impl.CircuitDAO();
                cdao.saveCircuit(toSave);
                
                // Associate circuit with project
                try (java.sql.Connection conn = com.logiccircuit.data.database.DatabaseConnection.getConnection();
                        java.sql.PreparedStatement stmt = conn
                                .prepareStatement("UPDATE circuits SET project_id = ? WHERE id = ?")) {
                    stmt.setString(1, project.getId());
                    stmt.setString(2, toSave.getId());
                    stmt.executeUpdate();
                }
                psvc.addCircuitToProject(project, toSave);
                showAlert("Success", "Circuit '" + circuitName + "' saved successfully to project '" + projectName + "'!");
            } catch (Exception e) {
                showAlert("Error", "Failed to save circuit: " + e.getMessage());
                e.printStackTrace();
            }
        });

        // Export button
        Button exportButton = new Button("📤 EXPORT");
        exportButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #38bdf8, #0ea5e9); " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 16; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(56,189,248,0.3), 8, 0, 0, 2);");
        exportButton.setOnAction(event -> {
            javafx.stage.Window owner = null;
            if (editorPane.getScene() != null)
                owner = editorPane.getScene().getWindow();
            if (workspace != null)
                workspace.exportToFile(owner);
        });

        // Load Circuit button
        Button loadCircuitButton = new Button("📂 LOAD CIRCUIT");
        loadCircuitButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #6366f1, #4f46e5); " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 16; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(99,102,241,0.3), 8, 0, 0, 2);");
        loadCircuitButton.setOnAction(event -> {
            if (workspace != null)
                workspace.loadCircuitIntoWorkspaceDialog();
        });

        addButtonAnimation(saveButton);
        addButtonAnimation(exportButton);
        addButtonAnimation(loadCircuitButton);

        // Menu bar
        menuBar = new MenuBar();

        topBar.getChildren().addAll(
            homeButton,
            new Separator(javafx.geometry.Orientation.VERTICAL),
            saveButton,
            exportButton,
            loadCircuitButton,
            new Separator(javafx.geometry.Orientation.VERTICAL),
            menuBar);
        HBox.setHgrow(menuBar, Priority.ALWAYS);

        return topBar;
    }

    private void createMenuBar() {
        menuBar = new MenuBar();

        // File Menu - reorganized with dropdown
        Menu fileMenu = new Menu("File");
        
        // Project operations submenu
        Menu projectMenu = new Menu("Project");
        MenuItem newProject = new MenuItem("New Project");
        MenuItem openProject = new MenuItem("Open Project");
        MenuItem saveProject = new MenuItem("Save Project");
        
        projectMenu.getItems().addAll(newProject, openProject, saveProject);
        fileMenu.getItems().add(projectMenu);
        
        // Export option
        MenuItem exportDiagram = new MenuItem("Export Diagram");
        exportDiagram.setOnAction(e -> {
            javafx.stage.Window owner = null;
            if (editorPane.getScene() != null)
                owner = editorPane.getScene().getWindow();
            if (workspace != null)
                workspace.exportToFile(owner);
        });
        fileMenu.getItems().addAll(new SeparatorMenuItem(), exportDiagram);

        // New project action: ask project name, create project and reset workspace
        newProject.setOnAction(ev -> handleNewProject());

        // Open project -> choose project, then choose circuit inside it to load
        openProject.setOnAction(ev -> handleOpenProject());

        // Save project: ask project name, create/find project and save current circuit
        // into DB
        saveProject.setOnAction(ev -> {
            try {
                javafx.scene.control.TextInputDialog tid = new javafx.scene.control.TextInputDialog("My Project");
                tid.setTitle("Save Project");
                tid.setHeaderText("Enter project name to save current circuit");
                java.util.Optional<String> nameOpt = tid.showAndWait();
                if (!nameOpt.isPresent())
                    return;
                String projName = nameOpt.get().trim();
                if (projName.isEmpty())
                    return;

                com.logiccircuit.data.impl.ProjectDAO pdao = new com.logiccircuit.data.impl.ProjectDAO();
                com.logiccircuit.business.services.ProjectService psvc = new com.logiccircuit.business.services.ProjectService(pdao);
                com.logiccircuit.business.entities.Project project = null;
                for (com.logiccircuit.business.entities.Project p : psvc.getAllProjects()) {
                    if (p.getName().equalsIgnoreCase(projName)) {
                        project = p;
                        break;
                    }
                }
                if (project == null)
                    project = psvc.createProject(projName);

                com.logiccircuit.business.entities.Circuit toSave = workspace.getCircuit();
                if (toSave == null) {
                    javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.WARNING, "No circuit to save");
                    a.showAndWait();
                    return;
                }
                if (toSave.getName() == null || toSave.getName().isEmpty())
                    toSave.setName("Circuit - " + System.currentTimeMillis());

                com.logiccircuit.data.impl.CircuitDAO cdao = new com.logiccircuit.data.impl.CircuitDAO();
                cdao.saveCircuit(toSave);
                // associate circuit with project
                try (java.sql.Connection conn = com.logiccircuit.data.database.DatabaseConnection.getConnection();
                        java.sql.PreparedStatement stmt = conn
                                .prepareStatement("UPDATE circuits SET project_id = ? WHERE id = ?")) {
                    stmt.setString(1, project.getId());
                    stmt.setString(2, toSave.getId());
                    stmt.executeUpdate();
                }
                psvc.addCircuitToProject(project, toSave);
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION,
                        "Saved circuit to project: " + project.getName());
                a.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Simulation Menu
        Menu simulationMenu = new Menu("Simulation");
        MenuItem runSimulation = new MenuItem("Run Simulation");
        MenuItem stopSimulation = new MenuItem("Stop Simulation");
        MenuItem generateTruthTable = new MenuItem("Generate Truth Table");

        simulationMenu.getItems().addAll(runSimulation, stopSimulation,
                new SeparatorMenuItem(), generateTruthTable);

        menuBar.getMenus().addAll(fileMenu, simulationMenu);
    }

    private void handleNewProject() {
        javafx.scene.control.TextInputDialog tid = new javafx.scene.control.TextInputDialog("My Project");
        tid.setTitle("New Project");
        tid.setHeaderText("Enter name for the new project:");
        java.util.Optional<String> nameOpt = tid.showAndWait();
        if (!nameOpt.isPresent())
            return;
        String projName = nameOpt.get().trim();
        if (projName.isEmpty())
            return;

        com.logiccircuit.data.impl.ProjectDAO pdao = new com.logiccircuit.data.impl.ProjectDAO();
        com.logiccircuit.business.services.ProjectService psvc = new com.logiccircuit.business.services.ProjectService(pdao);
        com.logiccircuit.business.entities.Project proj = psvc.createProject(projName);

        // Set current project
        this.currentProject = proj;

        // Create a fresh circuit and clear UI
        com.logiccircuit.business.entities.Circuit newCircuit = new com.logiccircuit.business.entities.Circuit("Untitled");
        this.currentCircuit = newCircuit;
        if (workspace != null) {
            workspace.setCircuit(newCircuit);
            workspace.clear();
        }

        // Update simulation panel bindings so it uses the new circuit
        if (simulationPanel != null) {
            simulationPanel.setCircuitAndService(currentCircuit, simulationService);
            simulationPanel.setWorkspace(workspace);
            // clear any previous truth table when creating a fresh circuit
            simulationPanel.clearTruthTable();
            if (simulationService != null)
                simulationService.resetCircuit(newCircuit);
        }

        // Switch to editor
        showEditor();

        javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION,
                "Created project: " + proj.getName());
        a.showAndWait();
    }

    private void handleOpenProject() {
        try {
            com.logiccircuit.data.impl.ProjectDAO pdao = new com.logiccircuit.data.impl.ProjectDAO();
            com.logiccircuit.business.services.ProjectService psvc = new com.logiccircuit.business.services.ProjectService(pdao);
            java.util.List<com.logiccircuit.business.entities.Project> projects = psvc.getAllProjects();
            if (projects.isEmpty()) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION, "No projects available");
                a.showAndWait();
                return;
            }
            java.util.List<String> names = new java.util.ArrayList<>();
            for (com.logiccircuit.business.entities.Project p : projects)
                names.add(p.getName() + " (" + p.getId() + ")");
            javafx.scene.control.ChoiceDialog<String> dlg = new javafx.scene.control.ChoiceDialog<>(names.get(0),
                    names);
            dlg.setTitle("Open Project");
            dlg.setHeaderText("Select a project to open");
            java.util.Optional<String> res = dlg.showAndWait();
            if (!res.isPresent())
                return;
            String sel = res.get();
            String id = sel.substring(sel.lastIndexOf('(') + 1, sel.lastIndexOf(')'));
            com.logiccircuit.business.entities.Project project = psvc.loadProject(id);
            if (project == null)
                return;

            // Set current project
            this.currentProject = project;

            com.logiccircuit.data.impl.CircuitDAO cdao = new com.logiccircuit.data.impl.CircuitDAO();
            java.util.List<com.logiccircuit.business.entities.Circuit> circuits = cdao.getCircuitsByProject(project.getId());
            if (circuits.isEmpty()) {
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION, "Project has no circuits");
                a.showAndWait();
                return;
            }
            java.util.List<String> cnames = new java.util.ArrayList<>();
            for (com.logiccircuit.business.entities.Circuit c : circuits)
                cnames.add(c.getName() + " (" + c.getId() + ")");
            javafx.scene.control.ChoiceDialog<String> cd2 = new javafx.scene.control.ChoiceDialog<>(cnames.get(0),
                    cnames);
            cd2.setTitle("Open Circuit");
            cd2.setHeaderText("Select a circuit to open");
            java.util.Optional<String> cres = cd2.showAndWait();
            if (!cres.isPresent())
                return;
            String csel = cres.get();
            String cid = csel.substring(csel.lastIndexOf('(') + 1, csel.lastIndexOf(')'));
            com.logiccircuit.business.entities.Circuit loaded = cdao.loadCircuit(cid);
            if (loaded != null) {
                // Update current circuit reference
                this.currentCircuit = loaded;
                workspace.loadCircuitToUI(loaded);
                if (simulationPanel != null) {
                    simulationPanel.clearTruthTable();
                    simulationPanel.setCircuitAndService(loaded, simulationService);
                    simulationPanel.setWorkspace(workspace);
                }
                if (simulationService != null)
                    simulationService.resetCircuit(loaded);
            }
            
            // Switch to editor
            showEditor();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void goHome() {
        homeScreen.getRoot().toFront();
        homeScreen.getRoot().setVisible(true);
        editorPane.setVisible(false);
    }

    private void showEditor() {
        editorPane.toFront();
        editorPane.setVisible(true);
        homeScreen.getRoot().setVisible(false);
    }

    private void createToolbox() {
        // Pass workspace reference so toolbox buttons can add components
        toolbox = new ToolboxPanel(workspace);
    }

    private void createWorkspace() {
        workspace = new WorkspaceCanvas();
    }

    private void createSimulationPanel() {
        simulationPanel = new SimulationPanel();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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

    public StackPane getRoot() {
        return root;
    }
}



