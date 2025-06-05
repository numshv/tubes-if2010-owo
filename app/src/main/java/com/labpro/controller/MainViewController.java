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

            // ---- START OF ADDED/MODIFIED CODE ----
            Object controller = loader.getController(); // Get the controller of the loaded FXML

            // Check if the loaded controller is ShipmentManagementController
            // and if the FXML path matches (as an extra safeguard, though checking controller type is often enough)
            if (controller instanceof ShipmentManagementController) {
                // Cast the controller and pass the current MainViewController instance ('this')
                ShipmentManagementController shipmentController = (ShipmentManagementController) controller;
                shipmentController.setMainViewController(this);
                System.out.println("MainViewController: Successfully set MainViewController reference in ShipmentManagementController."); // For debugging
            }
            // You can add similar 'else if' blocks here if other controllers also need a reference
            // to MainViewController, for example, ShipmentTrackingController for its back button.
            // else if (controller instanceof ShipmentTrackingController) {
            //     ShipmentTrackingController trackingController = (ShipmentTrackingController) controller;
            //     trackingController.setMainViewController(this); // Assuming ShipmentTrackingController has this method
            //     System.out.println("MainViewController: Successfully set MainViewController reference in ShipmentTrackingController.");
            // }
            // ---- END OF ADDED/MODIFIED CODE ----

            mainRoot.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showShipmentTrackingView(ShipmentManagementController.Shipment shipmentData) {
        try {
            // Ensure this FXML path is correct for your project structure
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/shipment/ShipmentTrackingView.fxml"));
            Parent trackingViewRoot = loader.load();

            ShipmentTrackingController trackingController = loader.getController();
            trackingController.initializeData(shipmentData);

            // If ShipmentTrackingController needs a way back to ShipmentManagementView via MainViewController
            // you would also pass 'this' MainViewController to it here:
            // trackingController.setMainViewController(this);
            // (This would require ShipmentTrackingController to have a setMainViewController method)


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