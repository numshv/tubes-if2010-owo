package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import javafx.scene.Parent;

import java.io.IOException;

public class MainViewController {
    @FXML
    private BorderPane mainRoot;

    public void setView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            mainRoot.setCenter(view); // or setTop, setBottom, etc.
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showShipmentTrackingView(ShipmentManagementController.Shipment shipmentData) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/ShipmentTrackingView.fxml"));
            Parent trackingViewRoot = loader.load();

            ShipmentTrackingController trackingController = loader.getController();
            trackingController.initializeData(shipmentData);


            if (this.mainRoot != null) {
                this.mainRoot.setCenter(trackingViewRoot);
            } else {
                System.err.println("MainViewController: mainRoot is null. Cannot set tracking view.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            // Handle error: show dialog, log, etc.
        }
    }
}
