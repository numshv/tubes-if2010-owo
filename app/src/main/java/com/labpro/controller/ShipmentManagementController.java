package com.labpro.controller;

import javafx.beans.value.ChangeListener;
import com.labpro.service.threading.Clock; // Ganti ke Parcel
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D; // Make sure this is imported
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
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
    // Updated FXML IDs for Tipe options
    @FXML private HBox tipeAllOption;
    @FXML private HBox tipeDomestikOption; // Changed from tipeRegularOption
    @FXML private HBox tipeInternasionalOption; // Changed from tipeExpressOption
    // @FXML private HBox tipeSameDayOption; // This was in your old FXML, remove if not used

    @FXML private Button statusFilterButton;
    @FXML private VBox statusDropdownMenu;
    @FXML private ImageView statusDropdownIcon;
    // Updated FXML IDs for Status options
    @FXML private HBox statusAllOption;
    @FXML private HBox statusMenungguKonfirmasiOption;
    @FXML private HBox statusDiprosesOption;
    @FXML private HBox statusMenungguKurirOption;
    @FXML private HBox statusDikirimOption;
    @FXML private HBox statusTibaDiTujuanOption;
    @FXML private HBox statusGagalOption;
    // Remove old status options like statusPendingOption if no longer in FXML

    @FXML private StackPane overlayContainer; // Ensure this is injected
    @FXML private PaginationController paginationControlController;

    private MainViewController mainViewController;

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
        setupClock();
        navbar.setClip(null);
//        setupTimeLabel();
        setupDummyData();
        setupTableColumns();
        setupTableProperties();
        updateTableData();
