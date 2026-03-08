package com.example.csc325_firebase_webview_auth.view;

import com.example.csc325_firebase_webview_auth.model.Person;
import com.example.csc325_firebase_webview_auth.viewmodel.AccessDataViewModel;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

public class AccessFBView {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField departmentField;
    @FXML private TextField majorField;
    @FXML private TextField emailField;
    @FXML private TextField imageURLField;
    @FXML private Button writeButton;
    @FXML private Button readButton;

    @FXML private TableView<Person> personTable;
    @FXML private TableColumn<Person, String> idColumn;
    @FXML private TableColumn<Person, String> firstNameColumn;
    @FXML private TableColumn<Person, String> lastNameColumn;
    @FXML private TableColumn<Person, String> departmentColumn;
    @FXML private TableColumn<Person, String> majorColumn;
    @FXML private TableColumn<Person, String> emailColumn;

    @FXML private ImageView profileImageView;

    private final ObservableList<Person> listOfUsers = FXCollections.observableArrayList();

    @FXML
    void initialize() {
        AccessDataViewModel vm = new AccessDataViewModel();
        firstNameField.textProperty().bindBidirectional(vm.userFirstNameProperty());
        lastNameField.textProperty().bindBidirectional(vm.userLastNameProperty());
        writeButton.disableProperty().bind(vm.isWritePossibleProperty().not());

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        majorColumn.setCellValueFactory(new PropertyValueFactory<>("major"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        personTable.setItems(listOfUsers);
    }

    @FXML
    private void addRecord(ActionEvent event) {
        addData();
    }

    public void addData() {
        String id = UUID.randomUUID().toString();
        DocumentReference docRef = App.fstore.collection("Users").document(id);

        Map<String, Object> data = new HashMap<>();
        data.put("id",         id);
        data.put("firstName",  firstNameField.getText());
        data.put("lastName",   lastNameField.getText());
        data.put("department", departmentField.getText());
        data.put("major",      majorField.getText());
        data.put("email",      emailField.getText());
        data.put("imageURL",   imageURLField.getText());

        ApiFuture<WriteResult> result = docRef.set(data);
        listOfUsers.add(new Person(id,
                firstNameField.getText(), lastNameField.getText(),
                departmentField.getText(), majorField.getText(),
                emailField.getText(), imageURLField.getText()));
    }

    @FXML
    private void readRecord(ActionEvent event) {
        readFirebase();
    }

    public boolean readFirebase() {
        listOfUsers.clear();
        ApiFuture<QuerySnapshot> future = App.fstore.collection("Users").get();
        try {
            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
            if (!documents.isEmpty()) {
                for (QueryDocumentSnapshot doc : documents) {
                    Person p = new Person(
                            String.valueOf(doc.getData().getOrDefault("id", "")),
                            String.valueOf(doc.getData().getOrDefault("firstName", "")),
                            String.valueOf(doc.getData().getOrDefault("lastName", "")),
                            String.valueOf(doc.getData().getOrDefault("department", "")),
                            String.valueOf(doc.getData().getOrDefault("major", "")),
                            String.valueOf(doc.getData().getOrDefault("email", "")),
                            String.valueOf(doc.getData().getOrDefault("imageURL", ""))
                    );
                    listOfUsers.add(p);
                }
            }
            return true;
        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    @FXML
    private void clearRecord(ActionEvent event) {
        firstNameField.clear();
        lastNameField.clear();
        departmentField.clear();
        majorField.clear();
        emailField.clear();
        imageURLField.clear();
    }

    @FXML
    private void deleteRecord(ActionEvent event) {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            App.fstore.collection("Users").document(selected.getId()).delete();
            listOfUsers.remove(selected);
        }
    }

    @FXML
    private void editRecord(ActionEvent event) {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            firstNameField.setText(selected.getFirstName());
            lastNameField.setText(selected.getLastName());
            departmentField.setText(selected.getDepartment());
            majorField.setText(selected.getMajor());
            emailField.setText(selected.getEmail());
            imageURLField.setText(selected.getImageURL());
            listOfUsers.remove(selected);
            App.fstore.collection("Users").document(selected.getId()).delete();
        }
    }

    @FXML
    private void uploadProfilePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Photo");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());
        if (file == null) return;
        profileImageView.setImage(new Image(file.toURI().toString()));
        imageURLField.setText(file.getAbsolutePath());
        System.out.println("Photo selected: " + file.getAbsolutePath());
    }

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("/files/WebContainer.fxml");
    }

    @FXML
    private void menuRegister() {
        try { App.setRoot("/files/Registration.fxml"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void menuSignIn() {
        try { App.setRoot("/files/SignIn.fxml"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    @FXML
    private void menuClose() {
        javafx.application.Platform.exit();
    }

    @FXML
    private void menuClearFields() {
        firstNameField.clear();
        lastNameField.clear();
        departmentField.clear();
        majorField.clear();
        emailField.clear();
        imageURLField.clear();
    }

    @FXML
    private void menuDelete() {
        Person selected = personTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            listOfUsers.remove(selected);
            App.fstore.collection("Users").document(selected.getId()).delete();
        }
    }

    @FXML
    private void menuAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("CSC325 Firebase App");
        alert.setContentText("JavaFX + Firebase project.\nBuilt with Firebase Admin SDK & Firestore.");
        alert.showAndWait();
    }

    public ObservableList<Person> getListOfUsers() { return listOfUsers; }
}