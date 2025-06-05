package com.labpro.controller; // Replace with your actual package structure

import com.labpro.controller.ShipmentManagementController.Shipment; // Assuming Shipment class is public static nested or in its own file
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ShipmentTrackingController implements Initializable {

    @FXML private Button backButton;
    @FXML private Label entryIdLabel;
    @FXML private Label overallStatusLabel;
    @FXML private HBox progressBar;

    @FXML private Label kurirNameLabel;
    @FXML private Label pengirimNameLabel;
    @FXML private Label pengirimContactLabel;
    @FXML private Label penerimaNameLabel;
    @FXML private Label penerimaContactLabel;
    @FXML private Button editButton;
    @FXML private Button deleteButton;

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDimensiColumn;
    @FXML private TableColumn<Parcel, String> parcelBeratColumn;
    @FXML private TableColumn<Parcel, String> parcelJenisColumn;
    @FXML private Button parcelPrevButton;
    @FXML private Label parcelPageLabel;
    @FXML private Button parcelNextButton;

    @FXML private TableView<StatusLogEntry> logStatusTable;
    @FXML private TableColumn<StatusLogEntry, String> logDatetimeColumn;
    @FXML private TableColumn<StatusLogEntry, String> logStatusColumn;
    @FXML private TableColumn<StatusLogEntry, String> logPesanColumn;

    private Shipment currentShipment;
    private ObservableList<Parcel> allParcels = FXCollections.observableArrayList();
    private ObservableList<StatusLogEntry> allStatusLogs = FXCollections.observableArrayList();

    private int parcelCurrentPage = 1;
    private final int parcelItemsPerPage = 3; // Adjust as needed

    // Define the order of progress steps
    private final List<String> progressStepOrder = Arrays.asList(
            "Menunggu Konfirmasi", "Diproses", "Menunggu Kurir", "Dikirim", "Tiba di Tujuan"
    );

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupParcelTableColumns();
        setupLogStatusTableColumns();
        // Dummy data for parcel pagination visibility, real data will come from initializeData
        updateParcelPagination();
    }

    public void initializeData(Shipment shipment) {
        this.currentShipment = shipment;
        if (shipment == null) {
            System.err.println("Shipment data is null in ShipmentTrackingController");
            // Potentially clear fields or show an error message
            entryIdLabel.setText("Error: Data tidak ditemukan");
            return;
        }

        entryIdLabel.setText("Entry ID#" + shipment.getId());
        // These are placeholders, actual data should come from Shipment object if it has more fields
        // Or fetch related data based on shipment.getId()
        kurirNameLabel.setText("Kurir Dinamis Transindo"); // Placeholder
        pengirimNameLabel.setText("PT. Sumber Jaya"); // Placeholder
        pengirimContactLabel.setText("Jl. Industri No. 1, Jakarta / 081234567890"); // Placeholder
        penerimaNameLabel.setText("John Doe"); // Placeholder
        penerimaContactLabel.setText(shipment.getAlamat()); // Use actual address

        updateProgressBar(shipment.getStatus());
        overallStatusLabel.setText(determineOverallStatusMessage(shipment.getStatus()));

        // Load dummy parcel and log data (replace with actual data loading)
        loadDummyParcels(shipment.getId());
        loadDummyStatusLogs(shipment.getId());

        updateParcelTable();
        updateParcelPagination();
        logStatusTable.setItems(allStatusLogs);
    }

    private String determineOverallStatusMessage(String status) {
        if (status == null) return "Status tidak diketahui";
        switch (status.toLowerCase()) {
            case "menunggu konfirmasi": return "Menunggu Konfirmasi oleh Admin";
            case "diproses": return "Paket sedang diproses di gudang";
            case "menunggu kurir": return "Menunggu penjemputan oleh kurir";
            case "dikirim": return "Out for delivery!";
            case "tiba di tujuan": return "Paket telah tiba di tujuan";
            case "gagal": return "Pengiriman Gagal";
            default: return "Status Update";
        }
    }
    private void updateProgressBar(String currentStatus) {
        progressBar.getChildren().clear();
        String normalizedCurrentStatus = currentStatus != null ? currentStatus.toLowerCase() : "";
        boolean currentFound = false;

        for (int i = 0; i < progressStepOrder.size(); i++) {
            String stepName = progressStepOrder.get(i);
            String normalizedStepName = stepName.toLowerCase();

            VBox stepVBox = new VBox(5); // Spacing between dot and label
            stepVBox.getStyleClass().add("progress-step");
            stepVBox.setAlignment(javafx.geometry.Pos.CENTER);


            Region dot = new Region();
            dot.getStyleClass().add("progress-step-dot");

            Label label = new Label(stepName);
            label.getStyleClass().add("progress-step-label");
            label.setWrapText(true);
            label.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);


            stepVBox.getChildren().addAll(dot, label);

            if (normalizedStepName.equals(normalizedCurrentStatus)) {
                stepVBox.getStyleClass().add("active");
                currentFound = true;
            } else if (!currentFound) {
                stepVBox.getStyleClass().add("completed");
            }

            progressBar.getChildren().add(stepVBox);

            // Add connector if not the last step
            if (i < progressStepOrder.size() - 1) {
                Region connector = new Region();
                connector.getStyleClass().add("progress-connector");
                if (!currentFound || normalizedStepName.equals(normalizedCurrentStatus)) {
                    // If current step is active or previous steps, connector is also completed/active
                    if (stepVBox.getStyleClass().contains("completed") || stepVBox.getStyleClass().contains("active")) {
                        connector.setStyle("-fx-background-color: #6c5ce7;"); // Active color
                    }
                }
                progressBar.getChildren().add(connector);
            }
        }
    }


    private void setupParcelTableColumns() {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        parcelDimensiColumn.setCellValueFactory(new PropertyValueFactory<>("dimensi"));
        parcelBeratColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));
        parcelJenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));
    }

    private void setupLogStatusTableColumns() {
        logDatetimeColumn.setCellValueFactory(new PropertyValueFactory<>("datetime"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        logPesanColumn.setCellValueFactory(new PropertyValueFactory<>("pesan"));
    }

    private void loadDummyParcels(String shipmentId) {
        allParcels.clear();
        // Example: shipmentId "SH001" has 3 parcels, others 1 or 2
        int numParcels = shipmentId.hashCode() % 2 + 1; // 1 to 2 parcels
        if ("SH001".equals(shipmentId)) numParcels = 3;
        if ("#001".equals(shipmentId)) numParcels = 4; // from image

        for (int i = 1; i <= numParcels; i++) {
            allParcels.add(new Parcel(
                    "P" + String.format("%03d", i),
                    (10 + i * 2) + "x" + (20 + i) + "x" + (5 + i),
                    (100 + i * 50) + " gr",
                    (i % 2 == 0) ? "Elektronik" : "Pakaian"
            ));
        }
        // Match image data for #001
        if ("#001".equals(shipmentId) || "SH001".equals(currentShipment.getId())) { // Assuming the example ID is #001
            allParcels.clear();
            allParcels.add(new Parcel("#001", "20 x 22", "100", "Elektronik"));
            allParcels.add(new Parcel("#001", "20 x 22", "100", "Elektronik")); // Image shows duplicate IDs, which is odd
            allParcels.add(new Parcel("#001", "20 x 22", "100", "Elektronik")); // Keeping as per image
            allParcels.add(new Parcel("#001", "20 x 22", "100", "Elektronik"));
        }
    }
    private void updateParcelTable() {
        int totalFilteredItems = allParcels.size();
        int startIndex = (parcelCurrentPage - 1) * parcelItemsPerPage;
        int endIndex = Math.min(startIndex + parcelItemsPerPage, totalFilteredItems);

        ObservableList<Parcel> currentPageParcels = FXCollections.observableArrayList();
        if (startIndex < totalFilteredItems && startIndex < endIndex) {
            currentPageParcels.addAll(allParcels.subList(startIndex, endIndex));
        }
        parcelTable.setItems(currentPageParcels);
        parcelTable.refresh();
    }

    private void updateParcelPagination() {
        int totalItems = allParcels.size();
        if (totalItems == 0) {
            parcelCurrentPage = 1;
            parcelPageLabel.setText("1");
            parcelPrevButton.setDisable(true);
            parcelNextButton.setDisable(true);
            updateParcelTable();
            return;
        }
        int totalPages = (int) Math.ceil((double) totalItems / parcelItemsPerPage);
        if (parcelCurrentPage > totalPages) parcelCurrentPage = totalPages;
        if (parcelCurrentPage < 1) parcelCurrentPage = 1;

        parcelPageLabel.setText(String.valueOf(parcelCurrentPage));
        parcelPrevButton.setDisable(parcelCurrentPage <= 1);
        parcelNextButton.setDisable(parcelCurrentPage >= totalPages);
        updateParcelTable();
    }


    @FXML
    private void handleParcelPrevPage() {
        if (parcelCurrentPage > 1) {
            parcelCurrentPage--;
            updateParcelPagination();
        }
    }

    @FXML
    private void handleParcelNextPage() {
        int totalPages = (int) Math.ceil((double) allParcels.size() / parcelItemsPerPage);
        if (parcelCurrentPage < totalPages) {
            parcelCurrentPage++;
            updateParcelPagination();
        }
    }


    private void loadDummyStatusLogs(String shipmentId) {
        allStatusLogs.clear();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        LocalDateTime now = LocalDateTime.now();

        // Match image data for #001
        if ("#001".equals(shipmentId) || "SH001".equals(currentShipment.getId())) {
            allStatusLogs.add(new StatusLogEntry(now.minusHours(5).format(formatter), "Menunggu Konfirmasi", "Elektronik"));
            allStatusLogs.add(new StatusLogEntry(now.minusHours(4).format(formatter), "Menunggu Konfirmasi", "Elektronik")); // Duplicates from image
            allStatusLogs.add(new StatusLogEntry(now.minusHours(3).format(formatter), "Menunggu Konfirmasi", "Elektronik"));
            allStatusLogs.add(new StatusLogEntry(now.minusHours(2).format(formatter), "Menunggu Konfirmasi", "Elektronik"));
            allStatusLogs.add(new StatusLogEntry(now.minusHours(1).format(formatter), "Menunggu Konfirmasi", "Elektronik"));
        } else {
            allStatusLogs.add(new StatusLogEntry(now.minusDays(2).format(formatter), "Menunggu Konfirmasi", "Pesanan dibuat oleh sistem"));
            allStatusLogs.add(new StatusLogEntry(now.minusDays(1).minusHours(5).format(formatter), "Diproses", "Paket diterima di fasilitas sortir"));
            allStatusLogs.add(new StatusLogEntry(now.minusHours(10).format(formatter), "Menunggu Kurir", "Siap dijemput oleh kurir"));
            allStatusLogs.add(new StatusLogEntry(now.minusHours(2).format(formatter), "Dikirim", "Paket dalam perjalanan ke alamat tujuan"));
        }
    }

    @FXML
    private void handleBackButton() {
        try {
            // Assuming ShipmentManagementView.fxml is in the same directory or a known path
            // Adjust path as necessary, e.g., "/com/labpro/view/ShipmentManagementView.fxml"
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/labpro/ShipmentManagementView.fxml"));
            Parent shipmentManagementRoot = loader.load();

            // This replaces the entire scene's root.
            // If you are embedding this in a BorderPane's center, you'd get the BorderPane and set its center.
            backButton.getScene().setRoot(shipmentManagementRoot);

        } catch (IOException e) {
            e.printStackTrace();
            // Handle error loading the FXML
        }
    }

    @FXML
    private void handleEditShipment() {
        System.out.println("Edit shipment: " + (currentShipment != null ? currentShipment.getId() : "null"));
        // Implement navigation to an edit view or a dialog
    }

    @FXML
    private void handleDeleteShipment() {
        System.out.println("Delete shipment: " + (currentShipment != null ? currentShipment.getId() : "null"));
        // Implement confirmation dialog and deletion logic
        // After deletion, likely navigate back to shipment management
        // handleBackButton(); // Example navigation after delete
    }


    // --- Data Classes (POJOs) ---
    // These should ideally be in their own files if they become complex or are used elsewhere.

    public static class Parcel {
        private String id;
        private String dimensi;
        private String berat;
        private String jenisBarang;

        public Parcel(String id, String dimensi, String berat, String jenisBarang) {
            this.id = id;
            this.dimensi = dimensi;
            this.berat = berat;
            this.jenisBarang = jenisBarang;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getDimensi() { return dimensi; }
        public void setDimensi(String dimensi) { this.dimensi = dimensi; }
        public String getBerat() { return berat; }
        public void setBerat(String berat) { this.berat = berat; }
        public String getJenisBarang() { return jenisBarang; }
        public void setJenisBarang(String jenisBarang) { this.jenisBarang = jenisBarang; }
    }

    public static class StatusLogEntry {
        private String datetime;
        private String status;
        private String pesan;

        public StatusLogEntry(String datetime, String status, String pesan) {
            this.datetime = datetime;
            this.status = status;
            this.pesan = pesan;
        }

        public String getDatetime() { return datetime; }
        public void setDatetime(String datetime) { this.datetime = datetime; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getPesan() { return pesan; }
        public void setPesan(String pesan) { this.pesan = pesan; }

    }
}