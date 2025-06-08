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
import javafx.geometry.Pos;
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

    // Changed: Use the same structure as AddShipmentDialogController
    private ObservableList<Parcel> availableParcels = FXCollections.observableArrayList();
    private ObservableList<Parcel> selectedParcels = FXCollections.observableArrayList(); // Renamed for consistency
    private ObservableList<Courier> availableCouriers = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupComboBoxConverters();

        // Make the dropdown visible and functional like in AddShipmentDialogController
        chooseParcelComboBox.setVisible(true);
        chooseParcelComboBox.setManaged(true);

        // Add the same event handler as in AddShipmentDialogController
        chooseParcelComboBox.setOnAction(event -> {
            Parcel selected = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addParcelToSelected(selected);
                chooseParcelComboBox.getSelectionModel().clearSelection();
                availableParcels.remove(selected); // Remove from available choices
            }
        });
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

        // Fill all form fields from original shipment object
        alamatField.setText(shipment.getDestination());
        namaPengirimField.setText(shipment.getSenderName());
        namaPenerimaField.setText(shipment.getRecipientName());
        nomorPengirimField.setText(shipment.getSenderPhone());
        nomorPenerimaField.setText(shipment.getRecipientPhone());

        // Fill and set ComboBox Courier values
        this.availableCouriers.setAll(allCouriers);
        courierComboBox.setItems(this.availableCouriers);
        if (shipment.getAssignedCourier() != null) {
            courierComboBox.setValue(shipment.getAssignedCourier());
        }

        // Clear and setup selected parcels like in AddShipmentDialogController
        selectedParcelsFlowPane.getChildren().clear();
        selectedParcels.clear();

        // Add current shipment parcels to selected parcels with remove buttons
        for (Parcel parcel : shipment.getParcels()) {
            selectedParcels.add(parcel);
            addParcelToSelectedUI(parcel);
        }

        // Setup available parcels dropdown: only unassigned parcels (exclude current shipment parcels)
        this.availableParcels.setAll(allUnassignedParcels);
        chooseParcelComboBox.setItems(this.availableParcels);
    }

    // New method: Same as in AddShipmentDialogController
    private void addParcelToSelected(Parcel parcel) {
        if (!selectedParcels.contains(parcel)) {
            selectedParcels.add(parcel);
            addParcelToSelectedUI(parcel);
        }
    }

    // New method: Create UI for selected parcel with remove button (like AddShipmentDialogController)
    private void addParcelToSelectedUI(Parcel parcel) {
        Label parcelTag = new Label(parcel.getId().substring(0, 8) + "..."); // Show shorter ID
        parcelTag.getStyleClass().add("parcel-tag");

        Button removeBtn = new Button("x");
        removeBtn.getStyleClass().add("parcel-tag-remove-button");
        removeBtn.setOnAction(e -> removeParcelFromSelected(parcel, (HBox) removeBtn.getParent()));

        HBox tagView = new HBox(5, parcelTag, removeBtn);
        tagView.setAlignment(javafx.geometry.Pos.CENTER);

        selectedParcelsFlowPane.getChildren().add(tagView);
    }

    // New method: Remove parcel from selected list (like AddShipmentDialogController)
    private void removeParcelFromSelected(Parcel parcel, HBox tagView) {
        selectedParcels.remove(parcel);
        selectedParcelsFlowPane.getChildren().remove(tagView);
        availableParcels.add(parcel); // Return to available choices
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
        System.out.println("clicked save");
        if (!validateInput()) {
            System.out.println("!validation");
            return;
        }

        try {
            boolean confirmed = showConfirmationModal(
                    "Konfirmasi Perubahan",
                    "Anda yakin ingin menyimpan perubahan pada shipment ini?",
                    "/assets/edit_confirm_icon.png" // Replace with appropriate icon path
            );

            if (confirmed) {
                createShipmentDTO(); // Call new method to create DTO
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

        // Changed: Use selectedParcels instead of selectedParcelsData
        List<String> selectedParcelIds = selectedParcels.stream()
                .map(Parcel::getId)
                .collect(Collectors.toList());

        // Create new DTO. Type & shipment code are not changed, so can be null or taken from original object if needed
        this.editedShipmentDTO = new ShipmentDTO(
                destination,
                null, // Type is not changed in this edit form
                senderName,
                senderPhone,
                recipientName,
                recipientPhone,
                selectedParcelIds,
                null, // shipmentCode is not changed
                selectedCourier.getId()
        );
    }

    public ShipmentDTO getEditedShipmentDTO() {
        return editedShipmentDTO;
    }

    public String getShipmentId() {
        return this.shipmentId;
    }

    private boolean validateInput() {
        if (alamatField.getText().trim().isEmpty() ||
                namaPengirimField.getText().trim().isEmpty() ||
                namaPenerimaField.getText().trim().isEmpty() ||
                nomorPengirimField.getText().trim().isEmpty() ||
                nomorPenerimaField.getText().trim().isEmpty() ||
                courierComboBox.getValue() == null ||
                selectedParcels.isEmpty()) { // Added validation for selected parcels

            showAlert(Alert.AlertType.WARNING, "Form Tidak Lengkap", "Semua field data pengiriman, kurir, dan minimal satu parcel harus diisi.");
            return false;
        }
        return true;
    }

    private boolean showConfirmationModal(String title, String message, String iconPath) throws IOException {
        System.out.println("showconfirmeditmod");
        // FXML path changed according to your instructions
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/EditConfirmationModal.fxml"));
        Parent confirmationRoot = loader.load();

        // Assume EditConfirmationModalController has the same methods as AddConfirmationModalController
        // If the controller name is different, adjust here.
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

    private void setupComboBoxConverters() {
        // Configure how Courier objects are displayed in ComboBox
        courierComboBox.setConverter(new StringConverter<Courier>() {
            @Override
            public String toString(Courier courier) {
                return courier == null ? "" : courier.getName();
            }
            @Override
            public Courier fromString(String string) {
                return null;
            }
        });

        // Configure how Parcel objects are displayed in ComboBox
        chooseParcelComboBox.setConverter(new StringConverter<Parcel>() {
            @Override
            public String toString(Parcel parcel) {
                return parcel == null ? "" : "ID: " + parcel.getId() + " (" + parcel.getItemType() + ")";
            }
            @Override
            public Parcel fromString(String string) {
                return null;
            }
        });
    }

    // --- Helper Methods ---
    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleClose(ActionEvent event) {
        closeModal(event);
    }

    private void closeModal(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}