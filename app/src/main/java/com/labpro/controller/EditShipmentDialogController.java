package com.labpro.controller; // Sesuaikan dengan paket Anda

import com.labpro.datastore.DataStore;
import com.labpro.dto.ShipmentDTO;
import com.labpro.exception.ShipmentException;
import com.labpro.model.entity.*;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.StringConverter;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EditShipmentDialogController implements Initializable {

    @FXML private AnchorPane dialogRoot;
    @FXML private Button closeButton;
    @FXML private ComboBox<Courier> courierComboBox;
    @FXML private TextField alamatField;
    @FXML private TextField namaPengirimField;
    @FXML private TextField namaPenerimaField;
    @FXML private TextField nomorPengirimField;
    @FXML private TextField nomorPenerimaField;
    @FXML private FlowPane selectedParcelsFlowPane;
    @FXML private ComboBox<Parcel> chooseParcelComboBox;
    @FXML private Button saveButton;
    @FXML private Label dialogTitleLabel;

    private ShipmentDTO editedShipmentDTO;
    private String shipmentId;
    private boolean saveClicked = false;

    private ObservableList<Parcel> availableParcels = FXCollections.observableArrayList();
    private ObservableList<Parcel> selectedParcelsData = FXCollections.observableArrayList();
    private ObservableList<Courier> availableCouriers = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // ... (Semua kode inisialisasi Anda tetap sama)
        setupComboBoxConverters();
        chooseParcelComboBox.setOnAction(event -> {
            Parcel selectedParcel = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selectedParcel != null && !selectedParcelsData.contains(selectedParcel)) {
                addParcelToSelectedUI(selectedParcel);
                selectedParcelsData.add(selectedParcel);
                availableParcels.remove(selectedParcel);
                chooseParcelComboBox.getSelectionModel().clearSelection();
            }
        });
        try{
            DataStore datastore = DataStore.getInstance();
            CourierRepository courierRepository = (CourierRepository) datastore.getRepository(Courier.class);
            ParcelRepository parcelRepository = (ParcelRepository) datastore.getRepository(Parcel.class);
            List<Courier> couriers = courierRepository.findActive();
            List<Parcel> parcels = parcelRepository.findUnassigned();

            setAvailableData(couriers, parcels);
        }catch (Exception e){}
    }

    public void setAvailableData(List<Courier> couriers, List<Parcel> unassignedParcels) {
        this.availableCouriers.setAll(couriers);
        courierComboBox.setItems(this.availableCouriers);

        this.availableParcels.setAll(unassignedParcels);
        chooseParcelComboBox.setItems(this.availableParcels);
    }

    public void setShipmentToEdit(Shipment shipment, List<Courier> allCouriers, List<Parcel> allUnassignedParcels) {
        this.shipmentId = shipment.getId();
        dialogTitleLabel.setText("Edit Shipment: " + shipment.getNoResi());

        // Isi semua field form dari objek shipment asli
        alamatField.setText(shipment.getDestination());
        namaPengirimField.setText(shipment.getSenderName());
        namaPenerimaField.setText(shipment.getRecipientName());
        nomorPengirimField.setText(shipment.getSenderPhone());
        nomorPenerimaField.setText(shipment.getRecipientPhone());

        // Isi dan set nilai ComboBox Kurir
        this.availableCouriers.setAll(allCouriers);
        courierComboBox.setItems(this.availableCouriers);
        if (shipment.getAssignedCourier() != null) {
            courierComboBox.setValue(shipment.getAssignedCourier());
        }

        // Tampilkan parcel yang sudah terpilih
        selectedParcelsData.setAll(shipment.getParcels());
        for (Parcel p : selectedParcelsData) {
            addParcelToSelectedUI(p);
        }

        // Siapkan daftar parcel yang bisa dipilih: parcel yang belum ditugaskan + parcel yang sudah ada di shipment ini
        List<Parcel> choosableParcels = new ArrayList<>(allUnassignedParcels);
        choosableParcels.addAll(shipment.getParcels());
        this.availableParcels.setAll(choosableParcels);
        chooseParcelComboBox.setItems(this.availableParcels);
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        System.out.println("clcijed handsls");
        if (!validateInput()) {
            System.out.println("!valin");
            return;
        }

        try {
            boolean confirmed = showConfirmationModal(
                    "Konfirmasi Perubahan",
                    "Anda yakin ingin menyimpan perubahan pada shipment ini?",
                    "/assets/icons/edit_icon.png" // Ganti dengan path ikon yang sesuai
            );

            if (confirmed) {
                createShipmentDTO(); // Panggil metode baru untuk membuat DTO
                saveClicked = true;
                closeModal(event);
            }
        } catch (IOException e) {
            System.out.println("error");
        }
    }

    private void createShipmentDTO() {
        String destination = alamatField.getText();
        String senderName = namaPengirimField.getText();
        String recipientName = namaPenerimaField.getText();
        String senderPhone = nomorPengirimField.getText();
        String recipientPhone = nomorPenerimaField.getText();
        Courier selectedCourier = courierComboBox.getValue();

        List<String> selectedParcelIds = selectedParcelsData.stream()
                .map(Parcel::getId)
                .collect(Collectors.toList());

        // Buat DTO baru. Tipe & kode shipment tidak diubah, jadi bisa null atau diambil dari objek asli jika perlu
        this.editedShipmentDTO = new ShipmentDTO(
                destination,
                null, // Tipe tidak diubah di form edit ini
                senderName,
                senderPhone,
                recipientName,
                recipientPhone,
                selectedParcelIds,
                null, // shipmentCode tidak diubah
                selectedCourier.getId()
        );
    }

    public ShipmentDTO getEditedShipmentDTO() {
        return editedShipmentDTO;
    }

    public String getShipmentId() {
        return this.shipmentId;
    }

