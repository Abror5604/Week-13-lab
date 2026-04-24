package com.week.week13;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.List;
import java.util.stream.Collectors;

public class ContactBook extends Application {
    private Stage stage;
    private Scene listScene, addScene;
    private ListView<String> contactListView = new ListView<>();
    private Label errorLabel = new Label();
    private final String contacts = "contacts.txt";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        errorLabel.setStyle("-fx-text-fill: #ff0000;");

        createListScene();
        createAddScene();

        primaryStage.setTitle("Mini Contact Book");
        primaryStage.setScene(listScene);
        loadContacts(); // Initial load
        primaryStage.show();
    }
    private void createListScene() {
        Button btnAdd = new Button("Add New");
        Button btnDelete = new Button("Delete Selected");
        Button btnRefresh = new Button("Refresh");

        btnAdd.setOnAction(e -> stage.setScene(addScene));
        btnRefresh.setOnAction(e -> loadContacts());

        btnDelete.setOnAction(e -> {
            String selected = contactListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteContact(selected);
            }
        });

        VBox layout = new VBox(10, new Label("My Contacts"), contactListView, btnAdd, btnDelete, btnRefresh, errorLabel);
        layout.setPadding(new Insets(15));
        layout.setAlignment(Pos.CENTER);
        listScene = new Scene(layout, 480, 380);
    }

    private void createAddScene() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setAlignment(Pos.CENTER);

        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        Button btnSave = new Button("Save");
        Button btnCancel = new Button("Cancel");
        Label addError = new Label();
        addError.setStyle("-fx-text-fill: red;");

        btnSave.setOnAction(e -> {
            if (nameField.getText().isEmpty() || phoneField.getText().isEmpty() || emailField.getText().isEmpty()) {
                addError.setText("All fields are required!");
            } else {
                saveContact(nameField.getText(), phoneField.getText(), emailField.getText());
                nameField.clear(); phoneField.clear(); emailField.clear();
                addError.setText("");
                loadContacts(); // Refresh before switching
                stage.setScene(listScene);
            }
        });

        btnCancel.setOnAction(e -> stage.setScene(listScene));

        VBox layout = new VBox(10, grid, btnSave, btnCancel, addError);
        layout.setAlignment(Pos.CENTER);
        addScene = new Scene(layout, 480, 380);
    }
    private void loadContacts() {
        ObservableList<String> items = FXCollections.observableArrayList();
        try {
            File file = new File(contacts);
            if (!file.exists()) file.createNewFile();

            List<String> lines = Files.readAllLines(Paths.get(contacts));
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    items.add(parts[0] + " --- " + parts[1] + "@" + parts[2]);
                }
            }
            contactListView.setItems(items);
            errorLabel.setText("");
        } catch (IOException e) {
            errorLabel.setText("Error loading contacts: " + e.getMessage());
        }
    }
    private void saveContact(String name, String phone, String email) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(contacts, true))) {
            writer.write(name + "|" + phone + "|" + email);
            writer.newLine();
        } catch (IOException e) {
            errorLabel.setText("Error saving contact.");
        }
    }
    private void deleteContact(String displayString) {
        try {
            String targetLine = displayString.replace(" --- ", "|").replace("@", "|");

            List<String> lines = Files.readAllLines(Paths.get(contacts));
            List<String> filteredLines = lines.stream()
                    .filter(line -> !line.equals(targetLine))
                    .collect(Collectors.toList());

            Files.write(Paths.get(contacts), filteredLines);
            loadContacts();
        } catch (IOException e) {
            errorLabel.setText("Error deleting contact.");
        }
    }
    public static void main(String[] args) {
        launch(args);
    }
}