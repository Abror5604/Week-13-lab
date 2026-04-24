package com.week.week13;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.net.URL;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;
    private FadeTransition fadeTransition;
    private MediaPlayer mediaPlayer;

    private Label timerLabel;
    private Label errorLabel;
    private TextField inputField;
    private Button pauseResumeBtn;

    @Override
    public void start(Stage primaryStage) {
        timerLabel = new Label("00:00");
        timerLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        inputField = new TextField();
        inputField.setPromptText("MM:SS or Minutes");
        inputField.setMaxWidth(150);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        Button startBtn = new Button("Start");
        pauseResumeBtn = new Button("Pause");
        Button resetBtn = new Button("Reset");

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timeline.setCycleCount(Animation.INDEFINITE);

        fadeTransition = new FadeTransition(Duration.seconds(0.5), timerLabel);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(Animation.INDEFINITE);
        startBtn.setOnAction(e -> startTimer());
        pauseResumeBtn.setOnAction(e -> togglePause());
        resetBtn.setOnAction(e -> resetTimer());
        HBox controls = new HBox(10, startBtn, pauseResumeBtn, resetBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(new Label("Set Timer:"), inputField, errorLabel, timerLabel, controls);

        Scene scene = new Scene(root, 340, 300);
        primaryStage.setTitle("Meme Timer 9000");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startTimer() {
        String input = inputField.getText().trim();
        try {
            if (input.contains(":")) {
                String[] parts = input.split(":");
                int mins = Integer.parseInt(parts[0]);
                int secs = Integer.parseInt(parts[1]);
                if (mins < 0 || secs < 0 || secs >= 60) throw new Exception();
                remainingSeconds = (mins * 60) + secs;
            } else {
                int minutes = Integer.parseInt(input);
                if (minutes <= 0) throw new Exception();
                remainingSeconds = minutes * 60;
            }

            stopEverything();
            updateDisplay();
            errorLabel.setText("");
            timerLabel.setTextFill(Color.BLACK);
            timeline.playFromStart();
            pauseResumeBtn.setText("Pause");

        } catch (Exception e) {
            errorLabel.setText("Invalid format! Use 5 or 5:30");
        }
    }
    private void tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            updateDisplay();

            // Meme Effect: Panic shake in last 5 seconds
            if (remainingSeconds < 5) {
                timerLabel.setTextFill(Color.ORANGERED);
                applyShake();
            }
        } else {
            timeline.stop();
            timerLabel.setText("TIME'S UP!");
            timerLabel.setTextFill(Color.RED);
            fadeTransition.play();
            playAlarm();
        }
    }

    private void playAlarm() {
        try {
            URL resource = getClass().getResource("alarm.mp3");
            if (resource != null) {
                Media hit = new Media(resource.toExternalForm());
                mediaPlayer = new MediaPlayer(hit);
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                mediaPlayer.play();
            } else {
                errorLabel.setText("alarm.mp3 not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applyShake() {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), timerLabel);
        tt.setFromX(-5);
        tt.setToX(5);
        tt.setCycleCount(4);
        tt.setAutoReverse(true);
        tt.play();
    }

    private void togglePause() {
        if (timeline.getStatus() == Animation.Status.RUNNING) {
            timeline.pause();
            pauseResumeBtn.setText("Resume");
        } else if (remainingSeconds > 0) {
            timeline.play();
            pauseResumeBtn.setText("Pause");
        }
    }

    private void resetTimer() {
        stopEverything();
        remainingSeconds = 0;
        updateDisplay();
        timerLabel.setTextFill(Color.BLACK);
        errorLabel.setText("");
    }

    private void stopEverything() {
        timeline.stop();
        fadeTransition.stop();
        if (mediaPlayer != null) mediaPlayer.stop();
        timerLabel.setOpacity(1.0);
        timerLabel.setTranslateX(0);
    }

    private void updateDisplay() {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", mins, secs));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
