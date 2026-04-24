package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    ArrayList<String[]> cards = new ArrayList<>();
    int currentIndex = 0;
    boolean showingQuestion = true;
    Label cardLabel = new Label();
    Label indexLabel = new Label();

    @Override
    public void start(Stage stage) {

        loadCards();

        if (cards.isEmpty()) {
            Label error = new Label("No cards found. Add cards to cards.txt and restart.");
            VBox root = new VBox(error);
            root.setAlignment(Pos.CENTER);
            Scene scene = new Scene(root, 480, 300);
            stage.setScene(scene);
            stage.show();
            return;
        }


        indexLabel.setFont(Font.font(14));
        cardLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardLabel.setWrapText(true);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setMaxWidth(400);
        cardLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 20;");

        Button flipbutton = new Button("Flip");
        Button nextbutton = new Button("Next");
        Button prevbutton= new Button("Previous");
        flipbutton.setOnAction(e -> flip());
        nextbutton.setOnAction(e -> next());
        prevbutton.setOnAction(e -> previous());
        VBox root = new VBox(16, indexLabel, cardLabel, flipbutton, nextbutton, prevbutton);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        updateCard();

        Scene scene = new Scene(root, 480, 300);
        stage.setTitle("Flashcard App");
        stage.setScene(scene);
        stage.show();
    }

    void loadCards() {
        try (BufferedReader br = new BufferedReader(new FileReader("cards.txt"))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length < 2) continue;

                cards.add(parts);
            }

        } catch (IOException e) {

        }
    }

    void updateCard() {
        String[] card = cards.get(currentIndex);

        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if (showingQuestion) {
            cardLabel.setText(card[0]);
            cardLabel.setStyle("-fx-background-color: lightblue; -fx-padding: 20;");
        } else {
            cardLabel.setText(card[1]);
            cardLabel.setStyle("-fx-background-color: lightgreen; -fx-padding: 20;");
        }
    }

    void flip() {
        showingQuestion = !showingQuestion;
        updateCard();
    }

    void next() {
        currentIndex++;

        if (currentIndex >= cards.size()) {
            currentIndex = 0;
        }

        showingQuestion = true;
        updateCard();
    }

    void previous() {
        currentIndex--;

        if (currentIndex < 0) {
            currentIndex = cards.size() - 1;
        }

        showingQuestion = true;
        updateCard();
    }

    public static void main(String[] args) {
        launch(args);
    }
}