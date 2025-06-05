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
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

public class EditCourierDialogController implements Initializable {

    @FXML private ImageView profileImageView;
    @FXML private Button uploadButton;
    @FXML private TextField nameField;
    @FXML private TextField usernameField;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField nomorTeleponField;
    @FXML private Button saveButton;
    @FXML private Button closeDialogButton;

    private File selectedImageFile;
    private CourierManagementController.Courier courierBeingEdited;
    private boolean saveClicked = false;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Map<TextField, String> originalTextFieldValues = new HashMap<>();
    private final String PLACEHOLDER_STYLE_CLASS = "text-field-placeholder-text-active";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genderComboBox.setItems(FXCollections.observableArrayList("Laki-laki", "Perempuan", "Lainnya"));
    }

    public void setCourierToEdit(CourierManagementController.Courier courier) {
        this.courierBeingEdited = courier;
        selectedImageFile = (courier.getPhotoPath() != null && !courier.getPhotoPath().startsWith("/assets/")) ? new File(courier.getPhotoPath()) : null;

        try {
            if (selectedImageFile != null && selectedImageFile.exists()) {
                profileImageView.setImage(new Image(selectedImageFile.toURI().toString()));
            } else if (courier.getPhotoPath() != null) {
                // Coba load sebagai resource jika pathnya resource
                Image defaultImg = new Image(getClass().getResourceAsStream(courier.getPhotoPath() != null ? courier.getPhotoPath() : "/assets/default-avatar.png"));
                profileImageView.setImage(defaultImg);
            }
        } catch (Exception e) {
            profileImageView.setImage(new Image(getClass().getResourceAsStream("/assets/default-avatar.png")));
            System.err.println("Gagal memuat gambar profil untuk edit: " + e.getMessage());
        }

        setupEditableField(nameField, courier.getName());
        setupEditableField(usernameField, courier.getUsername());
        genderComboBox.setValue(courier.getGender());
        if (courier.getDateOfBirth() != null && !courier.getDateOfBirth().isEmpty()) {
            try {
                dobPicker.setValue(LocalDate.parse(courier.getDateOfBirth(), dateFormatter));
            } catch (Exception e) {
                System.err.println("Gagal parse tanggal lahir: " + courier.getDateOfBirth());
                dobPicker.setValue(null);
            }
        }
        setupEditableField(nomorTeleponField, courier.getNomorTelepon());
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
            }
        }
    }

    @FXML
    private void handleSaveAction() {
        String name = nameField.getText();
        String username = usernameField.getText();
        String gender = genderComboBox.getValue();
        LocalDate dob = dobPicker.getValue();
        String nomorTelepon = nomorTeleponField.getText();

        // Validasi: pastikan tidak kosong dan tidak sama dengan placeholder
        if (isFieldEmpty(nameField) || isFieldEmpty(usernameField) ||
                gender == null || dob == null || isFieldEmpty(nomorTeleponField)) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Semua field harus diisi dengan data yang valid.");
            return;
        }

        courierBeingEdited.setName(name);
        courierBeingEdited.setUsername(username);
        courierBeingEdited.setGender(gender);
        courierBeingEdited.setDateOfBirth(dob.format(dateFormatter));
        courierBeingEdited.setNomorTelepon(nomorTelepon);
        if (selectedImageFile != null) {
            courierBeingEdited.setPhotoPath(selectedImageFile.getAbsolutePath());
        }
        // Jika selectedImageFile null, photoPath tidak diubah (mempertahankan yang lama)

        saveClicked = true;
        System.out.println("Kurir diperbarui: " + courierBeingEdited.getName());
        handleCloseAction();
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