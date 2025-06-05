package com.labpro.controller; // Sesuaikan dengan paket Anda

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddShipmentDialogController implements Initializable {

    @FXML private Button closeButton;
    @FXML private ComboBox<String> tipeComboBox;
    @FXML private ComboBox<String> courierComboBox;
    @FXML private TextField namaPengirimField;
    @FXML private TextField namaPenerimaField;
    @FXML private TextField nomorPengirimField;
    @FXML private TextField nomorPenerimaField;
    @FXML private FlowPane selectedParcelsFlowPane;
    @FXML private ComboBox<String> chooseParcelComboBox; // Untuk memilih parcel yang akan ditambahkan
    @FXML private Button addButtonDialog;
    private ShipmentManagementController.Shipment newlyCreatedShipment = null;

    // Untuk menyimpan data parcel yang tersedia untuk dipilih
    private ObservableList<String> availableParcels = FXCollections.observableArrayList();
    // Untuk menyimpan parcel yang sudah dipilih
    private ObservableList<String> selectedParcels = FXCollections.observableArrayList();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Isi ComboBox Tipe
        tipeComboBox.setItems(FXCollections.observableArrayList("Domestik", "Internasional"));

        // Isi ComboBox Kurir (dummy data)
        courierComboBox.setItems(FXCollections.observableArrayList("JNE Express", "SiCepat", "Ninja Van", "Kurir Internal"));

        // Isi ComboBox Parcel yang bisa dipilih (dummy data)
        // TODO:  well integrasi
        availableParcels.addAll("Parcel ID#A001", "Parcel ID#A002", "Parcel ID#A003", "Parcel ID#B001", "Parcel ID#B002");
        chooseParcelComboBox.setItems(availableParcels);

        // Listener untuk ComboBox pilih parcel
        chooseParcelComboBox.setOnAction(event -> {
            String selected = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selected != null && !selectedParcels.contains(selected)) {
                addParcelToSelected(selected);
                // Mungkin hapus dari available jika parcel hanya bisa dipilih sekali
                // availableParcels.remove(selected);
                chooseParcelComboBox.getSelectionModel().clearSelection(); // Reset pilihan
            }
        });
    }

    public ShipmentManagementController.Shipment getNewShipment() {
        return newlyCreatedShipment;
    }

    private void addParcelToSelected(String parcelId) {
        if (!selectedParcels.contains(parcelId)) {
            selectedParcels.add(parcelId);
            Label parcelTag = new Label(parcelId);
            parcelTag.getStyleClass().add("parcel-tag");
            // Tambahkan tombol close kecil pada tag jika diinginkan
            // HBox tagContainer = new HBox(parcelTag, closeTagButton);
            selectedParcelsFlowPane.getChildren().add(parcelTag);
        }
    }

    // Anda bisa memanggil ini dari luar jika ada list parcel yang sudah ada untuk diedit
    public void setSelectedParcels(List<String> parcelIds) {
        selectedParcelsFlowPane.getChildren().clear();
        selectedParcels.clear();
        for (String id : parcelIds) {
            addParcelToSelected(id);
        }
    }


    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleAddAction() {
        // Logika untuk mengambil semua data dari form dan membuat objek Shipment baru
        String tipe = tipeComboBox.getValue();
        String courier = courierComboBox.getValue();
        String namaPengirim = namaPengirimField.getText();
        String namaPenerima = namaPenerimaField.getText();
        String nomorPengirim = nomorPengirimField.getText();
        String nomorPenerima = nomorPenerimaField.getText();
        // selectedParcels (ObservableList<String>) sudah berisi ID parcel yang dipilih

        System.out.println("Tipe: " + tipe);
        System.out.println("Courier: " + courier);
        System.out.println("Nama Pengirim: " + namaPengirim);
        // ... cetak data lain ...
        System.out.println("Selected Parcels: " + selectedParcels);

        // TODO: Validasi input
        // TODO: Buat objek Shipment (atau objek data lain)
        // TODO: Kirim data ini kembali ke ShipmentManagementController atau proses penyimpanan

        // Contoh: Menutup dialog setelah add
        handleClose();
    }
}