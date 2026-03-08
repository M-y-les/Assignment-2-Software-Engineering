package com.example.csc325_firebase_webview_auth.view;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SignInController {

    private static final String WEB_API_KEY = "AIzaSyDshc6MDnPNo1yyWHkd3J8k6luCo3Zaa2o";

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;
    @FXML private Button signInButton;

    @FXML
    private void handleSignIn() {
        statusLabel.setText("");

        String email    = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isBlank() || password.isBlank()) {
            showError("Please enter your email and password.");
            return;
        }

        signInButton.setDisable(true);
        statusLabel.setText("Signing in...");

        new Thread(() -> {
            try {
                String uid = signInWithFirebase(email, password);
                System.out.println("Signed in. User ID: " + uid);

                javafx.application.Platform.runLater(() -> {
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");
                    statusLabel.setText("Welcome!");
                    signInButton.setDisable(false);

                    javafx.animation.PauseTransition pause =
                            new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
                    pause.setOnFinished(e -> {
                        try {
                            App.setRoot("/files/AccessFBView.fxml");
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                    pause.play();
                });

            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    showError("Sign-in failed: " + ex.getMessage());
                    signInButton.setDisable(false);
                });
            }
        }).start();
    }

    private String signInWithFirebase(String email, String password) throws Exception {
        String urlStr = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + WEB_API_KEY;

        String requestBody = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\",\"returnSecureToken\":true}";

        HttpURLConnection connection = (HttpURLConnection) new URL(urlStr).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);

        try (OutputStream os = connection.getOutputStream()) {
            os.write(requestBody.getBytes(StandardCharsets.UTF_8));
        }

        int statusCode = connection.getResponseCode();
        java.io.InputStream responseStream = (statusCode == 200)
                ? connection.getInputStream()
                : connection.getErrorStream();
        String responseText = new String(responseStream.readAllBytes(), StandardCharsets.UTF_8);
        connection.disconnect();

        if (statusCode == 200) {
            String key   = "\"localId\":\"";
            int start    = responseText.indexOf(key) + key.length();
            int end      = responseText.indexOf("\"", start);
            return responseText.substring(start, end);
        } else {
            String key   = "\"message\":\"";
            int start    = responseText.indexOf(key) + key.length();
            int end      = responseText.indexOf("\"", start);
            throw new Exception(responseText.substring(start, end));
        }
    }

    @FXML
    private void goToRegister() {
        try {
            App.setRoot("/files/Registration.fxml");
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
}
