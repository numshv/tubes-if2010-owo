package com.labpro.view.shipment;

import javafx.scene.control.Pagination;
import javafx.scene.control.TextField;

public class ShipmentManagementView extends BaseView {

    private ShipmentController shipmentController;
    private TableView<Shipment> shipmentTable;
    private TextField searchField;
    private ComboBox<ShipmentStatus> statusFilter;
    private ComboBox<ShipmentType> typeFilter;
    private Pagination pagination;

    public ShipmentManagementView() {
        // TODO: Implementasi konstruktor default
    }

    public initialize() {
        // TODO: Implementasi metode ini
        return null;
    }

    public refreshTable() {
        // TODO: Implementasi metode ini
        return null;
    }

    public showAddDialog() {
        // TODO: Implementasi metode ini
        return null;
    }

    public showEditDialog(Shipment shipment) {
        // TODO: Implementasi metode ini
        return null;
    }

    public handleDelete(Shipment shipment) {
        // TODO: Implementasi metode ini
        return null;
    }

    public handleSearch() {
        // TODO: Implementasi metode ini
        return null;
    }

    public handlePageChange(int newPage) {
        // TODO: Implementasi metode ini
        return null;
    }
}
