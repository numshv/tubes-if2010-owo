package com.labpro.controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.service.threading.Clock;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class CourierDashboardViewController implements Initializable {

    @FXML
    private BorderPane dashboardRoot;

    @FXML
    private Label clockLabel;

    @FXML 
    private HBox paginationControl; 

    @FXML 
    private PaginationController paginationControlController;

    @FXML
    private HBox statusFilter;

    @FXML
    private StatusFilter statusFilterController;

    private Clock clock;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupClock();
        setupFilter();
        setupPagination();
    }

    private void setupClock() {
        clock = new Clock();
        clockLabel.textProperty().bind(clock.currentTimeProperty());
        clock.start();
    }

    private void setupFilter() {
        statusFilterController.setOnFilterChanged(selectedStatus -> {
            System.out.println("Filter status changed to: " + selectedStatus);
            // Implement filtering logic here
        });
    }

    private void setupPagination() {
        int totalPages = 21; // contoh hardcode duls
        paginationControlController.updatePaging(totalPages, 1);

        paginationControlController.setOnPageChange(newPage -> {
            System.out.println("Navigasi ke halaman: " + newPage); // buat debug aja
        });
    }

    // Metode ini bisa dipanggil untuk menghentikan thread jam saat view ditutup
    public void shutdown() {
        if (clock != null) {
            clock.stop();
        }
    }
}