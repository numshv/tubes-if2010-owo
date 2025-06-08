package com.labpro.controller;

import java.io.IOException;

import com.labpro.model.entity.Shipment;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

public class MainViewController {
    @FXML
    private BorderPane mainRoot;
    private Object currentController;

    public void setView(String fxmlPath) {
        try {
//            shutdownCurrentController(); // Panggil shutdown jika ada

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            this.currentController = loader.getController();
            if (this.currentController instanceof ShipmentManagementController) {
                ((ShipmentManagementController) this.currentController).setMainViewController(this);
            } else if (this.currentController instanceof ShipmentTrackingController) {
                ((ShipmentTrackingController) this.currentController).setMainViewController(this);
            } else if (this.currentController instanceof SettingsViewController) { 
                ((SettingsViewController) this.currentController).setMainViewController(this);
            }

            mainRoot.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showShipmentTrackingView(Shipment shipmentData) { // Tipe diubah menjadi 'Shipment' saja
        try {
//            shutdownCurrentController(); // Panggil shutdown jika ada

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/ShipmentTrackingView.fxml"));
            Parent trackingViewRoot = loader.load();

            this.currentController = loader.getController();

            if (this.currentController instanceof ShipmentTrackingController) {
                ShipmentTrackingController trackingController = (ShipmentTrackingController) this.currentController;
                trackingController.initializeData(shipmentData); // Sekarang tipe datanya cocok
                trackingController.setMainViewController(this);
            }

            if (this.mainRoot != null) {
                this.mainRoot.setCenter(trackingViewRoot);
            } else {
                System.err.println("MainViewController: mainRoot is null. Cannot set tracking view.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    // Metode helper untuk memanggil shutdown pada controller lama
//    private void shutdownCurrentController() {
//        if (currentController != null) {
//            if (currentController instanceof ShipmentManagementController) {
//                System.out.println("MainViewController: Shutting down previous ShipmentManagementController...");
//                ((ShipmentManagementController) currentController).shutdown();
//            }
//        }
//    }
}