package com.labpro.controller;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class PluginsViewController implements Initializable {

    @FXML
    private StackPane dropZone;

    @FXML
    private ImageView uploadIconView;

    @FXML
    private Button savePluginButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Logika inisialisasi untuk halaman plugin bisa ditambahkan di sini nanti
        // Misalnya, menambahkan event handler untuk drag-and-drop file ke dropZone
        setupDropZone();
    }

    private void setupDropZone() {
        // Event handler untuk klik pada dropZone (untuk membuka file dialog)
        dropZone.setOnMouseClicked(event -> {
            System.out.println("Drop zone clicked! Implement file chooser logic here.");
            // TODO: Implementasi logika untuk membuka FileChooser
        });

        // TODO: Implementasi event handler untuk drag over (memberi feedback visual)
        // dropZone.setOnDragOver(event -> { ... });

        // TODO: Implementasi event handler untuk drag dropped (memproses file yang di-drop)
        // dropZone.setOnDragDropped(event -> { ... });
    }

    @FXML
    void handleSavePluginAction(ActionEvent event) {
        System.out.println("Save Plugin button clicked!");
        // TODO: Implementasi logika untuk menyimpan atau memproses plugin yang dipilih
    }
}