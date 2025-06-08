package com.labpro.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class EditConfirmationModalController {

    @FXML private ImageView iconImageView;
    @FXML private Label titleLabel;
    @FXML private Label messageLabel;
    @FXML private Button cancelButton;
    @FXML private Button confirmButton;
    @FXML private Button dialogCloseButton;

    private Stage stage;
    private boolean confirmed = false;

    @FXML
    public void initialize() {
        // Ikon, judul, dan pesan utama kemungkinan sudah di-set di FXML.
        // Jika perlu dinamis, buat metode setDialogData seperti di AddConfirmationModalController.
        // Contoh:
        // titleLabel.setText("Edit");
        // messageLabel.setText("Are you sure about this action?");
        // try {
        //     iconImageView.setImage(new Image(getClass().getResourceAsStream("/assets/icons/edit_icon_yellow.png")));
        // } catch (Exception e) {
        //     System.err.println("Gagal memuat ikon untuk EditConfirmationModal: " + e.getMessage());
        // }
    }

    // Opsional: jika Anda ingin set data dialog secara dinamis dari EditParcelModalController
    public void setDialogData(String title, String message, String iconPath) {
        if (titleLabel != null) titleLabel.setText(title);
        if (messageLabel != null) messageLabel.setText(message);
        if (iconImageView != null && iconPath != null && !iconPath.isEmpty()) {
            try {
                iconImageView.setImage(new Image(getClass().getResourceAsStream(iconPath)));
            } catch (Exception e) {
                System.err.println("Gagal memuat ikon: " + iconPath + " - " + e.getMessage());
                iconImageView.setImage(null);
            }
        } else if (iconImageView != null) {
            iconImageView.setImage(null);
        }
    }


    @FXML
    private void handleConfirmAction(ActionEvent event) {
        confirmed = true;
        closeDialog();
    }

    @FXML
    private void handleCancelAction(ActionEvent event) {
        confirmed = false;
        closeDialog();
    }

    @FXML
    private void handleDialogCloseAction(ActionEvent event) {
        confirmed = false;
        closeDialog();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void closeDialog() {
        if (stage != null) {
            stage.close();
        }
    }
}