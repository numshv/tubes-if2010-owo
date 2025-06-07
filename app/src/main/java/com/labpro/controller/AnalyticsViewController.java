package com.labpro.controller;

import com.labpro.exception.PluginException;
import com.labpro.service.plugin.Plugin;
import com.labpro.service.plugin.PluginManager;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.List;

public class AnalyticsViewController {

    @FXML
    private VBox pluginWidgetContainer; 

    private final PluginManager pluginManager = PluginManager.getInstance();

    public void setPlugins(List<String> activePluginJarNames) {
        pluginWidgetContainer.getChildren().clear(); 

        if (activePluginJarNames == null || activePluginJarNames.isEmpty()) {
            pluginWidgetContainer.getChildren().add(new Label("Tidak ada plugin analytics yang aktif."));
            return;
        }

        try {
            pluginManager.loadPlugins(activePluginJarNames);

            List<Plugin> loadedPlugins = pluginManager.getLoadedPlugins();

            if (loadedPlugins.isEmpty()) {
                pluginWidgetContainer.getChildren().add(new Label("Gagal memuat widget dari plugin yang dipilih."));
                return;
            }

            for (Plugin plugin : loadedPlugins) {
                Node widget = plugin.getNode(); 
                if (widget != null) {
                    pluginWidgetContainer.getChildren().add(widget);
                }
            }
        } catch (PluginException e) {
            e.printStackTrace();
            pluginWidgetContainer.getChildren().add(new Label("Terjadi error saat memuat plugin: " + e.getMessage()));
        }
    }
}