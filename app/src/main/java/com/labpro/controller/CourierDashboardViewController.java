package com.labpro.controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.model.entity.ShipmentRow;
import com.labpro.service.threading.Clock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class CourierDashboardViewController implements Initializable {

    // FXML Injections untuk komponen utama
    @FXML private BorderPane dashboardRoot;
    @FXML private Label clockLabel;
    @FXML private HBox statusFilter;
    @FXML private HBox paginationControl;

    // FXML Injections untuk controller komponen
    @FXML private StatusFilter statusFilterController;
    @FXML private PaginationController paginationControlController;

    // FXML Injections untuk Tabel
    @FXML private TableView<ShipmentRow> shipmentTable;
    @FXML private TableColumn<ShipmentRow, String> noResiColumn;
    @FXML private TableColumn<ShipmentRow, String> penerimaColumn;
    @FXML private TableColumn<ShipmentRow, String> alamatColumn;
    @FXML private TableColumn<ShipmentRow, String> statusColumn;
    @FXML private TableColumn<ShipmentRow, Void> editStatusColumn;
    @FXML private TableColumn<ShipmentRow, Void> parcelsColumn;

    // List untuk menampung data yang akan ditampilkan di tabel
    private final ObservableList<ShipmentRow> masterData = FXCollections.observableArrayList();
    private Clock clock;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Panggil semua metode setup untuk inisialisasi UI
        setupClock();
        setupFilter();
        setupTableColumns();
        setupTableStyling();
        
        // Muat data contoh ke dalam tabel
        loadMockData();
        
        // Setup paginasi setelah data dimuat
        setupPagination();
    }

    /**
     * Membuat data contoh (dummy) untuk ditampilkan di tabel.
     * Ini memungkinkan pengembangan UI tanpa menyentuh logika backend.
     */
    private void loadMockData() {
        masterData.add(new ShipmentRow("INV001", "John Doe", "Caringin no. 31, Kota Bandung", "Waiting Courier"));
        masterData.add(new ShipmentRow("INV002", "Jane Smith", "Jl. Sudirman Kav. 5, Bandung", "Shipped"));
        masterData.add(new ShipmentRow("INV003", "Ahmad Budi", "Jl. Merdeka No. 10, Jakarta", "Arrived"));
        masterData.add(new ShipmentRow("INV004", "Siti Aminah", "Jl. Pahlawan No. 45, Surabaya", "Failed"));
        masterData.add(new ShipmentRow("INV005", "David Chen", "Jl. Asia Afrika No. 8, Bandung", "Waiting Courier"));
        masterData.add(new ShipmentRow("INV006", "Maria Garcia", "Jl. Gatot Subroto No. 12, Medan", "Shipped"));
        masterData.add(new ShipmentRow("INV007", "Kevin Sanjaya", "Jl. Olahraga Raya No. 1, Jakarta", "Arrived"));
        masterData.add(new ShipmentRow("INV008", "Rina Nose", "Jl. Komedi No. 1, Ibu Kota", "Waiting Courier"));
        masterData.add(new ShipmentRow("INV009", "Toko Buku ABC", "Jl. Pendidikan No. 101", "Failed"));
        masterData.add(new ShipmentRow("INV010", "Elektronik Jaya", "Jl. Teknologi No. 202", "Waiting Courier"));
        masterData.add(new ShipmentRow("INV011", "Fashionista", "Jl. Mode No. 303", "Shipped"));
    }
    
    /**
     * Mengatur semua kolom tabel, termasuk sel kustom untuk status, edit, dan parsel.
     */
    private void setupTableColumns() {
        // Kaitkan kolom dengan properti di kelas ShipmentRow
        noResiColumn.setCellValueFactory(new PropertyValueFactory<>("noResi"));
        penerimaColumn.setCellValueFactory(new PropertyValueFactory<>("penerima"));
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Kustomisasi sel untuk kolom "Status" agar memiliki warna
        statusColumn.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(item.replace("_", " "));
                    statusLabel.getStyleClass().addAll("status-label", "status-" + item.toLowerCase());
                    String cssSuffix = item.toLowerCase().replace(" ", "_"); 
                    statusLabel.getStyleClass().add("status-" + cssSuffix);
                    setGraphic(statusLabel);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // Kustomisasi sel untuk kolom "Edit Status" agar berisi ComboBox
        editStatusColumn.setCellFactory(column -> new TableCell<ShipmentRow, Void>() {
            private final ComboBox<String> comboBox = new ComboBox<>(
                FXCollections.observableArrayList("Waiting Courier", "Shipped", "Arrived", "Failed")
            );

            {
                comboBox.setOnAction(event -> {
                    String selectedStatus = comboBox.getValue();
                    if (getTableRow() != null && getTableRow().getItem() != null && selectedStatus != null) {
                        ShipmentRow shipmentRow = getTableRow().getItem();
                        
                        shipmentRow.statusProperty().set(selectedStatus);        
                        System.out.println("Status untuk No. Resi " + shipmentRow.noResiProperty().get() + " diperbarui menjadi: " + selectedStatus);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    comboBox.setPromptText("Ubah Status");
                    setGraphic(comboBox);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // Kustomisasi sel untuk kolom "Parcels" agar berisi tombol ikon
        parcelsColumn.setCellFactory(column -> new TableCell<ShipmentRow, Void>() {
            private final Button button = new Button();
            {
                // Gunakan try-catch untuk menangani jika ikon tidak ditemukan
                try {
                    Image icon = new Image(getClass().getResourceAsStream("/images/parcel_icon.png"));
                    ImageView iconView = new ImageView(icon);
                    iconView.setFitHeight(20);
                    iconView.setFitWidth(20);
                    button.setGraphic(iconView);
                    button.getStyleClass().add("icon-button");
                } catch (Exception e) {
                    button.setText("📦"); // Teks cadangan jika ikon gagal dimuat
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : button);
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupTableStyling() {
        shipmentTable.setPlaceholder(new Label("Tidak ada data pengiriman untuk ditampilkan."));
        // shipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }
    
    private void setupClock() {
        clock = new Clock();
        clockLabel.textProperty().bind(clock.currentTimeProperty());
        clock.start();
    }

    private void setupFilter() {
        statusFilterController.setOnFilterChanged(selectedStatus -> {
            System.out.println("Filter status diubah menjadi: " + selectedStatus);
            // Nanti di sini Anda akan memfilter 'masterData' dan memperbarui tabel
        });
    }

    private void setupPagination() {
        int itemsPerPage = 11; // item per halaman
        int totalPages = (int) Math.ceil((double) masterData.size() / itemsPerPage);
        paginationControlController.updatePaging(totalPages, 1);

        paginationControlController.setOnPageChange(newPage -> {
            System.out.println("Navigasi ke halaman: " + newPage);
            updateTablePage(newPage, itemsPerPage);
        });

        // Tampilkan halaman pertama secara default
        updateTablePage(1, itemsPerPage);
    }

    /**
     * Memperbarui item di dalam tabel berdasarkan halaman yang dipilih.
     */
    private void updateTablePage(int page, int itemsPerPage) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, masterData.size());

        if (fromIndex < masterData.size()) {
            shipmentTable.setItems(FXCollections.observableArrayList(masterData.subList(fromIndex, toIndex)));
        } else {
            shipmentTable.setItems(FXCollections.emptyObservableList());
        }
    }
    
    public void shutdown() {
        if (clock != null) {
            clock.stop();
        }
    }
}