package com.example.csc325_firebase_webview_auth.view;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;

public class SplashScreenController {

    @FXML
    private ProgressBar progressBar;

    @FXML
    public void initialize() {

        Timeline progressAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,         new KeyValue(progressBar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(2.8), new KeyValue(progressBar.progressProperty(), 1))
        );
        progressAnimation.play();

        PauseTransition wait = new PauseTransition(Duration.seconds(3));
        wait.setOnFinished(event -> {
            try {
                App.setRoot("/files/AccessFBView.fxml");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        wait.play();
    }
}