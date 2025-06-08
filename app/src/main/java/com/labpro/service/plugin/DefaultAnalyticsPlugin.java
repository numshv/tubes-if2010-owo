package com.labpro.service.plugin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.repository.ShipmentRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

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

    private ShipmentStatus getStatusFromDisplayName(String displayName) {
        for (ShipmentStatus status : ShipmentStatus.values()) {
            if (status.getDisplayName().equals(displayName)) {
                return status;
            }
        }
        return null;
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
        
        statusCounts.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                String label = entry.getKey().getDisplayName() + " (" + entry.getValue() + ")";
                pieChartData.add(new PieChart.Data(label, entry.getValue()));
            });

        VBox widgetContainer = new VBox(10);
        widgetContainer.setPadding(new Insets(15));
        widgetContainer.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label title = new Label("Analisis Status Pengiriman");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");

        if (pieChartData.isEmpty()) {
            widgetContainer.getChildren().addAll(title, new Label("Tidak ada data pengiriman untuk ditampilkan."));
            return widgetContainer;
        }

        // Label chartTitle = new Label("Distribusi Status Pengiriman");
        // chartTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #555;");

        final PieChart pieChart = new PieChart(pieChartData);
        pieChart.setLabelsVisible(false);
        pieChart.setLegendVisible(false); 

        FlowPane customLegend = new FlowPane();
        customLegend.setHgap(20);
        customLegend.setVgap(8);
        customLegend.setAlignment(Pos.CENTER);
        customLegend.setPadding(new Insets(10, 0, 0, 0));

        VBox chartWrapper = new VBox(pieChart, customLegend);
        chartWrapper.setAlignment(Pos.CENTER);
        VBox.setVgrow(chartWrapper, javafx.scene.layout.Priority.ALWAYS);
        widgetContainer.getChildren().addAll(title, chartWrapper);
        
        javafx.application.Platform.runLater(() -> {
            // 1. Definisikan pemetaan warna yang Anda inginkan
            Map<ShipmentStatus, String> colorMap = new java.util.EnumMap<>(ShipmentStatus.class);
            colorMap.put(ShipmentStatus.WAITING_COURIER, "#BBB3E2");
            colorMap.put(ShipmentStatus.SHIPPED, "#FFFC9B");
            colorMap.put(ShipmentStatus.ARRIVED, "#B7E5B4");
            colorMap.put(ShipmentStatus.FAILED, "#F28585");
            String defaultColor = "#A9A9A9"; // Warna default jika status tidak ada di map

            for (PieChart.Data data : pieChart.getData()) {
                String displayName = data.getName().substring(0, data.getName().lastIndexOf(" ("));
                ShipmentStatus status = getStatusFromDisplayName(displayName);
                
                String color = colorMap.getOrDefault(status, defaultColor);

                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-pie-color: " + color + ";");
                }
                
                HBox legendItem = new HBox(8);
                legendItem.setAlignment(Pos.CENTER);

                javafx.scene.shape.Rectangle colorRect = new javafx.scene.shape.Rectangle(12, 12);
                colorRect.setStyle("-fx-fill: " + color + "; -fx-stroke: #888; -fx-stroke-width: 0.5;"); // Tambah border tipis

                Label legendLabel = new Label(data.getName());
                legendLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: black;");

                legendItem.getChildren().addAll(colorRect, legendLabel);
                customLegend.getChildren().add(legendItem);
            }
        });

        return widgetContainer;
    }
}