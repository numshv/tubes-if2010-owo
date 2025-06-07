package com.labpro.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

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

    @FXML
    private FlowPane activePluginsContainer;
    @FXML
    private ComboBox<String> pluginComboBox;
    @FXML
    private ComboBox<String> dataStoreComboBox;
    @FXML
    private Button saveButton;

    private ObservableList<String> availablePlugins = FXCollections.observableArrayList();
    private ObservableList<String> activePlugins = FXCollections.observableArrayList();
    private final String settingsFilePath = "app/src/main/data/settings.properties";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadSettings();
        scanForAvailablePlugins();
        setupPluginComboBox();
        setupDataStoreComboBox();
        updateActivePluginsView();
    }
    
    // ... (semua metode lain seperti scanForAvailablePlugins, setupPluginComboBox, dll.)
    
    private void scanForAvailablePlugins() {
        File pluginDir = new File("plugins");
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            System.out.println("Direktori 'plugins' tidak ditemukan. Membuat direktori baru.");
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

    private void setupPluginComboBox() {
        pluginComboBox.setOnAction(event -> {
            String selectedPlugin = pluginComboBox.getSelectionModel().getSelectedItem();
            if (selectedPlugin != null && !activePlugins.contains(selectedPlugin)) {
                activePlugins.add(selectedPlugin);
                updateActivePluginsView();
            }
            pluginComboBox.getSelectionModel().clearSelection();
        });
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

    /**
     * Pastikan metode ini ada persis seperti ini dengan anotasi @FXML.
     */
    @FXML
    void handleSaveAction(ActionEvent event) {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(settingsFilePath)) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Tidak dapat membaca settings.properties yang ada, akan membuat yang baru.");
        }

        String activePluginsString = String.join(",", activePlugins);
        props.setProperty("active.plugins", activePluginsString);

        String selectedFormat = dataStoreComboBox.getValue();
        if (selectedFormat != null) {
            props.setProperty("data.store.format", selectedFormat.toLowerCase());
        }

        try (FileOutputStream out = new FileOutputStream(settingsFilePath)) {
            props.store(out, "Application Settings");
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Pengaturan berhasil disimpan.");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan pengaturan: " + e.getMessage());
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