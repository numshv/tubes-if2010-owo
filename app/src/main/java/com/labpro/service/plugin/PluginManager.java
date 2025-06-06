package com.labpro.service.plugin;

import com.labpro.datastore.DataStore;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.entity.*;
import com.labpro.repository.*;
import com.labpro.exception.*;
/**
 * Mengelola seluruh siklus hidup plugin. Bertindak sebagai Singleton.
 */
public class PluginManager {
    private static PluginManager instance;
    private final List<Plugin> plugins = new ArrayList<>();
    private final PluginLoader pluginLoader = new PluginLoader();
    private boolean loaded = false;

    private PluginManager() {}

    public static synchronized PluginManager getInstance() {
        if (instance == null) {
            instance = new PluginManager();
        }
        return instance;
    }

    /**
     * Memuat semua plugin dari direktori yang ditentukan.
     * Hanya akan berjalan sekali untuk menghindari duplikasi.
     */
    public void loadPlugins() {
        if (loaded) return;

        // Buat konteks untuk diinjeksikan ke plugin
        PluginContext context = new PluginContext(
            (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class),
            (ParcelRepository) DataStore.getInstance().getRepository(Parcel.class),
            (CourierRepository) DataStore.getInstance().getRepository(Courier.class)
        );

        // Path direktori plugin relatif terhadap lokasi eksekusi aplikasi
        File pluginDir = new File("plugins");
        if (!pluginDir.exists()) {
            pluginDir.mkdir();
        }

        try {
            this.plugins.addAll(this.pluginLoader.loadPlugins(pluginDir, context));
            this.loaded = true;
        } catch (PluginException e) {
            // Handle the exception appropriately
            e.printStackTrace();
        }
    }

    /**
     * Mendapatkan semua plugin yang telah dimuat.
     * @return List dari semua plugin.
     */
    public List<Plugin> getAllPlugins() {
        return new ArrayList<>(plugins);
    }

    /**
     * Mendapatkan plugin yang merupakan instance dari tipe kelas tertentu.
     * @param type Tipe kelas plugin yang dicari (misalnya, AnalyticsPlugin.class).
     * @return List dari plugin yang cocok.
     */
    public <T extends Plugin> List<T> getPlugins(Class<T> type) {
        return plugins.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toList());
    }
}
