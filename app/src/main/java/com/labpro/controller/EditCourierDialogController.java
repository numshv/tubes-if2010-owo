package com.labpro.controller;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

import com.labpro.exception.CourierException;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.Gender;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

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

        // Gunakan metode loadImage yang lebih cerdas
        profileImageView.setImage(loadImage(courier.getPhotoPath()));

        // Isi semua field dengan data dari objek Courier
        nameField.setText(courier.getName());
        genderComboBox.setValue(courier.getGender());
        dobPicker.setValue(courier.getBirthDate());
        if (courier.getNomorTelepon() != null) {
        nomorTeleponField.setText(courier.getNomorTelepon());
        } else {
            nomorTeleponField.setText(""); // Kosongkan jika datanya null
        }
        if (courier.getUser() != null) {
            usernameField.setText(courier.getUser().getUsername());
        }
        usernameField.setEditable(false); // Username tidak boleh diedit
    }

    private Image loadImage(String path) {
        try {
            if (path != null && !path.isEmpty()) {
                // Coba muat sebagai resource internal terlebih dahulu
                // Cocok untuk path seperti "/images/default-avatar.png"
                InputStream inputStream = getClass().getResourceAsStream(path);
                if (inputStream != null) {
                    return new Image(inputStream);
                }

                // Jika gagal, coba muat sebagai file dari sistem (path absolut)
                // Cocok untuk path seperti "C:\Users\..." dari FileChooser
                File file = new File(path);
                if (file.exists()) {
                    return new Image(file.toURI().toString());
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar dari path: " + path + " | Error: " + e.getMessage());
        }

        // Jika semua cara gagal, kembalikan gambar default
        System.out.println("Menggunakan gambar default karena path tidak valid atau file tidak ditemukan.");
        return new Image(getClass().getResourceAsStream("/assets/default-avatar.png"));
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
            courierBeingEdited.setName(nameField.getText());
            courierBeingEdited.setGender(genderComboBox.getValue());
            courierBeingEdited.setBirthDate(dobPicker.getValue());
            if (selectedImageFile != null) {
                courierBeingEdited.setPhotoPath(selectedImageFile.getAbsolutePath());
            }
            courierBeingEdited.setNomorTelepon(nomorTeleponField.getText());

            // Panggil validasi dari entitas itu sendiri
            courierBeingEdited.validate(); 

            saveClicked = true; // Tandai bahwa perubahan ingin disimpan
            handleCloseAction(); // Tutup dialog

        } catch (IllegalArgumentException | CourierException e) {
            // ... di dalam blok catch
            showAlert(Alert.AlertType.ERROR, "Penyebab Error:", e.getClass().getSimpleName() + ": " + e.getMessage());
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