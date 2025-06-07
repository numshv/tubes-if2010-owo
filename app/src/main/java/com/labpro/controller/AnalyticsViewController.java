package com.labpro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import java.util.List;

public class AnalyticsViewController {

    @FXML
    private ListView<String> activePluginsListView;

    /**
     * Metode ini akan dipanggil dari luar untuk mengisi daftar plugin.
     * @param plugins Daftar nama file plugin yang aktif.
     */
    public void setPlugins(List<String> plugins) {
        if (plugins != null) {
            ObservableList<String> items = FXCollections.observableArrayList(plugins);
            activePluginsListView.setItems(items);
        }
    }
}