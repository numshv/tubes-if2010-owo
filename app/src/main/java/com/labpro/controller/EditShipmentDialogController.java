package com.labpro.controller; // Adjust to your package

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EditShipmentDialogController implements Initializable {

    @FXML private Button closeButton;
    @FXML private Label dialogTitleLabel; // Assuming your title Label has fx:id="dialogTitleLabel"
    // Or change "Edit Pengiriman" directly in FXML
    @FXML private ComboBox<String> tipeComboBox;
    @FXML private ComboBox<String> courierComboBox;
    @FXML private TextField alamatField;
    @FXML private TextField namaPengirimField;
    @FXML private TextField namaPenerimaField;
    @FXML private TextField nomorPengirimField;
    @FXML private TextField nomorPenerimaField;
    @FXML private FlowPane selectedParcelsFlowPane;
    @FXML private ComboBox<String> chooseParcelComboBox;
    @FXML private Button saveButton;

    private ShipmentManagementController.Shipment shipmentBeingEdited;
    private boolean saveClicked = false;

    private ObservableList<String> availableParcels = FXCollections.observableArrayList();
    private ObservableList<String> selectedParcelsData = FXCollections.observableArrayList(); // Data model for selected parcel IDs

    // To store original values for TextFields to manage the "clear on click" behavior
    private Map<TextField, String> originalTextFieldValues = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Populate ComboBoxes with options
        tipeComboBox.setItems(FXCollections.observableArrayList("Domestik", "Internasional"));
        courierComboBox.setItems(FXCollections.observableArrayList("JNE Express", "SiCepat", "Ninja Van", "Kurir Internal")); // Example couriers

        // Populate available parcels for 'chooseParcelComboBox' (dummy data)
        availableParcels.addAll("Parcel ID#A001", "Parcel ID#A002", "Parcel ID#A003", "Parcel ID#B001", "Parcel ID#B002", "Parcel ID#C001");
        chooseParcelComboBox.setItems(availableParcels);

        chooseParcelComboBox.setOnAction(event -> {
            String selectedParcelId = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selectedParcelId != null && !selectedParcelsData.contains(selectedParcelId)) {
                addParcelToSelectedUI(selectedParcelId);
                selectedParcelsData.add(selectedParcelId);
                // Optionally remove from availableParcels or disable if it can only be added once
                chooseParcelComboBox.getSelectionModel().clearSelection();
            }
        });
    }

    public void setShipmentToEdit(ShipmentManagementController.Shipment shipment) {
        this.shipmentBeingEdited = shipment;

        // Populate ComboBoxes
        tipeComboBox.setValue(shipment.getTipe());
        if (shipment.getKurir() != null) {
            courierComboBox.setValue(shipment.getKurir().getNama());
        } else {
            courierComboBox.getSelectionModel().clearSelection();
        }

        // Populate TextFields and set up "clear on click" behavior
        setupEditableField(alamatField, shipment.getAlamat());
        setupEditableField(namaPengirimField, shipment.getNamaPengirim());
        setupEditableField(namaPenerimaField, shipment.getNamaPenerima());
        setupEditableField(nomorPengirimField, shipment.getNomorPengirim());
        setupEditableField(nomorPenerimaField, shipment.getNomorPenerima());

        // Populate selected parcels
        selectedParcelsFlowPane.getChildren().clear();
        selectedParcelsData.clear();
        if (shipment.getParcels() != null) {
            for (ShipmentManagementController.Parcel p : shipment.getParcels()) {
                addParcelToSelectedUI(p.getId());
                selectedParcelsData.add(p.getId());
            }
        }
    }

    private void setupEditableField(TextField textField, String currentValue) {
        if (textField == null) return; // Guard against null FXML fields
        String valueToSet = (currentValue == null) ? "" : currentValue;
        originalTextFieldValues.put(textField, valueToSet);
        textField.setText(valueToSet);

        textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (isNowFocused) {
                // When field gains focus, if its text is the original value, clear it.
                if (textField.getText().equals(originalTextFieldValues.get(textField))) {
                    textField.setText("");
                }
            } else {
                // When field loses focus, if it's empty, restore the original value.
                if (textField.getText().isEmpty()) {
                    textField.setText(originalTextFieldValues.get(textField));
                }
            }
        });
    }

    private void addParcelToSelectedUI(String parcelId) {
        Label parcelTag = new Label(parcelId);
        parcelTag.getStyleClass().add("parcel-tag");

        Button removeTagButton = new Button("x");
        removeTagButton.getStyleClass().add("remove-parcel-tag-button"); // Style this button
        removeTagButton.setOnAction(e -> {
            selectedParcelsFlowPane.getChildren().remove(parcelTag.getParent()); // Assuming tag is in an HBox with button
            selectedParcelsData.remove(parcelId);
        });

        // Simple tag, can be enhanced with a remove button per tag
        HBox tagContainer = new HBox(5, parcelTag, removeTagButton); // Add spacing
        tagContainer.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        selectedParcelsFlowPane.getChildren().add(tagContainer);
    }


    @FXML
    private void handleSaveAction() {
        if (shipmentBeingEdited == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak ada data shipment untuk diedit.");
            return;
        }

        // Retrieve values, considering the "clear on click" behavior
        // If a field is empty after editing, it means the user wants to clear it (if allowed by your validation)
        // or if the focus-lost logic restored it, getText() will give the original.
        String tipe = tipeComboBox.getValue();
        String courierName = courierComboBox.getValue();
        String alamat = alamatField.getText();
        String namaPengirim = namaPengirimField.getText();
        String namaPenerima = namaPenerimaField.getText();
        String nomorPengirim = nomorPengirimField.getText();
        String nomorPenerima = nomorPenerimaField.getText();

        // Basic Validation
        if (tipe == null || tipe.isEmpty() || alamat.isEmpty() || namaPengirim.isEmpty() || namaPenerima.isEmpty() || nomorPengirim.isEmpty() || nomorPenerima.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Mohon isi semua field yang wajib diisi (Tipe, Alamat, Nama, Nomor).");
            return;
        }

//        // Update the existing shipment object
//        shipmentBeingEdited.setTipe(tipe);
//        shipmentBeingEdited.setAlamat(alamat);
//        shipmentBeingEdited.setNamaPengirim(namaPengirim);
//        shipmentBeingEdited.setNamaPenerima(namaPenerima);
//        shipmentBeingEdited.setNomorPengirim(nomorPengirim);
//        shipmentBeingEdited.setNomorPenerima(nomorPenerima);
//
//        if (courierName != null && !courierName.isEmpty()) {
//            shipmentBeingEdited.setKurir(new ShipmentManagementController.Kurir(courierName));
//        } else {
//            shipmentBeingEdited.setKurir(new ShipmentManagementController.Kurir("Belum Ditentukan")); // Or handle as error
//        }
//
//        List<ShipmentManagementController.Parcel> updatedParcels = new ArrayList<>();
//        for (String parcelId : selectedParcelsData) {
//            updatedParcels.add(new ShipmentManagementController.Parcel(parcelId)); // Assumes Parcel(String id) constructor
//        }
//        shipmentBeingEdited.setParcels(updatedParcels);

        // Update modification date
        shipmentBeingEdited.setTglDiperbarui(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        // Note: Shipment class needs setTglDiperbarui if you want to call it.
        // Or, this logic could be in ShipmentManagementController after dialog closes.

        saveClicked = true;
        handleClose();
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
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