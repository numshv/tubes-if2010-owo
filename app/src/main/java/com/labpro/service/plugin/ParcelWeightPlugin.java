package com.labpro.service.plugin;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ParcelWeightPlugin implements Plugin {

    @Override
    public String getId() {
        return "parcelWeightPlugin";
    }

    @Override
    public String getName() {
        return "Analisis Berat Parsel";
    }

    @Override
    public String getDescription() {
        return "Menampilkan persebaran berat parsel dalam beberapa kategori.";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public void initialize(PluginContext context) {}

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
        // --- PEMBUATAN WIDGET ---
        VBox widgetContainer = new VBox(10);
        widgetContainer.setPadding(new Insets(15));
        widgetContainer.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-background-radius: 8;");
        widgetContainer.setMinHeight(450);

        Label title = new Label(getName());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        try {
            // --- LOGIKA PENGAMBILAN DATA (Sama seperti sebelumnya) ---
            DataStore dataStore = DataStore.getInstance();
            ParcelRepository parcelRepository = (ParcelRepository) dataStore.getRepository(Parcel.class);

            if (parcelRepository == null) {
                throw new IllegalStateException("ParcelRepository tidak ditemukan di DataStore.");
            }
            
            List<Parcel> allParcels = parcelRepository.findAll();

            if (allParcels.isEmpty()) {
                widgetContainer.setAlignment(Pos.CENTER);
                widgetContainer.getChildren().addAll(title, new Label("Tidak ada data parsel untuk dianalisis."));
                return widgetContainer;
            }

            Map<String, Long> weightCounts = new LinkedHashMap<>();
            weightCounts.put("0-1 kg", 0L);
            weightCounts.put("1-5 kg", 0L);
            weightCounts.put("5-10 kg", 0L);
            weightCounts.put("10+ kg", 0L);

            for (Parcel parcel : allParcels) {
                double weight = parcel.getWeight();
                if (weight <= 1) weightCounts.merge("0-1 kg", 1L, Long::sum);
                else if (weight <= 5) weightCounts.merge("1-5 kg", 1L, Long::sum);
                else if (weight <= 10) weightCounts.merge("5-10 kg", 1L, Long::sum);
                else weightCounts.merge("10+ kg", 1L, Long::sum);
            }

            // --- PEMBUATAN BAR CHART (DENGAN PERBAIKAN STYLE) ---
            final CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Kategori Berat");
            xAxis.setStyle("-fx-tick-label-fill: #4A4A4A;"); // Warna teks untuk kategori di sumbu X

            final NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Jumlah Parsel");
            yAxis.setTickUnit(1);
            yAxis.setMinorTickVisible(false);
            yAxis.setStyle("-fx-tick-label-fill: #4A4A4A;"); // Warna teks untuk angka di sumbu Y

            final BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle("Persebaran Berat Parsel");
            barChart.setLegendVisible(false);
            barChart.setAnimated(false); // Matikan animasi agar label lebih mudah diposisikan

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            
            weightCounts.forEach((category, count) -> {
                series.getData().add(new XYChart.Data<>(category, count));
            });

            barChart.getData().add(series);

            // --- BAGIAN BARU: MENAMBAHKAN LABEL ANGKA DI ATAS BAR ---
            for (XYChart.Data<String, Number> data : series.getData()) {
                Node node = data.getNode(); // Ini adalah node visual (bar)
                Label dataLabel = new Label(data.getYValue().toString());
                dataLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #555555;");

                // Atur posisi label di atas bar
                node.parentProperty().addListener((obs, oldParent, newParent) -> {
                    if (newParent != null) {
                        // Kita perlu menambahkan label ke parent dari bar, yaitu 'plot-content'
                        // agar posisi X dan Y-nya benar
                        if (newParent instanceof javafx.scene.layout.Pane) {
                            javafx.scene.layout.Pane parentPane = (javafx.scene.layout.Pane) newParent;
                            parentPane.getChildren().add(dataLabel);
                        }
                    }
                });

                node.boundsInParentProperty().addListener((obs, oldBounds, newBounds) -> {
                    // Posisi X: di tengah bar
                    dataLabel.setLayoutX(newBounds.getMinX() + newBounds.getWidth() / 2 - dataLabel.prefWidth(-1) / 2);
                    // Posisi Y: sedikit di atas bar
                    dataLabel.setLayoutY(newBounds.getMinY() - 10);
                });
            }
            
            // Bungkus chart di dalam StackPane untuk memastikan semua elemen (termasuk label baru) tertampung
            StackPane chartPane = new StackPane(barChart);
            VBox.setVgrow(chartPane, Priority.ALWAYS);

            widgetContainer.getChildren().addAll(title, chartPane);

        } catch (Exception e) {
            e.printStackTrace();
            widgetContainer.getChildren().add(new Label("Terjadi error saat membuat widget: " + e.getMessage()));
        }
        
        return widgetContainer;
    }
}