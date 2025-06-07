package com.labpro.controller; // Sesuaikan dengan paket Anda

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.datastore.DataStore;
import com.labpro.exception.ShipmentException;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.DomesticShipment;
import com.labpro.model.entity.InternationalShipment;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.Gender;
import com.labpro.model.enums.ShipmentType;
import com.labpro.repository.ShipmentRepository;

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
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.StringConverter;

public class AddShipmentDialogController implements Initializable {

    @FXML private Button closeButton;
    @FXML private ComboBox<ShipmentType> tipeComboBox;
    @FXML private ComboBox<Courier> courierComboBox;
    @FXML private TextField namaPengirimField;
    @FXML private TextField namaPenerimaField;
    @FXML private TextField nomorPengirimField;
    @FXML private TextField nomorPenerimaField;
    @FXML private TextField destinationField;
    @FXML private TextField shipmentCodeField; // Untuk kode negara/provinsi
    @FXML private VBox shipmentCodeBox; // VBox untuk menampung label dan field kode
    @FXML private Label shipmentCodeLabel; // Label untuk kode
    @FXML private FlowPane selectedParcelsFlowPane;
    @FXML private ComboBox<Parcel> chooseParcelComboBox; // Untuk memilih parcel yang akan ditambahkan
    @FXML private Button addButtonDialog;
    private Shipment newShipment = null;
    @FXML private AnchorPane dialogRoot;

    // Untuk menyimpan data parcel yang tersedia untuk dipilih
    private ObservableList<Parcel> availableParcels = FXCollections.observableArrayList();
    // Untuk menyimpan parcel yang sudah dipilih
    private ObservableList<Parcel> selectedParcels = FXCollections.observableArrayList();
    private ObservableList<Courier> availableCouriers = FXCollections.observableArrayList();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Isi ComboBox Tipe dengan nilai dari enum
        tipeComboBox.setItems(FXCollections.observableArrayList(ShipmentType.values()));
        tipeComboBox.setConverter(new StringConverter<ShipmentType>() {
            @Override
            public String toString(ShipmentType type) {
                return type == null ? "" : type.getDisplayName();
            }
            @Override
            public ShipmentType fromString(String string) {
                return null;
            }
        });

        // Listener untuk menampilkan/menyembunyikan field kode negara/provinsi
        tipeComboBox.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            if (newValue == ShipmentType.DOMESTIC) {
                shipmentCodeLabel.setText("Kode Provinsi (3 huruf)");
                shipmentCodeField.setPromptText("Contoh: JBR");
                shipmentCodeBox.setVisible(true);
                shipmentCodeBox.setManaged(true);
            } else if (newValue == ShipmentType.INTERNATIONAL) {
                shipmentCodeLabel.setText("Kode Negara (2 huruf)");
                shipmentCodeField.setPromptText("Contoh: US");
                shipmentCodeBox.setVisible(true);
                shipmentCodeBox.setManaged(true);
            } else {
                shipmentCodeBox.setVisible(false);
                shipmentCodeBox.setManaged(false);
            }
        });

        // Konfigurasi bagaimana objek Courier ditampilkan di ComboBox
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

        // Konfigurasi bagaimana objek Parcel ditampilkan di ComboBox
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

        // Listener untuk ComboBox pilih parcel
        chooseParcelComboBox.setOnAction(event -> {
            Parcel selected = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addParcelToSelected(selected);
                chooseParcelComboBox.getSelectionModel().clearSelection();
                availableParcels.remove(selected); // Hapus dari pilihan
            }
        });

        // DUMMY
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

    public Shipment getNewShipment() {
        return this.newShipment;
    }

    private void addParcelToSelected(Parcel parcel) {
        if (!selectedParcels.contains(parcel)) {
            selectedParcels.add(parcel);

            Label parcelTag = new Label(parcel.getId().substring(0, 8) + "..."); // Tampilkan ID yang lebih pendek
            parcelTag.getStyleClass().add("parcel-tag");

            Button removeBtn = new Button("x");
            removeBtn.getStyleClass().add("parcel-tag-remove-button");
            removeBtn.setOnAction(e -> removeParcelFromSelected(parcel, (HBox) removeBtn.getParent()));

            HBox tagView = new HBox(5, parcelTag, removeBtn);
            tagView.setAlignment(javafx.geometry.Pos.CENTER);

            selectedParcelsFlowPane.getChildren().add(tagView);
        }
    }

    private void removeParcelFromSelected(Parcel parcel, HBox tagView) {
        selectedParcels.remove(parcel);
        selectedParcelsFlowPane.getChildren().remove(tagView);
        availableParcels.add(parcel); // Kembalikan ke daftar pilihan
    }

