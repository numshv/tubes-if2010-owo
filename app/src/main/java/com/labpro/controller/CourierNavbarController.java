package com.labpro.controller;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.AppSession;
import com.labpro.model.entity.Courier;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class CourierNavbarController implements Initializable {

    @FXML
    private Label logoLabel;

    @FXML
    private Label userNameLabel;

    @FXML
    private Button userProfileBtn;

    @FXML
    private ImageView userProfileImage;

    @FXML
    private Button hamburgerBtn;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (userProfileImage != null) {
            Circle clip = new Circle();
            clip.radiusProperty().bind(userProfileImage.fitWidthProperty().divide(2));
            clip.centerXProperty().bind(userProfileImage.fitWidthProperty().divide(2));
            clip.centerYProperty().bind(userProfileImage.fitHeightProperty().divide(2));
            
            userProfileImage.setClip(clip);
        }

        Courier loggedInCourier = AppSession.getCurrentCourier();

        if (loggedInCourier != null) {
            userNameLabel.setText(loggedInCourier.getName());
            userProfileImage.setImage(loadImage(loggedInCourier.getPhotoPath()));
        } else {
            userNameLabel.setText("Guest");
            userProfileImage.setImage(loadImage(null)); // Akan memuat gambar default
            System.err.println("CourierNavbarController: Tidak dapat menemukan data kurir di sesi.");
        }
    }

    private Image loadImage(String path) {
        String defaultImagePath = "/assets/default_profile.png"; // Gambar default jika semua gagal
        try {
            if (path != null && !path.isEmpty()) {
                // Coba muat sebagai file absolut dari sistem (untuk foto yang baru di-upload)
                File file = new File(path);
                if (file.exists()) {
                    return new Image(file.toURI().toString());
                }
                
                // Jika tidak ada, coba sebagai resource internal (untuk gambar default dari JSON)
                InputStream stream = getClass().getResourceAsStream(path);
                if (stream != null) {
                    return new Image(stream);
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar dari path: " + path + ". Error: " + e.getMessage());
        }
        
        // Jika semua cara di atas gagal, muat gambar default dari resources
        System.out.println("Navbar menggunakan gambar profil default.");
        return new Image(getClass().getResourceAsStream(defaultImagePath));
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
     * Add hover effect to navigation buttons
     */
    private void addHoverEffect(Button button) {
        // Hover effects are now handled by CSS
        // This method can be kept for any additional JavaScript-like interactions
        // or removed if not needed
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

}