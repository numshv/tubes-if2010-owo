package com.labpro.controller;

import java.io.IOException; // -> IMPORT UserSession
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import com.labpro.util.UserSession;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SettingsViewController implements Initializable {

    @FXML private Button userProfileBtn;
    @FXML private Button pluginsBtn;
    @FXML private Button backBtn;
    @FXML private StackPane contentArea;
    @FXML private VBox navMenuContainer;

    private Node userProfileView;
    private Node pluginsView;
    private Node analyticsView;
    private AnalyticsViewController analyticsViewController;
    private Button analyticsBtn;
    private MainViewController mainViewController;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("--- SettingsViewController: initialize() START ---");
        try {
            userProfileView = FXMLLoader.load(getClass().getResource("/fxml/settings/UserProfileView.fxml"));

            FXMLLoader analyticsLoader = new FXMLLoader(getClass().getResource("/fxml/settings/AnalyticsView.fxml"));
            analyticsView = analyticsLoader.load();
            analyticsViewController = analyticsLoader.getController();
            System.out.println("SettingsViewController: Analytics view and controller loaded.");
            
            FXMLLoader pluginsLoader = new FXMLLoader(getClass().getResource("/fxml/settings/PluginsView.fxml"));
            pluginsView = pluginsLoader.load();
            PluginsViewController pluginsController = pluginsLoader.getController();
            
            System.out.println("SettingsViewController: Mengirim referensi 'this' ke PluginsViewController.");
            pluginsController.setSettingsViewController(this); // Panggilan ini sekarang aman
            
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Gagal memuat sub-halaman settings: " + e.getMessage());
            contentArea.getChildren().setAll(new Label("Gagal memuat konten."));
            return;
        }

        // --- KODE GABUNGAN DIMULAI DI SINI ---
        
        // Periksa peran pengguna untuk mengatur tampilan awal dan visibilitas tombol
        if (UserSession.getInstance().isAdmin()) {
            // Jika admin: sembunyikan tombol User Profile
            userProfileBtn.setVisible(false);
            userProfileBtn.setManaged(false);

            // dan tampilkan halaman "Plugins" sebagai default
            if (pluginsView != null) {
                contentArea.getChildren().setAll(pluginsView);
                setActiveButton(pluginsBtn);
            }
        } else {
            // Jika bukan admin (courier): tampilkan halaman "User Profile" sebagai default
            if (userProfileView != null) {
                contentArea.getChildren().setAll(userProfileView);
                setActiveButton(userProfileBtn);
            }
        }
        
        // --- KODE GABUNGAN BERAKHIR DI SINI ---

        System.out.println("--- SettingsViewController: initialize() FINISH ---");
    }

    public void updateAnalyticsMenu(List<String> activePlugins) {
        System.out.println("SettingsViewController: updateAnalyticsMenu() dipanggil dengan " + (activePlugins != null ? activePlugins.size() : "null") + " plugin.");

        if (navMenuContainer == null) {
            System.err.println("FATAL ERROR: navMenuContainer adalah null! Periksa fx:id di SettingsView.fxml.");
            return;
        }

        if (analyticsBtn == null) {
            System.out.println("SettingsViewController: Membuat tombol Analytics untuk pertama kali.");
            analyticsBtn = new Button("Analytics");
            analyticsBtn.getStyleClass().add("nav-button");
            analyticsBtn.setPrefWidth(200);
            analyticsBtn.setOnAction(this::handleAnalyticsClick);
        }

        boolean hasActivePlugins = activePlugins != null && !activePlugins.isEmpty();
        boolean isButtonCurrentlyVisible = navMenuContainer.getChildren().contains(analyticsBtn);

        if (hasActivePlugins) {
            System.out.println("SettingsViewController: Kondisi terpenuhi (ada plugin aktif). Tombol Analytics akan ditampilkan.");
            if (!isButtonCurrentlyVisible) {
                System.out.println("SettingsViewController: Menambahkan tombol Analytics ke UI.");
                int pluginsBtnIndex = navMenuContainer.getChildren().indexOf(pluginsBtn);
                // Tambahkan tombol analytics sebelum tombol plugins
                navMenuContainer.getChildren().add(pluginsBtnIndex, analyticsBtn);
            }
            analyticsViewController.setPlugins(activePlugins);
        } else {
            System.out.println("SettingsViewController: Kondisi TIDAK terpenuhi (tidak ada plugin). Tombol Analytics akan dihapus.");
            if (isButtonCurrentlyVisible) {
                System.out.println("SettingsViewController: Menghapus tombol Analytics dari UI.");
                navMenuContainer.getChildren().remove(analyticsBtn);
            }
        }
    }

    @FXML
    void handleAnalyticsClick(ActionEvent event) {
        if (analyticsView != null) {
            contentArea.getChildren().setAll(analyticsView);
            setActiveButton(analyticsBtn);
        }
    }

    @FXML
    void handleUserProfileClick(ActionEvent event) {
        if (userProfileView != null) {
            contentArea.getChildren().setAll(userProfileView);
            setActiveButton(userProfileBtn);
        }
    }

    @FXML
    void handlePluginsClick(ActionEvent event) {
        if (pluginsView != null) {
            contentArea.getChildren().setAll(pluginsView);
            setActiveButton(pluginsBtn);
        }
    }

    @FXML
    void handleBackClick(ActionEvent event) {
        if (mainViewController == null) {
            System.err.println("Error: MainViewController tidak terhubung ke SettingsViewController.");
            return;
        }

        if (UserSession.getInstance().isAdmin()) {
            System.out.println("Navigasi kembali ke Shipment Management untuk Admin.");
            mainViewController.setView("/fxml/shipment/ShipmentManagementView.fxml");

        } else if (UserSession.getInstance().isCourier()) {
            System.out.println("Navigasi kembali ke Courier Dashboard untuk Courier.");
            mainViewController.setView("/fxml/courier/CourierDashboardView.fxml");

        } else {
            System.err.println("Tidak ada user yang login, tidak bisa navigasi kembali.");
        }
    }

    private void setActiveButton(Button activeButton) {
        // Hapus kelas 'active' dari semua tombol navigasi yang mungkin ada
        if (userProfileBtn != null) userProfileBtn.getStyleClass().remove("active");
        if (pluginsBtn != null) pluginsBtn.getStyleClass().remove("active");
        if (analyticsBtn != null) analyticsBtn.getStyleClass().remove("active");
        
        // Tambahkan kelas 'active' hanya ke tombol yang diklik
        if (activeButton != null) {
            activeButton.getStyleClass().add("active");
        }
    }

    public void setMainViewController(MainViewController mainViewController) { // -> TAMBAHKAN METODE INI
        this.mainViewController = mainViewController;
    }
}