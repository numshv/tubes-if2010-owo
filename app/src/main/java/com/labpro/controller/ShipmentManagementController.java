package com.labpro.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;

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

    @FXML private TextField searchField;
    @FXML private ImageView searchIcon;
    @FXML private StackPane searchbarContainer;

    // Custom Tipe Filter Dropdown elements
    @FXML private Button tipeFilterButton;
    @FXML private VBox tipeDropdownMenu;
    @FXML private ImageView tipeDropdownIcon;
    @FXML private HBox tipeAllOption;
    @FXML private HBox tipeRegularOption;
    @FXML private HBox tipeExpressOption;
    @FXML private HBox tipeSameDayOption;

    // Custom Status Filter Dropdown elements
    @FXML private Button statusFilterButton;
    @FXML private VBox statusDropdownMenu;
    @FXML private ImageView statusDropdownIcon;
    @FXML private HBox statusAllOption;
    @FXML private HBox statusPendingOption;
    @FXML private HBox statusInTransitOption;
    @FXML private HBox statusDeliveredOption;
    @FXML private HBox statusCancelledOption;

    private boolean isTipeDropdownOpen = false;
    private boolean isStatusDropdownOpen = false;
    private String selectedTipeFilter = "Semua tipe";
    private String selectedStatusFilter = "Semua status";

    // Full list of all Shipments
    private ObservableList<Shipment> allShipments;
    // Filtered list based on search and filters
    private FilteredList<Shipment> filteredShipments;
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

        // Initialize the searchbar
        setupSearchField();
        setupSearchIcon();

        // Ensure the TextField starts unfocused to show placeholder
        searchField.setFocusTraversable(false);
        javafx.application.Platform.runLater(() -> {
            searchField.setFocusTraversable(true);
        });

        // Initialize dropdowns as hidden
        tipeDropdownMenu.setVisible(false);
        tipeDropdownMenu.setManaged(false);
        statusDropdownMenu.setVisible(false);
        statusDropdownMenu.setManaged(false);

        // Add click-away listeners for both dropdowns
        setupClickAwayListeners();

        // Setup search field focus listener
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

        // Initialize filter selections
        updateTipeSelection("Semua tipe");
        updateStatusSelection("Semua status");
        tipeDropdownMenu.toFront();
        statusDropdownMenu.toFront();
    }

    private void setupTimeLabel() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        timeLabel.setText(formatter.format(now) + " PM");
    }

    private void setupDummyData() {
        allShipments = FXCollections.observableArrayList();
        currentPageShipments = FXCollections.observableArrayList();

        // Create dummy Shipment data with varied types and statuses
        allShipments.addAll(createDummyShipments());

        // Create filtered list
        filteredShipments = new FilteredList<>(allShipments, s -> true);
    }

    private List<Shipment> createDummyShipments() {
        List<Shipment> shipments = new ArrayList<>();

        String[] types = {"Regular", "Express", "Same Day", "Internasional"};
        String[] statuses = {"Pending", "In Transit", "Delivered", "Cancelled", "Menunggu Konfirmasi"};

        shipments.add(new Shipment("123456", "Jl. Tungtungtung sahurr hur hur sahurr", "Internasional", "Menunggu Konfirmasi", "22-02-1984", "22-03-1984"));

        // Add more dummy data with varied types and statuses
        for (int i = 123457; i <= 123490; i++) {
            String type = types[(i - 123457) % types.length];
            String status = statuses[(i - 123457) % statuses.length];
            shipments.add(new Shipment(String.valueOf(i), "Jl. Address " + i, type, status, "06-01-2019", "06-01-2019"));
        }

        return shipments;
    }

    private void setupTableColumns() {
        // Setup all columns with center alignment
        setupColumn(idColumn, "id");
        setupColumn(alamatColumn, "alamat");
        setupColumn(tipeColumn, "tipe");
        setupColumn(statusColumn, "status");
        setupColumn(tglKirimColumn, "tglKirim");
        setupColumn(tglDiperbaruiColumn, "tglDiperbarui");

        // Setup action columns
        setupActionColumns();
    }

    private void setupColumn(TableColumn<Shipment, String> column, String property) {
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setCellFactory(col -> {
            TableCell<Shipment, String> cell = new TableCell<Shipment, String>() {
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
            return cell;
        });
    }

    private void setupActionColumns() {
        // Parcels column
        parcelsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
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
        });

        // More info column
        moreInfoColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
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
        });
    }

    private void setupTableProperties() {
        shipmentTable.setRowFactory(tv -> new TableRow<>());
        shipmentTable.setFixedCellSize(50);
        shipmentTable.setPrefHeight(itemsPerPage * 50 + 30);
        shipmentTable.setMaxHeight(itemsPerPage * 50 + 30);
        shipmentTable.setMinHeight(itemsPerPage * 50 + 30);
    }

    private void updateTableData() {
        // Calculate start and end indices for current page from filtered data
        int totalFilteredItems = filteredShipments.size();
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalFilteredItems);

        // Clear current page data
        currentPageShipments.clear();

        // Add items for current page from filtered list
        if (startIndex < totalFilteredItems) {
            List<Shipment> pageItems = new ArrayList<>();
            for (int i = startIndex; i < endIndex; i++) {
                pageItems.add(filteredShipments.get(i));
            }
            currentPageShipments.addAll(pageItems);
        }

        // Set the table items to current page data
        shipmentTable.setItems(currentPageShipments);
    }

    private void updatePagination() {
        int totalPages = (int) Math.ceil((double) filteredShipments.size() / itemsPerPage);
        if (totalPages == 0) totalPages = 1;

        // Ensure current page is within bounds
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }
        if (currentPage < 1) {
            currentPage = 1;
        }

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
    }

    private void handleViewParcels(Shipment shipment) {
        System.out.println("View parcels for shipment: " + shipment.getId());
        // TODO: Implement view parcels functionality
    }

    private void handleViewTracking(Shipment shipment) {
        System.out.println("View tracking for shipment: " + shipment.getId());
        // TODO: Implement view tracking functionality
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
        int totalPages = (int) Math.ceil((double) filteredShipments.size() / itemsPerPage);
        if (currentPage < totalPages) {
            currentPage++;
            updatePagination();
        }
    }

    // Search functionality
    private void setupSearchField() {
        searchField.setOnKeyReleased(this::handleKeyReleased);
        searchField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                onSearchFieldFocused();
            } else {
                onSearchFieldBlurred();
            }
        });
    }

    private void setupSearchIcon() {
        searchIcon.setOnMouseClicked(this::handleSearchIconClick);
        searchIcon.setOnMouseEntered(e -> searchIcon.setOpacity(0.8));
        searchIcon.setOnMouseExited(e -> searchIcon.setOpacity(0.6));
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        String searchText = searchField.getText();
        if (event.getCode().toString().equals("ENTER")) {
            performSearch(searchText);
        } else {
            // Real-time search as user types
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
        applyFilters(); // Apply all filters including search
    }

    private void performSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            System.out.println("Empty search query");
        } else {
            System.out.println("Performing search for: " + searchText);
        }
        applyFilters();
    }

    // Dropdown setup and management
    private void setupClickAwayListeners() {
        // Use runLater to ensure scene is available
        javafx.application.Platform.runLater(() -> {
            if (tipeFilterButton.getScene() != null) {
                tipeFilterButton.getScene().addEventFilter(MouseEvent.MOUSE_CLICKED, this::handleGlobalClick);
            }
        });
    }

    private void handleGlobalClick(MouseEvent event) {
        Node target = (Node) event.getTarget();

        // Handle tipe dropdown click-away
        if (isTipeDropdownOpen) {
            if (!isNodeOrChildOf(tipeFilterButton, target) && !isNodeOrChildOf(tipeDropdownMenu, target)) {
                hideTipeDropdown();
            }
        }

        // Handle status dropdown click-away
        if (isStatusDropdownOpen) {
            if (!isNodeOrChildOf(statusFilterButton, target) && !isNodeOrChildOf(statusDropdownMenu, target)) {
                hideStatusDropdown();
            }
        }
    }

    private boolean isNodeOrChildOf(Node parent, Node node) {
        if (node == null || parent == null) {
            return false;
        }
        if (node.equals(parent)) {
            return true;
        }
        Parent p = node.getParent();
        while (p != null) {
            if (p.equals(parent)) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    // Tipe Filter Dropdown Methods
    @FXML
    private void toggleTipeDropdown() {
        if (isStatusDropdownOpen) {
            hideStatusDropdown();
        }

        if (isTipeDropdownOpen) {
            hideTipeDropdown();
        } else {
            showTipeDropdown();
        }
    }

    private void showTipeDropdown() {
        tipeDropdownMenu.setVisible(true);
        tipeDropdownMenu.setManaged(true);
        tipeDropdownMenu.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), tipeDropdownMenu);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), tipeDropdownMenu);
        scaleIn.setFromX(0.95);
        scaleIn.setFromY(0.95);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);

        ParallelTransition showTransition = new ParallelTransition(fadeIn, scaleIn);
        showTransition.play();

        isTipeDropdownOpen = true;
    }

    private void hideTipeDropdown() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), tipeDropdownMenu);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), tipeDropdownMenu);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.95);
        scaleOut.setToY(0.95);

        ParallelTransition hideTransition = new ParallelTransition(fadeOut, scaleOut);
        hideTransition.setOnFinished(e -> {
            tipeDropdownMenu.setVisible(false);
            tipeDropdownMenu.setManaged(false);
        });
        hideTransition.play();

        isTipeDropdownOpen = false;
    }

    // Status Filter Dropdown Methods
    @FXML
    private void toggleStatusDropdown() {
        if (isTipeDropdownOpen) {
            hideTipeDropdown();
        }

        if (isStatusDropdownOpen) {
            hideStatusDropdown();
        } else {
            showStatusDropdown();
        }
    }

    private void showStatusDropdown() {
        statusDropdownMenu.setVisible(true);
        statusDropdownMenu.setManaged(true);
        statusDropdownMenu.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), statusDropdownMenu);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), statusDropdownMenu);
        scaleIn.setFromX(0.95);
        scaleIn.setFromY(0.95);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);

        ParallelTransition showTransition = new ParallelTransition(fadeIn, scaleIn);
        showTransition.play();

        isStatusDropdownOpen = true;
    }

    private void hideStatusDropdown() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), statusDropdownMenu);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), statusDropdownMenu);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.95);
        scaleOut.setToY(0.95);

        ParallelTransition hideTransition = new ParallelTransition(fadeOut, scaleOut);
        hideTransition.setOnFinished(e -> {
            statusDropdownMenu.setVisible(false);
            statusDropdownMenu.setManaged(false);
        });
        hideTransition.play();

        isStatusDropdownOpen = false;
    }

    // Filter option handlers
    @FXML
    private void onTipeAllClicked(MouseEvent event) {
        updateTipeSelection("Semua tipe");
        hideTipeDropdown();
        applyFilters();
    }

    @FXML
    private void onTipeRegularClicked(MouseEvent event) {
        updateTipeSelection("Regular");
        hideTipeDropdown();
        applyFilters();
    }

    @FXML
    private void onTipeExpressClicked(MouseEvent event) {
        updateTipeSelection("Express");
        hideTipeDropdown();
        applyFilters();
    }

    @FXML
    private void onTipeSameDayClicked(MouseEvent event) {
        updateTipeSelection("Same Day");
        hideTipeDropdown();
        applyFilters();
    }

    @FXML
    private void onStatusAllClicked(MouseEvent event) {
        updateStatusSelection("Semua status");
        hideStatusDropdown();
        applyFilters();
    }

    @FXML
    private void onStatusPendingClicked(MouseEvent event) {
        updateStatusSelection("Pending");
        hideStatusDropdown();
        applyFilters();
    }

    @FXML
    private void onStatusInTransitClicked(MouseEvent event) {
        updateStatusSelection("In Transit");
        hideStatusDropdown();
        applyFilters();
    }

    @FXML
    private void onStatusDeliveredClicked(MouseEvent event) {
        updateStatusSelection("Delivered");
        hideStatusDropdown();
        applyFilters();
    }

    @FXML
    private void onStatusCancelledClicked(MouseEvent event) {
        updateStatusSelection("Cancelled");
        hideStatusDropdown();
        applyFilters();
    }

    private void updateTipeSelection(String selectedOption) {
        selectedTipeFilter = selectedOption;
        tipeFilterButton.setText(selectedOption);

        // Remove selected class from all options
        removeStyleClass(tipeAllOption, "selected");
        removeStyleClass(tipeRegularOption, "selected");
        removeStyleClass(tipeExpressOption, "selected");
        removeStyleClass(tipeSameDayOption, "selected");

        // Add selected class to chosen option
        switch (selectedOption) {
            case "Semua tipe":
                addStyleClass(tipeAllOption, "selected");
                break;
            case "Regular":
                addStyleClass(tipeRegularOption, "selected");
                break;
            case "Express":
                addStyleClass(tipeExpressOption, "selected");
                break;
            case "Same Day":
                addStyleClass(tipeSameDayOption, "selected");
                break;
        }
    }

    private void updateStatusSelection(String selectedOption) {
        selectedStatusFilter = selectedOption;
        statusFilterButton.setText(selectedOption);

        // Remove selected class from all options
        removeStyleClass(statusAllOption, "selected");
        removeStyleClass(statusPendingOption, "selected");
        removeStyleClass(statusInTransitOption, "selected");
        removeStyleClass(statusDeliveredOption, "selected");
        removeStyleClass(statusCancelledOption, "selected");

        // Add selected class to chosen option
        switch (selectedOption) {
            case "Semua status":
                addStyleClass(statusAllOption, "selected");
                break;
            case "Pending":
                addStyleClass(statusPendingOption, "selected");
                break;
            case "In Transit":
                addStyleClass(statusInTransitOption, "selected");
                break;
            case "Delivered":
                addStyleClass(statusDeliveredOption, "selected");
                break;
            case "Cancelled":
                addStyleClass(statusCancelledOption, "selected");
                break;
        }
    }

    private void addStyleClass(Node node, String styleClass) {
        if (node != null && !node.getStyleClass().contains(styleClass)) {
            node.getStyleClass().add(styleClass);
        }
    }

    private void removeStyleClass(Node node, String styleClass) {
        if (node != null) {
            node.getStyleClass().remove(styleClass);
        }
    }

    private void applyFilters() {
        System.out.println("Applying filters - Tipe: " + selectedTipeFilter + ", Status: " + selectedStatusFilter);

        String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";

        Predicate<Shipment> combinedFilter = shipment -> {
            // Type filter
            boolean tipeMatch = selectedTipeFilter.equals("Semua tipe") ||
                    shipment.getTipe().equalsIgnoreCase(selectedTipeFilter);

            // Status filter
            boolean statusMatch = selectedStatusFilter.equals("Semua status") ||
                    shipment.getStatus().equalsIgnoreCase(selectedStatusFilter);

            // Search filter (search in ID and address)
            boolean searchMatch = searchText.isEmpty() ||
                    shipment.getId().toLowerCase().contains(searchText) ||
                    shipment.getAlamat().toLowerCase().contains(searchText);

            return tipeMatch && statusMatch && searchMatch;
        };

        filteredShipments.setPredicate(combinedFilter);

        // Reset to first page after filtering
        currentPage = 1;
        updatePagination();
    }

    // Public API methods
    public void setShipmentList(List<Shipment> shipments) {
        allShipments.clear();
        allShipments.addAll(shipments);
        currentPage = 1;
        applyFilters(); // This will update pagination
    }

    public void addShipment(Shipment shipment) {
        allShipments.add(shipment);
        applyFilters(); // This will update pagination
    }

    public int getTotalPages() {
        return (int) Math.ceil((double) filteredShipments.size() / itemsPerPage);
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public String getSearchText() {
        return searchField.getText();
    }

    public void setSearchText(String text) {
        searchField.setText(text);
        applyFilters();
    }

    public void clearSearch() {
        searchField.clear();
        applyFilters();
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
        public void setAlamat(String alamat) { this.alamat = alamat; }

        public String getTipe() { return tipe; }
        public void setTipe(String tipe) { this.tipe = tipe; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getTglKirim() { return tglKirim; }
        public void setTglKirim(String tglKirim) { this.tglKirim = tglKirim; }

        public String getTglDiperbarui() { return tglDiperbarui; }
        public void setTglDiperbarui(String tglDiperbarui) { this.tglDiperbarui = tglDiperbarui; }
    }
}