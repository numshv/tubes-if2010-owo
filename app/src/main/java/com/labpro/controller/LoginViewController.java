// File: app/src/main/java/com/labpro/controller/LoginViewController.java

package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import com.labpro.AppSession; // <-- Pastikan ini diimpor
import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.UserRole;
import com.labpro.model.user.User;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.UserRepository;
import com.labpro.util.UserSession;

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

    private UserRepository userRepository;
    private CourierRepository courierRepository;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.userRepository = (UserRepository) DataStore.getInstance().getRepository(User.class);
        this.courierRepository = (CourierRepository) DataStore.getInstance().getRepository(Courier.class);
        
        if (this.userRepository == null || this.courierRepository == null) {
            System.err.println("FATAL: Repository tidak dapat diinisialisasi.");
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

        Optional<User> userOpt = userRepository.authenticate(username, username);

        if (userOpt.isPresent()) {
            User loggedInUser = userOpt.get();
            
            // Simpan user ke UserSession (praktik yang baik)
            UserSession.getInstance().login(loggedInUser);

            System.out.println("Login berhasil! Pengguna: " + loggedInUser.getUsername() + ", Role: " + loggedInUser.getRole());

            if (loggedInUser.getRole() == UserRole.COURIER) {
                // Gunakan metode yang lebih efisien dari repository
                Optional<Courier> courierOpt = courierRepository.findByUserId(loggedInUser.getId());

                if (courierOpt.isPresent()) {
                    // Set Courier ke AppSession agar bisa diakses oleh CourierDashboardViewController
                    AppSession.setCurrentCourier(courierOpt.get());
                    System.out.println("Profil Kurir ditemukan dan disimpan ke sesi: " + courierOpt.get().getName());
                    navigateTo("/fxml/courier/CourierDashboardView.fxml", "OWO - Courier Dashboard");
                } else {
                    errorLabel.setText("Data korup: Profil kurir untuk pengguna ini tidak ditemukan.");
                    UserSession.getInstance().logout(); // Logout karena sesi tidak lengkap
                }
            } else if (loggedInUser.getRole() == UserRole.ADMIN) {
                navigateTo("/fxml/shipment/ShipmentManagementView.fxml", "OWO - Shipment Management");
            } else {
                Optional<Courier> courierOpt = courierRepository.findAll().stream()
                        .filter(c -> loggedInUser.getId().equals(c.getUserId()))
                        .findFirst();

                if (courierOpt.isPresent()) {
                    // Simpan objek Courier ke AppSession
                    AppSession.setCurrentCourier(courierOpt.get());
                    System.out.println("Profil Kurir ditemukan dan disimpan ke sesi: " + courierOpt.get().getName());
                    navigateTo("/fxml/courier/CourierDashboardView.fxml", "OWO - Courier Dashboard");
                } else {
                    // Ini adalah kasus anomali, di mana ada user kurir tapi tidak ada profil kurirnya.
                    errorLabel.setText("Error: Profil kurir tidak ditemukan.");
                    System.err.println("Login Gagal: User " + username + " adalah kurir tetapi tidak memiliki data profil di couriers.json.");
                    AppSession.clearSession(); // Bersihkan sesi karena login tidak lengkap
                }
            }

        } else {
            System.out.println("Login gagal. Username tidak ditemukan atau password salah.");
            errorLabel.setText("Username tidak terdaftar.");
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
            // stage.setMaximized(true);
            stage.setFullScreen(true);

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal memuat halaman utama.");
        }
    }
}