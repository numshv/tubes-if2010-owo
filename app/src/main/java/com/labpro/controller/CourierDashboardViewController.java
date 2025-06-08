package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.labpro.AppSession;
import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.entity.ShipmentRow;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.threading.Clock;

import javafx.application.Platform;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

    private Courier currentCourier;
    private ShipmentController shipmentController;
    
    // Flag untuk mencegah error saat inisialisasi
    private boolean isInitializing = true;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.shipmentController = new ShipmentController();
        setupClock();
        
        loadData();

        // 1. Bungkus masterData dengan FilteredList. Awalnya, tampilkan semua (p -> true).
        this.filteredData = new FilteredList<>(masterData, p -> true);

        // 2. Setup listener filter untuk mengubah aturan (predicate) pada FilteredList.
        setupFilter();
        
        // 3. Setup UI lainnya.
        setupTableColumns();
        setupTableStyling();
        
        // 4. Setup paginasi yang sekarang akan bekerja dengan filteredData.
        setupPagination();
        
        // Set flag selesai inisialisasi setelah semua setup selesai
        Platform.runLater(() -> {
            isInitializing = false;
        });
    }

    private void loadData() {
        masterData.clear();
        ShipmentRepository shipmentRepo = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
        Courier loggedInCourier = AppSession.getCurrentCourier();

        if (loggedInCourier == null) {
            System.err.println("Courier login tidak ditemukan.");
            return;
        }

        System.out.println("Courier yang login: " + loggedInCourier.getId());

        for (Shipment ship : shipmentRepo.getEntities()) {
            if (loggedInCourier.getId().equals(ship.getCourierId())) {
                // UBAH CARA MEMBUAT ShipmentRow untuk menyertakan ID asli
                masterData.add(new ShipmentRow(ship));
            }
        }
    }
    
    private void refreshTableData() {
        loadData();
        // Predikat filter akan otomatis diterapkan kembali oleh FilteredList
        // Cukup perbarui paginasi untuk menyesuaikan dengan data yang mungkin berubah jumlahnya.
        setupPagination();
        shipmentTable.refresh(); 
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

    public void setCourier(Courier courier) {
        this.currentCourier = courier;

        // Setelah kita tahu siapa kurirnya, baru kita muat datanya.
        // Panggil `loadData()` di sini, bukan di initialize().
        if (this.currentCourier != null) {
            loadData();
        }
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

        editStatusColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        editStatusColumn.setCellFactory(column -> new TableCell<ShipmentRow, ShipmentRow>() {
            private final Button btnKonfirmasi = new Button("Konfirmasi");
            private final Button btnAmbilPaket = new Button("Ambil Paket");
            private final ComboBox<String> statusComboBox = new ComboBox<>();
            private final HBox actionPane = new HBox(5);
            
            {
                // Aksi untuk tombol "Konfirmasi"
                btnKonfirmasi.setOnAction(event -> {
                    updateShipmentStatus(getItem().getShipment(), ShipmentStatus.PROCESSING, "Dikonfirmasi oleh kurir.");
                });

                // Aksi untuk tombol "Ambil Paket"
                btnAmbilPaket.setOnAction(event -> {
                    updateShipmentStatus(getItem().getShipment(), ShipmentStatus.WAITING_COURIER, "Paket diambil oleh kurir.");
                });
                
                // Aksi untuk ComboBox
                statusComboBox.setOnAction(event -> {
                    String selectedStatusName = statusComboBox.getValue();
                    Shipment shipment = getItem().getShipment();
                    if (selectedStatusName == null || shipment == null) return;
                    
                    // Konversi display name kembali ke enum
                    Stream.of(ShipmentStatus.values())
                        .filter(s -> s.getDisplayName().equals(selectedStatusName))
                        .findFirst()
                        .ifPresent(newStatus -> {
                            updateShipmentStatus(shipment, newStatus, "Status diubah oleh kurir.");
                        });
                });

                actionPane.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(ShipmentRow shipmentRow, boolean empty) {
                super.updateItem(shipmentRow, empty);
                if (empty || shipmentRow == null) {
                    setGraphic(null);
                } else {
                    Shipment shipment = shipmentRow.getShipment();
                    ShipmentStatus currentStatus = shipment.getStatus();
                    
                    actionPane.getChildren().clear(); // Kosongkan panel aksi
                    
                    switch (currentStatus) {
                        case WAITING_CONFIRMATION:
                            actionPane.getChildren().add(btnKonfirmasi);
                            break;
                        case PROCESSING:
                            actionPane.getChildren().add(btnAmbilPaket);
                            break;
                        case WAITING_COURIER:
                        case SHIPPED:
                            // Isi ComboBox hanya dengan transisi yang valid
                            List<String> validTransitions = Stream.of(ShipmentStatus.values())
                                .filter(currentStatus::canTransitionTo)
                                .map(ShipmentStatus::getDisplayName)
                                .collect(Collectors.toList());
                            
                            statusComboBox.setItems(FXCollections.observableArrayList(validTransitions));
                            statusComboBox.setPromptText("Ubah Status");
                            actionPane.getChildren().add(statusComboBox);
                            break;
                        default:
                            // Untuk status ARRIVED, FAILED, atau status terminal lainnya
                            Label labelSelesai = new Label("-");
                            actionPane.getChildren().add(labelSelesai);
                            break;
                    }
                    setGraphic(actionPane);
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
    
    /**
     * Method untuk mengupdate status shipment ke repository/file
     */
    private void updateShipmentStatus(Shipment shipment, ShipmentStatus newStatus, String message) {
        if (shipment == null) return;
        try {
            shipmentController.updateStatus(shipment.getId(), newStatus, message);
            showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Status berhasil diubah ke: " + newStatus.getDisplayName());
            refreshTableData(); // Muat ulang data dari sumber dan perbarui seluruh UI
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Update Gagal", "Gagal mengubah status: " + e.getMessage());
        }
    }
    /**
     * Method untuk menampilkan alert dialog
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void handleViewParcelsAction(ShipmentRow shipmentRow, ActionEvent event) {
        Shipment originalShipment = shipmentRow.getShipment();

        System.out.println("Melihat parsel untuk pengiriman: " + originalShipment.getNoResi());
        List<Parcel> parcelsForShipment = originalShipment.getParcels();

        if (parcelsForShipment == null || parcelsForShipment.isEmpty()) {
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

            if (dashboardRoot != null) {
                dashboardRoot.setEffect(new GaussianBlur(10));
            }

            modalStage.showAndWait();

            if (dashboardRoot != null) {
                dashboardRoot.setEffect(null);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat ParcelListViewModal.fxml: " + e.getMessage());
        }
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