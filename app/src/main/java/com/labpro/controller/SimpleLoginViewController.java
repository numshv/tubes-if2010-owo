package com.labpro.controller;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class SimpleLoginViewController {

    @FXML
    private Button loginCourierBtn;

    @FXML
    private Button loginAdminBtn;

    @FXML
    void handleCourierLogin(ActionEvent event) {
        System.out.println("Navigasi ke Courier Dashboard...");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/CourierDashboardView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("OWO - Courier Dashboard");
            // stage.setMaximized(true);
            stage.setFullScreen(true);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat CourierDashboardView.fxml");
        }
    }

    @FXML
    void handleAdminLogin(ActionEvent event) {
        System.out.println("Tombol Login Admin diklik. ");
    }
}