package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class SettingsViewController implements Initializable {

    @FXML
    private Button userProfileBtn;

    @FXML
    private Button pluginsBtn;

    @FXML
    private Button backBtn;

    @FXML
    private StackPane contentArea;

    private Node userProfileView;
    private Node pluginsView;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            // Muat FXML untuk setiap sub-halaman
            userProfileView = FXMLLoader.load(getClass().getResource("/fxml/settings/UserProfileView.fxml"));
            pluginsView = FXMLLoader.load(getClass().getResource("/fxml/settings/PluginsView.fxml"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Tampilkan User Profile secara default saat halaman pertama kali dibuka
        contentArea.getChildren().setAll(userProfileView);
        setActiveButton(userProfileBtn);
    }

    @FXML
    void handleUserProfileClick(ActionEvent event) {
        contentArea.getChildren().setAll(userProfileView);
        setActiveButton(userProfileBtn);
    }

    @FXML
    void handlePluginsClick(ActionEvent event) {
        contentArea.getChildren().setAll(pluginsView);
        setActiveButton(pluginsBtn);
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        // Logika untuk kembali ke halaman sebelumnya (misal, dashboard)
        // Akan kita implementasikan saat menggabungkan halaman ini
        System.out.println("Tombol Back diklik!");
    }

    private void setActiveButton(Button activeButton) {
        // Reset style semua tombol
        userProfileBtn.getStyleClass().remove("active");
        pluginsBtn.getStyleClass().remove("active");

        // Set style untuk tombol yang aktif
        activeButton.getStyleClass().add("active");
    }
}