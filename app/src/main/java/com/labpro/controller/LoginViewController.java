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
            // Load the ShipmentManagementView
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/fxml/shipment/ShipmentManagementView.fxml"));
            Parent root = loader.load();

            // Get current stage
            Stage stage = (Stage) loginBtn.getScene().getWindow();

            // Create new scene with the shipment management view
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("OWO - Shipment Management");

            // Optional: maximize the window for the main view
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading ShipmentManagementView.fxml");
        }
    }
}