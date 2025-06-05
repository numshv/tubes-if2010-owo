package com.labpro.controller; // Sesuaikan dengan struktur paket Anda

import com.labpro.controller.ShipmentManagementController.Shipment;
import com.labpro.controller.ShipmentManagementController.Parcel; // << PASTIKAN INI BENAR

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map; // Untuk logStatus
import java.util.ResourceBundle;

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

    @FXML private TableView<StatusLogEntry> logStatusTable;
    @FXML private TableColumn<StatusLogEntry, String> logDatetimeColumn;
    @FXML private TableColumn<StatusLogEntry, String> logStatusColumn;
    @FXML private TableColumn<StatusLogEntry, String> logPesanColumn; // Kolom pesan di FXML, tapi tidak ada di Map logStatus

    private MainViewController mainViewController; // Untuk navigasi kembali
    private Shipment currentShipment;
    private ObservableList<Parcel> allParcels = FXCollections.observableArrayList();
    private ObservableList<StatusLogEntry> allStatusLogs = FXCollections.observableArrayList();

    private int parcelCurrentPage = 1;
    private final int parcelItemsPerPage = 3;

    private final List<String> progressStepOrder = Arrays.asList(
            "Menunggu Konfirmasi", "Diproses", "Menunggu Kurir", "Dikirim", "Tiba di Tujuan"
    );

    // Metode untuk injeksi MainViewController (untuk tombol kembali)
    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupParcelTableColumns();
        setupLogStatusTableColumns();
        updateParcelPagination(); // Awalnya tabel akan kosong sampai initializeData dipanggil
    }

    public void initializeData(Shipment shipment) {
        this.currentShipment = shipment;
        if (shipment == null) {
            System.err.println("Shipment data is null in ShipmentTrackingController");
            if (pageTitle != null) pageTitle.setText("Error");
            if (entryIdLabel != null) entryIdLabel.setText("Data tidak ditemukan");
            // Kosongkan field lain atau tampilkan pesan error yang lebih jelas
            return;
        }

        if (pageTitle != null) pageTitle.setText("Tracking Pengiriman"); // Set judul halaman
        if (entryIdLabel != null) entryIdLabel.setText("Entry ID#" + shipment.getId());

        // Gunakan data dari objek Shipment
        kurirNameLabel.setText(shipment.getKurir().getNama()); // Placeholder, atau ambil dari Shipment jika ada field kurir
        pengirimNameLabel.setText(shipment.getNamaPengirim());
        pengirimContactLabel.setText(shipment.getNomorPengirim() + " / " + shipment.getAlamat()); // Alamat pengirim mungkin perlu field sendiri
        penerimaNameLabel.setText(shipment.getNamaPenerima());
        penerimaContactLabel.setText(shipment.getNomorPenerima() + " / " + shipment.getAlamat()); // Alamat di sini adalah alamat tujuan/penerima


        updateProgressBar(shipment.getStatus());
        overallStatusLabel.setText(determineOverallStatusMessage(shipment.getStatus()));

        loadParcelsFromShipment();
        loadStatusLogsFromShipment();

        updateParcelTable();
        updateParcelPagination();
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

            VBox stepVBox = new VBox(5);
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

            if (i < progressStepOrder.size() - 1) {
                Region connector = new Region();
                connector.getStyleClass().add("progress-connector");
                if (stepVBox.getStyleClass().contains("completed") || stepVBox.getStyleClass().contains("active")) {
                    connector.setStyle("-fx-background-color: #6c5ce7;");
                }
                progressBar.getChildren().add(connector);
            }
        }
    }

    private void setupParcelTableColumns() {
        parcelIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        // Untuk dimensi, kita perlu menggabungkan panjang, lebar, tinggi
        parcelDimensiColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            String dimensi = String.format("%.1fx%.1fx%.1f",
                    parcel.getPanjangDimensi(),
                    parcel.getLebarDimensi(),
                    parcel.getTinggiDimensi());
            return new javafx.beans.property.SimpleStringProperty(dimensi);
        });
        parcelBeratColumn.setCellValueFactory(new PropertyValueFactory<>("berat"));
        parcelJenisColumn.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));
    }

    private void setupLogStatusTableColumns() {
        logDatetimeColumn.setCellValueFactory(new PropertyValueFactory<>("datetime"));
        logStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        logPesanColumn.setCellValueFactory(new PropertyValueFactory<>("pesan")); // "Pesan" perlu ada di StatusLogEntry
    }

    private void loadParcelsFromShipment() {
        allParcels.clear();
        if (currentShipment != null && currentShipment.getParcels() != null) {
            allParcels.addAll(currentShipment.getParcels());
        }
        // Jika ingin data dummy seperti di gambar untuk ID tertentu:
        if (currentShipment != null && ("#001".equals(currentShipment.getId()) || "SH001".equals(currentShipment.getId()))) {
            // Anda mungkin ingin meng-override dengan data dummy spesifik gambar di sini jika berbeda dari currentShipment.getParcels()
            // Contoh:
            // allParcels.clear();
            // allParcels.add(new Parcel("001", 20.0, 22.0, 10.0, 100.0, "Elektronik")); // Sesuaikan konstruktor Parcel
            // allParcels.add(new Parcel("001", 20.0, 22.0, 10.0, 100.0, "Elektronik"));
            // ...
            // Untuk sekarang, kita gunakan data dari currentShipment.getParcels()
        }
        updateParcelTable(); // Panggil ini setelah memuat data
        updateParcelPagination();
    }


    private void loadStatusLogsFromShipment() {
        allStatusLogs.clear();
        if (currentShipment != null && currentShipment.getLogStatus() != null) {
            for (Map.Entry<String, String> entry : currentShipment.getLogStatus().entrySet()) {
                // Kolom "Pesan" di tabel, tapi logStatus di Shipment hanya punya status -> datetime
                // Kita perlu memutuskan apa yang akan ditampilkan sebagai "Pesan".
                // Untuk saat ini, kita bisa gunakan status sebagai pesan atau pesan default.
                allStatusLogs.add(new StatusLogEntry(entry.getValue(), entry.getKey(), "Log event: " + entry.getKey()));
            }
        }
        // Jika ingin data dummy spesifik gambar untuk #001 atau SH001
        if (currentShipment != null && ("#001".equals(currentShipment.getId()) || "SH001".equals(currentShipment.getId()))) {
            // Override dengan data dummy dari gambar jika perlu
            // allStatusLogs.clear();
            // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"); // Pindahkan ke atas jika sering dipakai
            // LocalDateTime now = LocalDateTime.now();
            // allStatusLogs.add(new StatusLogEntry(now.minusHours(5).format(formatter), "Menunggu Konfirmasi", "Elektronik"));
            // ... (data dari gambar)
        }
        logStatusTable.setItems(allStatusLogs);
    }


    private void updateParcelTable() {
        int startIndex = (parcelCurrentPage - 1) * parcelItemsPerPage;
        int endIndex = Math.min(startIndex + parcelItemsPerPage, allParcels.size());

        if (startIndex < allParcels.size()) {
            parcelTable.setItems(FXCollections.observableArrayList(allParcels.subList(startIndex, endIndex)));
        } else {
            parcelTable.setItems(FXCollections.observableArrayList());
        }
        parcelTable.refresh();
    }

    private void updateParcelPagination() {
        int totalItems = allParcels.size();
        int totalPages = (totalItems == 0) ? 1 : (int) Math.ceil((double) totalItems / parcelItemsPerPage);

        if (parcelCurrentPage > totalPages) parcelCurrentPage = totalPages;
        if (parcelCurrentPage < 1) parcelCurrentPage = 1;

        parcelPageLabel.setText(String.valueOf(parcelCurrentPage));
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
            // Beritahu MainViewController untuk menampilkan ShipmentManagementView
            mainViewController.setView("/fxml/shipment/ShipmentManagementView.fxml"); // Sesuaikan path jika perlu
        } else {
            // Fallback jika mainViewController tidak di-set (seharusnya tidak terjadi jika setup benar)
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/labpro/ShipmentManagementView.fxml")); // Path fallback
                Parent shipmentManagementRoot = loader.load();
                if (backButton != null && backButton.getScene() != null) {
                    backButton.getScene().setRoot(shipmentManagementRoot);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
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
            dialogController.setShipmentToEdit(this.currentShipment); // Kirim data shipment yang akan diedit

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