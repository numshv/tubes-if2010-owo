package com.labpro.controller; // Sesuaikan dengan struktur paket Anda

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.labpro.model.entity.*;
import com.labpro.model.enums.*;

public class ShipmentTrackingController implements Initializable {

    @FXML private Button backButton;
    @FXML private Label entryIdLabel;
    @FXML private Label pageTitle;


    @FXML private Label overallStatusLabel;
    @FXML private HBox progressBar;

    @FXML private Label kurirNameLabel;
    @FXML private Label pengirimNameLabel;
    @FXML private Label pengirimContactLabel;
    @FXML private Label penerimaNameLabel;
    @FXML private Label penerimaContactLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    // Kolom Tabel Parcel disesuaikan dengan field di kelas Parcel baru Anda
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDimensiColumn; // Akan dibentuk dari panjang, lebar, tinggi
    @FXML private TableColumn<Parcel, Double> parcelBeratColumn;   // Tipe data diubah ke Double
    @FXML private TableColumn<Parcel, String> parcelJenisColumn;
    @FXML private Button parcelPrevButton;
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelNextButton;

    @FXML private TableView<StatusLog> logStatusTable;
    @FXML private TableColumn<StatusLog, String> logDatetimeColumn;
    @FXML private TableColumn<StatusLog, String> logStatusColumn;
    @FXML private TableColumn<StatusLog, String> logPesanColumn; // Kolom pesan di FXML, tapi tidak ada di Map logStatus

    private MainViewController mainViewController; // Untuk navigasi kembali
    private Shipment currentShipment;
    private ObservableList<Parcel> allParcels = FXCollections.observableArrayList();

    private int parcelCurrentPage = 1;
    private final int parcelItemsPerPage = 3;

    private final List<ShipmentStatus> progressStepOrder = Arrays.asList(
            ShipmentStatus.WAITING_CONFIRMATION,
            ShipmentStatus.PROCESSING,
            ShipmentStatus.WAITING_COURIER,
            ShipmentStatus.SHIPPED,
            ShipmentStatus.ARRIVED
    );