//        updatePagination();

        setupSearchField();
        setupSearchIcon();
        setupPagination();

        searchField.setFocusTraversable(false);
        javafx.application.Platform.runLater(() -> searchField.setFocusTraversable(true));

        tipeDropdownMenu.setVisible(false);
        tipeDropdownMenu.setManaged(false);
        statusDropdownMenu.setVisible(false);
        statusDropdownMenu.setManaged(false);

        // Initial toFront() call, useful if they were ever visible by FXML default.
        // With setVisible(false), their main effect is when they are actually shown.
        if (tipeDropdownMenu != null) tipeDropdownMenu.toFront();
        if (statusDropdownMenu != null) statusDropdownMenu.toFront();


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
        updateTipeSelection(selectedTipeFilter); // This will now use new options
        updateStatusSelection(selectedStatusFilter); // This will now use new options
    }

    private void setupClock() {
        if (timeLabel != null) {
            timeLabel.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        }
        System.out.println(Clock.getInstance().hourMinuteTimeProperty());
        timeLabel.textProperty().bind(Clock.getInstance().hourMinuteTimeProperty());
    }

    private void setupPagination() {
        int totalPages = (int) Math.ceil((double) allShipments.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1);

        paginationControlController.updatePaging(totalPages, 1);
        paginationControlController.setOnPageChange(newPage -> updateTablePage(newPage, itemsPerPage));
        updateTablePage(1, itemsPerPage);
    }

    private void updateTablePage(int page, int itemsPerPage) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, allShipments.size());

        if (fromIndex < allShipments.size()) {
            shipmentTable.setItems(FXCollections.observableArrayList(allShipments.subList(fromIndex, toIndex)));
        } else {
            shipmentTable.setItems(FXCollections.emptyObservableList());
        }
    }


    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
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

        for (int i = 0; i < 60; i++) {
            shipments.add(new Shipment(
                    "SH" + String.format("%03d", i + 1),
                    addresses[i % addresses.length],
                    tipes[i % tipes.length],
                    statuses[i % statuses.length],
                    String.format("%02d-06-2024", (i % 5) + 1),
                    String.format("%02d-06-2024", (i % 5) + 2),
                    "Edododododo",
                    "0888888",
                    "Edodododo",
                    "99999999"
            ));
        }
        System.out.println(shipments.size());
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
        setupAlamatColumn();
        setupGenericColumn(tglKirimColumn, "tglKirim");
        setupGenericColumn(tglDiperbaruiColumn, "tglDiperbarui");
        setupTipeColumn();
        setupStatusColumn();
        setupActionColumns();
    }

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
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupAlamatColumn() {
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        alamatColumn.setCellFactory(col -> new TableCell<Shipment, String>() {
            private final Label alamatLabel = new Label();
            {
                alamatLabel.setWrapText(false);
                alamatLabel.setTextOverrun(OverrunStyle.ELLIPSIS);
                alamatLabel.maxWidthProperty().bind(alamatColumn.widthProperty().subtract(20)); // Buffer for padding
                alamatLabel.setAlignment(Pos.CENTER_LEFT);
            }
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setGraphic(null);
                } else {
                    alamatLabel.setText(item);
                    setGraphic(alamatLabel); setText(null);
                }
                setAlignment(Pos.CENTER_LEFT);
            }
        });
    }

    private void setupTipeColumn() {
        tipeColumn.setCellValueFactory(new PropertyValueFactory<>("tipe"));
        tipeColumn.setCellFactory(col -> new TableCell<Shipment, String>() {
            private final Label tipeLabel = new Label();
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

    private void setupActionColumns() {
        parcelsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView parcelsIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/parcelsIcon.png"), 16, 16, true, true));
            private final Button parcelsBtn = new Button("", parcelsIconView);
            {
                parcelsBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                parcelsBtn.setCursor(Cursor.HAND);
                parcelsBtn.setOnAction(event -> handleViewParcels(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : parcelsBtn); setAlignment(Pos.CENTER);
            }
        });
        moreInfoColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView moreInfoIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/moreInfoIcon.png"), 16, 16, true, true));
            private final Button moreInfoBtn = new Button("", moreInfoIconView);
            {
                moreInfoBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                moreInfoBtn.setCursor(Cursor.HAND);
                moreInfoBtn.setOnAction(event -> handleViewTracking(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : moreInfoBtn); setAlignment(Pos.CENTER);
            }
        });
    }

    private void setupTableProperties() {
        shipmentTable.setRowFactory(tv -> new TableRow<>());
        shipmentTable.setFixedCellSize(60);
        double headerHeight = 32;
        Node headerNode = shipmentTable.lookup(".column-header-background");
        if (headerNode != null && headerNode.getBoundsInLocal().getHeight() > 0) {
            headerHeight = headerNode.getBoundsInLocal().getHeight();
        }
        shipmentTable.setPrefHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2);
        shipmentTable.setMaxHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2);
        shipmentTable.setMinHeight(itemsPerPage * shipmentTable.getFixedCellSize() + headerHeight + 2);
    }

    private void updateTableData() { /* ... (no changes from your provided code) ... */
        int totalFilteredItems = filteredShipments.size();
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalFilteredItems);
        currentPageShipments.clear();
        if (startIndex < totalFilteredItems && startIndex < endIndex) {
            currentPageShipments.addAll(filteredShipments.subList(startIndex, endIndex));
        }
        shipmentTable.setItems(currentPageShipments);
        shipmentTable.refresh();
    }

    private void updatePagination() { /* ... (no changes from your provided code) ... */
        int totalItems = filteredShipments.size();
        if (totalItems == 0) {
            currentPage = 1; pageLabel.setText("1");
            prevButton.setDisable(true); nextButton.setDisable(true);
            updateTableData(); return;
        }
        int totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        if (currentPage > totalPages) currentPage = totalPages;
        if (currentPage < 1) currentPage = 1;
        pageLabel.setText(String.valueOf(currentPage));
        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);
        updateTableData();
    }

    private void handleViewTracking(Shipment shipment) {
        System.out.println("ShipmentManagementController: View tracking for shipment: " + shipment.getId()); // Good for debugging

        if (this.mainViewController != null) {
            // Now, call the method on your MainViewController instance
            this.mainViewController.showShipmentTrackingView(shipment);
        } else {
            // This case should ideally not happen if MainViewController correctly calls setMainViewController()
            System.err.println("Error: MainViewController reference is not set in ShipmentManagementController.");
            System.err.println("Navigation to tracking view will not work. Ensure MainViewController calls setMainViewController().");
            // Optionally, show an error alert to the user here
            // Alert alert = new Alert(Alert.AlertType.ERROR);
            // alert.setTitle("Navigation Error");
            // alert.setHeaderText("Cannot open tracking view.");
            // alert.setContentText("The main application controller is not available.");
            // alert.showAndWait();
        }
    }

    @FXML
    private void handleAddShipment() {
        System.out.println("ShipmentManagementController: Attempting to open Add Shipment dialog.");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/AddShipmentDialog.fxml"));
            Parent dialogRoot = loader.load();

            // Get the controller for the dialog
            AddShipmentDialogController dialogController = loader.getController();
            // You might want to pass the ShipmentManagementController instance or other data
            // to the dialog controller if needed, e.g.:
            // dialogController.setShipmentManagementController(this);
            // dialogController.setExistingParcels(this.getAllAvailableParcels()); // Example

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add New Shipment");

            // If you want a transparent dialog, uncomment the next line
            // AND ensure your FXML root pane has a styled background and radius in CSS.
            // dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(dialogRoot);
            // If using StageStyle.TRANSPARENT, uncomment the next line
            // scene.setFill(null);

            dialogStage.setScene(scene);
            dialogStage.initModality(Modality.APPLICATION_MODAL);

            // Set the owner window for proper modal behavior
            if (addButton != null && addButton.getScene() != null && addButton.getScene().getWindow() != null) {
                dialogStage.initOwner(addButton.getScene().getWindow());
            } else {
                System.err.println("Warning: Could not set dialog owner. Add button or its scene/window is null.");
            }

            System.out.println("Showing Add Shipment dialog and waiting for input...");
            dialogStage.showAndWait(); // This line blocks execution until the dialog is closed.

            // After the dialog is closed, get the new shipment object from its controller
            Shipment newShipment = dialogController.getNewShipment(); // IMPORTANT: Implement this method in AddShipmentDialogController

            if (newShipment != null) {
                System.out.println("New shipment received from dialog: ID " + newShipment.getId());
                this.addShipment(newShipment); // Use your existing method to add to the list and update UI
                System.out.println("New shipment added to the table.");
            } else {
                System.out.println("Add Shipment dialog was cancelled or no shipment was created.");
            }

        } catch (IOException e) {
            System.err.println("Error loading or showing the Add Shipment dialog:");
            e.printStackTrace();
            // Optionally, show an error alert to the user
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Dialog Error");
            alert.setHeaderText("Could not open the Add Shipment dialog.");
            alert.setContentText("An error occurred: " + e.getMessage());
            alert.showAndWait();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred in handleAddShipment:");
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unexpected Error");
            alert.setHeaderText("An unexpected error occurred.");
            alert.setContentText("Details: " + e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Adds a shipment to the main list and updates filters and pagination.
     * This method is already in your code.
     * @param shipment The shipment to add.
     */
    public void addShipment(Shipment shipment) {
        if (shipment != null) {
            allShipments.add(0, shipment); // Add to the beginning of the list for better visibility
            applyFilters(); // This should re-apply filters and update pagination
        }
    }

    private void handleViewParcels(Shipment shipment) { System.out.println("View parcels for shipment: " + shipment.getId()); }

    @FXML private void handlePrevPage() { if (currentPage > 1) { currentPage--; updatePagination(); } }
    @FXML private void handleNextPage() {
        int totalPages = (int) Math.ceil((double) filteredShipments.size() / itemsPerPage);
        if (currentPage < totalPages) { currentPage++; updatePagination(); }
    }

    private void setupSearchField() { searchField.setOnKeyReleased(this::handleKeyReleased); }
    private void setupSearchIcon() {
        searchIcon.setOnMouseClicked(this::handleSearchIconClick);
        searchIcon.setOnMouseEntered(e -> searchIcon.setOpacity(0.8));
        searchIcon.setOnMouseExited(e -> searchIcon.setOpacity(0.6));
    }
    @FXML private void handleKeyReleased(KeyEvent event) {
        onSearchTextChanged(searchField.getText());
        if (event.getCode().toString().equals("ENTER")) performSearch(searchField.getText());
    }
    @FXML private void handleSearchIconClick(MouseEvent event) { performSearch(searchField.getText()); }
    private void onSearchTextChanged(String searchText) { applyFilters(); }
    private void performSearch(String searchText) { System.out.println("Explicit search: " + searchText); }

    private void setupClickAwayListeners() {
        javafx.application.Platform.runLater(() -> {
            Node rootNode = tipeFilterButton.getScene().getRoot();
            if (rootNode != null) rootNode.addEventFilter(MouseEvent.MOUSE_CLICKED, this::handleGlobalClick);
        });
    }
    private void handleGlobalClick(MouseEvent event) {
        Node target = (Node) event.getTarget();
        if (isTipeDropdownOpen && !isNodeOrChildOf(tipeFilterButton, target) && !isNodeOrChildOf(tipeDropdownMenu, target)) hideTipeDropdown();
        if (isStatusDropdownOpen && !isNodeOrChildOf(statusFilterButton, target) && !isNodeOrChildOf(statusDropdownMenu, target)) hideStatusDropdown();
    }
    private boolean isNodeOrChildOf(Node parentNode, Node targetNode) { /* ... (no changes) ... */
        if (targetNode == null || parentNode == null) return false;
        if (targetNode.equals(parentNode)) return true;
        Parent p = targetNode.getParent();
        while (p != null) { if (p.equals(parentNode)) return true; p = p.getParent(); }
        return false;
    }

    // MODIFIED: positionDropdown helper method
    private void positionDropdown(Node dropdownNode, Node anchorButton, StackPane parentOverlayPane) {
        if (anchorButton == null || parentOverlayPane == null || dropdownNode == null || anchorButton.getScene() == null) {
            // Defer if nodes aren't ready or not in scene
            if (anchorButton != null && anchorButton.getScene() == null) {
                javafx.application.Platform.runLater(() -> positionDropdown(dropdownNode, anchorButton, parentOverlayPane));
            } else {
                System.err.println("Cannot position dropdown, critical nodes are null or anchor not in scene.");
                // Position at default or hide if critical error
                dropdownNode.setLayoutX(0); // Fallback position
                dropdownNode.setLayoutY(0); // Fallback position
            }
            return;
        }

        Point2D anchorSceneCoords = anchorButton.localToScene(0, anchorButton.getLayoutBounds().getHeight());
        if (anchorSceneCoords == null) {
            System.err.println("Cannot get scene coordinates for anchorButton.");
            return;
        }
        Point2D dropdownPositionInOverlay = parentOverlayPane.sceneToLocal(anchorSceneCoords);
        if (dropdownPositionInOverlay == null) {
            System.err.println("Cannot convert to overlayContainer's local coordinates.");
            return;
        }

        dropdownNode.setLayoutX(dropdownPositionInOverlay.getX());
        dropdownNode.setLayoutY(dropdownPositionInOverlay.getY() + 2); // Small offset
    }


    // MODIFIED: showTipeDropdown and showStatusDropdown to call positionDropdown
    @FXML
    private void toggleTipeDropdown() {
        if (isStatusDropdownOpen) hideStatusDropdown();
        if (isTipeDropdownOpen) hideTipeDropdown();
        else showTipeDropdown();
    }

    private void showTipeDropdown() {
        if (tipeDropdownMenu == null || tipeFilterButton == null || overlayContainer == null) {
            System.err.println("Cannot show Tipe dropdown: critical FXML elements are null.");
            return;
        }
        // Defer if button is not yet in scene for coordinate calculation
        if (tipeFilterButton.getScene() == null) {
            javafx.application.Platform.runLater(this::showTipeDropdown);
            return;
        }

        positionDropdown(tipeDropdownMenu, tipeFilterButton, overlayContainer); // Position first
        tipeDropdownMenu.setVisible(true);
        tipeDropdownMenu.setManaged(true); // Make it participate in layout if StackPane needs
        tipeDropdownMenu.toFront();    // Then bring to front

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), tipeDropdownMenu);
        fadeIn.setFromValue(0.0); fadeIn.setToValue(1.0);
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), tipeDropdownMenu);
        scaleIn.setFromX(0.95); scaleIn.setFromY(0.95); scaleIn.setToX(1.0); scaleIn.setToY(1.0);
        new ParallelTransition(fadeIn, scaleIn).play();
        isTipeDropdownOpen = true;
    }

    private void hideTipeDropdown() {
        // Removed positionDropdown and toFront from here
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
        if (statusDropdownMenu == null || statusFilterButton == null || overlayContainer == null) {
            System.err.println("Cannot show Status dropdown: critical FXML elements are null.");
            return;
        }
        // Defer if button is not yet in scene for coordinate calculation
        if (statusFilterButton.getScene() == null) {
            javafx.application.Platform.runLater(this::showStatusDropdown);
            return;
        }

        positionDropdown(statusDropdownMenu, statusFilterButton, overlayContainer); // Position first
        statusDropdownMenu.setVisible(true);
        statusDropdownMenu.setManaged(true);
        statusDropdownMenu.toFront();   // Then bring to front

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), statusDropdownMenu);
        fadeIn.setFromValue(0.0); fadeIn.setToValue(1.0);
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(150), statusDropdownMenu);
        scaleIn.setFromX(0.95); scaleIn.setFromY(0.95); scaleIn.setToX(1.0); scaleIn.setToY(1.0);
        new ParallelTransition(fadeIn, scaleIn).play();
        isStatusDropdownOpen = true;
    }

    private void hideStatusDropdown() {
        // Removed positionDropdown and toFront from here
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

    // MODIFIED: Click handlers for Tipe dropdown
    @FXML private void onTipeAllClicked(MouseEvent event) { updateTipeSelection("Semua tipe"); hideTipeDropdown(); applyFilters(); }
    @FXML private void onTipeDomestikClicked(MouseEvent event) { updateTipeSelection("Domestik"); hideTipeDropdown(); applyFilters(); }    // Was onTipeRegularClicked
    @FXML private void onTipeInternasionalClicked(MouseEvent event) { updateTipeSelection("Internasional"); hideTipeDropdown(); applyFilters(); } // Was onTipeExpressClicked
    // Remove onTipeSameDayClicked if "Same Day" option is removed from FXML

    // MODIFIED: Click handlers for Status dropdown (add new ones, remove old ones not in FXML)
    @FXML private void onStatusAllClicked(MouseEvent event) { updateStatusSelection("Semua status"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusMenungguKonfirmasiClicked(MouseEvent event) { updateStatusSelection("Menunggu Konfirmasi"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusDiprosesClicked(MouseEvent event) { updateStatusSelection("Diproses"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusMenungguKurirClicked(MouseEvent event) { updateStatusSelection("Menunggu Kurir"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusDikirimClicked(MouseEvent event) { updateStatusSelection("Dikirim"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusTibaDiTujuanClicked(MouseEvent event) { updateStatusSelection("Tiba di Tujuan"); hideStatusDropdown(); applyFilters(); }
    @FXML private void onStatusGagalClicked(MouseEvent event) { updateStatusSelection("Gagal"); hideStatusDropdown(); applyFilters(); }
    // Remove onStatusPendingClicked, onStatusInTransitClicked, etc. if those options are removed from FXML

    // MODIFIED: updateTipeSelection to reflect new options
    private void updateTipeSelection(String selectedOption) {
        selectedTipeFilter = selectedOption;
        tipeFilterButton.setText(selectedOption);
        // Ensure all @FXML HBox options are non-null before using Stream
        // Add null checks or ensure FXML IDs match controller fields.
        // For this example, assuming tipeAllOption, tipeDomestikOption, tipeInternasionalOption are valid.
        Stream.of(tipeAllOption, tipeDomestikOption, tipeInternasionalOption) // Removed tipeRegularOption, tipeExpressOption, tipeSameDayOption
                .filter(java.util.Objects::nonNull)
                .forEach(opt -> removeStyleClass(opt, "selected"));

        if ("Semua tipe".equals(selectedOption) && tipeAllOption != null) addStyleClass(tipeAllOption, "selected");
        else if ("Domestik".equals(selectedOption) && tipeDomestikOption != null) addStyleClass(tipeDomestikOption, "selected");
        else if ("Internasional".equals(selectedOption) && tipeInternasionalOption != null) addStyleClass(tipeInternasionalOption, "selected");
    }

    // MODIFIED: updateStatusSelection to reflect new options
    private void updateStatusSelection(String selectedOption) {
        selectedStatusFilter = selectedOption;
        statusFilterButton.setText(selectedOption);
        Stream.of(statusAllOption, statusMenungguKonfirmasiOption, statusDiprosesOption, statusMenungguKurirOption,
                        statusDikirimOption, statusTibaDiTujuanOption, statusGagalOption) // Add all new status FXML HBox IDs
                .filter(java.util.Objects::nonNull)
                .forEach(opt -> removeStyleClass(opt, "selected"));

        if ("Semua status".equals(selectedOption) && statusAllOption != null) addStyleClass(statusAllOption, "selected");
        else if ("Menunggu Konfirmasi".equals(selectedOption) && statusMenungguKonfirmasiOption != null) addStyleClass(statusMenungguKonfirmasiOption, "selected");
        else if ("Diproses".equals(selectedOption) && statusDiprosesOption != null) addStyleClass(statusDiprosesOption, "selected");
        else if ("Menunggu Kurir".equals(selectedOption) && statusMenungguKurirOption != null) addStyleClass(statusMenungguKurirOption, "selected");
        else if ("Dikirim".equals(selectedOption) && statusDikirimOption != null) addStyleClass(statusDikirimOption, "selected");
        else if ("Tiba di Tujuan".equals(selectedOption) && statusTibaDiTujuanOption != null) addStyleClass(statusTibaDiTujuanOption, "selected");
        else if ("Gagal".equals(selectedOption) && statusGagalOption != null) addStyleClass(statusGagalOption, "selected");
    }


    private void addStyleClass(Node node, String styleClass) { /* ... (no changes) ... */
        if (node != null && !node.getStyleClass().contains(styleClass)) node.getStyleClass().add(styleClass);
    }
    private void removeStyleClass(Node node, String styleClass) { /* ... (no changes) ... */
        if (node != null) node.getStyleClass().remove(styleClass);
    }
    private void applyFilters() { /* ... (no changes, but ensure selectedTipeFilter/selectedStatusFilter match new values) ... */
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
//        updatePagination();
    }

    public void setShipmentList(List<Shipment> shipments) { /* ... (no changes) ... */
        allShipments.clear(); allShipments.addAll(shipments);
        currentPage = 1; applyFilters();
    }


    public static class Kurir{
        private String nama;

        public Kurir(String v){
            nama = v;
        }

        public String getNama(){
            return nama;
        }
    }

    public static class Parcel{
        private String id;
        private Double panjangDimensi;
        private Double lebarDimensi;
        private Double tinggiDimensi;
        private Double berat;
        private String jenisBarang;

        public Parcel(){
            id = "0001";
            panjangDimensi = 2.0;
            lebarDimensi = 2.0;
            tinggiDimensi = 2.0;
            berat = 2.0;
            jenisBarang = "Elektronik";
        }

        public String getId() {return id;}
        public Double getPanjangDimensi() {return panjangDimensi;}
        public Double getLebarDimensi() {return lebarDimensi;}
        public Double getTinggiDimensi() {return tinggiDimensi;}
        public Double getBerat() {return berat;}
        public String getJenisBarang() {return jenisBarang;}
    }

    public static class Shipment { /* ... (no changes) ... */
        private String id; private String alamat; private String tipe; private String status; private String tglKirim; private String tglDiperbarui;
        private String namaPenerima; private String nomorPenerima; private  String namaPengirim; private String nomorPengirim;
        private Map<String, String> logStatus;
        private List<Parcel> parcels;
        private Kurir kurir;
        public Shipment(String id, String alamat, String tipe, String status, String tglKirim, String tglDiperbarui, String namaPenerima, String nomorPenerima, String namaPengirim, String nomorPengirim) {
            this.id = id; this.alamat = alamat; this.tipe = tipe; this.status = status; this.tglKirim = tglKirim; this.tglDiperbarui = tglDiperbarui;
            this.namaPenerima = namaPenerima;
            this.nomorPenerima = nomorPenerima;
            this.namaPengirim = namaPengirim;
            this.nomorPengirim = nomorPengirim;
            this.logStatus = new HashMap<>();
            logStatus.put("Menunggu Konfirmasi", "12-12-2020");
            logStatus.put("Diproses", "12-12-2020");
            logStatus.put("Menunggu Kurir", "12-12-2020");
            logStatus.put("Menunggu Kurir", "12-12-2020");
            logStatus.put("Menunggu Kurir", "12-12-2020");
            parcels = new ArrayList<>();
            for(int i = 0; i<6;i++){
                parcels.add(new Parcel());
            }
            this.kurir = new Kurir("mas edo");
        }
        public String getId() { return id; } public void setId(String id) { this.id = id; }
        public String getAlamat() { return alamat; } public void setAlamat(String alamat) { this.alamat = alamat; }
        public String getTipe() { return tipe; } public void setTipe(String tipe) { this.tipe = tipe; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public String getTglKirim() { return tglKirim; } public void setTglKirim(String tglKirim) { this.tglKirim = tglKirim; }
        public String getTglDiperbarui() { return tglDiperbarui; } public void setTglDiperbarui(String tglDiperbarui) { this.tglDiperbarui = tglDiperbarui; }
        public String getNamaPenerima() { return namaPenerima; }
        public String getNomorPenerima() { return nomorPenerima; }
        public String getNamaPengirim() { return namaPengirim; }
        public String getNomorPengirim() { return nomorPengirim; }
        public Map<String, String> getLogStatus() { return logStatus; }
        public List<Parcel> getParcels() { return parcels; }
        public Kurir getKurir() { return kurir; }
    }
}