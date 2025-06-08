package com.labpro.controller;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import com.labpro.model.enums.Gender;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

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
    private boolean saveClicked = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        genderComboBox.setItems(FXCollections.observableArrayList(Gender.values()));
        genderComboBox.setConverter(new StringConverter<Gender>() {
            @Override
            public String toString(Gender gender) {
                if (gender == null) return null;
                return gender.name().charAt(0) + gender.name().substring(1).toLowerCase();
            }
            @Override
            public Gender fromString(String string) { return null; }
        });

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
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));
        File file = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            try {
                profileImageView.setImage(new Image(file.toURI().toString()));
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error Gambar", "Gagal memuat gambar: " + e.getMessage());
                selectedImageFile = null;
            }
        }
    }

    @FXML
    private void handleAddAction(ActionEvent event) {
        if (nameField.getText().trim().isEmpty() || usernameField.getText().trim().isEmpty() || genderComboBox.getValue() == null || dobPicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Nama, Username, Jenis Kelamin, dan Tanggal Lahir harus diisi.");
            return;
        }
        this.saveClicked = true;
        closeDialog(event);
    }

    public boolean isSaveClicked() { return saveClicked; }
    public String getEnteredName() { return nameField.getText(); }
    public String getEnteredUsername() { return usernameField.getText(); }
    public Gender getSelectedGender() { return genderComboBox.getValue(); }
    public LocalDate getSelectedDob() { return dobPicker.getValue(); }
    public String getSelectedPhotoPath() {
        return (selectedImageFile != null) ? selectedImageFile.getAbsolutePath() : "/images/default-avatar.png";
    }

    @FXML
    private void handleCloseAction(ActionEvent event) {
        closeDialog(event);
    }
    
    private void closeDialog(ActionEvent event) {
        Stage stage = (Stage) ((Control) event.getSource()).getScene().getWindow();
        stage.close();
    }

    public String getEnteredNomorTelepon() {
        return nomorTeleponField.getText();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}