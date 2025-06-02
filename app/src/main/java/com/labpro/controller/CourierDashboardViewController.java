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

public class CourierDashboardViewController implements Initializable {

    @FXML
    private BorderPane dashboardRoot;

    @FXML
    private Label clockLabel;

    @FXML
    private ComboBox<String> statusFilterComboBox;

    private Clock clock;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Inisialisasi jam digital
        setupClock();

        // Inisialisasi filter dropdown
        setupFilter();
    }

    private void setupClock() {
        clock = new Clock();
        clockLabel.textProperty().bind(clock.currentTimeProperty());
        clock.start();
    }

    private void setupFilter() {
        statusFilterComboBox.setItems(FXCollections.observableArrayList(
                "Menunggu Kurir", "Dikirim", "Tiba di Tujuan", "Gagal"
        ));
        statusFilterComboBox.setPromptText("Semua status");
    }

    // Metode ini bisa dipanggil untuk menghentikan thread jam saat view ditutup
    public void shutdown() {
        if (clock != null) {
            clock.stop();
        }
    }
}