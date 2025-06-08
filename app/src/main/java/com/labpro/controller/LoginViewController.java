// File: app/src/main/java/com/labpro/controller/LoginViewController.java

package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import com.labpro.AppSession;
import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Courier;
import com.labpro.model.user.AdminUser;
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
        // Kita sekarang mengambil UserRepository
        this.userRepository = (UserRepository) DataStore.getInstance().getRepository(User.class);
        this.courierRepository = (CourierRepository) DataStore.getInstance().getRepository(Courier.class); 
        
        if (this.userRepository == null) {
            System.err.println("FATAL: UserRepository tidak dapat diinisialisasi.");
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
        String credentials = username; // Model otentikasi Anda mencocokkan username
        errorLabel.setText("");

        if (username.isEmpty()) {
            errorLabel.setText("Username tidak boleh kosong.");
            return;
        }

        // --- LOGIKA LOGIN YANG DIPERBARUI ---

        // 1. Lakukan otentikasi menggunakan UserRepository
        Optional<User> userOpt = userRepository.authenticate(username, credentials);

        if (userOpt.isPresent()) {
            // 2. Jika otentikasi berhasil, ambil objek User
            User loggedInUser = userOpt.get();
            
            // 3. (KRUSIAL) Simpan user ke dalam UserSession!
            UserSession.getInstance().login(loggedInUser);

            System.out.println("Login berhasil! Pengguna: " + loggedInUser.getUsername() + ", Role: " + loggedInUser.getRole());

            // 4. Navigasi berdasarkan peran (role) pengguna
            if (loggedInUser instanceof AdminUser) {
                // Jika Admin, navigasi ke halaman manajemen pengiriman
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
            // Jika otentikasi gagal, tampilkan pesan error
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
            stage.setMaximized(true);

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Gagal memuat halaman utama.");
        }
    }
}