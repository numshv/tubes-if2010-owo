package com.labpro.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class AddConfirmationModalController {

    @FXML
    private ImageView iconImageView;

    @FXML
    private Label titleLabel;

    @FXML
    private Label messageLabel;

    @FXML
    private Button cancelButton;

    @FXML
    private Button confirmButton;

    @FXML
    private Button dialogCloseButton; // Tombol close (X) baru

    private Stage stage;
    private boolean confirmed = false;

    public void initialize() {
        // Setup default, bisa di-override
    }

    // Metode ini akan mengisi data dinamis dari AddParcelModalController
    public void setDialogData(String title, String message, String iconPath) {
        // titleLabel.setText(title); // Jika ingin menggunakan title dinamis
        messageLabel.setText(message); // Pesan tetap dinamis
        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                // Untuk ikon utama (plus hijau)
                // Jika Anda set ikon utama di FXML, baris ini bisa di-remark
                // iconImageView.setImage(new Image(getClass().getResourceAsStream(iconPath)));
            } catch (Exception e) {
                System.err.println("Gagal memuat ikon utama konfirmasi: " + iconPath + " - " + e.getMessage());
                iconImageView.setImage(null);
            }
        } else {
            iconImageView.setImage(null);
            // iconImageView.setVisible(false); // Dihandle oleh CSS jika tidak ada gambar
            // iconImageView.setManaged(false);
        }
    }
    
    // Overload jika Anda hanya ingin menggunakan title & message default dari FXML
    public void setDialogData(String title, String message) {
        setDialogData(title, message, null); 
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
    private void handleDialogCloseAction(ActionEvent event) { // Handler untuk tombol X
        confirmed = false;
        closeDialog();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void closeDialog() { // Dibuat private dan tanpa parameter event
        if (stage != null) {
            stage.close();
        }
        // Tidak perlu fallback karena stage selalu di-set
    }
}