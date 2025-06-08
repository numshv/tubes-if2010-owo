package com.labpro.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class DeleteConfirmationModalController {

    @FXML private ImageView iconImageView;
    @FXML private Label titleLabel;
    @FXML private Label messageLabel; // Pastikan fx:id ini ada di FXML Anda
    @FXML private Button cancelButton;
    @FXML private Button confirmButton; // Pastikan fx:id "confirmButton"
    @FXML private Button dialogCloseButton;

    private Stage stage;
    private boolean confirmed = false;

    @FXML
    public void initialize() {
        // Anda bisa set default di sini atau sepenuhnya dari setDialogData
        // Contoh set default jika FXML belum disesuaikan:
        if (titleLabel != null) titleLabel.setText("Delete");
        if (confirmButton != null) confirmButton.setText("Confirm");
        // Atur style tombol confirm jika perlu, misal:
        // confirmButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
    }

    // Metode untuk mengatur data dialog secara dinamis
    public void setDialogData(String parcelId) {
        if (messageLabel != null) {
            messageLabel.setText("Are you sure you want to delete parcel #" + parcelId + "?");
        }
        // Anda juga bisa mengatur ikon di sini jika FXML tidak mengaturnya secara default
        // try {
        //     iconImageView.setImage(new Image(getClass().getResourceAsStream("/assets/icons/delete_icon_red.png")));
        // } catch (Exception e) {
        //     System.err.println("Gagal memuat ikon delete: " + e.getMessage());
        // }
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