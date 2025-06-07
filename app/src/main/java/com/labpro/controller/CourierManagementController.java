package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.datastore.DataStore;
import com.labpro.dto.CourierDTO;
import com.labpro.exception.CourierException;
import com.labpro.exception.NotFoundException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.Gender;
import com.labpro.repository.CourierRepository;
import com.labpro.service.threading.Clock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class CourierManagementController implements Initializable {

    @FXML private Label greetingLabel;
    @FXML private Label timeLabel;
    @FXML private Button addButton;
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> photoColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, Gender> genderColumn;
    @FXML private TableColumn<Courier, LocalDate> dobColumn;
    @FXML private TableColumn<Courier, Void> editColumn;
    @FXML private TableColumn<Courier, Void> deleteColumn;
    @FXML private PaginationController paginationControlController;

    // Full list of all couriers
    private List<Courier> allCouriers;
    // Observable list for current page display
    private ObservableList<Courier> currentPageCouriers;
    private int currentPage = 1;
    private final int itemsPerPage = 5;
    

    private CourierRepository courierRepository;
    private CourierController courierController;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupClock();
        this.courierController = new CourierController();
// 1. Dapatkan instance repository dari DataStore
        this.courierRepository = (CourierRepository) DataStore.getInstance().getRepository(Courier.class);

        // 2. Ganti pemanggilan setupDummyData() dengan metode baru
        if (this.courierRepository != null) {
            loadDataFromRepository();
        } else {
            // Fallback ke data dummy jika repository tidak ditemukan
            System.err.println("CourierRepository not found. Falling back to dummy data.");
            setupDummyData();
        }
        setupTableColumns();
        setupPagination();
        setupTableProperties();
    }

    private void loadDataFromRepository() {
        // Ambil semua data kurir dari repository
        this.allCouriers = new ArrayList<>(courierRepository.findAll());
        
        // Jika repository kosong setelah load, mungkin file JSON-nya kosong.
        // Anda bisa memilih untuk tetap menggunakan data dummy sebagai fallback.
        if (this.allCouriers.isEmpty()) {
            System.out.println("No couriers found in repository. Loading dummy data as a fallback.");
            setupDummyData();
        } else {
            System.out.println(this.allCouriers.size() + " couriers loaded from repository.");
        }
    }

    private void setupPagination() {
        int totalPages = (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1);

        paginationControlController.updatePaging(totalPages, 1);
        paginationControlController.setOnPageChange(newPage -> updateTablePage(newPage, itemsPerPage));
        updateTablePage(1, itemsPerPage);
    }

    private void updateTablePage(int page, int itemsPerPage) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, allCouriers.size());

        if (fromIndex < allCouriers.size()) {
            courierTable.setItems(FXCollections.observableArrayList(allCouriers.subList(fromIndex, toIndex)));
        } else {
            courierTable.setItems(FXCollections.emptyObservableList());
        }
    }

    private void setupClock() {
        if (timeLabel != null) {
            timeLabel.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        }
        System.out.println(Clock.getInstance().hourMinuteTimeProperty());
        timeLabel.textProperty().bind(Clock.getInstance().hourMinuteTimeProperty());
    }


    private void setupDummyData() {
        try {
            allCouriers = createDummyCouriers();
        } catch (Exception e) {
            e.printStackTrace();
            allCouriers = new ArrayList<>(); // Inisialisasi list kosong jika ada error
        }
    }

    private List<Courier> createDummyCouriers() throws CourierException {
        List<Courier> couriers = new ArrayList<>();
        couriers.add(new Courier("Muhammad Edo", Gender.MALE, LocalDate.of(2005, 4, 27), "/images/courier1.jpg"));
        couriers.add(new Courier("Siti Aminah", Gender.FEMALE, LocalDate.of(1998, 8, 15), "/images/courier2.jpg"));

        for (int i = 3; i <= 25; i++) {
            couriers.add(new Courier(
                    "Kurir " + i,
                    (i % 2 == 0) ? Gender.MALE : Gender.FEMALE,
                    LocalDate.of(1995, 1, 1).plusYears(i - 3),
                    "/images/default-avatar.png"
            ));
        }
        return couriers;
    }

    private void setupTableColumns() {
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photoPath"));
        photoColumn.setCellFactory(param -> new TableCell<Courier, String>() {
            private final ImageView imageView = new ImageView();
            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                if (empty || imagePath == null || imagePath.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        Image image = new Image(getClass().getResourceAsStream(imagePath));
                        if(image.isError()) throw new Exception("Image not found");
                        imageView.setImage(image);
                    } catch (Exception e) {
                        // Jika path gambar spesifik gagal, gunakan default
                        imageView.setImage(new Image(getClass().getResourceAsStream("/assets/default-avatar.png")));
                    }
                    imageView.setFitWidth(40);
                    imageView.setFitHeight(40);
                    setGraphic(imageView);
                }
                setAlignment(Pos.CENTER);
            }
        });

        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        // Kolom Gender: Mengambil enum Gender dan menampilkan namanya
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        genderColumn.setCellFactory(column -> new TableCell<Courier, Gender>() {
            @Override
            protected void updateItem(Gender item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    // Mengubah MALE -> Male, FEMALE -> Female
                    setText(item.name().charAt(0) + item.name().substring(1).toLowerCase());
                }
                setAlignment(Pos.CENTER);
            }
        });

        // PropertyValueFactory akan mengambil objek LocalDate dari courier.getBirthDate()
        dobColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));

        dobColumn.setCellFactory(column -> new TableCell<Courier, LocalDate>() { // <<-- UBAH TIPE KEDUA MENJADI LocalDate
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) { // Sekarang ini adalah override yang VALID
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(formatter));
                }
                setAlignment(Pos.CENTER);
            }
        });
        // Kolom Aksi (Edit dan Delete)
        setupActionColumn(editColumn, "✏️", "edit-button", this::handleEditCourier);
        setupActionColumn(deleteColumn, "🗑️", "delete-button", this::handleDeleteCourier);
    }

    private void setupActionColumn(TableColumn<Courier, Void> column, String buttonText, String styleClass, java.util.function.Consumer<Courier> handler) {
        column.setCellFactory(param -> new TableCell<Courier, Void>() {
            private final Button btn = new Button(buttonText);
            {
                btn.getStyleClass().add(styleClass);
                btn.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    handler.accept(courier);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupTableProperties() {
        courierTable.setFixedCellSize(60); // Tinggi baris yang lebih sesuai untuk gambar
    }

    private void updateTableData() {
        // Calculate start and end indices for current page
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allCouriers.size());

        // Clear current page data
        currentPageCouriers.clear();

        // Add items for current page
        if (startIndex < allCouriers.size()) {
            currentPageCouriers.addAll(allCouriers.subList(startIndex, endIndex));
        }

        // Set the table items to current page data
        courierTable.setItems(currentPageCouriers);
    }

    @FXML
    private void handleAddCourier() {
        System.out.println("Tombol tambah kurir ditekan.");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/AddCourierDialog.fxml"));
            Parent root = loader.load();
            AddCourierDialogController controller = loader.getController();

            Stage dialogStage = new Stage();
            // ... (kode setup dialog stage)
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            // Cek apakah pengguna menekan tombol "Add" di dialog
            if (controller.isSaveClicked()) {
                try {
                    // Ambil semua data dari getter yang baru dibuat di dialog
                    CourierDTO dto = new CourierDTO(
                        controller.getEnteredName(),
                        controller.getEnteredUsername(), // <-- Ambil username
                        controller.getSelectedGender(),
                        controller.getSelectedPhotoPath(),
                        controller.getSelectedDob()
                    );

                    // Kirim DTO ke controller untuk diproses
                    courierController.createCourier(dto);

                    // Muat ulang data untuk memperbarui UI
                    loadDataFromRepository();
                    setupPagination();

                    System.out.println("Kurir baru '" + dto.name + "' dan user terkait berhasil dibuat.");

                } catch (ValidationException | CourierException e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Menambahkan Kurir", e.getUserMessage());
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat membuka dialog tambah kurir: " + e.getMessage());
        }
    }

    // Tambahkan metode helper ini jika belum ada untuk menampilkan alert
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void handleEditCourier(Courier courier) {
        if (courier == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/EditCourierDialog.fxml"));
            Parent root = loader.load();
            EditCourierDialogController controller = loader.getController();
            controller.setCourierToEdit(courier);

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit Courier");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            if (courierTable != null && courierTable.getScene() != null) {
                dialogStage.initOwner(courierTable.getScene().getWindow());
            }
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                try {
                    // Dapatkan username dari objek User yang terhubung
                    String username = (courier.getUser() != null) ? courier.getUser().getUsername() : "";

                    // Panggil konstruktor DTO dengan 5 argumen
                    CourierDTO dto = new CourierDTO(
                        courier.getName(),
                        username,
                        courier.getGender(),
                        courier.getPhotoPath(),
                        courier.getBirthDate()
                    );
                    
                    courierController.updateCourier(courier.getId(), dto);
                    
                    courierTable.refresh();
                    System.out.println("Kurir berhasil diupdate di repository.");

                } catch (NotFoundException | ValidationException | CourierException e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Mengupdate Kurir", e.getUserMessage());
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat membuka dialog edit kurir: " + e.getMessage());
        }
    }

    private void handleDeleteCourier(Courier courier) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        // ... (kode setup alert)
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // -- BAGIAN YANG DIUBAH --
                try {
                    // 1. Panggil controller untuk melakukan soft delete
                    courierController.softDeleteCourier(courier.getId()); //

                    // 2. Muat ulang data dari repository untuk memperbarui UI
                    loadDataFromRepository();
                    setupPagination();
                    System.out.println("Kurir berhasil di-soft delete dari repository.");

                } catch (NotFoundException e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Menghapus", e.getUserMessage()); //
                }
                // -- AKHIR BAGIAN YANG DIUBAH --
            }
        });
    }

    // Method to set courier list from external source
    public void setCourierList(List<Courier> couriers) {
        allCouriers.clear();
        allCouriers.addAll(couriers);
        currentPage = 1; // Reset to first page
    }

    // Method to add a new courier
    public void addCourier(Courier courier) {
        allCouriers.add(courier);
    }


}