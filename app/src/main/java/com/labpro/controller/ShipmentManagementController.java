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
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class ShipmentManagementController implements Initializable {

    @FXML private Label greetingLabel;
    @FXML private Label timeLabel;
    @FXML private Button addButton;
    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> idColumn;
    @FXML private TableColumn<Shipment, String> alamatColumn;
    @FXML private TableColumn<Shipment, String> tipeColumn;
    @FXML private TableColumn<Shipment, String> statusColumn;
    @FXML private TableColumn<Shipment, String> tglKirimColumn;
    @FXML private TableColumn<Shipment, String> tglDiperbaruiColumn;
    @FXML private TableColumn<Shipment, Void> moreInfoColumn;
    @FXML private TableColumn<Shipment, Void> parcelsColumn;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    @FXML
    private ComboBox<String> statusFilterComboBox;

    private Consumer<String> onFilterChangeCallback;
    @FXML
    private ComboBox<String> tipeFilterComboBox;

    @FXML
    private TextField searchField;

    @FXML
    private ImageView searchIcon;

    @FXML
    private StackPane searchbarContainer;


    // Full list of all Shipment
    private List<Shipment> allShipments;
    // Observable list for current page display
    private ObservableList<Shipment> currentPageShipments;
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
        statusFilterComboBox.setItems(FXCollections.observableArrayList(
                "Menunggu Kurir", "Dikirim", "Tiba di Tujuan", "Gagal"
        ));
        statusFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (onFilterChangeCallback != null) {
                onFilterChangeCallback.accept(newVal);
            }
        });
        tipeFilterComboBox.setItems(FXCollections.observableArrayList(
                "Domestik", "Internasional"
        ));
        tipeFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (onFilterChangeCallback != null) {
                onFilterChangeCallback.accept(newVal);
            }
        });
        // Initialize the searchbar
        setupSearchField();
        setupSearchIcon();

        // Ensure the TextField starts unfocused to show placeholder
        searchField.setFocusTraversable(false);

        // Set focus traversable back to true after a short delay
        javafx.application.Platform.runLater(() -> {
            searchField.setFocusTraversable(true);
        });


        searchField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                searchbarContainer.getStyleClass().remove("unfocused");
                if (!searchbarContainer.getStyleClass().contains("focused")) {
                    searchbarContainer.getStyleClass().add("focused");
                }
            } else {
                searchbarContainer.getStyleClass().remove("focused");
                if (!searchbarContainer.getStyleClass().contains("unfocused")) {
                    searchbarContainer.getStyleClass().add("unfocused");
                }
            }
        });
    }

    public void setOnFilterChanged(Consumer<String> callback) {
        this.onFilterChangeCallback = callback;
    }

    public String getSelectedStatus() {
        return statusFilterComboBox.getValue();
    }

    public void clearStatusSelection() {
        statusFilterComboBox.getSelectionModel().clearSelection();
    }

    public String getSelectedTipe() {
        return tipeFilterComboBox.getValue();
    }

    public void clearTipeSelection() {
        tipeFilterComboBox.getSelectionModel().clearSelection();
    }

    private void setupTimeLabel() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        timeLabel.setText(formatter.format(now) + " PM");
    }

    private void setupDummyData() {
        allShipments = new ArrayList<>();
        currentPageShipments = FXCollections.observableArrayList();

        // Create dummy Shipment data
        allShipments.addAll(createDummyShipments());
    }

    private List<Shipment> createDummyShipments() {
        List<Shipment> shipments = new ArrayList<>();

        shipments.add(new Shipment("123456", "Jl. Tungtungtung sahurr hur hur sahurr", "Internasional", "Menunggu Konfirmasi", "22-02-1984", "22-03-1984"));

        // Add more dummy data to test pagination
        for (int i = 123457; i <= 123490; i++) {
            shipments.add(new Shipment(String.valueOf(i), "Jl. Tungtungtung sahurr hur hur sahurr", "Internasional", "Menunggu Konfirmasi", "06-01-2019","06-01-2019"));
        }

        return shipments;
    }

    private void setupTableColumns() {

        // id column
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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

        // alamat column
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        alamatColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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

        // tipe column
        tipeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe"));
        tipeColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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


        // status column
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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


        // tgl kirim column
        tglKirimColumn.setCellValueFactory(new PropertyValueFactory<>("tglKirim"));
        tglKirimColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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

        // tgl diperbarui column
        tglDiperbaruiColumn.setCellValueFactory(new PropertyValueFactory<>("tglDiperbarui"));
        tglDiperbaruiColumn.setCellFactory(column -> {
            return new TableCell<Shipment, String>() {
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

        // parcel column
        parcelsColumn.setCellFactory(new Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>>() {
            @Override
            public TableCell<Shipment, Void> call(TableColumn<Shipment, Void> param) {
                return new TableCell<Shipment, Void>() {
                    private final Button parcelsBtn = new Button("", new ImageView(new Image(getClass().getResourceAsStream("/assets/parcelsIcon.png"), 16, 16, true, true)));

                    {
                        parcelsBtn.getStyleClass().add("parcel-button");
                        parcelsBtn.setOnAction(event -> {
                            Shipment shipment = getTableView().getItems().get(getIndex());
                            handleViewParcels(shipment);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(parcelsBtn);
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });

        // more info column
        moreInfoColumn.setCellFactory(new Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>>() {
            @Override
            public TableCell<Shipment, Void> call(TableColumn<Shipment, Void> param) {
                return new TableCell<Shipment, Void>() {
                    private final Button moreInfoBtn = new Button("", new ImageView(new Image(getClass().getResourceAsStream("/assets/moreInfoIcon.png"), 16, 16, true, true)));


                    {
                        moreInfoBtn.getStyleClass().add("more-info-button");
                        moreInfoBtn.setOnAction(event -> {
                            Shipment shipment = getTableView().getItems().get(getIndex());
                            handleViewTracking(shipment);
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(moreInfoBtn);
                        }
                        setAlignment(Pos.CENTER);
                    }
                };
            }
        });
    }

    private void setupTableProperties() {
        // Disable scrollbars and set fixed row height
        shipmentTable.setRowFactory(tv -> {
            TableRow<Shipment> row = new TableRow<>();
            return row;
        });

        // Set the table to show exactly itemsPerPage rows
        shipmentTable.setFixedCellSize(50); // Set a fixed row height
        shipmentTable.setPrefHeight(itemsPerPage * 50 + 30); // Header height + rows
        shipmentTable.setMaxHeight(itemsPerPage * 50 + 30);
        shipmentTable.setMinHeight(itemsPerPage * 50 + 30);
    }

    private void updateTableData() {
        // Calculate start and end indices for current page
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allShipments.size());

        // Clear current page data
        currentPageShipments.clear();

        // Add items for current page
        if (startIndex < allShipments.size()) {
            currentPageShipments.addAll(allShipments.subList(startIndex, endIndex));
        }

        // Set the table items to current page data
        shipmentTable.setItems(currentPageShipments);
    }

    private void updatePagination() {
        int totalPages = (int) Math.ceil((double) allShipments.size() / itemsPerPage);
        pageLabel.setText(String.valueOf(currentPage));

        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);

        // Update table data for current page
        updateTableData();
    }

    @FXML
    private void handleAddShipment() {
        System.out.println("Add Shipment clicked");
        // TODO: Implement add Shipment functionality
        // This could open a dialog or navigate to an add Shipment form
    }

    private void handleViewParcels(Shipment shipment) {
        // TODO: Implement Shipment functionality
        // This could open a dialog or navigate to an  Shipment form
    }

    private void handleViewTracking(Shipment shipment) {
        //TODO: implement it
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
        int totalPages = (int) Math.ceil((double) allShipments.size() / itemsPerPage);
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
        }
    }

    // Method to set Shipment list from external source
    public void setShipmentList(List<Shipment> shipments) {
        allShipments.clear();
        allShipments.addAll(shipments);
        currentPage = 1; // Reset to first page
        updatePagination();
    }

    // Method to add a new Shipment
    public void addShipment(Shipment shipment) {
        allShipments.add(shipment);
        updatePagination();
    }

    // Method to get total number of pages
    public int getTotalPages() {
        return (int) Math.ceil((double) allShipments.size() / itemsPerPage);
    }

    // Method to get current page
    public int getCurrentPage() {
        return currentPage;
    }

    private void setupSearchField() {
        // Add event handlers for search field
        searchField.setOnKeyReleased(this::handleKeyReleased);

        // Focus and blur events for styling
        searchField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                // Field is focused
                onSearchFieldFocused();
            } else {
                // Field lost focus
                onSearchFieldBlurred();
            }
        });
    }

    private void setupSearchIcon() {
        // Make search icon clickable
        searchIcon.setOnMouseClicked(this::handleSearchIconClick);

        // Add hover effects
        searchIcon.setOnMouseEntered(e -> searchIcon.setOpacity(0.8));
        searchIcon.setOnMouseExited(e -> searchIcon.setOpacity(0.6));
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        String searchText = searchField.getText();

        // Handle Enter key for search
        if (event.getCode().toString().equals("ENTER")) {
            performSearch(searchText);
        } else {
            // Real-time search as user types (optional)
            onSearchTextChanged(searchText);
        }
    }

    @FXML
    private void handleSearchIconClick(MouseEvent event) {
        String searchText = searchField.getText();
        performSearch(searchText);
    }

    private void onSearchFieldFocused() {
        searchbarContainer.getStyleClass().remove("unfocused");
        if (!searchbarContainer.getStyleClass().contains("focused")) {
            searchbarContainer.getStyleClass().add("focused");
        }
    }

    private void onSearchFieldBlurred() {
        searchbarContainer.getStyleClass().remove("focused");
        if (!searchbarContainer.getStyleClass().contains("unfocused")) {
            searchbarContainer.getStyleClass().add("unfocused");
        }
    }


    private void onSearchTextChanged(String searchText) {
        // Handle real-time search (optional)
        System.out.println("Search text changed: " + searchText);

        // You can implement real-time filtering here
        // For example, filter a list or table based on the search text
    }

    private void performSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            System.out.println("Empty search query");
            return;
        }

        System.out.println("Performing search for: " + searchText);

        // Implement your search logic here
        // This could involve:
        // - Filtering data in a table
        // - Calling a search service
        // - Updating UI components
        // - etc.
    }

    // Public methods for external access
    public String getSearchText() {
        return searchField.getText();
    }

    public void setSearchText(String text) {
        searchField.setText(text);
    }

    public void clearSearch() {
        searchField.clear();
    }

    public void focusSearchField() {
        searchField.requestFocus();
    }

    // Shipment model class
    public static class Shipment {
        private String id;
        private String alamat;
        private String tipe;
        private String status;
        private String tglKirim;
        private String tglDiperbarui;

        public Shipment(String id, String alamat, String tipe, String status, String tglKirim, String tglDiperbarui) {
            this.id = id;
            this.alamat = alamat;
            this.tipe = tipe;
            this.status = status;
            this.tglKirim = tglKirim;
            this.tglDiperbarui = tglDiperbarui;
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getAlamat() { return alamat; }
        public void setAlamat(String name) { this.alamat = name; }

        public String getTipe() { return tipe; }
        public void setTipe(String gender) { this.tipe = gender; }

        public String getStatus() { return status; }
        public void setStatus(String dateOfBirth) { this.status = dateOfBirth; }

        public String getTglKirim() { return tglKirim; }
        public void setTglKirim(String photoPath) { this.tglKirim = photoPath; }

        public String getTglDiperbarui() { return tglDiperbarui; }

        public void setTglDiperbarui(String tglDiperbarui) {
            this.tglDiperbarui = tglDiperbarui;
        }
    }
}