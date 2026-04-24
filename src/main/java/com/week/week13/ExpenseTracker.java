package com.week.week13;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class ExpenseTracker extends Application {

    private TextField categoryField, amountField, noteField;
    private Label statusLabel;
    private TextArea summaryArea;
    private final String FILE = "expenses.txt";

    @Override
    public void start(Stage primaryStage) {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));
        form.add(new Label("Category:"), 0, 0);
        categoryField = new TextField();
        form.add(categoryField, 1, 0);
        form.add(new Label("Amount:"), 0, 1);
        amountField = new TextField();
        form.add(amountField, 1, 1);
        form.add(new Label("Note:"), 0, 2);
        noteField = new TextField();
        form.add(noteField, 1, 2);
        Button addButton = new Button("Add Expense");
        Button showSummaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");
        statusLabel = new Label();
        addButton.setOnAction(e -> addExpense());
        showSummaryButton.setOnAction(e -> showSummary());
        clearButton.setOnAction(e -> clearFields());

        VBox buttonBox = new VBox(10, addButton, showSummaryButton, clearButton, statusLabel);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPromptText("Expense summary will appear here...");
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(form, buttonBox, summaryArea);

        Scene scene = new Scene(root, 460, 420);
        primaryStage.setTitle("Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        if (category.isEmpty() || amountStr.isEmpty()) {
            updateStatus("Error: Category and Amount are required!", "red");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            String entry = String.format("%s|%.2f|%s\n", category, amount, note.isEmpty() ? "No description" : note);

            Files.write(Paths.get(FILE), entry.getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            updateStatus("Saved!", "green");
            clearFields();
        } catch (NumberFormatException e) {
            updateStatus("Error: Invalid amount format!", "red");
        } catch (IOException e) {
            updateStatus("Error: Could not save to file.", "red");
        }
    }
    private void showSummary() {
        summaryArea.clear();
        double total = 0;
        File file = new File(FILE);

        if (!file.exists()) {
            summaryArea.setText("No expenses recorded yet.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    String category = parts[0];
                    double amount = Double.parseDouble(parts[1]);
                    String note = parts.length > 2 ? parts[2] : "";

                    sb.append(String.format("%s --- $%.2f (%s)\n", category, amount, note));
                    total += amount;
                }
            }
            sb.append("\nTotal: $").append(String.format("%.2f", total));
            summaryArea.setText(sb.toString());
        } catch (Exception e) {
            updateStatus("Error loading summary.", "red");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("");
    }

    private void updateStatus(String message, String color) {
        statusLabel.setText(message);
        statusLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    public static void main(String[] args) {
        launch(args);
    }
}

