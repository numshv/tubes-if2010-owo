package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginViewController implements Initializable {

    @FXML
    private Button loginBtn;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Add hover effect to login button
        loginBtn.setOnMouseEntered(e -> {
            loginBtn.setStyle("-fx-background-color: #555555; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        });

        loginBtn.setOnMouseExited(e -> {
            loginBtn.setStyle("-fx-background-color: #333333; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        });
    }

    @FXML
    private void handleLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/shipment/ShipmentManagementView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}