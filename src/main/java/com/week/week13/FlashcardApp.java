package com.week.week13;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FlashcardApp extends Application {

    private List<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private Label indexLabel, cardDisplay;
    private TextField wordInput, defInput;
    private final String FILE_NAME = "cards.txt";

    @Override
    public void start(Stage primaryStage) {
        loadCards();
        indexLabel = new Label("No cards loaded.");
        cardDisplay = new Label("Add a card below to start!");
        cardDisplay.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardDisplay.setWrapText(true);
        cardDisplay.setTextAlignment(TextAlignment.CENTER);
        cardDisplay.setAlignment(Pos.CENTER);
        cardDisplay.setPrefSize(400, 150);
        cardDisplay.setPadding(new Insets(10));
        cardDisplay.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: gray; -fx-background-radius: 10; -fx-border-radius: 10;");
        Button prevButton = new Button("Previous");
        Button flipButton = new Button("Flip");
        Button nextButton = new Button("Next");

        prevButton.setOnAction(e -> navigate(-1));
        nextButton.setOnAction(e -> navigate(1));
        flipButton.setOnAction(e -> toggleFlip());

        HBox navButtons = new HBox(15, prevButton, flipButton, nextButton);
        navButtons.setAlignment(Pos.CENTER);

        wordInput = new TextField();
        wordInput.setPromptText("English Word");
        defInput = new TextField();
        defInput.setPromptText("Definition/Translation");
        Button saveButton = new Button("Add Card");
        saveButton.setOnAction(e -> saveNewCard());
        HBox addBox = new HBox(10, wordInput, defInput, saveButton);
        addBox.setAlignment(Pos.CENTER);
        VBox root = new VBox(16);
        root.setPadding(new Insets(20, 30, 20, 30));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(indexLabel, cardDisplay, navButtons, new Separator(), new Label("Add New Card:"), addBox);

        if (!cards.isEmpty()) {
            updateView();
        }

        Scene scene = new Scene(root, 520, 450);
        primaryStage.setTitle("English Flashcard Builder");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadCards() {
        cards.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 2) cards.add(parts);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveNewCard() {
        String word = wordInput.getText().trim();
        String def = defInput.getText().trim();

        if (word.isEmpty() || def.isEmpty()) return;

        String line = word + "|" + def + "\n";
        try {
            Files.write(Paths.get(FILE_NAME), line.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            cards.add(new String[]{word, def});

            wordInput.clear();
            defInput.clear();

            currentIndex = cards.size() - 1;
            updateView();
        } catch (IOException e) {
            System.err.println("Could not save card.");
        }
    }

    private void navigate(int direction) {
        if (cards.isEmpty()) return;
        currentIndex = (currentIndex + direction + cards.size()) % cards.size();
        showingQuestion = true;
        updateView();
    }

    private void toggleFlip() {
        if (cards.isEmpty()) return;
        showingQuestion = !showingQuestion;
        updateView();
    }

    private void updateView() {
        if (cards.isEmpty()) return;

        String[] currentCard = cards.get(currentIndex);
        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if (showingQuestion) {
            cardDisplay.setText(currentCard[0]);
            cardDisplay.setStyle("-fx-background-color: lightblue; -fx-border-color: gray; -fx-background-radius: 10; -fx-border-radius: 10;");
        } else {
            cardDisplay.setText(currentCard[1]);
            cardDisplay.setStyle("-fx-background-color: lightgreen; -fx-border-color: gray; -fx-background-radius: 10; -fx-border-radius: 10;");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
