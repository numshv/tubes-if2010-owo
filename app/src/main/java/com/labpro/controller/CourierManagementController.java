package com.labpro.controller;

import com.labpro.service.threading.Clock;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class CourierManagementController implements Initializable {

    @FXML private Label greetingLabel;
    @FXML private Label timeLabel;
    @FXML private Button addButton;
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> photoColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, String> dobColumn;
    @FXML private TableColumn<Courier, Void> editColumn;
    @FXML private TableColumn<Courier, Void> deleteColumn;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    @FXML private PaginationController paginationControlController;

    // Full list of all couriers
    private List<Courier> allCouriers;
    // Observable list for current page display
    private ObservableList<Courier> currentPageCouriers;
    private int currentPage = 1;
    private final int itemsPerPage = 5;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupClock();
        setupDummyData();
        setupTableColumns();
        setupTableProperties();
        updateTableData();
        setupPagination();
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
        allCouriers = new ArrayList<>();
        currentPageCouriers = FXCollections.observableArrayList();

        // Create dummy courier data
        allCouriers.addAll(createDummyCouriers());
    }

    private List<Courier> createDummyCouriers() {
        List<Courier> couriers = new ArrayList<>();
        // Contoh data dummy yang diperbarui
        couriers.add(new Courier("1", "Muhammad Edo", "edo123", "Laki-laki", "27/04/2005", "081234567890", "/images/courier1.jpg"));
        couriers.add(new Courier("2", "Siti Aminah", "siti_a", "Perempuan", "15/08/1998", "081209876543", "/images/courier2.jpg"));
        // ... tambahkan data dummy lainnya dengan field baru ...

        for (int i = 3; i <= 25; i++) {
            couriers.add(new Courier(
                    String.valueOf(i),
                    "Kurir " + i,
                    "kurir" + i,
                    (i % 2 == 0) ? "Laki-laki" : "Perempuan",
                    "01/01/1995",
                    "080000000" + String.format("%02d", i),
                    "/images/default-avatar.png"
            ));
        }
        return couriers;
    }

    private void setupTableColumns() {
        // Photo column
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photoPath"));
        photoColumn.setCellFactory(new Callback<TableColumn<Courier, String>, TableCell<Courier, String>>() {
            @Override
            public TableCell<Courier, String> call(TableColumn<Courier, String> param) {
                return new TableCell<Courier, String>() {
                    private final ImageView imageView = new ImageView();

                    @Override
                    protected void updateItem(String imagePath, boolean empty) {
                        super.updateItem(imagePath, empty);
                        if (empty || imagePath == null) {
                            setGraphic(null);
                        } else {
                            try {
                                // Use default image if path doesn't exist
                                Image image = new Image(getClass().getResourceAsStream("/images/default-avatar.png"));
                                imageView.setImage(image);
                                imageView.setFitWidth(40);
                                imageView.setFitHeight(40);
                                imageView.setPreserveRatio(true);
                                imageView.getStyleClass().add("courier-photo");
                                setGraphic(imageView);
                            } catch (Exception e) {
                                // If image loading fails, show placeholder
                                Label placeholder = new Label("👤");
                                placeholder.setStyle("-fx-font-size: 24px;");
                                setGraphic(placeholder);
                            }
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });

        // Name column
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setCellFactory(column -> {
            return new TableCell<Courier, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);
                    }
                    setAlignment(Pos.CENTER);
                }
            };
        });

        // Gender column
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        genderColumn.setCellFactory(column -> {
            return new TableCell<Courier, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);
                    }
                    setAlignment(Pos.CENTER);
                }
            };
        });

        // Date of birth column
        dobColumn.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        dobColumn.setCellFactory(column -> {
            return new TableCell<Courier, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item);
                    }
                    setAlignment(Pos.CENTER);
                }
            };
        });

        // Edit column
        editColumn.setCellFactory(new Callback<TableColumn<Courier, Void>, TableCell<Courier, Void>>() {
            @Override
            public TableCell<Courier, Void> call(TableColumn<Courier, Void> param) {
                return new TableCell<Courier, Void>() {
                    private final Button editBtn = new Button("✏️");

                    {
                        editBtn.getStyleClass().add("edit-button");
                        editBtn.setOnAction(event -> {
                            Courier courier = getTableView().getItems().get(getIndex());
                            handleEditCourier(courier);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(editBtn);
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });

        // Delete column
        deleteColumn.setCellFactory(new Callback<TableColumn<Courier, Void>, TableCell<Courier, Void>>() {
            @Override
            public TableCell<Courier, Void> call(TableColumn<Courier, Void> param) {
                return new TableCell<Courier, Void>() {
                    private final Button deleteBtn = new Button("🗑️");

                    {
                        deleteBtn.getStyleClass().add("delete-button");
                        deleteBtn.setOnAction(event -> {
                            Courier courier = getTableView().getItems().get(getIndex());
                            handleDeleteCourier(courier);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(deleteBtn);
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });
    }

    private void setupTableProperties() {
        // Disable scrollbars and set fixed row height
        courierTable.setRowFactory(tv -> {
            TableRow<Courier> row = new TableRow<>();
            return row;
        });

        // Set the table to show exactly itemsPerPage rows
        courierTable.setFixedCellSize(50); // Set a fixed row height
        courierTable.setPrefHeight(itemsPerPage * 50 + 30); // Header height + rows
        courierTable.setMaxHeight(itemsPerPage * 50 + 30);
        courierTable.setMinHeight(itemsPerPage * 50 + 30);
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

    private void updatePagination() {
        int totalPages = (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
        pageLabel.setText(String.valueOf(currentPage));

        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);

        // Update table data for current page
        updateTableData();
    }

    @FXML
    private void handleAddCourier() {
        System.out.println("courier add: ");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/AddCourierDialog.fxml")); // Sesuaikan path ke FXML Anda
            Parent root = loader.load();

            AddCourierDialogController controller = loader.getController();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add New Courier");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            if (addButton != null && addButton.getScene() != null) { // addButton adalah tombol Add di CourierManagementView
                dialogStage.initOwner(addButton.getScene().getWindow());
            }
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            // Terapkan CSS jika belum otomatis dari FXML root
            // scene.getStylesheets().add(getClass().getResource("/com/labpro/css/CourierDialog.css").toExternalForm());


            dialogStage.showAndWait();

            CourierManagementController.Courier newCourier = controller.getNewCourier();
            if (newCourier != null) {
                allCouriers.add(0, newCourier); // Tambah di awal list
                updatePagination(); // Update tabel dan pagination
                System.out.println("Courier added: " + newCourier.getName());
            }

        } catch (IOException e) {
            e.printStackTrace();
            // Tampilkan alert error
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open add courier dialog: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void handleEditCourier(Courier courier) {
        System.out.println("courier edit: " + courier.getName());
        if (courier == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/EditCourierDialog.fxml")); // Sesuaikan path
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
            // scene.getStylesheets().add(getClass().getResource("/com/labpro/css/CourierDialog.css").toExternalForm());


            dialogStage.showAndWait();

            if (controller.isSaveClicked()) {
                // Objek courier sudah termodifikasi, cukup refresh tabel
                courierTable.refresh();
                System.out.println("Courier updated: " + courier.getName());
            }

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open edit courier dialog: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void handleDeleteCourier(Courier courier) {
        System.out.println("Delete courier: " + courier.getName());

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Courier");
        alert.setHeaderText("Are you sure you want to delete this courier?");
        alert.setContentText("Courier: " + courier.getName());

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Remove from the main list
                allCouriers.remove(courier);

                // Check if current page is now empty and adjust if necessary
                int totalPages = (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }

                updatePagination();
            }
        });
    }

    @FXML
    private void handlePrevPage() {
        if (currentPage > 1) {
            currentPage--;
            updatePagination();
        }
    }

    @FXML
    private void handleNextPage() {
        int totalPages = (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
        }
    }

    // Method to set courier list from external source
    public void setCourierList(List<Courier> couriers) {
        allCouriers.clear();
        allCouriers.addAll(couriers);
        currentPage = 1; // Reset to first page
        updatePagination();
    }

    // Method to add a new courier
    public void addCourier(Courier courier) {
        allCouriers.add(courier);
        updatePagination();
    }

    // Method to get total number of pages
    public int getTotalPages() {
        return (int) Math.ceil((double) allCouriers.size() / itemsPerPage);
    }

    // Method to get current page
    public int getCurrentPage() {
        return currentPage;
    }

    // Courier model class
    public static class Courier {
        private String id;
        private String name;
        private String username; // BARU
        private String gender;
        private String dateOfBirth; // Sebaiknya String jika dari DatePicker, atau LocalDate
        private String nomorTelepon; // BARU
        private String photoPath; // Path ke file gambar

        // Konstruktor diperbarui
        public Courier(String id, String name, String username, String gender, String dateOfBirth, String nomorTelepon, String photoPath) {
            this.id = id;
            this.name = name;
            this.username = username;
            this.gender = gender;
            this.dateOfBirth = dateOfBirth;
            this.nomorTelepon = nomorTelepon;
            this.photoPath = photoPath;
        }

        // Getters dan setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getUsername() { return username; } // Getter BARU
        public void setUsername(String username) { this.username = username; } // Setter BARU

        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }

        public String getDateOfBirth() { return dateOfBirth; }
        public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

        public String getNomorTelepon() { return nomorTelepon; } // Getter BARU
        public void setNomorTelepon(String nomorTelepon) { this.nomorTelepon = nomorTelepon; } // Setter BARU

        public String getPhotoPath() { return photoPath; }
        public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    }
}