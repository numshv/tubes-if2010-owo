package com.labpro.controller;

import java.net.URL; // Gunakan model Parcel yang sudah ada
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ParcelListViewModalController implements Initializable {

    @FXML private Button closeButton;
    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> idColumn;
    @FXML private TableColumn<Parcel, String> dimensiColumn;
    @FXML private TableColumn<Parcel, Integer> beratColumn;
    @FXML private TableColumn<Parcel, String> jenisBarangColumn;
    @FXML private PaginationController paginationControlController;

    // List untuk menampung semua parsel yang diterima dari CourierDashboard
    private final ObservableList<Parcel> masterData = FXCollections.observableArrayList();
    private final int itemsPerPage = 11; // Jumlah parsel per halaman modal

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
    }

    public void loadParcels(List<Parcel> parcels) {
        masterData.setAll(parcels);
        setupPagination();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dimensiColumn.setCellValueFactory(cellData -> {
            Dimension3D dim = cellData.getValue().getDimensions(); // Asumsi nama methodnya getDimension()
            if (dim != null) {
                String formattedDim = String.format("%.1f x %.1f x %.1f", dim.getLength(), dim.getWidth(), dim.getHeight());
                return new javafx.beans.property.SimpleStringProperty(formattedDim);
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });

        beratColumn.setCellValueFactory(new PropertyValueFactory<>("weight")); // Sesuaikan "weight" jika nama field/getter berbeda
        jenisBarangColumn.setCellValueFactory(new PropertyValueFactory<>("itemType")); // Sesuaikan "itemType" jika nama field/getter berbeda

        idColumn.setCellFactory(column -> createCenterAlignedCell());
        dimensiColumn.setCellFactory(column -> createCenterAlignedCell());
        beratColumn.setCellFactory(column -> createCenterAlignedCell());
        jenisBarangColumn.setCellFactory(column -> createCenterAlignedCell());
    }

    private <T> TableCell<Parcel, T> createCenterAlignedCell() {
        return new TableCell<Parcel, T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setAlignment(Pos.CENTER);
                }
            }
        };
    }

    private void setupPagination() {
        int totalPages = (int) Math.ceil((double) masterData.size() / itemsPerPage);
        totalPages = Math.max(totalPages, 1);

        paginationControlController.updatePaging(totalPages, 1);
        paginationControlController.setOnPageChange(newPage -> updateTablePage(newPage));
        updateTablePage(1);
    }

    private void updateTablePage(int page) {
        int fromIndex = (page - 1) * itemsPerPage;
        int toIndex = Math.min(fromIndex + itemsPerPage, masterData.size());

        if (fromIndex < masterData.size()) {
            parcelTable.setItems(FXCollections.observableArrayList(masterData.subList(fromIndex, toIndex)));
        } else {
            parcelTable.setItems(FXCollections.emptyObservableList());
        }
    }

    @FXML
    void handleCloseAction(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }
}