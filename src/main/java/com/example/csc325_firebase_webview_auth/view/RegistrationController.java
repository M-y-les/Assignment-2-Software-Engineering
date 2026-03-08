package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegistrationController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label statusLabel;
    @FXML private Button registerButton;

    @FXML
    private void handleRegister() {
        statusLabel.setText("");

        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField.getText();

        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            showError("All fields are required.");
            return;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        registerButton.setDisable(true);
        statusLabel.setText("Creating account...");

        new Thread(() -> {
            try {
                UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                        .setEmail(email)
                        .setPassword(password)
                        .setDisplayName(name)
                        .setEmailVerified(false)
                        .setDisabled(false);

                UserRecord userRecord = App.fauth.createUser(request);
                System.out.println("Registered new user: " + userRecord.getUid());

                javafx.application.Platform.runLater(() -> {
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");
                    statusLabel.setText("Account created! You can now sign in.");
                    registerButton.setDisable(false);
                    clearFields();
                });

            } catch (FirebaseAuthException ex) {
                javafx.application.Platform.runLater(() -> {
                    showError("Error: " + ex.getMessage());
                    registerButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void goToSignIn() {
        try {
            App.setRoot("/files/SignIn.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goToMain() {
        try {
            App.setRoot("/files/AccessFBView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showError(String msg) {
        statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        statusLabel.setText(msg);
    }

    private void clearFields() {
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }
}
