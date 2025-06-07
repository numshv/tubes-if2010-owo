package com.labpro.controller; // Sesuaikan dengan paket Anda

import com.labpro.datastore.DataStore;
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

    private Shipment shipmentBeingEdited;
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
        // ... (Logika untuk mengisi data ke form tetap sama)
        this.shipmentBeingEdited = shipment;
        dialogTitleLabel.setText("Edit Shipment: " + shipment.getNoResi());
        alamatField.setText(shipment.getDestination());
        namaPengirimField.setText(shipment.getSenderName());
        namaPenerimaField.setText(shipment.getRecipientName());
        nomorPengirimField.setText(shipment.getSenderPhone());
        nomorPenerimaField.setText(shipment.getRecipientPhone());
        this.availableCouriers.setAll(allCouriers);
        courierComboBox.setItems(this.availableCouriers);
        courierComboBox.setValue(shipment.getAssignedCourier());
        selectedParcelsFlowPane.getChildren().clear();
        selectedParcelsData.setAll(shipment.getParcels());
        for (Parcel p : selectedParcelsData) {
            addParcelToSelectedUI(p);
        }
        // this.availableParcels.clear();
        // this.availableParcels.addAll(allUnassignedParcels);
        // this.availableParcels.addAll(shipment.getParcels());
        chooseParcelComboBox.setItems(this.availableParcels);
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        if (!validateInput()) {
            return;
        }

        try {
            boolean confirmed = showConfirmationModal(
                    "Konfirmasi Perubahan",
                    "Anda yakin ingin menyimpan perubahan pada shipment ini?",
                    "/assets/icons/save_icon.png" // Ganti dengan path ikon yang sesuai
            );

            if (confirmed) {
                updateShipmentObject();
                saveClicked = true;
                closeModal(event);
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat dialog konfirmasi.");
            e.printStackTrace();
        } catch (ShipmentException e) {
            showAlert(Alert.AlertType.ERROR, "Data Tidak Valid", e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateShipmentObject() throws ShipmentException {
        // ... (Logika untuk update objek shipment tetap sama)
        if (shipmentBeingEdited == null) return;
        shipmentBeingEdited.setDestination(alamatField.getText());
        shipmentBeingEdited.setSenderName(namaPengirimField.getText());
        shipmentBeingEdited.setRecipientName(namaPenerimaField.getText());
        shipmentBeingEdited.setSenderPhone(nomorPengirimField.getText());
        shipmentBeingEdited.setRecipientPhone(nomorPenerimaField.getText());
        shipmentBeingEdited.assignCourier(courierComboBox.getValue());
        List<Parcel> parcelsToRemove = new ArrayList<>(shipmentBeingEdited.getParcels());
        parcelsToRemove.removeAll(selectedParcelsData);
        for(Parcel p : parcelsToRemove) shipmentBeingEdited.removeParcel(p);
        List<Parcel> parcelsToAdd = new ArrayList<>(selectedParcelsData);
        parcelsToAdd.removeAll(shipmentBeingEdited.getParcels());
        for(Parcel p : parcelsToAdd) shipmentBeingEdited.addParcel(p);
        shipmentBeingEdited.validate();
    }

    private boolean validateInput() {
        // ... (Logika validasi Anda tetap sama)
        if (alamatField.getText().trim().isEmpty() || courierComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Form Tidak Lengkap", "Alamat dan kurir harus diisi.");
            return false;
        }
        return true;
    }

    // ====================================================================
    // BAGIAN YANG BERUBAH ADA DI SINI
    // ====================================================================
    private boolean showConfirmationModal(String title, String message, String iconPath) throws IOException {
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