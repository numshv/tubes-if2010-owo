package com.labpro.service.plugin;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// Implementasikan interface Plugin
public class DefaultAnalyticsPlugin implements Plugin {

    private PluginContext context;

    @Override
    public String getId() {
        return "defaultAnalyticsPlugin";
    }

    @Override
    public String getName() {
        return "Default Analytics Widget";
    }

    @Override
    public String getDescription() {
        return "Menampilkan contoh widget analytics sederhana.";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public void initialize(PluginContext context) {
        this.context = context;
        System.out.println("DefaultAnalyticsPlugin Initialized!");
    }

    @Override
    public void onLoad() {
        // Logika saat plugin dimuat
    }

    @Override
    public void onUnload() {
        // Logika saat plugin dilepas
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public Node getNode() {
        // Buat widget sederhana sebagai contoh
        VBox widgetContainer = new VBox(10);
        widgetContainer.setPadding(new Insets(15));
        widgetContainer.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label title = new Label("Analisis Status Pengiriman");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Contoh data 
        PieChart.Data slice1 = new PieChart.Data("Tiba di Tujuan (ARRIVED)", 50);
        PieChart.Data slice2 = new PieChart.Data("Dikirim (SHIPPED)", 25);
        PieChart.Data slice3 = new PieChart.Data("Gagal (FAILED)", 5);
        PieChart.Data slice4 = new PieChart.Data("Menunggu Kurir", 20);

        PieChart pieChart = new PieChart();
        pieChart.getData().addAll(slice1, slice2, slice3, slice4);
        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(false);

        widgetContainer.getChildren().addAll(title, pieChart);
        
        return widgetContainer;
    }
}