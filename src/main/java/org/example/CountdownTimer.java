package org.example;
import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;
    private Label timerLabel;
    private boolean isRunning = false;

    @Override
    public void start(Stage stage) {
        TextField input = new TextField();
        input.setPromptText("Enter minutes");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        timerLabel = new Label("00:00");
        timerLabel.setFont(Font.font("Monospaced", 52));
        Button startBtn = new Button("Start");
        Button pauseBtn = new Button("Pause/Resume");
        Button resetBtn = new Button("Reset");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                updateDisplay();
            } else {
                timeline.stop();
                isRunning = false;
                timerFinished();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        startBtn.setOnAction(e -> {
            String text = input.getText().trim();

            try {
                int minutes = Integer.parseInt(text);

                if (minutes <= 0) {
                    errorLabel.setText("Enter a number greater than 0");
                    return;
                }

                errorLabel.setText("");
                remainingSeconds = minutes * 60;
                updateDisplay();

                timeline.play();
                isRunning = true;

            } catch (Exception ex) {
                errorLabel.setText("Invalid number");
            }
        });
        pauseBtn.setOnAction(e -> {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                isRunning = false;
            } else {
                if (remainingSeconds > 0) {
                    timeline.play();
                    isRunning = true;
                }
            }
        });

        resetBtn.setOnAction(e -> {
            timeline.stop();
            remainingSeconds = 0;
            isRunning = false;

            timerLabel.setText("00:00");
            timerLabel.setStyle("-fx-text-fill: black;");
            timerLabel.setOpacity(1.0);
        });

        VBox root = new VBox(16, input, startBtn, pauseBtn, resetBtn, timerLabel, errorLabel);
        root.setStyle("-fx-padding: 30; -fx-alignment: center;");

        Scene scene = new Scene(root, 340, 260);

        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void updateDisplay() {
        int min = remainingSeconds / 60;
        int sec = remainingSeconds % 60;

        timerLabel.setText(String.format("%02d:%02d", min, sec));
    }

    private void timerFinished() {
        timerLabel.setText("00:00");
        timerLabel.setStyle("-fx-text-fill: red;");

        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), timerLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setAutoReverse(true);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}