//    // Anda bisa memanggil ini dari luar jika ada list parcel yang sudah ada untuk diedit
//    public void setSelectedParcels(List<String> parcelIds) {
//        selectedParcelsFlowPane.getChildren().clear();
//        selectedParcels.clear();
//        for (String id : parcelIds) {
//            addParcelToSelected(id);
//        }
//    }


    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleAddAction(ActionEvent event) {
        if (!validateInput()) {
            return; // Hentikan jika validasi gagal
        }

        try {
            // Tampilkan modal konfirmasi
            boolean confirmed = showConfirmationModal(
                    "Confirm New Shipment",
                    "Are you sure you want to add this shipment?",
                    "/assets/icons/add_plus_icon_green.png" // Ganti dengan path ikon Anda
            );

            // Hanya jika pengguna menekan "Confirm"
            if (confirmed) {
                System.out.println("Shipment addition confirmed by user.");

                String destination = destinationField.getText();
                String senderName = namaPengirimField.getText();
                String senderPhone = nomorPengirimField.getText();
                String recipientName = namaPenerimaField.getText();
                String recipientPhone = nomorPenerimaField.getText();
                String shipmentCode = shipmentCodeField.getText();
                ShipmentType type = tipeComboBox.getValue();
                Courier assignedCourier = courierComboBox.getValue();

                Shipment shipment;
                if (type == ShipmentType.DOMESTIC) {
                    shipment = new DomesticShipment(destination, senderName, senderPhone, recipientName, recipientPhone, shipmentCode);
                } else {
                    shipment = new InternationalShipment(destination, senderName, senderPhone, recipientName, recipientPhone, shipmentCode);
                }

                for (Parcel p : selectedParcels) {
                    shipment.addParcel(p);
                }
                shipment.assignCourier(assignedCourier);

                this.newShipment = shipment; // Simpan hasil
                closeModal(event); // Tutup dialog utama
            } else {
                System.out.println("Shipment addition cancelled by user.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load confirmation dialog.");
        } catch (ShipmentException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Creation Error", "Failed to create shipment: " + e.getMessage());
        }
    }

    private boolean validateInput() {
        if (tipeComboBox.getValue() == null ||
                courierComboBox.getValue() == null ||
                namaPengirimField.getText().trim().isEmpty() ||
                namaPenerimaField.getText().trim().isEmpty() ||
                nomorPengirimField.getText().trim().isEmpty() ||
                nomorPenerimaField.getText().trim().isEmpty() ||
                destinationField.getText().trim().isEmpty() ||
                shipmentCodeField.getText().trim().isEmpty() ||
                selectedParcels.isEmpty()) {

            showAlert(Alert.AlertType.WARNING, "Incomplete Form", "Please fill in all fields and select at least one parcel.");
            return false;
        }
        // Tambahkan validasi lain jika perlu (misal, format nomor telepon)
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private boolean showConfirmationModal(String title, String message, String iconPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/AddConfirmationModal.fxml"));
        Parent confirmationRoot = loader.load();

        AddConfirmationModalController controller = loader.getController();
        controller.setDialogData(title, message, iconPath);

        Stage confirmationStage = new Stage();
        confirmationStage.initModality(Modality.APPLICATION_MODAL);
        // Set owner ke stage dari dialog "Add Shipment" saat ini
        confirmationStage.initOwner((Stage) dialogRoot.getScene().getWindow());
        confirmationStage.initStyle(StageStyle.TRANSPARENT);

        Scene confirmationScene = new Scene(confirmationRoot);
        confirmationScene.setFill(null);
        confirmationStage.setScene(confirmationScene);

        controller.setStage(confirmationStage);
        confirmationStage.showAndWait();

        return controller.isConfirmed();
    }

    @FXML
    void handleClose(ActionEvent event) {
        closeModal(event);
    }

    // KUNCI 4: Metode closeModal dibuat lebih umum
    private void closeModal(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

}