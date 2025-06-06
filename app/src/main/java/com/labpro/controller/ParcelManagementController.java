package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel;
import com.labpro.model.enums.ParcelStatus;
import com.labpro.repository.BaseRepository;
import com.labpro.service.threading.Clock; // Ganti ke Parcel
import com.labpro.util.Page;
import com.labpro.util.Pageable;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class ParcelManagementController implements Initializable {

    @FXML private BorderPane dashboardRoot;
    @FXML private Label clockLabel;
    @FXML private PaginationController paginationControlController;

    // FXML Injections untuk Tabel Parsel
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> idColumn;
    @FXML private TableColumn<Parcel, String> dimensiColumn;
    @FXML private TableColumn<Parcel, Double> beratColumn;
    @FXML private TableColumn<Parcel, String> jenisBarangColumn;
    @FXML private TableColumn<Parcel, String> statusColumn;
    @FXML private TableColumn<Parcel, Parcel> editColumn;
    @FXML private TableColumn<Parcel, Parcel> deleteColumn;

    @FXML private Button addParcelButton;

    // Menggunakan ObservableList dari Parcel
    private final ObservableList<Parcel> masterData = FXCollections.observableArrayList();
    private Clock clock;
    private ParcelController parcelController;

    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.parcelController = new ParcelController(); 
        setupClock();
        loadAndDisplayData();
        setupTableColumns();
    }

    private Dimension3D parseDimensions(String dimStr) {
        if (dimStr == null || dimStr.trim().isEmpty()) {
            System.err.println("Dimension string cannot be null or empty. Using default (1,1,1).");
            return new Dimension3D(1, 1, 1);
        }
        String[] parts = dimStr.split("x");
        if (parts.length == 3) {
            try {
                double length = Double.parseDouble(parts[0].trim());
                double width = Double.parseDouble(parts[1].trim());
                double height = Double.parseDouble(parts[2].trim());
                return new Dimension3D(length, width, height);
            } catch (NumberFormatException e) {
                System.err.println("Error parsing dimension string numbers: '" + dimStr + "' - " + e.getMessage() + ". Using default (1,1,1).");
                return new Dimension3D(1, 1, 1);
            } catch (IllegalArgumentException e) {
                 System.err.println("Error creating Dimension3D with parsed values from '" + dimStr + "': " + e.getMessage() + ". Using default (1,1,1).");
                return new Dimension3D(1,1,1);
            }
        }
        System.err.println("Invalid dimension string format: '" + dimStr + "'. Expected 'length x width x height'. Using default (1,1,1).");
        return new Dimension3D(1,1,1);
    }

    private void loadAndDisplayData() {
        try {
            Pageable initialPageable = new Pageable(0, 1000); 
            Page<Parcel> parcelPage = parcelController.getParcelsPaged(initialPageable);

            masterData.clear();
            
            System.out.println("DEBUG: parcelPage = " + parcelPage);
            if (parcelPage != null) {
                System.out.println("DEBUG: parcelPage.hasContent() = " + parcelPage.hasContent());
                System.out.println("DEBUG: parcelPage.getContent().size() = " + 
                    (parcelPage.getContent() != null ? parcelPage.getContent().size() : "null"));
            }

            if (parcelPage != null && parcelPage.hasContent()) {
                masterData.addAll(parcelPage.getContent());
            } else {
                // Jika tidak ada data dari repository, load mock data untuk testing
                System.out.println("No data from repository, loading mock data...");
                loadMockData();
            }

            // LANGSUNG SET KE TABEL
            parcelTable.setItems(masterData);

            System.out.println("Total parsel dimuat ke tabel: " + masterData.size());
            
            // Debug: Print semua data yang dimuat
            for (Parcel p : masterData) {
                System.out.println("Loaded parcel: ID=" + p.getId() + 
                    ", Type=" + p.getItemType() + 
                    ", Status=" + p.getStatus());
            }
        } catch (Exception e) {
            System.err.println("Error in loadAndDisplayData: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback ke mock data jika ada error
            loadMockData();
            parcelTable.setItems(masterData);
        }
    }

    private void ensureRepositoryRegistered() {
        DataStore dataStore = DataStore.getInstance();
        BaseRepository<Parcel> parcelRepo = dataStore.getRepository(Parcel.class);
        
        if (parcelRepo == null) {
            System.err.println("Parcel repository not registered! Creating and registering...");
            // Assuming you have a ParcelRepository class
            // ParcelRepository newRepo = new ParcelRepository();
            // dataStore.register(Parcel.class, newRepo);
        } else {
            System.out.println("Parcel repository found with " + 
                parcelRepo.getEntities().size() + " entities");
        }
    }

    // Data diubah menjadi data parsel
    private void loadMockData() {
        masterData.clear(); // Bersihkan data lama jika ada

        try {
            Parcel parcel1 = new Parcel(parseDimensions("25 x 25 x 25"), 200.0, "Edodododododo");
            parcel1.setStatus(ParcelStatus.UNREGISTERED); // Status diatur setelah pembuatan objek
            masterData.add(parcel1);

            Parcel parcel2 = new Parcel(parseDimensions("30 x 20 x 15"), 500.0, "Barang Elektronik");
            parcel2.setStatus(ParcelStatus.UNREGISTERED);
            masterData.add(parcel2);

            Parcel parcel3 = new Parcel(parseDimensions("15 x 10 x 5"), 100.0, "Buku dan Dokumen");
            // Status default dari constructor adalah REGISTERED, jadi tidak perlu diubah jika targetnya REGISTERED
            // parcel3.setStatus(ParcelStatus.REGISTERED); // Ini sudah default
            masterData.add(parcel3);

            Parcel parcel4 = new Parcel(parseDimensions("40 x 30 x 20"), 1200.0, "Pakaian dan Aksesoris");
            masterData.add(parcel4); // Default REGISTERED

            Parcel parcel5 = new Parcel(parseDimensions("20 x 20 x 20"), 350.0, "Mainan Anak");
            parcel5.setStatus(ParcelStatus.UNREGISTERED);
            masterData.add(parcel5);

            Parcel parcel6 = new Parcel(parseDimensions("50 x 40 x 30"), 2500.0, "Peralatan Rumah Tangga");
            masterData.add(parcel6); // Default REGISTERED

            Parcel parcel7 = new Parcel(parseDimensions("10 x 5 x 2"), 50.0, "Kosmetik");
            masterData.add(parcel7); // Default REGISTERED

            Parcel parcel8 = new Parcel(parseDimensions("35 x 25 x 10"), 800.0, "Makanan Kering");
            parcel8.setStatus(ParcelStatus.UNREGISTERED);
            masterData.add(parcel8);

        } catch (Exception e) { // Menangkap ParcelException jika terjadi dari constructor Parcel
            System.err.println("Error loading mock data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupPagination() {
        int itemsPerPage = 10; // Jumlah item per halaman
        int totalPages = (int) Math.ceil((double) masterData.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1);

        paginationControlController.updatePaging(totalPages, 1);
        paginationControlController.setOnPageChange(newPage -> updateTablePage(newPage, itemsPerPage));
        updateTablePage(1, itemsPerPage);
    }
    
    private void updateTablePage(int page, int itemsPerPage) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, masterData.size());

        if (fromIndex < masterData.size()) {
            parcelTable.setItems(FXCollections.observableArrayList(masterData.subList(fromIndex, toIndex)));
        } else {
            parcelTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void setupTableColumns() {
        // Kolom data standar
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dimensiColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            if (parcel != null && parcel.getDimensions() != null) {
                Dimension3D dims = parcel.getDimensions();
                String dimStr = String.format("%.1f x %.1f x %.1f cm", dims.getLength(), dims.getWidth(), dims.getHeight());
                return new javafx.beans.property.SimpleStringProperty(dimStr);
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
        beratColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        jenisBarangColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        statusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name())
        );
        statusColumn.setCellFactory(column -> new TableCell<Parcel, String>() {
        @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label statusLabel = new Label(item.replace("_", " "));
                    statusLabel.getStyleClass().add("status-label"); // Kelas CSS umum
                    // Menambahkan kelas spesifik berdasarkan status
                    String styleClass = "status-" + item.toLowerCase(); // e.g., "status-registered"
                    statusLabel.getStyleClass().add(styleClass);
                    setGraphic(statusLabel);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        dimensiColumn.setCellFactory(column -> new TableCell<Parcel, String>() {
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

        beratColumn.setCellFactory(column -> new TableCell<Parcel, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setAlignment(Pos.CENTER); // Atur perataan ke tengah
                }
            }
        });

        jenisBarangColumn.setCellFactory(column -> new TableCell<Parcel, String>() {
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

        // Kustomisasi kolom Status dengan Label berwarna
        statusColumn.setCellFactory(column -> new TableCell<Parcel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(item);
                    statusLabel.getStyleClass().add("status-label");
                    // Menambahkan kelas CSS berdasarkan status
                    statusLabel.getStyleClass().add("status-" + item.toLowerCase());
                    setGraphic(statusLabel);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // Kustomisasi kolom Edit dengan tombol ikon
        editColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        editColumn.setCellFactory(column -> new TableCell<Parcel, Parcel>() {
            private final Button button = createIconButton("/assets/editIcon.png", "✎");

            {
                button.setOnAction(event -> {
                    Parcel parcel = getItem();
                    if (parcel != null) {
                        System.out.println("Edit parcel: " + parcel.getId());
                        // Tambahkan logika untuk membuka form edit di sini
                    }
                });
            }

            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                setGraphic(empty ? null : button);
                setAlignment(Pos.CENTER);
            }
        });

        // Kustomisasi kolom Delete dengan tombol ikon
        deleteColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue()));
        deleteColumn.setCellFactory(column -> new TableCell<Parcel, Parcel>() {
            private final Button button = createIconButton("/assets/deleteIcon.png", "🗑");

            {
                button.setOnAction(event -> {
                    Parcel parcel = getItem();
                    if (parcel != null) {
                        System.out.println("Delete parcel: " + parcel.getId());
                        // Tambahkan logika untuk konfirmasi dan hapus data di sini
                        getTableView().getItems().remove(parcel);
                    }
                });
            }
            
            @Override
            protected void updateItem(Parcel parcel, boolean empty) {
                super.updateItem(parcel, empty);
                setGraphic(empty ? null : button);
                setAlignment(Pos.CENTER);
            }
        });
    }

    // Helper method untuk membuat tombol ikon
    private Button createIconButton(String iconPath, String fallbackText) {
        Button button = new Button();
        try {
            Image icon = new Image(getClass().getResourceAsStream(iconPath));
            ImageView iconView = new ImageView(icon);
            iconView.setFitHeight(20);
            iconView.setFitWidth(20);
            button.setGraphic(iconView);
            button.getStyleClass().add("icon-button");
        } catch (Exception e) {
            System.err.println("Icon not found: " + iconPath);
            button.setText(fallbackText); // Teks cadangan jika ikon tidak ditemukan
        }
        return button;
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

    @FXML
    private void handleAddParcelAction(ActionEvent event) {
        try {
            // 1. Load FXML untuk modal
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/parcel/AddParcelModal.fxml"));
            Parent modalRoot = loader.load();

            // (Opsional) Dapatkan controller modal jika perlu interaksi sebelum ditampilkan
            // AddParcelModalController addParcelModalController = loader.getController();

            // 2. Buat Stage baru untuk modal
            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL); // Blokir window utama
            // Tentukan owner dari modal ini adalah stage dari tombol yang diklik (atau scene utama)
            modalStage.initOwner(addParcelButton.getScene().getWindow()); 
            
            // Gunakan StageStyle.TRANSPARENT agar style dari AnchorPane (radius, shadow) di FXML modal terlihat
            modalStage.initStyle(StageStyle.TRANSPARENT);

            Scene modalScene = new Scene(modalRoot);
            // Agar background transparan dari AnchorPane di FXML modal berfungsi
            modalScene.setFill(null); 
            modalStage.setScene(modalScene);

            // 3. Terapkan efek blur pada background
            if (dashboardRoot != null) {
                dashboardRoot.setEffect(new GaussianBlur(10)); // Angka 10 adalah radius blur, bisa disesuaikan
            }

            // 4. Tampilkan modal dan tunggu sampai ditutup
            modalStage.showAndWait();

            // 5. Hapus efek blur setelah modal ditutup
            if (dashboardRoot != null) {
                dashboardRoot.setEffect(null);
            }

            // TODO: Tambahkan logika untuk merefresh tabel parsel jika parsel baru berhasil ditambahkan
            // refreshTableData(); 

        } catch (IOException e) {
            e.printStackTrace();
            // Tampilkan pesan error ke pengguna jika gagal memuat modal
            System.err.println("Gagal memuat AddParcelModal.fxml: " + e.getMessage());
            // Anda bisa menggunakan Alert di sini
        }
    }
}
