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
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class SettingsViewController implements Initializable {

    @FXML private Button userProfileBtn;
    @FXML private Button pluginsBtn;
    @FXML private Button backBtn;
    @FXML private StackPane contentArea;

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
            // Handle error loading FXML, mungkin tampilkan pesan ke pengguna
            System.err.println("Gagal memuat sub-halaman settings: " + e.getMessage());
            Label errorLabel = new Label("Gagal memuat konten. " + e.getMessage());
            contentArea.getChildren().setAll(errorLabel);
            return;
        }

        // Tampilkan User Profile secara default saat halaman pertama kali dibuka
        if (userProfileView != null) {
            contentArea.getChildren().setAll(userProfileView);
            setActiveButton(userProfileBtn);
        } else {
             setActiveButton(pluginsBtn); // Fallback jika userProfileView gagal dimuat
             if(pluginsView != null) contentArea.getChildren().setAll(pluginsView);
        }
    }

    @FXML
    void handleUserProfileClick(ActionEvent event) {
        if (userProfileView != null) {
            contentArea.getChildren().setAll(userProfileView);
            setActiveButton(userProfileBtn);
        }
    }

    @FXML
    void handlePluginsClick(ActionEvent event) {
        if (pluginsView != null) {
            contentArea.getChildren().setAll(pluginsView);
            setActiveButton(pluginsBtn);
        }
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        System.out.println("Tombol Back diklik!");
    }

    private void setActiveButton(Button activeButton) {
        userProfileBtn.getStyleClass().remove("active");
        pluginsBtn.getStyleClass().remove("active");
        activeButton.getStyleClass().add("active");
    }
}