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
import javafx.scene.Cursor; // IMPORT THIS for Cursor.HAND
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
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Stream;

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
    @FXML private VBox navbar;

    @FXML private TextField searchField;
    @FXML private ImageView searchIcon;
    @FXML private StackPane searchbarContainer;

    @FXML private Button tipeFilterButton;
    @FXML private VBox tipeDropdownMenu;
    @FXML private ImageView tipeDropdownIcon;
    @FXML private HBox tipeAllOption;
    @FXML private HBox tipeRegularOption;
    @FXML private HBox tipeExpressOption;
    @FXML private HBox tipeSameDayOption;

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

    private ObservableList<Shipment> allShipments;
    private FilteredList<Shipment> filteredShipments;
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

        setupSearchField();
        setupSearchIcon();

        searchField.setFocusTraversable(false);
        javafx.application.Platform.runLater(() -> searchField.setFocusTraversable(true));

        tipeDropdownMenu.setVisible(false);
        tipeDropdownMenu.setManaged(false);
        statusDropdownMenu.setVisible(false);
        statusDropdownMenu.setManaged(false);

        // Ensure dropdowns are brought to front initially if they were ever visible by default from FXML
        // (though setVisible(false) makes this less critical until they are shown)
        tipeDropdownMenu.toFront();
        statusDropdownMenu.toFront();

        setupClickAwayListeners();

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
        updateTipeSelection(selectedTipeFilter);
        updateStatusSelection(selectedStatusFilter);
    }

    private void setupTimeLabel() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        timeLabel.setText(formatter.format(now));
    }

    private void setupDummyData() {
        allShipments = FXCollections.observableArrayList();
        currentPageShipments = FXCollections.observableArrayList();
        allShipments.addAll(createDummyShipments());
        filteredShipments = new FilteredList<>(allShipments, s -> true);
    }

    private List<Shipment> createDummyShipments() {
        List<Shipment> shipments = new ArrayList<>();
        String[] tipes = {"Domestik", "Internasional"};
        String[] statuses = {"Menunggu konfirmasi", "Diproses", "Menunggu kurir", "Dikirim", "Tiba di tujuan", "Gagal"};
        // Add some longer addresses to test ellipsis
        String[] addresses = {
                "Jl. Merdeka No. 10, Bandung, Jawa Barat, Indonesia",
                "Jl. Asia Afrika No. 112, Bandung, Jawa Barat, Kode Pos 40112, Ini adalah alamat yang sangat panjang sekali dan kemungkinan akan membutuhkan ellipsis untuk ditampilkan dengan benar di dalam kolom tabel.",
                "Jl. Sudirman Kav. 45, Jakarta Pusat, DKI Jakarta, Gedung Perkantoran Menara Infiniti, Lantai 25 Suite B",
                "Jl. Thamrin Boulevard No. 1, Jakarta Pusat, Apartemen Eksekutif Dengan Pemandangan Monas",
                "Jl. Orchard Road No. 23, Singapore, Pusat Perbelanjaan Terkenal Dekat Stasiun MRT Somerset",
                "Jl. Hollywood Blvd No. 7018, Los Angeles, CA, USA, Terkenal dengan Walk of Fame dan Teater Bersejarah",
                "Jl. Champs-Élysées No. 42, Paris, Prancis, Dekat Arc de Triomphe dan berbagai butik mewah",
                "Jl. Diponegoro No. 56, Surabaya, Jawa Timur, Dekat Kebun Binatang Surabaya dan Monumen Bambu Runcing",
                "Jl. Gajah Mada No. 1, Semarang, Jawa Tengah, Area Kota Tua dengan Bangunan Kolonial Belanda",
                "Jl. Malioboro No. 77, Yogyakarta, DI Yogyakarta, Pusat Oleh-Oleh dan Budaya Jawa yang Kental"
        };

        for (int i = 0; i < 10; i++) {
            shipments.add(new Shipment(
                    "SH" + String.format("%03d", i + 1),
                    addresses[i % addresses.length],
                    tipes[i % tipes.length],
                    statuses[i % statuses.length],
                    String.format("%02d-06-2024", (i % 5) + 1),
                    String.format("%02d-06-2024", (i % 5) + 2)
            ));
        }
        for (int i = 10; i < 25; i++) {
            shipments.add(new Shipment(
                    "SH" + String.format("%03d", i + 1),
                    addresses[i % addresses.length] + " (Tambahan " + (i + 1) + ")",
                    tipes[i % tipes.length],
                    statuses[i % statuses.length],
                    String.format("%02d-06-2024", (i % 5) + 3),
                    String.format("%02d-06-2024", (i % 5) + 4)
            ));
        }
        return shipments;
    }

    private String getStatusStyleClass(String status) {
        if (status == null) return "status-default";
        switch (status.toLowerCase()) {
            case "menunggu konfirmasi": return "status-menunggu-konfirmasi";
            case "diproses": return "status-diproses";
            case "menunggu kurir": return "status-menunggu-kurir";
            case "dikirim": return "status-dikirim";
            case "tiba di tujuan": return "status-tiba-di-tujuan";
            case "gagal": return "status-gagal";
            default: return "status-default";
        }
    }

    private String getTipeStyleClass(String tipe) {
        if (tipe == null) return "tipe-default";
        switch (tipe.toLowerCase()) {
            case "internasional": return "tipe-internasional";
            case "domestik": return "tipe-domestik";
            default: return "tipe-default";
        }
    }

    private void setupTableColumns() {
        setupGenericColumn(idColumn, "id");
        // setupGenericColumn(alamatColumn, "alamat"); // We will use a specific setup for alamat
        setupAlamatColumn(); // NEW: Dedicated setup for alamat column
        setupGenericColumn(tglKirimColumn, "tglKirim");
        setupGenericColumn(tglDiperbaruiColumn, "tglDiperbarui");

        setupTipeColumn();
        setupStatusColumn();
        setupActionColumns(); // MODIFIED: Will add cursor changes here
    }

    // User's original setupGenericColumn, slightly modified to NOT handle "alamat"
    private void setupGenericColumn(TableColumn<Shipment, String> column, String property) {
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setCellFactory(col -> new TableCell<Shipment, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setGraphic(null);
                }
                // Original alignment logic from user's code for non-alamat generic columns
                setAlignment(Pos.CENTER);
            }
        });
    }

    // NEW: Dedicated method for setting up the alamatColumn with ellipsis
    private void setupAlamatColumn() {
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        alamatColumn.setCellFactory(col -> new TableCell<Shipment, String>() {
            private final Label alamatLabel = new Label();

            { // Instance initializer block for the TableCell
                alamatLabel.setWrapText(false);
                alamatLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
                // Bind the label's max width to the column's actual width minus some padding
                // This makes the ellipsis more reliable as the column resizes.
                // The subtraction value (e.g., 15-20) should roughly account for cell padding.
                alamatLabel.maxWidthProperty().bind(alamatColumn.widthProperty().subtract(20));
                alamatLabel.setAlignment(Pos.CENTER_LEFT); // Align alamat text to left
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    alamatLabel.setText(item);
                    setGraphic(alamatLabel);
                    setText(null); // Text is on the label
                }
                // Cell's own alignment for the graphic (the label)
                setAlignment(Pos.CENTER_LEFT);
            }
        });
    }


    private void setupTipeColumn() {
        tipeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe"));
        tipeColumn.setCellFactory(col -> new TableCell<Shipment, String>() {
            private final Label tipeLabel = new Label();
            private final List<String> allTipeStyles = Arrays.asList("tipe-internasional", "tipe-domestik", "tipe-default");

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setGraphic(null);
                } else {
                    tipeLabel.setText(item);
                    tipeLabel.getStyleClass().clear();
                    tipeLabel.getStyleClass().add("cell-tipe-label");
                    String styleClass = getTipeStyleClass(item);
                    if (!styleClass.isEmpty()) tipeLabel.getStyleClass().add(styleClass);
                    setGraphic(tipeLabel); setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });
    }

    private void setupStatusColumn() {
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(col -> new TableCell<Shipment, String>() {
            private final Label statusLabel = new Label();
            private final List<String> allStatusStyles = Arrays.asList(
                    "status-menunggu-konfirmasi", "status-diproses", "status-menunggu-kurir",
                    "status-dikirim", "status-tiba-di-tujuan", "status-gagal", "status-default"
            );

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setGraphic(null);
                } else {
                    statusLabel.setText(item);
                    statusLabel.getStyleClass().clear();
                    statusLabel.getStyleClass().add("cell-status-label");
                    String styleClass = getStatusStyleClass(item);
                    if (!styleClass.isEmpty()) statusLabel.getStyleClass().add(styleClass);
                    setGraphic(statusLabel); setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });
    }

    // MODIFIED setupActionColumns for CURSOR
    private void setupActionColumns() {
        parcelsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView parcelsIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/parcelsIcon.png"), 16, 16, true, true));
            private final Button parcelsBtn = new Button("", parcelsIconView);

            {
                // parcelsBtn.getStyleClass().add("parcel-button"); // Kept from your code
                parcelsBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                parcelsBtn.setCursor(Cursor.HAND); // MODIFIED: Set hand cursor
                parcelsBtn.setOnAction(event -> {
                    Shipment shipment = getTableView().getItems().get(getIndex());
                    handleViewParcels(shipment);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : parcelsBtn);
                setAlignment(Pos.CENTER);
            }
        });

        moreInfoColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView moreInfoIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/moreInfoIcon.png"), 16, 16, true, true));
            private final Button moreInfoBtn = new Button("", moreInfoIconView);

            {
                // moreInfoBtn.getStyleClass().add("more-info-button"); // Kept from your code
                moreInfoBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                moreInfoBtn.setCursor(Cursor.HAND); // MODIFIED: Set hand cursor
                moreInfoBtn.setOnAction(event -> {
                    Shipment shipment = getTableView().getItems().get(getIndex());
                    handleViewTracking(shipment);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : moreInfoBtn);
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupTableProperties() {
        shipmentTable.setRowFactory(tv -> new TableRow<>());
        shipmentTable.setFixedCellSize(60);
        // Consider if getPadding() is reliably giving small values or if headerHeight needs adjustment
        double headerHeight = shipmentTable.lookup(".column-header-background") != null ? shipmentTable.lookup(".column-header-background").getBoundsInLocal().getHeight() : 32;
        if (headerHeight <=0) headerHeight = 32; // Fallback

        shipmentTable.setPrefHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2); // +2 for border/padding
        shipmentTable.setMaxHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2);
        shipmentTable.setMinHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2);
    }

    private void updateTableData() {
        int totalFilteredItems = filteredShipments.size();
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalFilteredItems);

        currentPageShipments.clear();
        if (startIndex < totalFilteredItems && startIndex < endIndex) { // check endIndex > startIndex
            currentPageShipments.addAll(filteredShipments.subList(startIndex, endIndex));
        }
        shipmentTable.setItems(currentPageShipments);
        shipmentTable.refresh();
    }

    private void updatePagination() {
        int totalItems = filteredShipments.size();
        if (totalItems == 0) {
            currentPage = 1;
            pageLabel.setText("1");
            prevButton.setDisable(true);
            nextButton.setDisable(true);
            updateTableData(); // To clear table if empty
            return;
        }
        int totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);

        if (currentPage > totalPages) currentPage = totalPages;
        if (currentPage < 1) currentPage = 1;

        pageLabel.setText(String.valueOf(currentPage));
        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);
        updateTableData();
    }

    @FXML
    private void handleAddShipment() {
        System.out.println("Add Shipment clicked");
    }

    private void handleViewParcels(Shipment shipment) {
        System.out.println("View parcels for shipment: " + shipment.getId());
    }

    private void handleViewTracking(Shipment shipment) {
        System.out.println("View tracking for shipment: " + shipment.getId());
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

    private void setupSearchField() {
        searchField.setOnKeyReleased(this::handleKeyReleased);
    }

    private void setupSearchIcon() {
        searchIcon.setOnMouseClicked(this::handleSearchIconClick);
        searchIcon.setOnMouseEntered(e -> searchIcon.setOpacity(0.8));
        searchIcon.setOnMouseExited(e -> searchIcon.setOpacity(0.6));
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        onSearchTextChanged(searchField.getText());
        if (event.getCode().toString().equals("ENTER")) {
            performSearch(searchField.getText());
        }
    }

    @FXML
    private void handleSearchIconClick(MouseEvent event) {
        performSearch(searchField.getText());
    }

    private void onSearchTextChanged(String searchText) {
        applyFilters();
    }

    private void performSearch(String searchText) {
        System.out.println("Explicit search performed for: " + (searchText.isEmpty() ? "[empty]" : searchText));
    }

    private void setupClickAwayListeners() {
        javafx.application.Platform.runLater(() -> {
            Node rootNode = tipeFilterButton.getScene().getRoot();
            if (rootNode != null) {
                rootNode.addEventFilter(MouseEvent.MOUSE_CLICKED, this::handleGlobalClick);
            }
        });
    }

    private void handleGlobalClick(MouseEvent event) {
        Node target = (Node) event.getTarget();
        if (isTipeDropdownOpen && !isNodeOrChildOf(tipeFilterButton, target) && !isNodeOrChildOf(tipeDropdownMenu, target)) {
            hideTipeDropdown();
        }
        if (isStatusDropdownOpen && !isNodeOrChildOf(statusFilterButton, target) && !isNodeOrChildOf(statusDropdownMenu, target)) {
            hideStatusDropdown();
        }
    }

    private boolean isNodeOrChildOf(Node parentNode, Node targetNode) {
        if (targetNode == null || parentNode == null) return false;
        if (targetNode.equals(parentNode)) return true;
        Parent p = targetNode.getParent();
        while (p != null) {
            if (p.equals(parentNode)) return true;
            p = p.getParent();
        }
        return false;
    }

    @FXML
    private void toggleTipeDropdown() {
        if (isStatusDropdownOpen) hideStatusDropdown();
        if (isTipeDropdownOpen) hideTipeDropdown();
        else showTipeDropdown();
    }

    private void showTipeDropdown() {
        tipeDropdownMenu.setVisible(true);
        tipeDropdownMenu.setManaged(true);
        tipeDropdownMenu.toFront(); // Ensure it's on top of siblings

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), tipeDropdownMenu);
        fadeIn.setFromValue(0.0); fadeIn.setToValue(1.0);
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), tipeDropdownMenu);
        scaleIn.setFromX(0.95); scaleIn.setFromY(0.95); scaleIn.setToX(1.0); scaleIn.setToY(1.0);
        new ParallelTransition(fadeIn, scaleIn).play();
        isTipeDropdownOpen = true;
    }

    private void hideTipeDropdown() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), tipeDropdownMenu);
        fadeOut.setFromValue(1.0); fadeOut.setToValue(0.0);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), tipeDropdownMenu);
        scaleOut.setFromX(1.0); scaleOut.setFromY(1.0); scaleOut.setToX(0.95); scaleOut.setToY(0.95);
        ParallelTransition hideTransition = new ParallelTransition(fadeOut, scaleOut);
        hideTransition.setOnFinished(e -> {
            tipeDropdownMenu.setVisible(false);
            tipeDropdownMenu.setManaged(false);
        });
        hideTransition.play();
        isTipeDropdownOpen = false;
    }

    @FXML
    private void toggleStatusDropdown() {
        if (isTipeDropdownOpen) hideTipeDropdown();
        if (isStatusDropdownOpen) hideStatusDropdown();
        else showStatusDropdown();
    }

    private void showStatusDropdown() {
        statusDropdownMenu.setVisible(true);
        statusDropdownMenu.setManaged(true);
        statusDropdownMenu.toFront(); // Ensure it's on top of siblings

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), statusDropdownMenu);
        fadeIn.setFromValue(0.0); fadeIn.setToValue(1.0);
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), statusDropdownMenu);
        scaleIn.setFromX(0.95); scaleIn.setFromY(0.95); scaleIn.setToX(1.0); scaleIn.setToY(1.0);
        new ParallelTransition(fadeIn, scaleIn).play();
        isStatusDropdownOpen = true;
    }

    private void hideStatusDropdown() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(100), statusDropdownMenu);
        fadeOut.setFromValue(1.0); fadeOut.setToValue(0.0);
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(100), statusDropdownMenu);
        scaleOut.setFromX(1.0); scaleOut.setFromY(1.0); scaleOut.setToX(0.95); scaleOut.setToY(0.95);
        ParallelTransition hideTransition = new ParallelTransition(fadeOut, scaleOut);
        hideTransition.setOnFinished(e -> {
            statusDropdownMenu.setVisible(false);
            statusDropdownMenu.setManaged(false);
        });
        hideTransition.play();
        isStatusDropdownOpen = false;
    }

    @FXML private void onTipeAllClicked(MouseEvent event) { updateTipeSelection("Semua tipe"); hideTipeDropdown(); applyFilters(); }
    @FXML private void onTipeRegularClicked(MouseEvent event) { updateTipeSelection("Regular"); hideTipeDropdown(); applyFilters(); }
    @FXML private void onTipeExpressClicked(MouseEvent event) { updateTipeSelection("Express"); hideTipeDropdown(); applyFilters(); }
    @FXML private void onTipeSameDayClicked(MouseEvent event) { updateTipeSelection("Same Day"); hideTipeDropdown(); applyFilters(); }

    @FXML private void onStatusAllClicked(MouseEvent event) { updateStatusSelection("Semua status"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusPendingClicked(MouseEvent event) { updateStatusSelection("Pending"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusInTransitClicked(MouseEvent event) { updateStatusSelection("In Transit"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusDeliveredClicked(MouseEvent event) { updateStatusSelection("Delivered"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusCancelledClicked(MouseEvent event) { updateStatusSelection("Cancelled"); hideStatusDropdown(); applyFilters(); }

    private void updateTipeSelection(String selectedOption) {
        selectedTipeFilter = selectedOption;
        tipeFilterButton.setText(selectedOption);
        Stream.of(tipeAllOption, tipeRegularOption, tipeExpressOption, tipeSameDayOption)
                .filter(java.util.Objects::nonNull)
                .forEach(opt -> removeStyleClass(opt, "selected"));
        if ("Semua tipe".equals(selectedOption) && tipeAllOption != null) addStyleClass(tipeAllOption, "selected");
        else if ("Regular".equals(selectedOption) && tipeRegularOption != null) addStyleClass(tipeRegularOption, "selected");
        else if ("Express".equals(selectedOption) && tipeExpressOption != null) addStyleClass(tipeExpressOption, "selected");
        else if ("Same Day".equals(selectedOption) && tipeSameDayOption != null) addStyleClass(tipeSameDayOption, "selected");
    }

    private void updateStatusSelection(String selectedOption) {
        selectedStatusFilter = selectedOption;
        statusFilterButton.setText(selectedOption);
        Stream.of(statusAllOption, statusPendingOption, statusInTransitOption, statusDeliveredOption, statusCancelledOption)
                .filter(java.util.Objects::nonNull)
                .forEach(opt -> removeStyleClass(opt, "selected"));
        if ("Semua status".equals(selectedOption) && statusAllOption != null) addStyleClass(statusAllOption, "selected");
        else if ("Pending".equals(selectedOption) && statusPendingOption != null) addStyleClass(statusPendingOption, "selected");
        else if ("In Transit".equals(selectedOption) && statusInTransitOption != null) addStyleClass(statusInTransitOption, "selected");
        else if ("Delivered".equals(selectedOption) && statusDeliveredOption != null) addStyleClass(statusDeliveredOption, "selected");
        else if ("Cancelled".equals(selectedOption) && statusCancelledOption != null) addStyleClass(statusCancelledOption, "selected");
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
        String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";
        Predicate<Shipment> combinedFilter = shipment -> {
            boolean tipeMatch = selectedTipeFilter.equals("Semua tipe") || (shipment.getTipe() != null && shipment.getTipe().equalsIgnoreCase(selectedTipeFilter));
            boolean statusMatch = selectedStatusFilter.equals("Semua status") || (shipment.getStatus() != null && shipment.getStatus().equalsIgnoreCase(selectedStatusFilter));
            boolean searchMatch = searchText.isEmpty() ||
                    (shipment.getId() != null && shipment.getId().toLowerCase().contains(searchText)) ||
                    (shipment.getAlamat() != null && shipment.getAlamat().toLowerCase().contains(searchText));
            return tipeMatch && statusMatch && searchMatch;
        };
        filteredShipments.setPredicate(combinedFilter);
        currentPage = 1;
        updatePagination();
    }

    public void setShipmentList(List<Shipment> shipments) {
        allShipments.clear(); allShipments.addAll(shipments);
        currentPage = 1; applyFilters();
    }
    public void addShipment(Shipment shipment) {
        allShipments.add(shipment); applyFilters();
    }

    public static class Shipment {
        private String id; private String alamat; private String tipe; private String status; private String tglKirim; private String tglDiperbarui;
        public Shipment(String id, String alamat, String tipe, String status, String tglKirim, String tglDiperbarui) {
            this.id = id; this.alamat = alamat; this.tipe = tipe; this.status = status; this.tglKirim = tglKirim; this.tglDiperbarui = tglDiperbarui;
        }
        public String getId() { return id; } public void setId(String id) { this.id = id; }
        public String getAlamat() { return alamat; } public void setAlamat(String alamat) { this.alamat = alamat; }
        public String getTipe() { return tipe; } public void setTipe(String tipe) { this.tipe = tipe; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public String getTglKirim() { return tglKirim; } public void setTglKirim(String tglKirim) { this.tglKirim = tglKirim; }
        public String getTglDiperbarui() { return tglDiperbarui; } public void setTglDiperbarui(String tglDiperbarui) { this.tglDiperbarui = tglDiperbarui; }
    }
}