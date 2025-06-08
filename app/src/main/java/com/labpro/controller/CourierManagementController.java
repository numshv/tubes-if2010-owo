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
        loadDataFromRepository();
        setupTableColumns();
        setupPagination();
        setupTableProperties();
    }

    private void loadDataFromRepository() {
        if (this.courierRepository != null) {
            // Langsung ambil data dari repository, jangan filter yang soft-deleted di sini
            // agar tetap bisa ditampilkan jika ada fitur "show deleted" nanti.
            // Untuk sekarang, kita filter saja agar hanya yang aktif yang masuk list.
            this.allCouriers = this.courierRepository.findActive(); // findActive() akan memfilter kurir yang isActive=true
            
            System.out.println(this.allCouriers.size() + " active couriers loaded from repository.");
            
            // Hapus logika fallback ke data dummy. Biarkan kosong jika memang tidak ada data.
            // Tabel akan otomatis menampilkan pesan "placeholder" jika kosong.

        } else {
            System.err.println("CourierRepository not found. Courier list will be empty.");
            this.allCouriers = new ArrayList<>(); // Inisialisasi list kosong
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
        setupActionColumn(editColumn, "/assets/edit_icon.png", "edit-button", this::handleEditCourier);
        setupActionColumn(deleteColumn, "/assets/delete_icon.png", "delete-button", this::handleDeleteCourier);
    }

    private void setupActionColumn(TableColumn<Courier, Void> column, String iconPath, String styleClass, java.util.function.Consumer<Courier> handler) {
        column.setCellFactory(param -> new TableCell<Courier, Void>() {
            private final Button btn = new Button();
            {
                try {
                    ImageView iconView = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
                    iconView.setFitHeight(16);
                    iconView.setFitWidth(16);
                    btn.setGraphic(iconView);
                } catch (Exception e) {
                    // Fallback jika ikon gagal dimuat
                    btn.setText(styleClass.equals("edit-button") ? "E" : "D");
                    System.err.println("Gagal memuat ikon: " + iconPath);
                }
                
                btn.getStyleClass().add(styleClass);
                btn.setStyle("-fx-background-color: transparent;");
                btn.setCursor(javafx.scene.Cursor.HAND);
                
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
                        controller.getSelectedDob(),
                        controller.getEnteredNomorTelepon()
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

    // In app/src/main/java/com/labpro/controller/CourierManagementController.java

    private void handleEditCourier(Courier courier) {
        if (courier == null) return;
        try {
            // 1. Muat FXML untuk dialog edit
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/EditCourierDialog.fxml"));
            Parent root = loader.load();

            // 2. Dapatkan controller dari dialog untuk mengirim data
            EditCourierDialogController controller = loader.getController();
            controller.setCourierToEdit(courier); // Kirim objek kurir yang akan diedit

            // 3. Tampilkan dialog sebagai modal
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit Courier");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(courierTable.getScene().getWindow()); // Set owner
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            dialogStage.showAndWait(); // Tunggu sampai dialog ditutup

            // 4. Proses data jika pengguna menekan tombol "Save"
            if (controller.isSaveClicked()) {
                // Buat DTO (Data Transfer Object) dari data yang sudah diubah di dialog
                CourierDTO dto = new CourierDTO(
                    courier.getName(),
                    (courier.getUser() != null) ? courier.getUser().getUsername() : "", // Dapatkan username
                    courier.getGender(),
                    courier.getPhotoPath(),
                    courier.getBirthDate(),
                    courier.getNomorTelepon()
                );

                // Panggil controller utama untuk melakukan update
                courierController.updateCourier(courier.getId(), dto);

                // Refresh tabel untuk menampilkan perubahan
                courierTable.refresh();
                System.out.println("Data kurir berhasil diperbarui.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Tidak dapat membuka dialog edit kurir.");
        } catch (NotFoundException | ValidationException | CourierException e) {
            showAlert(Alert.AlertType.ERROR, "Update Gagal", e.getUserMessage());
        }
    }

    private void handleDeleteCourier(Courier courier) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Kurir: " + courier.getName());
        alert.setContentText("Apakah Anda yakin ingin menghapus kurir ini? Aksi ini akan menonaktifkan kurir (soft delete).");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    courierController.softDeleteCourier(courier.getId());
                    
                    // PENTING: Panggil ulang loadDataFromRepository() untuk menyegarkan daftar 'allCouriers'
                    // dengan data terbaru dari repository (yang sekarang tidak lagi menyertakan kurir yang dihapus).
                    loadDataFromRepository();
                    setupPagination(); // Atur ulang paginasi berdasarkan data baru
                    
                    System.out.println("Kurir berhasil di-soft delete.");

                } catch (NotFoundException e) {
                    showAlert(Alert.AlertType.ERROR, "Gagal Menghapus", e.getUserMessage());
                }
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