package com.labpro.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.UUID;

public class AddCourierDialogController implements Initializable {

    @FXML private ImageView profileImageView;
    @FXML private Button uploadButton;
    @FXML private TextField nameField;
    @FXML private TextField usernameField;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField nomorTeleponField;
    @FXML private Button addButton;
    @FXML private Button closeDialogButton;

    private File selectedImageFile;
    private CourierManagementController.Courier newlyAddedCourier;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genderComboBox.setItems(FXCollections.observableArrayList("Laki-laki", "Perempuan", "Lainnya"));
        // Set default image
        try {
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/assets/default-avatar.png")));
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar default: " + e.getMessage());
        }
    }

    @FXML
    private void handleUploadAction() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File file = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            try {
                Image image = new Image(file.toURI().toString());
                profileImageView.setImage(image);
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error Gambar", "Gagal memuat gambar: " + e.getMessage());
                selectedImageFile = null; // Reset jika gagal
            }
        }
    }

    @FXML
    private void handleAddAction() {
        String name = nameField.getText();
        String username = usernameField.getText();
        String gender = genderComboBox.getValue();
        LocalDate dob = dobPicker.getValue();
        String nomorTelepon = nomorTeleponField.getText();

        if (name.isEmpty() || username.isEmpty() || gender == null || dob == null || nomorTelepon.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Semua field harus diisi.");
            return;
        }

        String dobString = dob.format(dateFormatter);
        String photoPath = (selectedImageFile != null) ? selectedImageFile.getAbsolutePath() : "/assets/default-avatar.png"; // Simpan path absolut atau path relatif resource

        // Buat ID unik
        String id = "CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        newlyAddedCourier = new CourierManagementController.Courier(id, name, username, gender, dobString, nomorTelepon, photoPath);

        System.out.println("Kurir baru dibuat: " + newlyAddedCourier.getName());
        handleCloseAction(); // Tutup dialog setelah berhasil
    }

    public CourierManagementController.Courier getNewCourier() {
        return newlyAddedCourier;
    }

    @FXML
    private void handleCloseAction() {
        Stage stage = (Stage) closeDialogButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}