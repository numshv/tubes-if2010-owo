package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class ShipmentAdminNavbarController implements Initializable {

    @FXML
    private Label logoLabel;

    @FXML
    private Button manajemenPengirimanBtn;

    @FXML
    private Button manajemenKurirBtn;

    @FXML
    private Button manajemenParselBtn;

    @FXML
    private Label userNameLabel;

    @FXML
    private Button userProfileBtn;

    @FXML
    private ImageView userProfileImage;

    @FXML
    private HBox navigationTabs;

    @FXML
    private Button hamburgerBtn;

    @FXML
    private HBox userSection;


    // Enum for navigation options
    public enum NavigationPage {
        MANAJEMEN_PENGIRIMAN,
        MANAJEMEN_KURIR,
        MANAJEMEN_PARSEL
    }

    // Interface for navigation callback
    public interface NavigationListener {
        void onNavigate(NavigationPage page);
    }

    private NavigationListener navigationListener;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set initial active tab
        userSection.setClip(null);
        setActiveTab(manajemenPengirimanBtn);

        // Set placeholder user data
        userNameLabel.setText("Admin");

        // Add hover effects for navigation buttons
        addHoverEffect(manajemenPengirimanBtn);
        addHoverEffect(manajemenKurirBtn);
        addHoverEffect(manajemenParselBtn);
    }

    /**
     * Set the navigation listener for handling page changes
     */
    public void setNavigationListener(NavigationListener listener) {
        this.navigationListener = listener;
    }

    /**
     * Handle Manajemen Pengiriman navigation
     */
    @FXML
    private void handleManajemenPengiriman(ActionEvent event) {
        setActiveTab(manajemenPengirimanBtn);
        if (navigationListener != null) {
            navigationListener.onNavigate(NavigationPage.MANAJEMEN_PENGIRIMAN);
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/shipment/ShipmentManagementView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) manajemenPengirimanBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            // stage.setMaximized(true);
            stage.setFullScreen(true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    /**
     * Handle Manajemen Kurir navigation
     */
    @FXML
    private void handleManajemenKurir(ActionEvent event) {
        System.out.println("kurir clicked");
        setActiveTab(manajemenKurirBtn);
        if (navigationListener != null) {
            navigationListener.onNavigate(NavigationPage.MANAJEMEN_KURIR);
        }
        // Alternative: Direct scene switching
        // loadScene("ManajemenKurir.fxml", event);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/courier/CourierManagementView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) manajemenPengirimanBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            // stage.setMaximized(true);
            stage.setFullScreen(true);
            System.out.println("clicked kurir");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handle Manajemen Parsel navigation
     */
    @FXML
    private void handleManajemenParsel(ActionEvent event) {
        setActiveTab(manajemenParselBtn);
        if (navigationListener != null) {
            navigationListener.onNavigate(NavigationPage.MANAJEMEN_PARSEL);
        }
        // Alternative: Direct scene switching
        // loadScene("ManajemenParsel.fxml", event);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            // Load the shipment view into the center of the main layout
            mainController.setView("/fxml/parcel/ParcelManagementView.fxml");

            // Switch the scene ONCE, but stay in the same stage for future view changes
            Stage stage = (Stage) manajemenPengirimanBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            // stage.setMaximized(true);
            stage.setFullScreen(true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handle user profile click
     */
    @FXML
    private void handleUserProfile(ActionEvent event) {
        System.out.println("User profile clicked");
        // Implement user profile logic here
        // Example: Show user profile dropdown or navigate to profile page
    }

    /**
     * Handle hamburger menu click
     */
    @FXML
    private void handleHamburgerMenu(ActionEvent event) {
        System.out.println("Hamburger menu clicked");
        // Since you mentioned hamburger component already exists,
        // you can call your existing hamburger menu logic here
    }

    /**
     * Set active tab styling
     */
    private void setActiveTab(Button activeButton) {
        // Reset all buttons to inactive state
        resetTabStyle(manajemenPengirimanBtn);
        resetTabStyle(manajemenKurirBtn);
        resetTabStyle(manajemenParselBtn);

        // Set active button style
        activeButton.getStyleClass().clear();
        activeButton.getStyleClass().addAll("nav-button", "active");
    }

    /**
     * Reset tab to inactive style
     */
    private void resetTabStyle(Button button) {
        button.getStyleClass().clear();
        button.getStyleClass().addAll("nav-button", "inactive");
    }

    /**
     * Add hover effect to navigation buttons
     */
    private void addHoverEffect(Button button) {
        // Hover effects are now handled by CSS
        // This method can be kept for any additional JavaScript-like interactions
        // or removed if not needed
    }

    /**
     * Check if button is currently active
     */
    private boolean isActiveTab(Button button) {
        return button.getStyleClass().contains("active");
    }

    /**
     * Load a new scene (alternative approach for navigation)
     */
    private void loadScene(String fxmlFile, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading scene: " + fxmlFile);
            e.printStackTrace();
        }
    }

    /**
     * Update user information
     */
    public void setUserName(String userName) {
        userNameLabel.setText(userName);
    }

    /**
     * Update user profile image
     */
    public void setUserProfileImage(String imagePath) {
        try {
            userProfileImage.setImage(new javafx.scene.image.Image(imagePath));
        } catch (Exception e) {
            System.err.println("Error loading profile image: " + imagePath);
        }
    }

    /**
     * Programmatically set active tab
     */
    public void setActiveNavigation(NavigationPage page) {
        switch (page) {
            case MANAJEMEN_PENGIRIMAN:
                setActiveTab(manajemenPengirimanBtn);
                break;
            case MANAJEMEN_KURIR:
                setActiveTab(manajemenKurirBtn);
                break;
            case MANAJEMEN_PARSEL:
                setActiveTab(manajemenParselBtn);
                break;
        }
    }
}