    // Metode untuk injeksi MainViewController (untuk tombol kembali)
    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupParcelTableColumns();
        setupLogStatusTableColumns();
        updateParcelPagination();
    }

    public void initializeData(Shipment shipment) {
        this.currentShipment = shipment;
        if (shipment == null) {
            pageTitle.setText("Error");
            entryIdLabel.setText("Data pengiriman tidak ditemukan.");
            return;
        }

        // << PERBAIKAN 4: Mengisi UI dengan data asli dari objek Shipment >>
        pageTitle.setText("Tracking Pengiriman");
        entryIdLabel.setText("No. Resi: " + shipment.getNoResi()); // Tampilkan No. Resi

        Courier courier = shipment.getAssignedCourier();
        kurirNameLabel.setText(courier != null ? courier.getName() : "Belum Ditugaskan");

        pengirimNameLabel.setText(shipment.getSenderName());
        pengirimContactLabel.setText(shipment.getSenderPhone());
        penerimaNameLabel.setText(shipment.getRecipientName());
        penerimaContactLabel.setText(shipment.getRecipientPhone() + "\n" + shipment.getDestination());
        penerimaContactLabel.setWrapText(true);

        updateProgressBar(shipment.getStatus());
        overallStatusLabel.setText(determineOverallStatusMessage(shipment.getStatus()));

        loadParcelsFromShipment();
        loadStatusLogsFromShipment();
    }

    private String determineOverallStatusMessage(ShipmentStatus status) {
        if (status == null) return "Status tidak diketahui";
        switch (status) {
            case WAITING_CONFIRMATION: return "Menunggu Konfirmasi oleh Admin";
            case PROCESSING: return "Paket sedang diproses di gudang";
            case WAITING_COURIER: return "Menunggu penjemputan oleh kurir";
            case SHIPPED: return "Dalam perjalanan menuju tujuan";
            case ARRIVED: return "Paket telah tiba di tujuan";
            case FAILED: return "Pengiriman Gagal";
            default: return "Status dalam pembaruan";
        }
    }

    private void updateProgressBar(ShipmentStatus currentStatus) {
        progressBar.getChildren().clear();
        progressBar.getStyleClass().setAll("progress-bar-container");

        boolean isFailed = (currentStatus == ShipmentStatus.FAILED);

        StackPane stack = new StackPane();
        HBox.setHgrow(stack, Priority.ALWAYS);

        Region backgroundBar = new Region();
        backgroundBar.getStyleClass().add("progress-background-bar");

        Region foregroundBar = new Region();
        foregroundBar.getStyleClass().add("progress-foreground-bar");

        // Hapus HBox untuk dot
        // HBox dotsContainer = new HBox();
        // dotsContainer.getStyleClass().add("dots-container");
        // dotsContainer.setAlignment(Pos.CENTER_LEFT);
        StackPane.setAlignment(foregroundBar, Pos.CENTER_LEFT);
        HBox labelsContainer = new HBox();
        labelsContainer.getStyleClass().add("labels-container");

        // Modifikasi tumpukan, sekarang hanya ada 3 elemen
        stack.getChildren().addAll(backgroundBar, foregroundBar, labelsContainer);

        double progress = 0.0;
        int currentStatusIndex = progressStepOrder.indexOf(currentStatus);

        if (isFailed) {
            progress = 1.0;
            foregroundBar.getStyleClass().add("failed");
        } else if (currentStatusIndex != -1) {
            // Progres dihitung ke tengah step yang aktif
            progress = (double) (currentStatusIndex + 0.5) / progressStepOrder.size();
        }

        foregroundBar.maxWidthProperty().bind(backgroundBar.widthProperty().multiply(progress));

        for (int i = 0; i < progressStepOrder.size(); i++) {
            ShipmentStatus stepStatus = progressStepOrder.get(i);

            String labelText = stepStatus.getDisplayName().replace(" ", "\n");

            if (isFailed && i == progressStepOrder.size() - 1) {
                labelText = "Gagal";
            }

            Label label = new Label(labelText);
            label.getStyleClass().add("progress-label");

            if (!isFailed && i <= currentStatusIndex) {
                label.getStyleClass().add("completed");
                if (i == currentStatusIndex) {
                    label.getStyleClass().add("active");
                }
            } else if (isFailed) {
                label.getStyleClass().add("failed");
            }

            labelsContainer.getChildren().add(label);
        }

        progressBar.getChildren().add(stack);
    }

    private void setupParcelTableColumns() {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        parcelDimensiColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            if (parcel.getDimensions() != null) {
                return new SimpleStringProperty(String.format("%.1fx%.1fx%.1f",
                        parcel.getDimensions().getLength(),
                        parcel.getDimensions().getWidth(),
                        parcel.getDimensions().getHeight()));
            }
            return new SimpleStringProperty("N/A");
        });
        parcelBeratColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        parcelJenisColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
    }

    private void setupLogStatusTableColumns() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        logDatetimeColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTimestamp().format(formatter))
        );
        logStatusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().getDisplayName())
        );
        logPesanColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    private void loadParcelsFromShipment() {
        allParcels.clear();
        if (currentShipment != null && currentShipment.getParcels() != null) {
            allParcels.addAll(currentShipment.getParcels());
        }
        updateParcelTable();
        updateParcelPagination();
    }


    private void loadStatusLogsFromShipment() {
        if (currentShipment != null && currentShipment.getStatusLogs() != null) {
            logStatusTable.setItems(FXCollections.observableArrayList(currentShipment.getStatusLogs()));
        } else {
            logStatusTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void updateParcelTable() {
        int fromIndex = (parcelCurrentPage - 1) * parcelItemsPerPage;
        int toIndex = Math.min(fromIndex + parcelItemsPerPage, allParcels.size());

        if (fromIndex < allParcels.size()) {
            parcelTable.setItems(FXCollections.observableArrayList(allParcels.subList(fromIndex, toIndex)));
        } else {
            parcelTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void updateParcelPagination() {
        int totalItems = allParcels.size();
        int totalPages = (totalItems == 0) ? 1 : (int) Math.ceil((double) totalItems / parcelItemsPerPage);

        parcelPageLabel.setText(String.format("%d / %d", parcelCurrentPage, totalPages));
        parcelPrevButton.setDisable(parcelCurrentPage <= 1);
        parcelNextButton.setDisable(parcelCurrentPage >= totalPages);
    }

    @FXML
    private void handleParcelPrevPage() {
        if (parcelCurrentPage > 1) {
            parcelCurrentPage--;
            updateParcelTable();
            updateParcelPagination();
        }
    }

    @FXML
    private void handleParcelNextPage() {
        int totalPages = (allParcels.isEmpty()) ? 1 : (int) Math.ceil((double) allParcels.size() / parcelItemsPerPage);
        if (parcelCurrentPage < totalPages) {
            parcelCurrentPage++;
            updateParcelTable();
            updateParcelPagination();
        }
    }

    @FXML
    private void handleBackButton() {
        if (mainViewController != null) {
            mainViewController.setView("/fxml/shipment/ShipmentManagementView.fxml");
        }
    }

    @FXML
    private void handleEditShipment() {
        if (this.currentShipment == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tidak Ada Data");
            alert.setHeaderText(null);
            alert.setContentText("Tidak ada shipment yang dipilih untuk diedit.");
            alert.showAndWait();
            return;
        }

        System.out.println("Attempting to open Edit Shipment dialog for: " + currentShipment.getId());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/EditShipmentDialog.fxml"));
            Parent dialogRoot = loader.load();

            // Dapatkan controller yang benar
            EditShipmentDialogController dialogController = loader.getController();
            List<Courier> allAvailCouriers = new ArrayList<Courier>();
            List<Parcel> allAvailParcels = new ArrayList<Parcel>();
            dialogController.setShipmentToEdit(this.currentShipment, allAvailCouriers, allAvailParcels); // Kirim data shipment yang akan diedit

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit Shipment");
            // dialogStage.initStyle(StageStyle.TRANSPARENT); // Jika Anda menggunakan style transparan
            Scene scene = new Scene(dialogRoot);
            // if (dialogStage.getStyle() == StageStyle.TRANSPARENT) scene.setFill(null);

            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);

            if (editButton != null && editButton.getScene() != null && editButton.getScene().getWindow() != null) {
                dialogStage.initOwner(editButton.getScene().getWindow());
            }

            dialogStage.showAndWait(); // Tunggu dialog ditutup

            if (dialogController.isSaveClicked()) {
                System.out.println("Shipment " + this.currentShipment.getId() + " updated.");
                // Muat ulang data di halaman tracking untuk merefleksikan perubahan
                initializeData(this.currentShipment);
                // Jika Anda perlu memberitahu ShipmentManagementController bahwa data telah berubah,
                // Anda mungkin perlu mekanisme callback atau event.
                // Untuk sekarang, kita hanya update tampilan di controller ini.
            } else {
                System.out.println("Edit Shipment dialog was cancelled.");
            }

        } catch (IOException e) {
            System.err.println("Error loading or showing the Edit Shipment dialog:");
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Dialog Error");
            alert.setHeaderText("Could not open the Edit Shipment dialog.");
            alert.setContentText("An error occurred: " + e.getMessage());
            alert.showAndWait();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred in handleEditShipment:");
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unexpected Error");
            alert.setHeaderText("An unexpected error occurred.");
            alert.setContentText("Details: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void handleDeleteShipment() {
        System.out.println("Delete shipment: " + (currentShipment != null ? currentShipment.getId() : "null"));
        // Implementasi dialog konfirmasi dan logika hapus
    }

    // Kelas StatusLogEntry (POJO)
    // Pastikan field cocok dengan PropertyValueFactory di setupLogStatusTableColumns
    public static class StatusLogEntry {
        private String datetime;
        private String status;
        private String pesan; // Ditambahkan field pesan

        public StatusLogEntry(String datetime, String status, String pesan) {
            this.datetime = datetime;
            this.status = status;
            this.pesan = pesan;
        }

        public String getDatetime() { return datetime; }
        public String getStatus() { return status; }
        public String getPesan() { return pesan; } // Getter untuk pesan
    }

    // Kelas Parcel TIDAK didefinisikan ulang di sini, akan menggunakan dari ShipmentManagementController
    // Jika Anda memutuskan untuk memisahkannya ke file Parcel.java sendiri, maka impor biasa.
}