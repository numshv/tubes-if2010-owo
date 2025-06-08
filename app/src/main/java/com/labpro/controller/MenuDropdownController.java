package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.animation.FadeTransition; // Import Node
import javafx.animation.ParallelTransition; // Import Parent
import javafx.animation.ScaleTransition; // Import Scene
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MenuDropdownController implements Initializable {

    @FXML
    private Button menuButton;

    @FXML
    private VBox dropdownMenu;

    @FXML
    private HBox settingsButton;

    @FXML
    private HBox switchAccountButton;

    @FXML
    private ImageView menuIcon; // Pastikan path gambar FXML untuk ini benar

    @FXML
    private ImageView settingsIcon; // Pastikan path gambar FXML untuk ini benar

    @FXML
    private ImageView switchAccountIcon; // Pastikan path gambar FXML untuk ini benar

    private boolean isDropdownOpen = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize dropdown as hidden
        dropdownMenu.setVisible(false);
        dropdownMenu.setManaged(false);

        // Add click-away listener to close dropdown when clicking outside
        // Defer this until the scene is available
        menuButton.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(MouseEvent.MOUSE_CLICKED, this::handleOutsideClick);
            }
            if (newScene != null) {
                newScene.addEventFilter(MouseEvent.MOUSE_CLICKED, this::handleOutsideClick);
            }
        });
    }

    private void handleOutsideClick(MouseEvent event) {
        if (isDropdownOpen) {
            Node target = (Node) event.getTarget();
            // Check if the click was outside the menuButton and outside the dropdownMenu
            if (!isNodeOrChildOf(menuButton, target) && !isNodeOrChildOf(dropdownMenu, target)) {
                hideDropdown();
            }
        }
    }

    // Helper method to check if 'node' is 'parent' or a child of 'parent'
    private boolean isNodeOrChildOf(Node parent, Node node) {
        if (node == null) {
            return false;
        }
        if (node.equals(parent)) {
            return true;
        }
        Parent p = node.getParent();
        while (p != null) {
            if (p.equals(parent)) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    @FXML
    private void toggleDropdown() {
        if (isDropdownOpen) {
            hideDropdown();
        } else {
            showDropdown();
        }
    }

    private void showDropdown() {
        dropdownMenu.setVisible(true);
        dropdownMenu.setManaged(true);

        // Animation for smooth dropdown appearance
        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), dropdownMenu);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), dropdownMenu);
        scaleIn.setFromX(0.95);
        scaleIn.setFromY(0.95);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        // Opsional: Mengatur pivot point untuk animasi scale jika diperlukan,
        // namun ini bisa dianggap mengubah "styling" jika tidak hati-hati.
        // Untuk sekarang, biarkan default.

        ParallelTransition showTransition = new ParallelTransition(fadeIn, scaleIn);
        showTransition.play();

        isDropdownOpen = true;
    }

    private void hideDropdown() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), dropdownMenu);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), dropdownMenu);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.95);
        scaleOut.setToY(0.95);
        // Opsional: Mengatur pivot point untuk animasi scale

        ParallelTransition hideTransition = new ParallelTransition(fadeOut, scaleOut);
        hideTransition.setOnFinished(e -> {
            dropdownMenu.setVisible(false);
            dropdownMenu.setManaged(false);
        });
        hideTransition.play();

        isDropdownOpen = false;
    }

    @FXML
    private void onSettingsClicked(MouseEvent event) {
        // Handle settings click
        System.out.println("Settings clicked");
//        hideDropdown();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/settings/SettingsView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) settingsButton.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            // stage.setMaximized(true);
            stage.setFullScreen(true);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @FXML
    private void onSwitchAccountClicked(MouseEvent event) {
        // Handle switch account click
        System.out.println("Switch Account clicked");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/auth/LoginView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) settingsButton.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            // stage.setMaximized(true);
            stage.setFullScreen(true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Metode setupClickAwayHandler() dan isClickInsideDropdown() yang lama sudah tidak diperlukan
    // karena logikanya telah digantikan oleh sceneProperty listener dan handleOutsideClick.
}