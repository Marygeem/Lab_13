package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    TextField notefield = new TextField();
    TextField amountfield = new TextField();
    TextField categoryfield = new TextField();

    Label statusLabel = new Label("");
    TextArea textarea = new TextArea();

    @Override
    public void start(Stage primarystage) {
        Label title = new Label("Expense Tracker");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        textarea.setEditable(false);
        textarea.setPrefHeight(150);

        Label Category = new Label("Category:");
        Label Amount = new Label("Amount:");
        Label Note = new Label("Note:");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(Category, 0, 0);
        grid.add(Amount, 0, 1);
        grid.add(Note, 0, 2);

        grid.add(categoryfield, 1, 0);
        grid.add(amountfield, 1, 1);
        grid.add(notefield, 1, 2);
        Button add_expense = new Button("Add Expense");
        Button showsummary = new Button("Show Summary");
        Button clearfields = new Button("Clear Fields");

        HBox hbox = new HBox(10, clearfields, add_expense, showsummary);
        hbox.setAlignment(Pos.CENTER);

        add_expense.setOnAction(e -> {
            if (checking()) {
                statusLabel.setTextFill(Color.GREEN);
                statusLabel.setText("Saved!");
            } else {
                statusLabel.setTextFill(Color.RED);
                statusLabel.setText("Invalid input or file error");
            }
        });

        showsummary.setOnAction(e -> showexpense());

        clearfields.setOnAction(e -> clear());

        // Layout
        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(title, grid, hbox, statusLabel, textarea);
        vbox.setAlignment(Pos.TOP_CENTER);

        Scene scene = new Scene(vbox, 460, 420);
        primarystage.setTitle("ExpenseTracker");
        primarystage.setScene(scene);
        primarystage.show();
    }

    boolean checking() {
        String category = categoryfield.getText().trim();
        String amount = amountfield.getText().trim();
        String note = notefield.getText().trim();

        if (category.isEmpty() || amount.isEmpty()) {
            return false;
        }

        double amountvalue;
        try {
            amountvalue = Double.parseDouble(amount);
        } catch (NumberFormatException e) {
            return false;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter("expenses.txt", true))) {
            bw.write(category + "|" + amountvalue + "|" + note);
            bw.newLine();
        } catch (IOException e) {
            return false;
        }

        return true;
    }

    void showexpense() {
        StringBuilder sb = new StringBuilder();
        double total = 0.0;

        File file = new File("expenses.txt");
        if (!file.exists()) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("No expenses yet");
            return;
        }

        try (BufferedReader breader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = breader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length < 3) continue;

                String categoryvalue = parts[0];
                String notetext = parts[2];

                double amountvl;
                try {
                    amountvl = Double.parseDouble(parts[1]);
                } catch (NumberFormatException e) {
                    continue;
                }

                total += amountvl;

                sb.append(categoryvalue)
                        .append(" --- $")
                        .append(String.format("%.2f", amountvl))
                        .append(" (")
                        .append(notetext)
                        .append(")\n");
            }

            sb.append("Total: $").append(String.format("%.2f", total));
            textarea.setText(sb.toString());

        } catch (IOException e) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Error reading file");
        }
    }

    void clear() {
        notefield.clear();
        amountfield.clear();
        categoryfield.clear();
        statusLabel.setText("");
    }

    public static void main(String[] args) {
        launch(args);
    }
}