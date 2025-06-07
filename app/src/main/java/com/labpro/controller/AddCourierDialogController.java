package com.labpro.controller;

import com.labpro.exception.CourierException;
import com.labpro.model.entity.*;
import com.labpro.model.enums.*;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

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
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField nomorTeleponField;
    @FXML private Button addButton;
    @FXML private Button closeDialogButton;

    private File selectedImageFile;
    private Courier newlyAddedCourier;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genderComboBox.setItems(FXCollections.observableArrayList(Gender.values()));

        // Mengatur bagaimana enum Gender ditampilkan di ComboBox
        genderComboBox.setConverter(new StringConverter<Gender>() {
            @Override
            public String toString(Gender gender) {
                if (gender == null) {
                    return null;
                }
                // Mengubah MALE -> Male, FEMALE -> Female
                return gender.name().charAt(0) + gender.name().substring(1).toLowerCase();
            }

            @Override
            public Gender fromString(String string) {
                // Tidak perlu implementasi untuk ComboBox yang tidak bisa diedit
                return null;
            }
        });

        // Set gambar default
        try {
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar default: " + e.getMessage());
        }
    }

    @FXML
    private void handleUploadAction() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            try {
                Image image = new Image(file.toURI().toString());
                profileImageView.setImage(image);
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error Gambar", "Gagal memuat gambar: " + e.getMessage());
                selectedImageFile = null;
            }
        }
    }

    @FXML
    private void handleAddAction() {
        // << PERBAIKAN 4: Logika pembuatan objek diubah total >>
        String name = nameField.getText();
        String username = usernameField.getText(); // Kita ambil datanya
        Gender gender = genderComboBox.getValue();
        LocalDate dob = dobPicker.getValue();
        String nomorTelepon = nomorTeleponField.getText();

        if (name.trim().isEmpty() || gender == null || dob == null) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Nama, Jenis Kelamin, dan Tanggal Lahir harus diisi.");
            return;
        }

        String photoPath = (selectedImageFile != null) ? selectedImageFile.getAbsolutePath() : "/images/default-avatar.png";

        try {
            // Panggil konstruktor Courier yang sebenarnya. ID akan digenerate otomatis di dalam konstruktor.
            Courier newCourier = new Courier(name, gender, dob, photoPath);

            // TODO: Tambahkan field dan setter untuk username & nomorTelepon di kelas Courier.java Anda
            // Contoh jika setter sudah ada:
            // newCourier.setUsername(username);
            // newCourier.setNomorTelepon(nomorTelepon);

            // Simpan objek yang berhasil dibuat
            this.newlyAddedCourier = newCourier;

            System.out.println("Kurir baru berhasil dibuat: " + newlyAddedCourier.getName() + " dengan ID: " + newlyAddedCourier.getId());
            handleCloseAction(); // Tutup dialog setelah berhasil

        } catch (CourierException e) {
            // Tangkap error validasi dari entitas Courier dan tampilkan ke pengguna
            showAlert(Alert.AlertType.ERROR, "Data Tidak Valid", e.getMessage());
        }
    }

    public Courier getNewCourier() {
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