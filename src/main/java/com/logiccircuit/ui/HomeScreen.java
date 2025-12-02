package com.logiccircuit.ui;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/**
 * Home screen UI component displayed when the application starts or user
 * returns from a project. Presents the application title with animations
 * and buttons to create a new project or open an existing one.
 */
public class HomeScreen {
    private BorderPane root;
    private Runnable onNewProject;
    private Runnable onOpenProject;

    /**
     * Constructs the home screen with callbacks for button actions.
     *
     * @param onNewProject callback invoked when "New Project" button is clicked
     * @param onOpenProject callback invoked when "Open Project" button is clicked
     */
    public HomeScreen(Runnable onNewProject, Runnable onOpenProject) {
        this.onNewProject = onNewProject;
        this.onOpenProject = onOpenProject;
        initializeUI();
    }

    private void initializeUI() {
        root = new BorderPane();
        root.getStyleClass().add("home-screen");
        root.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #0f172a 0%, #111827 100%);");

        // Center content
        VBox centerBox = new VBox();
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setSpacing(50);
        centerBox.setPadding(new javafx.geometry.Insets(60));

        // Title with animation
        Text title = new Text("LOGIC CIRCUIT DESIGNER");
        title.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 64));
        title.setFill(javafx.scene.paint.Color.web("#38bdf8"));
        title.setTextAlignment(TextAlignment.CENTER);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(56,189,248,0.3), 20, 0, 0, 5);");

        // Scale animation for title
        ScaleTransition scaleTitle = new ScaleTransition(Duration.millis(900), title);
        scaleTitle.setFromX(0.3);
        scaleTitle.setFromY(0.3);
        scaleTitle.setToX(1.0);
        scaleTitle.setToY(1.0);
        scaleTitle.setDelay(Duration.millis(100));

        // Fade animation for title
        FadeTransition fadeTitle = new FadeTransition(Duration.millis(1200), title);
        fadeTitle.setFromValue(0.0);
        fadeTitle.setToValue(1.0);

        RotateTransition rotateTitle = new RotateTransition(Duration.millis(1500), title);
        rotateTitle.setFromAngle(-5);
        rotateTitle.setToAngle(0);
        rotateTitle.setDelay(Duration.millis(100));

        ParallelTransition titleAnimation = new ParallelTransition(scaleTitle, fadeTitle, rotateTitle);
        titleAnimation.play();

        // Subtitle
        Text subtitle = new Text("Design & Simulate Complex Logic Circuits");
        subtitle.setFont(Font.font("Arial", 20));
        subtitle.setFill(javafx.scene.paint.Color.web("#e0e7ff"));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        FadeTransition fadeSubtitle = new FadeTransition(Duration.millis(1200), subtitle);
        fadeSubtitle.setFromValue(0.0);
        fadeSubtitle.setToValue(1.0);
        fadeSubtitle.setDelay(Duration.millis(400));
        fadeSubtitle.play();

        // Quote
        Text quote = new Text("\"Build, simulate, and understand digital logic\"");
        quote.setFont(Font.font("Arial", javafx.scene.text.FontPosture.ITALIC, 16));
        quote.setFill(javafx.scene.paint.Color.web("#a0aec0"));
        quote.setTextAlignment(TextAlignment.CENTER);

        FadeTransition fadeQuote = new FadeTransition(Duration.millis(1200), quote);
        fadeQuote.setFromValue(0.0);
        fadeQuote.setToValue(1.0);
        fadeQuote.setDelay(Duration.millis(700));
        fadeQuote.play();

        // Buttons container
        HBox buttonBox = new HBox();
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setSpacing(40);

        // New Project Button
        Button newProjectBtn = new Button("✦ NEW PROJECT");
        newProjectBtn.getStyleClass().add("home-button");
        newProjectBtn.setPrefWidth(220);
        newProjectBtn.setPrefHeight(55);
        newProjectBtn.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));
        newProjectBtn.setOnAction(e -> {
            if (onNewProject != null) onNewProject.run();
        });

        addScaleHoverEffect(newProjectBtn);

        // Open Project Button
        Button openProjectBtn = new Button("⚡ OPEN PROJECT");
        openProjectBtn.getStyleClass().add("home-button");
        openProjectBtn.setPrefWidth(220);
        openProjectBtn.setPrefHeight(55);
        openProjectBtn.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));
        openProjectBtn.setOnAction(e -> {
            if (onOpenProject != null) onOpenProject.run();
        });

        addScaleHoverEffect(openProjectBtn);

        buttonBox.getChildren().addAll(newProjectBtn, openProjectBtn);

        // Fade animation for buttons
        FadeTransition fadeButtons = new FadeTransition(Duration.millis(1200), buttonBox);
        fadeButtons.setFromValue(0.0);
        fadeButtons.setToValue(1.0);
        fadeButtons.setDelay(Duration.millis(1000));
        fadeButtons.play();

        // Add all to center
        centerBox.getChildren().addAll(title, subtitle, quote, buttonBox);
        root.setCenter(centerBox);

        // Bottom footer with animation
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new javafx.geometry.Insets(20));
        footer.setStyle("-fx-text-fill: #a0aec0;");
        Text footerText = new Text("Logic Circuit Designer v2.0 • Powered by JavaFX");
        footerText.setFill(javafx.scene.paint.Color.web("#a0aec0"));
        footerText.setFont(Font.font("Arial", 11));
        footer.getChildren().add(footerText);

        FadeTransition fadeFooter = new FadeTransition(Duration.millis(1200), footer);
        fadeFooter.setFromValue(0.0);
        fadeFooter.setToValue(0.7);
        fadeFooter.setDelay(Duration.millis(1500));
        fadeFooter.play();

        root.setBottom(footer);
    }

    private void addScaleHoverEffect(Button btn) {
        btn.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), btn);
            scale.setToX(1.08);
            scale.setToY(1.08);
            scale.play();
        });

        btn.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(200), btn);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    public BorderPane getRoot() {
        return root;
    }
}



