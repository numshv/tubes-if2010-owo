package com.labpro.controller; // Sesuaikan dengan paket Anda

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import com.labpro.dto.ShipmentDTO;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.CustomsInformation;
import com.labpro.model.entity.Parcel;
import com.labpro.model.enums.ShipmentType;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.StringConverter;
import javafx.util.converter.NumberStringConverter;

public class AddShipmentDialogController implements Initializable {


    @FXML private HBox internationalFieldsBox;
    @FXML private TextField taxField;
    @FXML private Button chooseFileButton;
    @FXML private Label selectedFileNameLabel;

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
    private ShipmentDTO newShipment = null;
    @FXML private AnchorPane dialogRoot;

    private ObservableList<Parcel> availableParcels = FXCollections.observableArrayList();
    private ObservableList<Parcel> selectedParcels = FXCollections.observableArrayList();
    private ObservableList<Courier> availableCouriers = FXCollections.observableArrayList();
    private File selectedFile;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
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

        tipeComboBox.getSelectionModel().selectedItemProperty().addListener((options, oldValue, newValue) -> {
            // Sembunyikan semua field dinamis terlebih dahulu
            shipmentCodeBox.setVisible(false);
            shipmentCodeBox.setManaged(false);
            internationalFieldsBox.setVisible(false);
            internationalFieldsBox.setManaged(false);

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
                internationalFieldsBox.setVisible(true);
                internationalFieldsBox.setManaged(true);
            }
            Stage stage = (Stage) dialogRoot.getScene().getWindow();
            if (stage != null) {
                stage.sizeToScene();
            }
        });

        taxField.setTextFormatter(new TextFormatter<>(new NumberStringConverter()));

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

        chooseParcelComboBox.setOnAction(event -> {
            Parcel selected = chooseParcelComboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addParcelToSelected(selected);
                chooseParcelComboBox.getSelectionModel().clearSelection();
                availableParcels.remove(selected); // Hapus dari pilihan
            }
        });

    }

    @FXML
    private void handleChooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Dokumen PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showOpenDialog(chooseFileButton.getScene().getWindow());
        if (file != null) {
            this.selectedFile = file;
            selectedFileNameLabel.setText(file.getName());
        }
    }

    private String saveFile(File file) throws IOException {
        if (file == null) return null;

        Path destinationFolder = Paths.get("src/main/resources/files");
        if (!Files.exists(destinationFolder)) {
            Files.createDirectories(destinationFolder);
        }

        String fileName = System.currentTimeMillis() + "_" + file.getName();
        Path destinationPath = destinationFolder.resolve(fileName);

        Files.copy(file.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

        return destinationPath.toString(); // Mengembalikan path relatif sebagai string
    }

    public void setAvailableData(List<Courier> couriers, List<Parcel> unassignedParcels) {
        this.availableCouriers.setAll(couriers);
        courierComboBox.setItems(this.availableCouriers);

        this.availableParcels.setAll(new ArrayList<>(unassignedParcels));
        chooseParcelComboBox.setItems(this.availableParcels);
    }

    public ShipmentDTO getNewShipment() {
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


    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleAddAction(ActionEvent event) {
        if (!validateInput()) {
            return;
        }

        try {
            boolean confirmed = showConfirmationModal(
                    "Confirm New Shipment",
                    "Are you sure you want to add this shipment?",
                    "/assets/icons/add_plus_icon_green.png" // Ganti dengan path ikon Anda
            );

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

                List<String> selectedParcelIds = selectedParcels.stream()
                        .map(Parcel::getId)
                        .collect(Collectors.toList());

                CustomsInformation customsInfo = null;
                if (type == ShipmentType.INTERNATIONAL) {
                    String filePath = saveFile(selectedFile);
                    String taxValue = taxField.getText();
                    customsInfo = new CustomsInformation(taxValue, filePath);
                }

                this.newShipment = new ShipmentDTO(
                        destination,
                        type,
                        senderName,
                        senderPhone,
                        recipientName,
                        recipientPhone,
                        selectedParcelIds,
                        shipmentCode,
                        assignedCourier.getId(),
                        customsInfo
                );
                closeModal(event);

            } else {
                System.out.println("Shipment addition cancelled by user.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load confirmation dialog.");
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
                (shipmentCodeBox.isVisible() && shipmentCodeField.getText().trim().isEmpty()) ||
                selectedParcels.isEmpty()) {

            showAlert(Alert.AlertType.WARNING, "Formulir Tidak Lengkap", "Harap isi semua field, pilih kurir, dan pilih minimal satu parsel.");
            return false;
        }

        if (destinationField.getText().trim().length() < 3) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Alamat tujuan minimal harus 3 karakter.");
            return false;
        }

        ShipmentType shipmentType = tipeComboBox.getValue();
        String shipmentCode = shipmentCodeField.getText().trim();

        if (shipmentType == ShipmentType.DOMESTIC) {
            if (!shipmentCode.matches("^[A-Z]{3}$")) {
                showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Kode Provinsi untuk pengiriman Domestik harus terdiri dari 3 huruf kapital (contoh: JBR).");
                return false;
            }
        } else if (shipmentType == ShipmentType.INTERNATIONAL) {
            if (!shipmentCode.matches("^[A-Z]{2}$")) {
                showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Kode Negara untuk pengiriman Internasional harus terdiri dari 2 huruf kapital (contoh: US).");
                return false;
            }
            if (taxField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Formulir Tidak Lengkap", "Harap isi field pajak.");
                return false;
            }
            try {
                Double.parseDouble(taxField.getText().trim());
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Pajak harus berupa angka.");
                return false;
            }
            if (selectedFile == null) {
                showAlert(Alert.AlertType.WARNING, "Formulir Tidak Lengkap", "Harap pilih dokumen pendukung.");
                return false;
            }
        }

        String phoneRegex = "\\d{10,13}";
        String senderPhone = nomorPengirimField.getText().trim();
        String recipientPhone = nomorPenerimaField.getText().trim();

        if (!senderPhone.matches(phoneRegex)) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Format nomor telepon pengirim tidak valid. Harap masukkan 10-13 digit angka.");
            return false;
        }

        if (!recipientPhone.matches(phoneRegex)) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Valid", "Format nomor telepon penerima tidak valid. Harap masukkan 10-13 digit angka.");
            return false;
        }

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

    private void closeModal(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

}