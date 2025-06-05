package com.labpro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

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

    // Full list of all couriers
    private List<Courier> allCouriers;
    // Observable list for current page display
    private ObservableList<Courier> currentPageCouriers;
    private int currentPage = 1;
    private final int itemsPerPage = 5;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTimeLabel();
        setupDummyData();
        setupTableColumns();
        setupTableProperties();
        updateTableData();
        updatePagination();
    }

    private void setupTimeLabel() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        timeLabel.setText(formatter.format(now) + " PM");
    }

    private void setupDummyData() {
        allCouriers = new ArrayList<>();
        currentPageCouriers = FXCollections.observableArrayList();

        // Create dummy courier data
        allCouriers.addAll(createDummyCouriers());
    }

    private List<Courier> createDummyCouriers() {
        List<Courier> couriers = new ArrayList<>();

        couriers.add(new Courier("1", "Muhammad Edo Edo Muhammad Muhammad", "binary", "27/04/2005", "/images/courier1.jpg"));
        couriers.add(new Courier("2", "Muhammad Edo Edo Muhammad Muhammad", "he/him", "27/04/2025", "/images/courier2.jpg"));
        couriers.add(new Courier("3", "Muhammad Edo Edo Muhammad Muhammad", "she/her", "27/04/2005BC", "/images/courier3.jpg"));
        couriers.add(new Courier("4", "Muhammad Edo Edo Muhammad Muhammad", "they/them", "27/04/2005", "/images/courier4.jpg"));
        couriers.add(new Courier("5", "Ahmad Budi Santoso", "he/him", "15/08/1990", "/images/courier5.jpg"));
        couriers.add(new Courier("6", "Siti Nurhaliza", "she/her", "22/03/1995", "/images/courier6.jpg"));
        couriers.add(new Courier("7", "Andi Wijaya", "he/him", "10/12/1988", "/images/courier7.jpg"));
        couriers.add(new Courier("8", "Maya Sari", "she/her", "05/07/1992", "/images/courier8.jpg"));
        couriers.add(new Courier("9", "Rizki Pratama", "he/him", "18/11/1993", "/images/courier9.jpg"));
        couriers.add(new Courier("10", "Dewi Lestari", "she/her", "30/09/1991", "/images/courier10.jpg"));

        // Add more dummy data to test pagination
        for (int i = 11; i <= 25; i++) {
            couriers.add(new Courier(String.valueOf(i), "Courier " + i, "he/him", "01/01/1990", "/images/default-avatar.png"));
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
        System.out.println("Add courier clicked");
        // TODO: Implement add courier functionality
        // This could open a dialog or navigate to an add courier form
    }

    private void handleEditCourier(Courier courier) {
        System.out.println("Edit courier: " + courier.getName());
        // TODO: Implement edit courier functionality
        // This could open a dialog or navigate to an edit courier form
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
        private String gender;
        private String dateOfBirth;
        private String photoPath;

        public Courier(String id, String name, String gender, String dateOfBirth, String photoPath) {
            this.id = id;
            this.name = name;
            this.gender = gender;
            this.dateOfBirth = dateOfBirth;
            this.photoPath = photoPath;
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }

        public String getDateOfBirth() { return dateOfBirth; }
        public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

        public String getPhotoPath() { return photoPath; }
        public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    }
}