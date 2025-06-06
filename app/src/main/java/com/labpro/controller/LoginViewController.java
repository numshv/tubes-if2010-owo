package com.labpro.controller;

// import com.labpro.datastore.DataStoreAdapter;
// import com.labpro.datastore.JsonDataStoreAdapter;
// import com.labpro.model.entity.Courier;
// import com.labpro.repository.CourierRepository;
// import java.util.Optional;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.ResourceBundle;
import java.util.Set;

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

    // Ganti CourierRepository dengan daftar nama kurir dummy
    private Set<String> dummyCourierUsernames;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.dummyCourierUsernames = new HashSet<>(Arrays.asList(
            "John Doe",
            "Jane Smith",
            "Ahmad Budi", 
            "Siti Aminah"
        ));
        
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
            boolean isCourierFound = dummyCourierUsernames.stream()
                                         .anyMatch(name -> name.equalsIgnoreCase(username));

            if (isCourierFound) {
                System.out.println("Login sebagai Courier " + username + " berhasil!");
                navigateTo("/fxml/courier/CourierDashboardView.fxml", "OWO - Courier Dashboard");
            } else {
                System.out.println("Login gagal. Username tidak ditemukan.");
                errorLabel.setText("Username tidak terdaftar.");
            }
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