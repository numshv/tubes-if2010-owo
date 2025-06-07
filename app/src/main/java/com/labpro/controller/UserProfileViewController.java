package com.labpro.controller;

import java.io.File;
import java.io.InputStream; //  Tambahkan impor ini
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert; // Import Alert
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle; //  Tambahkan impor ini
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
        genderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE"));
        genderComboBox.setPromptText("Pilih...");

        if (usernameFieldController != null) {
            usernameFieldController.setPromptText("cth: johndoe");
            usernameFieldController.setInputText("M. Edo. R.");
        }
        if (fullNameFieldController != null) {
            fullNameFieldController.setPromptText("cth: John Doe");
            fullNameFieldController.setInputText("Muhammad Edo Riansyah");
        }
        if (phoneFieldController != null) {
            phoneFieldController.setPromptText("cth: +628123456789");
            phoneFieldController.setInputText("+62-82-82-82");
        }
        if (birthDateFieldController != null) {
            birthDateFieldController.setPromptText("Pilih tanggal");
            birthDateFieldController.setSelectedDate(LocalDate.of(2005, 4, 27));
        }

        if (profileImageView != null) {
            // Membuat ImageView menjadi bulat
            // Asumsikan ukuran ImageView di FXML (fitWidth/fitHeight) adalah 120x120
            // Jika ukurannya berbeda, sesuaikan nilai radius.
            double imageViewSize = 120.0; // Sesuaikan dengan fitWidth/fitHeight ImageView Anda
            double radius = imageViewSize / 2.0;

            Circle clip = new Circle();
            clip.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2)); // Asumsi fitWidth = fitHeight
            clip.centerXProperty().bind(profileImageView.fitWidthProperty().divide(2));
            clip.centerYProperty().bind(profileImageView.fitHeightProperty().divide(2));
            profileImageView.setClip(clip);

            // Mengatur gambar placeholder default dengan path yang benar
            // Pastikan file 'user_profile_placeholder.png' ada di 'src/main/resources/images/'
            // Sesuai referensi dari CourierManagementController, path gambar ada di /images/
            String placeholderPath = "/assets/default_profile.png"; //  Sesuaikan jika nama file atau lokasinya berbeda
            try {
                InputStream placeholderStream = getClass().getResourceAsStream(placeholderPath);
                if (placeholderStream != null) {
                    Image defaultImage = new Image(placeholderStream);
                    profileImageView.setImage(defaultImage);
                } else {
                    System.err.println("Peringatan: File placeholder '" + placeholderPath + "' tidak ditemukan. Pastikan file ada di src/main/resources" + placeholderPath);
                    // Anda bisa menampilkan pesan di UI atau membiarkan ImageView kosong
                }
            } catch (Exception e) {
                System.err.println("Gagal memuat gambar placeholder default: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("UserProfileViewController Error: profileImageView belum di-inject. Periksa fx:id di UserProfileView.fxml.");
        }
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
            // Di sini Anda akan menambahkan logika untuk:
            // 1. Menyalin file gambar ke direktori aset aplikasi Anda (jika diinginkan).
            // 2. Menyimpan path (relatif atau absolut) ke file JSON users.json atau database.
        } else {
            System.out.println("Tidak ada gambar profil baru yang dipilih untuk disimpan.");
        }
        // TODO: Implementasikan logika penyimpanan data pengguna, termasuk path gambar profil.
    }
}