//    private void updateShipmentObject() throws ShipmentException {
//        // ... (Logika untuk update objek shipment tetap sama)
//        if (shipmentBeingEdited == null) return;
//        shipmentBeingEdited.setDestination(alamatField.getText());
//        shipmentBeingEdited.setSenderName(namaPengirimField.getText());
//        shipmentBeingEdited.setRecipientName(namaPenerimaField.getText());
//        shipmentBeingEdited.setSenderPhone(nomorPengirimField.getText());
//        shipmentBeingEdited.setRecipientPhone(nomorPenerimaField.getText());
//        shipmentBeingEdited.assignCourier(courierComboBox.getValue());
//        List<Parcel> parcelsToRemove = new ArrayList<>(shipmentBeingEdited.getParcels());
//        parcelsToRemove.removeAll(selectedParcelsData);
//        for(Parcel p : parcelsToRemove) shipmentBeingEdited.removeParcel(p);
//        List<Parcel> parcelsToAdd = new ArrayList<>(selectedParcelsData);
//        parcelsToAdd.removeAll(shipmentBeingEdited.getParcels());
//        for(Parcel p : parcelsToAdd) shipmentBeingEdited.addParcel(p);
//        shipmentBeingEdited.validate();
//    }

    private boolean validateInput() {
        if (alamatField.getText().trim().isEmpty() ||
                namaPengirimField.getText().trim().isEmpty() ||
                namaPenerimaField.getText().trim().isEmpty() ||
                nomorPengirimField.getText().trim().isEmpty() ||
                nomorPenerimaField.getText().trim().isEmpty() ||
                courierComboBox.getValue() == null) {

            showAlert(Alert.AlertType.WARNING, "Form Tidak Lengkap", "Semua field data pengiriman dan kurir harus diisi.");
            return false;
        }
        return true;
    }

    // ====================================================================
    // BAGIAN YANG BERUBAH ADA DI SINI
    // ====================================================================
    private boolean showConfirmationModal(String title, String message, String iconPath) throws IOException {

        System.out.println("showconfirmeditmod");
        // Path FXML diubah sesuai instruksi Anda
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/EditConfirmationModal.fxml"));
        Parent confirmationRoot = loader.load();

        // Asumsi EditConfirmationModalController memiliki metode yang sama dengan AddConfirmationModalController
        // Jika nama controllernya berbeda, sesuaikan di sini.
        EditConfirmationModalController controller = loader.getController();
        controller.setDialogData(title, message, iconPath);

        Stage confirmationStage = new Stage();
        confirmationStage.initModality(Modality.APPLICATION_MODAL);
        confirmationStage.initOwner((Stage) dialogRoot.getScene().getWindow());
        confirmationStage.initStyle(StageStyle.TRANSPARENT);

        Scene confirmationScene = new Scene(confirmationRoot);
        confirmationScene.setFill(null);
        confirmationStage.setScene(confirmationScene);

        controller.setStage(confirmationStage);
        confirmationStage.showAndWait();

        return controller.isConfirmed();
    }

    // --- Helper Methods Lainnya (Tetap Sama) ---
    public boolean isSaveClicked() { return saveClicked; }
    @FXML private void handleClose(ActionEvent event) { closeModal(event); }
    private void closeModal(ActionEvent event){ Stage stage = (Stage) ((Node)event.getSource()).getScene().getWindow(); stage.close(); }
    private void showAlert(Alert.AlertType type, String title, String content) { /* ... sama ... */ }
    private void addParcelToSelectedUI(Parcel parcel) { /* ... sama ... */ }
    private void setupComboBoxConverters() { /* ... sama ... */ }
}