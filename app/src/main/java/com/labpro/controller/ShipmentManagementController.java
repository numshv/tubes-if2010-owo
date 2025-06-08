package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.labpro.datastore.DataStore;
import com.labpro.dto.ShipmentDTO;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.entity.ShipmentRow;
import com.labpro.repository.ShipmentSearcher;
import com.labpro.repository.SearchCriteria;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.threading.Clock;

import com.labpro.util.Page;
import com.labpro.util.Pageable;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class ShipmentManagementController implements Initializable {

    @FXML private Label greetingLabel;
    @FXML private Label timeLabel;
    @FXML private Button addButton;
    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> idColumn;
    @FXML private TableColumn<Shipment, String> alamatColumn;
    @FXML private TableColumn<Shipment, ShipmentType> tipeColumn;
    @FXML private TableColumn<Shipment, ShipmentStatus> statusColumn;
    @FXML private TableColumn<Shipment, String> tglKirimColumn;
    @FXML private TableColumn<Shipment, String> tglDiperbaruiColumn;
    @FXML private TableColumn<Shipment, Void> moreInfoColumn;
    @FXML private TableColumn<Shipment, Void> deleteColumn;
    @FXML private TableColumn<Shipment, Void> parcelsColumn;
    @FXML private VBox navbar;

    @FXML private TextField searchField;
    @FXML private ImageView searchIcon;
    @FXML private StackPane searchbarContainer;

    @FXML private Button tipeFilterButton;
    @FXML private VBox tipeDropdownMenu;
    @FXML private ImageView tipeDropdownIcon;
    @FXML private HBox tipeAllOption;
    @FXML private HBox tipeDomestikOption;
    @FXML private HBox tipeInternasionalOption;

    @FXML private Button statusFilterButton;
    @FXML private VBox statusDropdownMenu;
    @FXML private ImageView statusDropdownIcon;
    @FXML private HBox statusAllOption;
    @FXML private HBox statusMenungguKonfirmasiOption;
    @FXML private HBox statusDiprosesOption;
    @FXML private HBox statusMenungguKurirOption;
    @FXML private HBox statusDikirimOption;
    @FXML private HBox statusTibaDiTujuanOption;
    @FXML private HBox statusGagalOption;

    @FXML private StackPane overlayContainer;
    @FXML private PaginationController paginationControlController;

    private MainViewController mainViewController;
    private ShipmentController shipmentController;
    private CourierController courierController;
    private ParcelController parcelController;

    private boolean isTipeDropdownOpen = false;
    private boolean isStatusDropdownOpen = false;
    private String selectedTipeFilter = "Semua tipe";
    private String selectedStatusFilter = "Semua status";

    private final ObservableList<Shipment> masterData = FXCollections.observableArrayList();
    private FilteredList<Shipment> filteredData;

    private int currentPage = 1;
    private final int itemsPerPage = 5;

    private final ObservableList<Shipment> pagedData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.courierController = new CourierController();
        this.parcelController = new ParcelController();

        this.filteredData = new FilteredList<>(masterData, p -> true);
        shipmentTable.setItems(pagedData);
        setupClock();
        navbar.setClip(null);
        setupTableColumns();
        setupTableProperties();

        setupSearchField();
        setupSearchIcon();
        setupPagination();

        searchField.setFocusTraversable(false);
        javafx.application.Platform.runLater(() -> searchField.setFocusTraversable(true));

        tipeDropdownMenu.setVisible(false);
        tipeDropdownMenu.setManaged(false);
        statusDropdownMenu.setVisible(false);
        statusDropdownMenu.setManaged(false);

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
        int totalPages = (int) Math.ceil((double) filteredData.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1);

        int currentPageNow = paginationControlController.getCurrentPage();
        if (currentPageNow > totalPages) {
            currentPageNow = totalPages;
        }

        paginationControlController.updatePaging(totalPages, currentPageNow);
        paginationControlController.setOnPageChange(newPage -> updateTablePage(newPage, itemsPerPage));
        updateTablePage(currentPageNow, itemsPerPage);
    }

    private void updateTablePage(int page, int itemsPerPage) {
        pagedData.clear();

        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, filteredData.size());

        if (fromIndex < filteredData.size()) {
            pagedData.addAll(filteredData.subList(fromIndex, toIndex));
        }
    }


    public void setMainViewController(MainViewController mainViewController) {
        this.mainViewController = mainViewController;
    }

    public void setShipmentController(ShipmentController shipmentController) {
        this.shipmentController = shipmentController;
        if (this.shipmentController != null) {
            loadAndDisplayData();
        }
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
        idColumn.setCellValueFactory(new PropertyValueFactory<>("noResi")); // Menampilkan noResi lebih umum daripada ID internal
        alamatColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));

        tipeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        tipeColumn.setCellFactory(column -> new TableCell<Shipment, ShipmentType>() {
            private final Label tipeLabel = new Label();
            @Override
            protected void updateItem(ShipmentType item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String tipeText = item.getDisplayName(); // Gunakan getDisplayName()
                    tipeLabel.setText(tipeText);
                    tipeLabel.getStyleClass().setAll("cell-tipe-label", getTipeStyleClass(tipeText));
                    setGraphic(tipeLabel);
                }
                setAlignment(Pos.CENTER);
            }
        });

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<Shipment, ShipmentStatus>() {
            private final Label statusLabel = new Label();
            @Override
            protected void updateItem(ShipmentStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String statusText = item.getDisplayName(); // Gunakan getDisplayName()
                    statusLabel.setText(statusText);
                    statusLabel.getStyleClass().setAll("cell-status-label", getStatusStyleClass(statusText));
                    setGraphic(statusLabel);
                }
                setAlignment(Pos.CENTER);
            }
        });

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        tglKirimColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCreatedDate().format(formatter))
        );
        tglDiperbaruiColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getUpdatedDate().format(formatter))
        );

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

    private void setupActionColumns() {
        parcelsColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView parcelsIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/parcelsIcon.png"), 16, 16, true, true));
            private final Button parcelsBtn = new Button("", parcelsIconView);
            {
                parcelsBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                parcelsBtn.setCursor(Cursor.HAND);
                parcelsBtn.setOnAction(event -> {
                    Shipment shipment = getTableRow().getItem();
                    if (shipment != null) {
                        handleViewParcels(shipment, event);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(parcelsBtn);
                }
                setAlignment(Pos.CENTER);
            }
        });

        moreInfoColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView moreInfoIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/moreInfoIcon.png"), 16, 16, true, true));
            private final Button moreInfoBtn = new Button("", moreInfoIconView);
            {
                moreInfoBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                moreInfoBtn.setCursor(Cursor.HAND);
                moreInfoBtn.setOnAction(event -> {
                    Shipment shipment = getTableRow().getItem();
                    if (shipment != null) {
                        handleViewTracking(shipment);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    setGraphic(moreInfoBtn);
                }
                setAlignment(Pos.CENTER);
            }
        });

        deleteColumn.setCellFactory(param -> new TableCell<Shipment, Void>() {
            private final ImageView deleteIconView = new ImageView(new Image(getClass().getResourceAsStream("/assets/deleteIcon.png"), 16, 16, true, true));
            private final Button deleteBtn = new Button("", deleteIconView);
            {
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-padding: 4px;");
                deleteBtn.setCursor(Cursor.HAND);
                deleteBtn.getStyleClass().add("delete-button");

                deleteBtn.setOnAction(event -> {
                    Shipment shipment = getTableRow().getItem();
                    if (shipment != null) {
                        handleDeleteShipment(shipment, event);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Shipment shipment = getTableRow().getItem();

                    // Cek status pengiriman. Hanya izinkan hapus jika statusnya WAITING_CONFIRMATION.
                    boolean isDeletable = (shipment.getStatus() == ShipmentStatus.WAITING_CONFIRMATION);

                    // Nonaktifkan tombol jika tidak bisa dihapus
                    deleteBtn.setDisable(!isDeletable);

                    setGraphic(deleteBtn);
                }
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void handleDeleteShipment(Shipment shipment, ActionEvent event) {
        if (shipment.getStatus() != ShipmentStatus.WAITING_CONFIRMATION) {
            Alert infoAlert = new Alert(Alert.AlertType.INFORMATION);
            infoAlert.setTitle("Aksi Tidak Diizinkan");
            infoAlert.setHeaderText(null);
            infoAlert.setContentText("Pengiriman dengan status '" + shipment.getStatus().getDisplayName() + "' tidak dapat dihapus.");
            infoAlert.showAndWait();
            return;
        }

        Node backgroundNode = overlayContainer.getScene().getRoot();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/DeleteConfirmationModal.fxml"));
            Parent modalRoot = loader.load();

            DeleteConfirmationModalController deleteConfirmController = loader.getController();

            deleteConfirmController.setDialogData(String.valueOf(shipment.getNoResi()));

            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL);
            Node sourceNode = (Node) event.getSource();
            modalStage.initOwner(sourceNode.getScene().getWindow());
            modalStage.initStyle(StageStyle.TRANSPARENT);

            Scene modalScene = new Scene(modalRoot);
            modalScene.setFill(null);
            modalStage.setScene(modalScene);

            deleteConfirmController.setStage(modalStage);

            if (backgroundNode != null) {
                backgroundNode.setEffect(new GaussianBlur(10));
            }
            modalStage.showAndWait();

            if (deleteConfirmController.isConfirmed()) {
                try {
                    shipmentController.deleteShipment(shipment.getId());

                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setTitle("Sukses");
                    successAlert.setHeaderText(null);
                    successAlert.setContentText("Pengiriman dengan No. Resi " + shipment.getNoResi() + " berhasil dihapus.");
                    successAlert.showAndWait();

                    loadAndDisplayData();

                } catch (Exception e) {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Gagal Menghapus");
                    errorAlert.setHeaderText("Terjadi kesalahan saat menghapus pengiriman.");
                    errorAlert.setContentText("Pesan Error: " + e.getMessage());
                    errorAlert.showAndWait();
                    e.printStackTrace();
                }
            }

        } catch (IOException e) {
            System.err.println("Error loading delete confirmation dialog: " + e.getMessage());
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Error UI");
            errorAlert.setContentText("Gagal memuat dialog konfirmasi hapus.");
            errorAlert.showAndWait();
            e.printStackTrace();
        } finally {
            if (backgroundNode != null) {
                backgroundNode.setEffect(null);
            }
        }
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



    private void handleViewTracking(Shipment shipment) {
        System.out.println("ShipmentManagementController: View tracking for shipment: " + shipment.getId()); // Good for debugging

        if (this.mainViewController != null) {
            this.mainViewController.showShipmentTrackingView(shipment);
        } else {
            System.err.println("Error: MainViewController reference is not set in ShipmentManagementController.");
            System.err.println("Navigation to tracking view will not work. Ensure MainViewController calls setMainViewController().");
        }
    }

    @FXML
    private void handleAddShipment() {
        Node backgroundNode = overlayContainer.getScene().getRoot();
        try {
            if (backgroundNode != null) {
                backgroundNode.setEffect(new GaussianBlur(10));
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/AddShipmentDialog.fxml"));
            Parent dialogRoot = loader.load();

            AddShipmentDialogController dialogController = loader.getController();

            List<Courier> activeCouriers = courierController.getAvailableCouriers(); // Asumsi metode ini ada
            List<Parcel> unassignedParcels = parcelController.getUnassignedParcels(); // Asumsi metode ini ada
            dialogController.setAvailableData(activeCouriers, unassignedParcels);

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(addButton.getScene().getWindow());
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(dialogRoot);
            scene.setFill(null);
            dialogStage.setScene(scene);

            dialogStage.showAndWait();

            ShipmentDTO newShipment = dialogController.getNewShipment();
            System.out.println(newShipment);
            if (newShipment != null) {
                shipmentController.createShipment(newShipment);
                loadAndDisplayData();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (backgroundNode != null) {
                backgroundNode.setEffect(null);
            }
        }
    }


    private void loadAndDisplayData() {
        try {
            Page<Shipment> shipmentPage = shipmentController.getShipmentsPaged(new Pageable(0, Integer.MAX_VALUE));
            masterData.clear();
            if (shipmentPage != null && shipmentPage.hasContent()) {
                masterData.addAll(shipmentPage.getContent());
            }
            applyFilters();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void handleViewParcels(Shipment shipment, ActionEvent event) {
        System.out.println("Melihat parsel untuk pengiriman: " + shipment.getNoResi());

        List<Parcel> parcelsForShipment = shipment.getParcels();

        if (parcelsForShipment == null || parcelsForShipment.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Informasi Parsel");
            alert.setHeaderText(null);
            alert.setContentText("Tidak ada data parsel untuk pengiriman ini.");
            alert.showAndWait();
            return;
        }

        try {
            Node sourceNode = (Node) event.getSource();

            Node backgroundNode = overlayContainer;
            if (backgroundNode != null) {
                backgroundNode.setEffect(new GaussianBlur(10));
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/parcel/ParcelListViewModal.fxml"));
            Parent modalRoot = loader.load();

            ParcelListViewModalController controller = loader.getController();
            controller.loadParcels(parcelsForShipment);

            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(sourceNode.getScene().getWindow());
            modalStage.initStyle(StageStyle.TRANSPARENT);

            Scene modalScene = new Scene(modalRoot);
            modalScene.setFill(null);
            modalStage.setScene(modalScene);

            modalStage.showAndWait();

            if (backgroundNode != null) {
                backgroundNode.setEffect(null);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat ParcelListViewModal.fxml: " + e.getMessage());
        }
    }


    private void setupSearchField() { searchField.setOnKeyReleased(this::handleKeyReleased);  }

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

    private void applyFilters() {
        String searchText = searchField.getText() != null ? searchField.getText().toLowerCase().trim() : "";

        Predicate<Shipment> combinedFilter = shipment -> {
            boolean tipeMatch = selectedTipeFilter.equals("Semua tipe") ||
                    (shipment.getType() != null && shipment.getType().getDisplayName().equalsIgnoreCase(selectedTipeFilter));

            boolean statusMatch = selectedStatusFilter.equals("Semua status") ||
                    (shipment.getStatus() != null && shipment.getStatus().getDisplayName().equalsIgnoreCase(selectedStatusFilter));

            boolean searchMatch = searchText.isEmpty() ||
                    (shipment.getId().toLowerCase().contains(searchText)) ||
                    (Integer.toString(shipment.getNoResi()).contains(searchText)) ||
                    (shipment.getDestination().toLowerCase().contains(searchText)) ||
                    (shipment.getRecipientName().toLowerCase().contains(searchText));
           
            // ShipmentRepository sr = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
            // ShipmentSearcher<Shipment> searcher = new ShipmentSearcher<>(sr);
            // SearchCriteria criteria = new SearchCriteria();

            return tipeMatch && statusMatch && searchMatch;
        };

        filteredData.setPredicate(combinedFilter);
        setupPagination();
    }

    public void setShipmentList(List<Shipment> shipments) { /* ... (no changes) ... */
        masterData.clear(); masterData.addAll(shipments);
        currentPage = 1;
        applyFilters();
    }



}