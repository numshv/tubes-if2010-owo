// File: app/src/main/java/com/labpro/controller/LoginViewController.java

package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import com.labpro.AppSession;
import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Courier;
import com.labpro.repository.CourierRepository;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class LoginViewController implements Initializable {

    @FXML private TextInputFieldController usernameFieldController;
    @FXML private Button loginBtn;
    @FXML private Label errorLabel;

    private CourierRepository courierRepository;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.courierRepository = (CourierRepository) DataStore.getInstance().getRepository(Courier.class);
        
        if (this.courierRepository == null) {
            System.err.println("FATAL: CourierRepository tidak dapat diinisialisasi.");
            loginBtn.setDisable(true);
            errorLabel.setText("Gagal memuat data aplikasi.");
            return;
        }
        
        usernameFieldController.setPromptText("Masukkan username Anda");
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameFieldController.getInputText().trim();
        errorLabel.setText("");

        if (username.isEmpty()) {
            errorLabel.setText("Username tidak boleh kosong.");
            return;
        }

        if (username.equalsIgnoreCase("admin")) {
            System.out.println("Login sebagai Admin berhasil!");
            navigateTo("/fxml/shipment/ShipmentManagementView.fxml", "OWO - Shipment Management");
        } else {
            // Gunakan findByUsername
            Optional<Courier> courierOpt = courierRepository.findByUsername(username);
            if (courierOpt.isPresent()) {
                Courier courier = courierOpt.get();
                // Simpan sesi login
                AppSession.setCurrentUser(courier.getUser());
                AppSession.setCurrentCourier(courier);
                System.out.println("Courier login diset: " + courier.getId());

                System.out.println("Login sebagai Courier " + username + " berhasil!");
                navigateToCourierDashboard(loggedInCourier);
            } else {
                System.out.println("Login gagal. Username tidak ditemukan.");
                errorLabel.setText("Username tidak terdaftar.");
            }

        }
    }

    private void navigateToCourierDashboard(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            mainController.showCourierDashboard(courier);

            Stage stage = (Stage) loginBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            stage.setTitle("OWO - Courier Dashboard");
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal memuat halaman utama.");
        }
    }

    private void navigateTo(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent mainViewRoot = loader.load();
            MainViewController mainController = loader.getController();

            mainController.setView(fxmlPath);

            Stage stage = (Stage) loginBtn.getScene().getWindow();
            stage.setScene(new Scene(mainViewRoot));
            stage.setTitle(title);
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal memuat halaman utama.");
        }
    }
}