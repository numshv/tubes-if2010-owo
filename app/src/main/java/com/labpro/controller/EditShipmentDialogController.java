package com.labpro.controller; // Adjust to your package

import com.labpro.exception.ShipmentException;
import com.labpro.model.entity.*;
import com.labpro.model.enums.*;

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
import javafx.util.StringConverter;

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
    private Map<TextField, String> originalTextFieldValues = new HashMap<>();
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Konfigurasi ComboBox untuk menampilkan nama Courier, bukan objeknya
        courierComboBox.setConverter(new StringConverter<Courier>() {
            @Override
            public String toString(Courier courier) {
                return courier == null ? "" : courier.getName();
            }
            @Override
            public Courier fromString(String string) { return null; }
        });

        // Konfigurasi ComboBox untuk menampilkan ID dan tipe Parcel
        chooseParcelComboBox.setConverter(new StringConverter<Parcel>() {
            @Override
            public String toString(Parcel parcel) {
                return parcel == null ? "" : "ID: " + parcel.getId().substring(0, 8) + "... (" + parcel.getItemType() + ")";
            }
            @Override
            public Parcel fromString(String string) { return null; }
        });

        // Aksi saat parcel baru dipilih untuk ditambahkan
        chooseParcelComboBox.setOnAction(event -> {
            Parcel selectedParcel = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selectedParcel != null && !selectedParcelsData.contains(selectedParcel)) {
                addParcelToSelectedUI(selectedParcel);
                selectedParcelsData.add(selectedParcel);
                availableParcels.remove(selectedParcel);
                chooseParcelComboBox.getSelectionModel().clearSelection();
            }
        });
    }

    public void setShipmentToEdit(Shipment shipment, List<Courier> allCouriers, List<Parcel> allParcels) {
        this.shipmentBeingEdited = shipment;

        dialogTitleLabel.setText("Edit Shipment: " + shipment.getNoResi());

        // Isi field dengan data dari shipment yang ada
        alamatField.setText(shipment.getDestination());
        namaPengirimField.setText(shipment.getSenderName());
        namaPenerimaField.setText(shipment.getRecipientName());
        nomorPengirimField.setText(shipment.getSenderPhone());
        nomorPenerimaField.setText(shipment.getRecipientPhone());

        // Atur ComboBox Kurir
        this.availableCouriers.setAll(allCouriers);
        courierComboBox.setItems(this.availableCouriers);
        courierComboBox.setValue(shipment.getAssignedCourier());

        // Atur Parcel yang bisa dipilih (hanya yang belum terasosiasi)
        this.availableParcels.clear();
        for (Parcel p : allParcels) {
            if (!p.isAssigned() || p.getAssociatedShipment().equals(shipment)) {
                this.availableParcels.add(p);
            }
        }
        chooseParcelComboBox.setItems(this.availableParcels);

        // Tampilkan Parcel yang sudah ada di shipment ini
        selectedParcelsFlowPane.getChildren().clear();
        selectedParcelsData.setAll(shipment.getParcels());
        for (Parcel p : selectedParcelsData) {
            addParcelToSelectedUI(p);
            this.availableParcels.remove(p); // Hapus dari pilihan yang tersedia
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

    private void addParcelToSelectedUI(Parcel parcel) {
        Label parcelTag = new Label(parcel.getId().substring(0, 8));
        parcelTag.getStyleClass().add("parcel-tag");

        Button removeBtn = new Button("x");
        removeBtn.getStyleClass().add("parcel-tag-remove-button");
        HBox tagView = new HBox(5, parcelTag, removeBtn);
        tagView.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        removeBtn.setOnAction(e -> {
            selectedParcelsFlowPane.getChildren().remove(tagView);
            selectedParcelsData.remove(parcel);
            availableParcels.add(parcel); // Kembalikan ke pilihan
        });

        selectedParcelsFlowPane.getChildren().add(tagView);
    }


    @FXML
    private void handleSaveAction() {
        if (shipmentBeingEdited == null) {
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak ada data shipment untuk disimpan.");
            return;
        }

        // << PERBAIKAN 3: Logika update objek asli, bukan membuat yang baru >>
        try {
            // Update properti dari objek shipment yang sudah ada
            shipmentBeingEdited.setDestination(alamatField.getText());
            shipmentBeingEdited.setSenderName(namaPengirimField.getText());
            shipmentBeingEdited.setRecipientName(namaPenerimaField.getText());
            shipmentBeingEdited.setSenderPhone(nomorPengirimField.getText());
            shipmentBeingEdited.setRecipientPhone(nomorPenerimaField.getText());
            shipmentBeingEdited.assignCourier(courierComboBox.getValue());

            // Sinkronkan daftar parcel
            // Hapus parcel yang tidak lagi ada di UI dari shipment
            List<Parcel> parcelsToRemove = new ArrayList<>();
            for (Parcel p : shipmentBeingEdited.getParcels()) {
                if (!selectedParcelsData.contains(p)) {
                    parcelsToRemove.add(p);
                }
            }
            for (Parcel p : parcelsToRemove) {
                shipmentBeingEdited.removeParcel(p);
            }

            // Tambahkan parcel baru yang ada di UI ke shipment
            for (Parcel p : selectedParcelsData) {
                if (!shipmentBeingEdited.getParcels().contains(p)) {
                    shipmentBeingEdited.addParcel(p);
                }
            }

            // Panggil validasi untuk memastikan data yang diubah valid
            shipmentBeingEdited.validate();

            saveClicked = true;
            handleClose();

        } catch (IllegalArgumentException | ShipmentException e) {
            // Tangkap error validasi dari setter atau validate()
            showAlert(Alert.AlertType.ERROR, "Data Tidak Valid", e.getMessage());
        }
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