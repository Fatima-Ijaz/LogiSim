package com.logiccircuit.ui.dialogs;

import com.logiccircuit.business.services.GateDetailResult;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;

public class GateDetailWindow {
    public static void show(Stage owner, GateDetailResult detail, String title) {
        if (detail == null)
            return;

        Stage stage = new Stage();
        if (owner != null)
            stage.initOwner(owner);
        stage.setTitle(title == null ? "Gate Details" : title);

        VBox root = new VBox(10);
        root.setPadding(new Insets(12));

        Label exprLabel = new Label("Boolean Expression:");
        TextArea exprArea = new TextArea(detail.getExpression());
        exprArea.setEditable(false);
        exprArea.setWrapText(true);
        exprArea.setPrefRowCount(3);

        Label tableLabel = new Label("Truth Table (inputs → output)");
        TableView<java.util.List<String>> table = new TableView<>();
        // create columns for inputs
        java.util.List<String> inputs = detail.getInputLabels();
        for (int i = 0; i < inputs.size(); i++) {
            final int idx = i;
            TableColumn<java.util.List<String>, String> col = new TableColumn<>(inputs.get(i));
            col.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().get(idx)));
            table.getColumns().add(col);
        }
        TableColumn<java.util.List<String>, String> outCol = new TableColumn<>("Out");
        outCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().get(cell.getValue().size() - 1)));
        table.getColumns().add(outCol);

        // populate rows
        for (boolean[] row : detail.getRows()) {
            java.util.List<String> r = new java.util.ArrayList<>();
            for (boolean b : row)
                r.add(b ? "1" : "0");
            table.getItems().add(r);
        }

        root.getChildren().addAll(exprLabel, exprArea, new Separator(), tableLabel, table);

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.show();
    }
}



