package com.labpro.controller;

import java.io.IOException;
import java.util.function.UnaryOperator;

import com.labpro.dto.ParcelDTO;
import com.labpro.exception.LogisticsException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter; // Impor yang benar
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AddParcelModalController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private Button closeButton;

    @FXML
    private TextField tipeField;

    @FXML
    private TextField panjangField;

    @FXML
    private TextField lebarField;

    @FXML
    private TextField tinggiField;

    @FXML
    private TextField beratField;

    @FXML
    private Button addButton;

    private ParcelController parcelController;
    private boolean parcelAddedSuccessfully = false;

    @FXML
    public void initialize() {
        this.parcelController = new ParcelController();
        // Menerapkan TextFormatter untuk memastikan input hanya angka (termasuk desimal)
        // Ini adalah bagian dari validasi input, bukan styling, jadi tetap di sini.
        UnaryOperator<TextFormatter.Change> numberFilter = change -> {
            String newText = change.getControlNewText();
            // Regex untuk angka (opsional negatif, opsional desimal)
            // Jika Anda hanya ingin angka positif, hilangkan "-?"
            if (newText.matches("-?([0-9]*[.])?[0-9]*") || newText.isEmpty()) {
                return change;
            }
            return null; // Tolak perubahan jika tidak sesuai format
        };

        panjangField.setTextFormatter(new TextFormatter<>(numberFilter));
        lebarField.setTextFormatter(new TextFormatter<>(numberFilter));
        tinggiField.setTextFormatter(new TextFormatter<>(numberFilter));
        beratField.setTextFormatter(new TextFormatter<>(numberFilter));
        // tipeField tidak memerlukan numberFilter karena itu adalah teks biasa.
    }

    @FXML
    void handleCloseAction(ActionEvent event) {
        closeModal(event);
    }

    @FXML
    void handleAddAction(ActionEvent event) {
        String tipe = tipeField.getText().trim();
        String panjangStr = panjangField.getText().trim();
        String lebarStr = lebarField.getText().trim();
        String tinggiStr = tinggiField.getText().trim();
        String beratStr = beratField.getText().trim();

        // Validasi dasar agar field tidak kosong (bisa ditambahkan alert yang lebih baik)
        if (tipe.isEmpty() || panjangStr.isEmpty() || lebarStr.isEmpty() || tinggiStr.isEmpty() || beratStr.isEmpty()) {
            System.out.println("Semua field harus diisi!"); // Ganti dengan Alert jika perlu
            // Contoh Alert sederhana (opsional):
            // Alert alert = new Alert(Alert.AlertType.WARNING, "Semua field harus diisi.", ButtonType.OK);
            // alert.setHeaderText(null);
            // alert.setTitle("Input Tidak Lengkap");
            // alert.showAndWait();
            return;
        }

        try {
            // Parsing ke double (atau tipe data yang sesuai)
            double panjang = Double.parseDouble(panjangStr);
            double lebar = Double.parseDouble(lebarStr);
            double tinggi = Double.parseDouble(tinggiStr);
            double berat = Double.parseDouble(beratStr);

            // Validasi tambahan (misal, angka harus positif)
            if (panjang <= 0 || lebar <= 0 || tinggi <= 0 || berat <= 0) {
                 System.out.println("Dimensi dan berat harus bernilai positif!"); // Ganti dengan Alert
                 // Alert alert = new Alert(Alert.AlertType.WARNING, "Dimensi dan berat harus bernilai positif.", ButtonType.OK);
                 // alert.setHeaderText(null);
                 // alert.setTitle("Input Tidak Valid");
                 // alert.showAndWait();
                 return;
            }


            // Menampilkan modal konfirmasi
            boolean confirmed = showConfirmationModal(
                "Konfirmasi Tambah Parsel",
                "Are you sure about this action?\n\n\n\n",
                "/assets/icons/add_plus_icon_green.png" // Pastikan path ikon ini benar
            );

            if (confirmed) {
                ParcelDTO newParcelDTO = new ParcelDTO(panjang, lebar, tinggi, berat, tipe);
                
                try {
                    // Call the business logic controller
                    parcelController.createParcel(newParcelDTO);
                    
                    // Set flag to true on success, so the calling view knows to refresh
                    this.parcelAddedSuccessfully = true; 
                    
                    showAlert(Alert.AlertType.INFORMATION, "Sukses", "Parcel baru berhasil dibuat dan disimpan.");
                    
                    // Close the "Add New Parcel" modal
                    closeModal(event); 

                } catch (LogisticsException e) {
                    // Handle exceptions from the controller (e.g., validation failed)
                    showAlert(Alert.AlertType.ERROR, "Gagal Membuat Parcel", e.getUserMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("Penambahan Parsel Dibatalkan.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Input dimensi dan berat harus berupa angka yang valid!"); // Ganti dengan Alert
            // Alert alert = new Alert(Alert.AlertType.ERROR, "Input dimensi dan berat harus berupa angka yang valid.", ButtonType.OK);
            // alert.setHeaderText(null);
            // alert.setTitle("Format Angka Salah");
            // alert.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat modal konfirmasi: " + e.getMessage());
            // Tampilkan alert ke pengguna jika gagal load FXML konfirmasi
        }
    }

    public boolean wasParcelAddedSuccessfully() {
        return this.parcelAddedSuccessfully;
    }

    private boolean showConfirmationModal(String title, String message, String iconPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/AddConfirmationModal.fxml")); //
        Parent confirmationRoot = loader.load();

        AddConfirmationModalController controller = loader.getController();
        controller.setDialogData(title, message, iconPath); //

        Stage confirmationStage = new Stage();
        confirmationStage.initModality(Modality.APPLICATION_MODAL); //
        
        // Set owner ke stage dari modal "Add New Parcel" saat ini
        Stage currentStage = (Stage) rootPane.getScene().getWindow(); 
        confirmationStage.initOwner(currentStage); 
        
        confirmationStage.initStyle(StageStyle.TRANSPARENT); //

        Scene confirmationScene = new Scene(confirmationRoot);
        confirmationScene.setFill(null); //
        confirmationStage.setScene(confirmationScene);
        
        controller.setStage(confirmationStage); 

        confirmationStage.showAndWait(); //

        return controller.isConfirmed(); //
    }

    private void closeModal(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
 
    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}