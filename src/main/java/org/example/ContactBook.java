package org.example;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;

public class ContactBook extends Application {

    private Stage stage;

    private Scene listScene, addScene;

    private ListView<String> listView;
    private ObservableList<String> contacts;

    private File file = new File("contacts.txt");

    private Label errorLabel = new Label();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        createListScene();
        createAddScene();

        stage.setScene(listScene);
        stage.setTitle("Contact Book");
        stage.show();

        loadContacts();
    }

    private void createListScene() {

        listView = new ListView<>();
        contacts = FXCollections.observableArrayList();
        listView.setItems(contacts);

        Button addBtn = new Button("Add New");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setOnAction(e -> {
            errorLabel.setText("");
            stage.setScene(addScene);
        });

        deleteBtn.setOnAction(e -> deleteContact());
        refreshBtn.setOnAction(e -> loadContacts());
        VBox root = new VBox(10, listView, addBtn, deleteBtn, refreshBtn);
        root.setStyle("-fx-padding: 20;");

        listScene = new Scene(root, 480, 380);
    }

    private void createAddScene() {

        TextField name = new TextField();
        TextField phone = new TextField();
        TextField email = new TextField();
        Label err = new Label();
        err.setStyle("-fx-text-fill: red;");
        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);
        grid.add(new Label("Name:"), 0, 0);
        grid.add(name, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phone, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(email, 1, 2);
        Button save = new Button("Save");
        Button cancel = new Button("Cancel");

        save.setOnAction(e -> {

            String n = name.getText().trim();
            String p = phone.getText().trim();
            String em = email.getText().trim();

            if (n.isEmpty() || p.isEmpty() || em.isEmpty()) {
                err.setText("All fields are required");
                return;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(n + "|" + p + "|" + em);
                bw.newLine();
            } catch (IOException ex) {
                err.setText("Error saving contact");
                return;
            }

            name.clear();
            phone.clear();
            email.clear();

            loadContacts();
            stage.setScene(listScene);
        });

        cancel.setOnAction(e -> stage.setScene(listScene));

        HBox buttons = new HBox(10, save, cancel);

        VBox root = new VBox(10, grid, buttons, err);
        root.setStyle("-fx-padding: 20;");

        addScene = new Scene(root, 480, 380);
    }
    private void loadContacts() {

        contacts.clear();

        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {

                String[] parts = line.split("\\|");

                if (parts.length == 3) {
                    contacts.add(parts[0] + " --- " + parts[1] + " " + parts[2]);
                }
            }

        } catch (IOException e) {
            errorLabel.setText("Error reading file");
        }
    }
    private void deleteContact() {

        int index = listView.getSelectionModel().getSelectedIndex();

        if (index < 0) return;

        contacts.remove(index);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            for (String c : contacts) {

                String[] parts = c.split(" --- ")[1].split(" ");

                String name = c.split(" --- ")[0];
                String phone = parts[0];
                String email = parts[1];

                bw.write(name + "|" + phone + "|" + email);
                bw.newLine();
            }

        } catch (IOException e) {
            errorLabel.setText("Error deleting contact");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}