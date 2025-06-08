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
        UnaryOperator<TextFormatter.Change> numberFilter = change -> {
            String newText = change.getControlNewText();
            // Regex untuk angka (opsional negatif, opsional desimal)
            // Jika Anda hanya ingin angka positif, hilangkan "-?"
            if (newText.matches("[0-9]*\\.?[0-9]*") || newText.isEmpty()) {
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

    public void setParcelController(ParcelController parcelController) {
        this.parcelController = parcelController;
    }

    @FXML
    void handleAddAction(ActionEvent event) {
        String tipe = tipeField.getText().trim();
        String panjangStr = panjangField.getText().trim();
        String lebarStr = lebarField.getText().trim();
        String tinggiStr = tinggiField.getText().trim();
        String beratStr = beratField.getText().trim();

        // --- VALIDASI DIMULAI DI SINI ---

        // 1. Validasi bahwa semua field tidak boleh kosong
        if (tipe.isEmpty() || panjangStr.isEmpty() || lebarStr.isEmpty() || tinggiStr.isEmpty() || beratStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Semua field wajib diisi.");
            return; // Hentikan eksekusi jika ada field yang kosong
        }

        try {
            // Parsing string ke double
            double panjang = Double.parseDouble(panjangStr);
            double lebar = Double.parseDouble(lebarStr);
            double tinggi = Double.parseDouble(tinggiStr);
            double berat = Double.parseDouble(beratStr);

            // 2. Validasi bahwa angka harus bernilai positif (lebih besar dari nol)
            if (panjang <= 0 || lebar <= 0 || tinggi <= 0 || berat <= 0) {
                showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Dimensi dan berat harus bernilai lebih dari nol.");
                return; // Hentikan eksekusi jika ada nilai yang tidak valid
            }

            // --- VALIDASI SELESAI ---

            // Menampilkan modal konfirmasi
            boolean confirmed = showConfirmationModal(
                    "Konfirmasi Tambah Parsel",
                    "Apakah Anda yakin dengan data yang dimasukkan?",
                    "/assets/icons/add_plus_icon_green.png"
            );

            if (confirmed) {
                ParcelDTO newParcelDTO = new ParcelDTO(panjang, lebar, tinggi, berat, tipe);

                try {
                    parcelController.createParcel(newParcelDTO);
                    this.parcelAddedSuccessfully = true;
                    showAlert(Alert.AlertType.INFORMATION, "Sukses", "Parcel baru berhasil dibuat dan disimpan.");
                    closeModal(event);

                } catch (LogisticsException e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Membuat Parcel", e.getUserMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("Penambahan Parsel Dibatalkan.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format Angka Salah", "Input untuk panjang, lebar, tinggi, dan berat harus berupa angka yang valid.");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat modal konfirmasi: " + e.getMessage());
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