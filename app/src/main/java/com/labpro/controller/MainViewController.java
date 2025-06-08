// GANTI SELURUH ISI FILE DENGAN INI
// File: com/labpro/controller/MainViewController.java

package com.labpro.controller;

import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

import java.io.IOException;

public class MainViewController {
    @FXML
    private BorderPane mainRoot;
    private Object currentController;

    // "Kantor Pusat" untuk semua logika bisnis, dibuat satu kali.
    private final ShipmentController shipmentController = new ShipmentController();

    /**
     * Metode ini dipanggil setelah login berhasil untuk menampilkan view utama.
     */
    public void initMainView() {
        // Ganti dengan path FXML untuk daftar pengiriman Anda
        setView("/fxml/shipment/ShipmentManagementView.fxml");
    }

    /**
     * Metode serbaguna untuk mengganti view di tengah BorderPane.
     * Metode ini secara otomatis akan meneruskan (inject) controller yang dibutuhkan.
     * @param fxmlPath Path ke file FXML yang akan dimuat.
     */
    public void setView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            this.currentController = loader.getController();
            if (this.currentController instanceof ShipmentManagementController) {
                ((ShipmentManagementController) this.currentController).setMainViewController(this);
                ((ShipmentManagementController)this.currentController).setShipmentController(this.shipmentController);
            } else if (this.currentController instanceof ShipmentTrackingController) {
                ((ShipmentTrackingController) this.currentController).setMainViewController(this);
                try {
                    ((ShipmentTrackingController)this.currentController).setShipmentController(this.shipmentController);
                } catch (Exception e) {
                    
                }
            } else if (this.currentController instanceof SettingsViewController) { 
                ((SettingsViewController) this.currentController).setMainViewController(this);
            }
            // Tambahkan else if untuk tipe controller lain di sini

            mainRoot.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
            // Tampilkan dialog error jika gagal memuat view
        }
    }

    /**
     * Metode spesifik untuk menampilkan detail tracking dari view manapun.
     * @param shipmentData Objek shipment yang akan ditampilkan detailnya.
     */
    public void showShipmentTrackingView(Shipment shipmentData) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/ShipmentTrackingView.fxml"));
            Parent trackingViewRoot = loader.load();

            ShipmentTrackingController trackingController = loader.getController();

            // Inject semua dependensi yang dibutuhkan oleh Tracking Controller
            trackingController.setShipmentController(this.shipmentController); // Inject!
            trackingController.setMainViewController(this);

            // Panggil initializeData SETELAH semua dependensi di-inject
            trackingController.initializeData(shipmentData);

            mainRoot.setCenter(trackingViewRoot);
        } catch (IOException e) {
            e.printStackTrace();
            // Tampilkan dialog error
        }
    }

    public void showCourierDashboard(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/CourierDashboardView.fxml"));
            Parent dashboardView = loader.load();

            // Ambil controller dari dashboard yang baru dimuat
            CourierDashboardViewController dashboardController = loader.getController();

            // Inject objek Courier yang login ke dalam dashboard controller!
            dashboardController.setCourier(courier);

            // Set view ini sebagai konten utama
            mainRoot.setCenter(dashboardView);

        } catch (IOException e) {
            e.printStackTrace();
            // Handle error, misalnya tampilkan dialog
        }
    }
}