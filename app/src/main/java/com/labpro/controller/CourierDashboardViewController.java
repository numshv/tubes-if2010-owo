package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.entity.ShipmentRow;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.threading.Clock;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import  javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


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
    @FXML private TableColumn<ShipmentRow, ShipmentRow> editStatusColumn;
    @FXML private TableColumn<ShipmentRow, ShipmentRow> parcelsColumn;

    // Daftar masterData menampung semua data asli dari sumber.
    private final ObservableList<ShipmentRow> masterData = FXCollections.observableArrayList();
    
    // FilteredList akan membungkus masterData dan menangani logika filter secara otomatis.
    private FilteredList<ShipmentRow> filteredData;
    private Clock clock;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupClock();
        
        loadData();

        // 1. Bungkus masterData dengan FilteredList. Awalnya, tampilkan semua (p -> true).
        filteredData = new FilteredList<>(masterData, p -> true);

        // 2. Setup listener filter untuk mengubah aturan (predicate) pada FilteredList.
        setupFilter();
        
        // 3. Setup UI lainnya.
        setupTableColumns();
        setupTableStyling();
        
        // 4. Setup paginasi yang sekarang akan bekerja dengan filteredData.
        setupPagination();
    }

    private void loadData() {
        DataStore datastore = DataStore.getInstance();
        ShipmentRepository repository = (ShipmentRepository) datastore.getRepository(Shipment.class);
        for (Shipment ship : repository.getEntities()) {
            masterData.add(new ShipmentRow("INV" + String.valueOf(ship.getNoResi()), ship.getRecipientName(), ship.getDestination(), String.valueOf(ship.getStatus())));
        }
    }


    private void loadMockData() {
        masterData.add(new ShipmentRow("INV001", "John Doe", "Caringin no. 31, Kota Bandung, Provinsi Jawa Barat", "Waiting Courier"));
        masterData.add(new ShipmentRow("INV002", "Jane Smith", "Jl. Sudirman Kav. 5, Bandung, Provinsi Jawa Barat", "Shipped"));
        masterData.add(new ShipmentRow("INV003", "Ahmad Budi", "Jl. Merdeka No. 10, Jakarta, Provinsi DKI Jakarta", "Arrived"));
        masterData.add(new ShipmentRow("INV004", "Siti Aminah", "Jl. Pahlawan No. 45, Surabaya, Provinsi Jawa Timur", "Failed"));
        masterData.add(new ShipmentRow("INV005", "David Chen", "Jl. Asia Afrika No. 8, Bandung, Provinsi Jawa Barat", "Waiting Courier"));
        // masterData.add(new ShipmentRow("INV006", "Maria Garcia", "Jl. Gatot Subroto No. 12, Medan, Provinsi Sumatera Utara", "Shipped"));
        // masterData.add(new ShipmentRow("INV007", "Kevin Sanjaya", "Jl. Olahraga Raya No. 1, Jakarta, Provinsi DKI Jakarta", "Arrived"));
        // masterData.add(new ShipmentRow("INV008", "Rina Nose", "Jl. Komedi No. 1, Jakarta, Provinsi DKI Jakarta", "Waiting Courier"));
        // masterData.add(new ShipmentRow("INV009", "Toko Buku ABC", "Jl. Pendidikan No. 101, Semarang, Provinsi Jawa Tengah", "Failed"));
        // masterData.add(new ShipmentRow("INV010", "Elektronik Jaya", "Jl. Teknologi No. 202, Bandung, Provinsi Jawa Barat", "Waiting Courier"));
        // masterData.add(new ShipmentRow("INV011", "Fashionista", "Jl. Mode No. 303, Jakarta, Provinsi DKI Jakarta", "Shipped"));
    }
    
    /**
     * Mengatur listener filter untuk mengubah predicate dari FilteredList.
     */
    private void setupFilter() {
        statusFilterController.setOnFilterChanged(selectedStatus -> {
            // Ubah aturan filter (predicate) dari FilteredList
            filteredData.setPredicate(shipmentRow -> {
                // Jika filter "Semua" atau null, tampilkan semua baris
                if (selectedStatus == null || selectedStatus.equals("All")) {
                    return true;
                }
                
                return shipmentRow.statusProperty().get().equalsIgnoreCase(selectedStatus);
            });
            
            setupPagination();
        });
    }

    /**
     * Mengatur paginasi berdasarkan ukuran filteredData.
     */
    private void setupPagination() {
        int itemsPerPage = 11;
        int totalPages = (int) Math.ceil((double) filteredData.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1); 

        paginationControlController.updatePaging(totalPages, 1);

        paginationControlController.setOnPageChange(newPage -> {
            updateTablePage(newPage, itemsPerPage);
        });

        updateTablePage(1, itemsPerPage);
    }

    /**
     * Memperbarui item di dalam tabel berdasarkan halaman yang dipilih dari filteredData.
     */
    private void updateTablePage(int page, int itemsPerPage) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, filteredData.size());

        if (fromIndex < filteredData.size()) {
            shipmentTable.setItems(FXCollections.observableArrayList(filteredData.subList(fromIndex, toIndex)));
        } else {
            shipmentTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void setupTableColumns() {
        noResiColumn.setCellValueFactory(new PropertyValueFactory<>("noResi"));
        penerimaColumn.setCellValueFactory(new PropertyValueFactory<>("penerima"));
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        noResiColumn.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER); // Atur perataan ke tengah
                }
            }
        });

        penerimaColumn.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER); // Atur perataan ke tengah
                }
            }
        });

        alamatColumn.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER); // Atur perataan ke tengah
                }
            }
        });

        statusColumn.setCellFactory(column -> new TableCell<ShipmentRow, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label statusLabel = new Label(item.replace("_", " "));
                    String cssSuffix = item.toLowerCase().replace(" ", "_");
                    statusLabel.getStyleClass().clear();
                    statusLabel.getStyleClass().add("status-label");
                    statusLabel.getStyleClass().add("status-" + cssSuffix);
                    setGraphic(statusLabel);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // --- Perubahan untuk editStatusColumn ---
        editStatusColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        editStatusColumn.setCellFactory(column -> new TableCell<ShipmentRow, ShipmentRow>() {
            private final ComboBox<String> comboBox = new ComboBox<>(
                FXCollections.observableArrayList("Waiting Courier", "Shipped", "Arrived", "Failed")
            );

            { 
                comboBox.setOnAction(event -> {
                    String selectedStatus = comboBox.getValue();
                    // 'getItem()' sekarang mengacu pada ShipmentRow yang diterima oleh updateItem
                    ShipmentRow shipmentRow = getItem(); 
                    if (shipmentRow != null && selectedStatus != null) {
                        shipmentRow.statusProperty().set(selectedStatus);
                    }
                });
            }

            @Override
            protected void updateItem(ShipmentRow shipmentRowItem, boolean empty) { // Parameter item sekarang adalah ShipmentRow
                super.updateItem(shipmentRowItem, empty);
                if (empty || shipmentRowItem == null) {
                    setGraphic(null);
                } else {
                    comboBox.setValue(shipmentRowItem.statusProperty().get());
                    setGraphic(comboBox);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        parcelsColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        parcelsColumn.setCellFactory(column -> new TableCell<ShipmentRow, ShipmentRow>() {
            private final Button button = new Button();
            {
                try {
                    // Gunakan path yang benar dari resources
                    Image icon = new Image(getClass().getResourceAsStream("/assets/parcelsIcon.png"));
                    ImageView iconView = new ImageView(icon);
                    iconView.setFitHeight(20);
                    iconView.setFitWidth(20);
                    button.setGraphic(iconView);
                    button.getStyleClass().add("icon-button");
                } catch (Exception e) {
                    button.setText("📦");
                    System.err.println("Gagal memuat ikon parsel: " + e.getMessage());
                }

                button.setOnAction(event -> {
                    ShipmentRow shipmentRow = getItem();
                    if (shipmentRow != null) {
                        handleViewParcelsAction(shipmentRow, event);
                    }
                });
            }

            @Override
            protected void updateItem(ShipmentRow shipmentRowItem, boolean empty) {
                super.updateItem(shipmentRowItem, empty);
                if (empty || shipmentRowItem == null) {
                    setGraphic(null);
                } else {
                    setGraphic(button);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        noResiColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.10)); 
        penerimaColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.15)); 
        alamatColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.35));
        statusColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.15));
        editStatusColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.15)); 
        parcelsColumn.prefWidthProperty().bind(shipmentTable.widthProperty().multiply(0.075));
    }

    private void handleViewParcelsAction(ShipmentRow shipmentRow, ActionEvent event) {
        System.out.println("Melihat parsel untuk pengiriman: " + shipmentRow.noResiProperty().get());

        List<Parcel> parcelsForShipment = getDummyParcelsForShipment(shipmentRow.noResiProperty().get());

        if (parcelsForShipment.isEmpty()) {
            System.out.println("Tidak ada parsel untuk pengiriman ini.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/parcel/ParcelListViewModal.fxml"));
            Parent modalRoot = loader.load();

            ParcelListViewModalController controller = loader.getController();
            controller.loadParcels(parcelsForShipment);

            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            modalStage.initStyle(StageStyle.TRANSPARENT);

            Scene modalScene = new Scene(modalRoot);
            modalScene.setFill(null);
            modalStage.setScene(modalScene);
            
            // --- TAMBAHKAN KODE INI ---
            // Terapkan efek blur pada background
            if (dashboardRoot != null) {
                dashboardRoot.setEffect(new GaussianBlur(10));
            }
            // -------------------------

            modalStage.showAndWait(); // Tampilkan modal dan tunggu

            if (dashboardRoot != null) {
                dashboardRoot.setEffect(null);
            }
            // -------------------------

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat ParcelListViewModal.fxml: " + e.getMessage());
        }
    }

    private List<Parcel> getDummyParcelsForShipment(String shipmentId) {
        List<Parcel> parcels = new ArrayList<>();

        // Buat 15 data parsel dummy untuk menguji paginasi
        for (int i = 1; i <= 15; i++) {
            // PERBAIKAN 1: Buat objek Dimension3D terlebih dahulu
            Dimension3D dimensions = new Dimension3D(20.0, 20.0, 10.0); // Gunakan nilai double

            // PERBAIKAN 2: Siapkan parameter lain dengan tipe data yang benar
            double weight = i * 150.0; // Gunakan double
            String itemType = "Elektronik " + i;

            // PERBAIKAN 3: Panggil konstruktor Parcel yang sebenarnya
            // ID dan Status akan diatur secara otomatis di dalam konstruktor Parcel
            try{
                Parcel newParcel = new Parcel(dimensions, weight, itemType);
                parcels.add(newParcel);
            }catch (Exception e){}

        }
        return parcels;
    }

    private void setupTableStyling() {
        shipmentTable.setPlaceholder(new Label("Tidak ada data pengiriman untuk ditampilkan."));
    }
    
    private void setupClock() {
        clock = new Clock();
        clockLabel.textProperty().bind(clock.currentTimeProperty());
        clock.start();
    }
    
    public void shutdown() {
        if (clock != null) {
            clock.stop();
        }
    }
}