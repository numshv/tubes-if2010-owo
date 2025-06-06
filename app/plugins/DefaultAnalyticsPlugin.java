import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.*;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.plugin.AnalyticsPlugin;
import com.labpro.service.plugin.PluginContext;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DefaultAnalyticsPlugin implements AnalyticsPlugin {

    private PluginContext context;

    @Override
    public String getName() {
        return "Default Analytics Engine";
    }

    @Override
    public String getDescription() {
        return "Menyediakan visualisasi data dasar untuk pengiriman dan parsel.";
    }

    @Override
    public void onLoad(PluginContext context) {
        this.context = context;
    }

    @Override
    public Parent createAnalyticsView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(15));
        
        Label title = new Label("Statistik Sistem Logistik");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        PieChart pieChart = new PieChart();
        pieChart.setTitle("Silakan Pilih Kategori");

        ComboBox<AnalyticsCategory> categoryComboBox = new ComboBox<>();
        categoryComboBox.setItems(FXCollections.observableArrayList(AnalyticsCategory.values()));
        categoryComboBox.setPromptText("Pilih Kategori Analisis");

        categoryComboBox.setOnAction(event -> {
            AnalyticsCategory selected = categoryComboBox.getValue();
            if (selected != null) {
                pieChart.setTitle(selected.getDisplayName());
                pieChart.setData(generatePieChartData(selected));
            }
        });

        container.getChildren().addAll(title, categoryComboBox, pieChart);
        return container;
    }

    /**
     * Metode generik untuk membuat data PieChart dari berbagai sumber dan enum.
     */
    private ObservableList<PieChart.Data> generatePieChartData(AnalyticsCategory category) {
        // Logika untuk mendapatkan data berdasarkan kategori yang dipilih
        switch(category) {
            case SHIPMENT_STATUS:
                return createChartData(
                    context.getShipmentRepository().findAll(),
                    Shipment::getStatus,
                    ShipmentStatus.class
                );
            case SHIPMENT_TYPE:
                return createChartData(
                    context.getShipmentRepository().findAll(),
                    s -> s instanceof com.labpro.model.entity.DomesticShipment ? ShipmentType.DOMESTIC : ShipmentType.INTERNATIONAL,
                    ShipmentType.class
                );
            case PARCEL_STATUS:
                 return createChartData(
                    context.getParcelRepository().findAll(),
                    Parcel::getStatus,
                    ParcelStatus.class
                );
            default:
                return FXCollections.observableArrayList();
        }
    }
    
    /**
     * Fungsi helper yang benar-benar generik untuk menghitung data statistik.
     * @param <T> Tipe entitas (e.g., Shipment, Parcel)
     * @param <E> Tipe Enum (e.g., ShipmentStatus)
     * @param data Koleksi dari entitas yang akan dianalisis.
     * @param mapper Fungsi untuk mengekstrak nilai enum dari entitas.
     * @param enumClass Kelas dari enum untuk mendapatkan semua nilai yang mungkin.
     * @return ObservableList dari PieChart.Data.
     */
    private <T, E extends Enum<E>> ObservableList<PieChart.Data> createChartData(Collection<T> data, Function<T, E> mapper, Class<E> enumClass) {
        // Hitung frekuensi setiap nilai enum
        Map<E, Long> counts = data.stream()
                .map(mapper)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        // Pastikan semua nilai enum ada di chart, meskipun hitungannya nol
        Arrays.stream(enumClass.getEnumConstants()).forEach(enumVal -> {
            counts.putIfAbsent(enumVal, 0L);
        });

        // Konversi map ke list data PieChart
        return counts.entrySet().stream()
                .map(entry -> new PieChart.Data(entry.getKey().toString(), entry.getValue()))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    /**
     * Enum helper untuk mendefinisikan kategori analisis di ComboBox.
     */
    private enum AnalyticsCategory {
        SHIPMENT_STATUS("Status Pengiriman"),
        SHIPMENT_TYPE("Tipe Pengiriman"),
        PARCEL_STATUS("Status Parsel");

        private final String displayName;

        AnalyticsCategory(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }
}