package com.labpro.controller;

import java.io.File;
import java.io.InputStream; 
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import com.labpro.AppSession;
import com.labpro.model.entity.Courier; 
import com.labpro.model.user.User;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert; 
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle; 
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class UserProfileViewController implements Initializable {

    @FXML private TextInputFieldController usernameFieldController;
    @FXML private TextInputFieldController fullNameFieldController;
    @FXML private TextInputFieldController phoneFieldController;
    @FXML private DateInputFieldController birthDateFieldController;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private Button uploadButton;
    @FXML private Button saveButton;
    @FXML private ImageView profileImageView;

    private String selectedProfileImagePath;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Courier currentCourier = AppSession.getCurrentCourier();

        if (currentCourier == null) {
            System.err.println("UserProfileViewController Error: Tidak ada data kurir di sesi.");
            setFieldsDisabled(true);
            fullNameFieldController.setInputText("Data Kurir Tidak Ditemukan");
            return;
        }

        populateProfileData(currentCourier);
    }

    private void populateProfileData(Courier courier) {
        usernameFieldController.getTextInputField().setEditable(false);
        
        User user = courier.getUser();
        if (user != null) {
            usernameFieldController.setInputText(user.getUsername());
        } else {
            usernameFieldController.setInputText("(Username tidak terhubung)");
        }
        
        fullNameFieldController.setInputText(courier.getName());
        phoneFieldController.setInputText(courier.getNomorTelepon());
        birthDateFieldController.setSelectedDate(courier.getBirthDate());
        
        genderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE"));
        if (courier.getGender() != null) {
            genderComboBox.setValue(courier.getGender().name());
        }

        if (profileImageView != null) {
            Circle clip = new Circle(60, 60, 60); // Asumsi ukuran 120x120, radius 60
            profileImageView.setClip(clip);

            profileImageView.setImage(loadImage(courier.getPhotoPath()));
        }
    }

    private Image loadImage(String path) {
        String defaultImagePath = "/assets/default_profile.png";
        try {
            if (path != null && !path.isEmpty()) {
                File file = new File(path);
                if (file.exists()) {
                    return new Image(file.toURI().toString());
                }
                InputStream stream = getClass().getResourceAsStream(path);
                if (stream != null) {
                    return new Image(stream);
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat gambar dari path: " + path + ". Error: " + e.getMessage());
        }
        System.out.println("Menggunakan gambar profil default.");
        return new Image(getClass().getResourceAsStream(defaultImagePath));
    }
    
    private void setFieldsDisabled(boolean disabled) {
        usernameFieldController.getTextInputField().setDisable(disabled);
        fullNameFieldController.getTextInputField().setDisable(disabled);
        phoneFieldController.getTextInputField().setDisable(disabled);
        birthDateFieldController.getDatePickerField().setDisable(disabled);
        genderComboBox.setDisable(disabled);
        uploadButton.setDisable(disabled);
        saveButton.setDisable(disabled);
    }

    @FXML
    void handleUploadAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("File Gambar", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("Semua File", "*.*")
        );

        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();

        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                Image image = new Image(selectedFile.toURI().toString());
                if (profileImageView != null) {
                    profileImageView.setImage(image);
                    this.selectedProfileImagePath = selectedFile.getAbsolutePath();
                    System.out.println("Gambar profil dipilih: " + this.selectedProfileImagePath);
                    // Clip sudah di-set di initialize, jadi akan otomatis berlaku untuk gambar baru
                } else {
                    System.err.println("UserProfileViewController Error: profileImageView adalah null.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error Memuat Gambar");
                alert.setHeaderText(null);
                alert.setContentText("Tidak dapat memuat file gambar yang dipilih.\nPastikan file adalah format gambar yang didukung.");
                alert.showAndWait();
                System.err.println("Gagal memuat gambar: " + e.getMessage());
            }
        } else {
            System.out.println("Pemilihan gambar dibatalkan.");
        }
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        System.out.println("Save button clicked!");
        String username = usernameFieldController.getInputText();
        String fullName = fullNameFieldController.getInputText();
        String phone = phoneFieldController.getInputText();
        LocalDate birthDate = birthDateFieldController.getSelectedDate();
        String gender = genderComboBox.getValue();

        System.out.println("Username: " + username);
        System.out.println("Full Name: " + fullName);
        System.out.println("Phone: " + phone);
        System.out.println("Birth Date: " + birthDate);
        System.out.println("Gender: " + gender);

        if (selectedProfileImagePath != null && !selectedProfileImagePath.isEmpty()) {
            System.out.println("Path Gambar Profil untuk Disimpan: " + selectedProfileImagePath);
        } else {
            System.out.println("Tidak ada gambar profil baru yang dipilih untuk disimpan.");
        }
        // TODO: Implementasikan logika penyimpanan data pengguna, termasuk path gambar profil.
    }
}