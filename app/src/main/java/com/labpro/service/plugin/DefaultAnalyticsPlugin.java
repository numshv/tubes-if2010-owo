package com.labpro.service.plugin;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.repository.ShipmentRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
        return "Menampilkan analisis status pengiriman.";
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
    public void onLoad() {}

    @Override
    public void onUnload() {}

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public Node getNode() {
        DataStore dataStore = DataStore.getInstance();
        ShipmentRepository shipmentRepository = (ShipmentRepository) dataStore.getRepository(Shipment.class);
        if (shipmentRepository == null) {
            return new VBox(new Label("Error: ShipmentRepository tidak ditemukan."));
        }
        List<Shipment> allShipments = shipmentRepository.findAll();
        Map<ShipmentStatus, Long> statusCounts = allShipments.stream()
                .collect(Collectors.groupingBy(Shipment::getStatus, Collectors.counting()));
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        statusCounts.forEach((status, count) -> {
            String label = status.getDisplayName() + " (" + count + ")";
            pieChartData.add(new PieChart.Data(label, count));
        });

        VBox widgetContainer = new VBox(10);
        widgetContainer.setPadding(new Insets(15));
        widgetContainer.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label title = new Label("Analisis Status Pengiriman");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        if (pieChartData.isEmpty()) {
            widgetContainer.getChildren().addAll(title, new Label("Tidak ada data pengiriman untuk ditampilkan."));
            return widgetContainer;
        }

        Label chartTitle = new Label("Distribusi Status Pengiriman");
        chartTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #555;");

        final PieChart pieChart = new PieChart(pieChartData);
        pieChart.setLabelsVisible(false);
        pieChart.setLegendSide(Side.BOTTOM);
        pieChart.setLegendVisible(true);

        VBox chartWrapper = new VBox(pieChart);

        VBox.setVgrow(chartWrapper, javafx.scene.layout.Priority.ALWAYS);
        widgetContainer.getChildren().addAll(title, chartTitle, chartWrapper);

        return widgetContainer;
    }
}