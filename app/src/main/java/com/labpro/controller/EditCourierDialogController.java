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
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class EditCourierDialogController implements Initializable {

    @FXML private ImageView profileImageView;
    @FXML private Button uploadButton;
    @FXML private TextField nameField;
    @FXML private TextField usernameField;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField nomorTeleponField;
    @FXML private Button saveButton;
    @FXML private Button closeDialogButton;

    private File selectedImageFile;
    private Courier courierBeingEdited;
    private boolean saveClicked = false;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Map<TextField, String> originalTextFieldValues = new HashMap<>();
    private final String PLACEHOLDER_STYLE_CLASS = "text-field-placeholder-text-active";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genderComboBox.setItems(FXCollections.observableArrayList(Gender.values()));

        // Mengatur bagaimana enum Gender ditampilkan di ComboBox
        genderComboBox.setConverter(new StringConverter<Gender>() {
            @Override
            public String toString(Gender gender) {
                if (gender == null) return null;
                // Mengubah MALE -> Male, FEMALE -> Female
                return gender.name().charAt(0) + gender.name().substring(1).toLowerCase();
            }
            @Override
            public Gender fromString(String string) { return null; }
        });

        // Set gambar default awal
        try {
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar default: " + e.getMessage());
        }
    }

    public void setCourierToEdit(Courier courier) {
        this.courierBeingEdited = courier;

        // Tampilkan gambar yang ada
        String photoPath = courier.getPhotoPath();
        try {
            if (photoPath != null && !photoPath.isEmpty()) {
                File imgFile = new File(photoPath);
                if (imgFile.exists()) {
                    profileImageView.setImage(new Image(imgFile.toURI().toString()));
                    this.selectedImageFile = imgFile;
                } else {
                    // Coba muat sebagai resource jika bukan path absolut
                    profileImageView.setImage(new Image(getClass().getResourceAsStream(photoPath)));
                }
            } else {
                throw new Exception("Photo path is null or empty, using default.");
            }
        } catch (Exception e) {
            // Jika semua gagal, gunakan gambar default
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
        }

        // Isi semua field dengan data dari objek Courier
        nameField.setText(courier.getName());
        genderComboBox.setValue(courier.getGender());
        dobPicker.setValue(courier.getBirthDate());

        // TODO: Ganti ini setelah Anda menambahkan field ke entitas Courier
        // Asumsi sementara untuk username dan nomor telepon
        // usernameField.setText(courier.getUsername());
        // nomorTeleponField.setText(courier.getNomorTelepon());
        usernameField.setText("user_" + courier.getName().toLowerCase()); // Contoh
        nomorTeleponField.setText("08123456789"); // Contoh
    }

    private void setupEditableField(TextField textField, String currentValue) {
        if (textField == null) return;
        String originalValue = (currentValue == null) ? "" : currentValue;
        originalTextFieldValues.put(textField, originalValue);
        textField.setText(originalValue);
        updatePlaceholderTextStyle(textField, originalValue);

        textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                if (textField.getText().equals(originalTextFieldValues.get(textField))) {
                    textField.setText("");
                }
            } else {
                if (textField.getText().isEmpty()) {
                    textField.setText(originalTextFieldValues.get(textField));
                }
            }
            updatePlaceholderTextStyle(textField, originalValue);
        });

        textField.textProperty().addListener((obs, oldText, newText) -> {
            updatePlaceholderTextStyle(textField, originalValue);
        });
    }

    private void updatePlaceholderTextStyle(TextField textField, String originalValue) {
        if (textField == null) return;
        boolean isEffectivelyPlaceholder;
        if (textField.isFocused()) {
            isEffectivelyPlaceholder = false;
        } else {
            isEffectivelyPlaceholder = textField.getText().equals(originalValue) && !originalValue.isEmpty();
        }

        if (isEffectivelyPlaceholder) {
            if (!textField.getStyleClass().contains(PLACEHOLDER_STYLE_CLASS)) {
                textField.getStyleClass().add(PLACEHOLDER_STYLE_CLASS);
            }
        } else {
            textField.getStyleClass().remove(PLACEHOLDER_STYLE_CLASS);
        }
    }

    @FXML
    private void handleUploadAction() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Profil Baru");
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
                selectedImageFile = null;
            }
        }
    }

    @FXML
    private void handleSaveAction() {
        String name = nameField.getText();
        Gender gender = genderComboBox.getValue();
        LocalDate dob = dobPicker.getValue();

        if (name.trim().isEmpty() || gender == null || dob == null) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Nama, Jenis Kelamin, dan Tanggal Lahir harus diisi.");
            return;
        }

        try {
            // Update objek Courier yang ada dengan memanggil setter-nya
            courierBeingEdited.setName(name);
            courierBeingEdited.setGender(gender);
            courierBeingEdited.setBirthDate(dob);
            if (selectedImageFile != null) {
                courierBeingEdited.setPhotoPath(selectedImageFile.getAbsolutePath());
            }

            // TODO: Panggil setter untuk username dan nomor telepon setelah ditambahkan ke entitas
            // courierBeingEdited.setUsername(usernameField.getText());
            // courierBeingEdited.setNomorTelepon(nomorTeleponField.getText());

            // Panggil validasi internal dari entitas
            courierBeingEdited.validate();

            saveClicked = true;
            System.out.println("Kurir diperbarui: " + courierBeingEdited.getName());
            handleCloseAction();

        } catch (IllegalArgumentException | CourierException e) {
            // Tangkap error dari setter atau validate() dan tampilkan ke pengguna
            showAlert(Alert.AlertType.ERROR, "Data Tidak Valid", e.getMessage());
        }
    }

    private boolean isFieldEmpty(TextField field) {
        if (field == null || field.getText() == null || field.getText().trim().isEmpty()) {
            return true;
        }
        // Cek jika text field masih berisi nilai original (placeholder)
        String originalValue = originalTextFieldValues.get(field);
        return field.getText().equals(originalValue) && originalValue != null && !originalValue.isEmpty();
    }

    public boolean isSaveClicked() {
        return saveClicked;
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