package com.labpro.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Properties;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

public class PluginsViewController implements Initializable {

    @FXML private FlowPane activePluginsContainer;
    @FXML private ComboBox<String> pluginComboBox;
    @FXML private ComboBox<String> dataStoreComboBox;
    @FXML private Button saveButton;

    private ObservableList<String> availablePlugins = FXCollections.observableArrayList();
    private ObservableList<String> activePlugins = FXCollections.observableArrayList();
    private final String settingsFilePath = "app/src/main/data/settings.properties";
    
    private SettingsViewController settingsViewController;

    // JEJAK 2: Memastikan referensi diterima
    public void setSettingsViewController(SettingsViewController controller) {
        System.out.println("PluginsViewController: setSettingsViewController() dipanggil.");
        this.settingsViewController = controller;
        if (this.settingsViewController == null) {
            System.err.println("PluginsViewController: Referensi induk yang diterima adalah NULL!");
        } else {
            System.out.println("PluginsViewController: Referensi induk berhasil diterima. Melakukan update menu awal.");
            // Panggil update saat pertama kali controller di-set
            settingsViewController.updateAnalyticsMenu(activePlugins);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadSettings();
        scanForAvailablePlugins();
        setupPluginComboBox();
        setupDataStoreComboBox();
        updateActivePluginsView();
    }
    
    private void setupPluginComboBox() {
        pluginComboBox.setPromptText("Add plugin");

        pluginComboBox.setOnAction(event -> {
            // Ambil item yang baru saja dipilih
            String selectedPlugin = pluginComboBox.getSelectionModel().getSelectedItem();

            // Jika ada yang dipilih dan belum ada di daftar aktif, tambahkan
            if (selectedPlugin != null && !activePlugins.contains(selectedPlugin)) {
                activePlugins.add(selectedPlugin);
                updateActivePluginsView();
            }
            // SELESAI. Tidak ada lagi kode di sini.
        });
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        // ... logika penyimpanan Anda ...
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(settingsFilePath)) {
            props.load(in);
        } catch (IOException e) {
            // Abaikan, buat baru
        }
        props.setProperty("active.plugins", String.join(",", activePlugins));
        if (dataStoreComboBox.getValue() != null) {
            props.setProperty("data.store.format", dataStoreComboBox.getValue().toLowerCase());
        }

        try (FileOutputStream out = new FileOutputStream(settingsFilePath)) {
            props.store(out, "Application Settings");
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Pengaturan berhasil disimpan.");

            // JEJAK 3: Memastikan pemanggilan ke induk dilakukan
            System.out.println("PluginsViewController: handleSaveAction() selesai menyimpan. Akan memanggil induk.");
            if (settingsViewController != null) {
                System.out.println("PluginsViewController: Memanggil settingsViewController.updateAnalyticsMenu()...");
                settingsViewController.updateAnalyticsMenu(activePlugins);
            } else {
                System.err.println("PluginsViewController Error: settingsViewController adalah null saat Save! Komunikasi GAGAL.");
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan pengaturan: " + e.getMessage());
        }
    }
    
    // --- Metode lainnya biarkan sama seperti yang sudah Anda miliki ---
    // (scanForAvailablePlugins, setupDataStoreComboBox, updateActivePluginsView, createPluginTag, loadSettings, showAlert)
    
    private void scanForAvailablePlugins() {
        File pluginDir = new File("app/plugins");
        System.out.println("Mencari folder plugins di: " + pluginDir.getAbsolutePath());
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            pluginDir.mkdir();
            return;
        }
        File[] jarFiles = pluginDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar"));
        if (jarFiles != null) {
            for (File jarFile : jarFiles) {
                availablePlugins.add(jarFile.getName());
            }
        }
        pluginComboBox.setItems(availablePlugins);
    }

    private void setupDataStoreComboBox() {
        dataStoreComboBox.setItems(FXCollections.observableArrayList("JSON", "XML"));
    }

    private void updateActivePluginsView() {
        activePluginsContainer.getChildren().clear();
        for (String pluginName : activePlugins) {
            activePluginsContainer.getChildren().add(createPluginTag(pluginName));
        }
    }

    private HBox createPluginTag(String pluginName) {
        Label nameLabel = new Label(pluginName);
        nameLabel.getStyleClass().add("plugin-tag-label");
        Button removeButton = new Button("x");
        removeButton.getStyleClass().add("plugin-tag-remove-button");
        removeButton.setOnAction(event -> {
            activePlugins.remove(pluginName);
            updateActivePluginsView();
        });
        HBox tag = new HBox(5, nameLabel, removeButton);
        tag.setAlignment(Pos.CENTER);
        tag.getStyleClass().add("plugin-tag");
        return tag;
    }

    private void loadSettings() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(settingsFilePath)) {
            props.load(in);
            String activePluginsProp = props.getProperty("active.plugins", "");
            if (!activePluginsProp.isEmpty()) {
                activePlugins.addAll(Arrays.asList(activePluginsProp.split(",")));
            }
            String dataStoreFormat = props.getProperty("data.store.format", "JSON").toUpperCase();
            dataStoreComboBox.setValue(dataStoreFormat);
        } catch (IOException e) {
            System.err.println("Gagal memuat file 'settings.properties'. Menggunakan nilai default. " + e.getMessage());
            dataStoreComboBox.setValue("JSON");
        }
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}