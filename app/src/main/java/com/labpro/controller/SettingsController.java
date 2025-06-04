package com.labpro.controller;

import java.util.Properties;
import java.util.List;
import java.util.ArrayList; // Untuk getLoadedPlugins
import java.util.Optional; // Untuk getLoadedPlugins jika PluginManager mengembalikan Optional

import com.labpro.service.plugin.PluginManager;
import com.labpro.service.plugin.Plugin;
import com.labpro.datastore.DataStore; //
import com.labpro.exception.PluginException; //
import com.labpro.util.EventBus;
import com.labpro.service.notification.NotificationService;
import com.labpro.model.user.User; // Untuk notifikasi

public class SettingsController extends BaseController {

    private Properties appSettings; // Ini mungkin perlu diinisialisasi atau dimuat dari file
    private PluginManager pluginManager;
    private DataStore dataStore;

    // Konstruktor untuk injeksi dependensi
    public SettingsController(PluginManager pluginManager, DataStore dataStore,
                              EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        if (pluginManager == null) {
            throw new IllegalArgumentException("PluginManager tidak boleh null untuk SettingsController.");
        }
        if (dataStore == null) {
            throw new IllegalArgumentException("DataStore tidak boleh null untuk SettingsController.");
        }
        this.pluginManager = pluginManager;
        this.dataStore = dataStore;
        this.appSettings = new Properties(); // Inisialisasi
        loadSettings(); // Muat pengaturan saat inisialisasi
    }

    // Konstruktor default
    public SettingsController() {
        super();
        // Inisialisasi default atau tunggu setter
        this.pluginManager = PluginManager.getInstance(); //
        this.dataStore = DataStore.getInstance(); //
        this.appSettings = new Properties();
        loadSettings(); // Muat pengaturan saat inisialisasi
    }

    // Setters
    public void setPluginManager(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    public void setDataStore(DataStore dataStore) {
        this.dataStore = dataStore;
    }


    /**
     * Mendapatkan path datastore saat ini.
     * @return String path datastore.
     */
    public String getDataStorePath() {
        // Asumsi path disimpan di appSettings atau langsung dari DataStore
        // Jika DataStore memiliki getter untuk basePath:
        // return dataStore.getBasePath();
        return appSettings.getProperty("datastore.basepath", System.getProperty("user.dir") + "/data"); // Default value
    }

    /**
     * Mengatur path datastore baru.
     * @param path Path baru untuk datastore.
     */
    public void setDataStorePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            // Handle error atau abaikan
            System.err.println("Path datastore tidak valid.");
            return;
        }
        appSettings.setProperty("datastore.basepath", path.trim());
        dataStore.setBasePath(path.trim()); //
        publishEvent("SETTINGS_DATASTORE_PATH_CHANGED", path.trim());
        // Pertimbangkan untuk memanggil saveSettings() di sini atau biarkan pengguna menyimpannya secara manual
    }

    /**
     * Mendapatkan format datastore saat ini (misalnya, "json", "xml").
     * @return String format datastore.
     */
    public String getDataStoreFormat() {
        // return dataStore.getFormat();
        return appSettings.getProperty("datastore.format", "json"); // Default value
    }

    /**
     * Mengatur format datastore baru.
     * @param format Format baru (misalnya, "json", "xml").
     */
    public void setDataStoreFormat(String format) {
        if (format == null || (!"json".equalsIgnoreCase(format) && !"xml".equalsIgnoreCase(format))) {
            System.err.println("Format datastore tidak valid. Harus 'json' atau 'xml'.");
            return;
        }
        appSettings.setProperty("datastore.format", format.toLowerCase());
        dataStore.setFormat(format.toLowerCase()); //
        publishEvent("SETTINGS_DATASTORE_FORMAT_CHANGED", format.toLowerCase());
        // Pertimbangkan untuk memanggil saveSettings()
    }

    /**
     * Memuat plugin dari path JAR yang diberikan.
     * @param jarPath Path ke file JAR plugin.
     * @return true jika plugin berhasil dimuat.
     * @throws PluginException jika terjadi kesalahan saat memuat plugin.
     */
    public boolean loadPlugin(String jarPath) throws PluginException {
        if (jarPath == null || jarPath.trim().isEmpty()) {
            throw new PluginException("Path JAR plugin tidak boleh kosong.", null); //
        }
        try {
            Plugin plugin = pluginManager.loadPlugin(jarPath); //
            if (plugin != null) {
                publishEvent("PLUGIN_LOADED", plugin);
                if (notificationService != null) {
                    notificationService.sendNotification("Plugin dimuat: " + plugin.getName(), (User) null); //
                }
                return true;
            }
            return false;
        } catch (Exception e) { // PluginManager.loadPlugin mungkin melempar exception spesifik
            if (e instanceof PluginException) throw (PluginException) e;
            throw new PluginException("Gagal memuat plugin dari " + jarPath + ": " + e.getMessage(), e); //
        }
    }

    /**
     * Melepas (unload) plugin berdasarkan ID-nya.
     * @param pluginId ID plugin yang akan dilepas.
     * @return true jika plugin berhasil dilepas.
     * @throws PluginException jika terjadi kesalahan saat melepas plugin.
     */
    public boolean unloadPlugin(String pluginId) throws PluginException {
        if (pluginId == null || pluginId.trim().isEmpty()) {
            throw new PluginException("ID Plugin tidak boleh kosong untuk proses unload.", null); //
        }
        try {
            Optional<Plugin> pluginOpt = pluginManager.getPlugin(pluginId); //
            boolean unloaded = pluginManager.unloadPlugin(pluginId); //
            if (unloaded && pluginOpt.isPresent()) {
                publishEvent("PLUGIN_UNLOADED", pluginOpt.get()); // Atau kirim pluginId
                if (notificationService != null) {
                    notificationService.sendNotification("Plugin dilepas: " + pluginOpt.get().getName(), (User) null); //
                }
            } else if (unloaded && !pluginOpt.isPresent()){
                 publishEvent("PLUGIN_UNLOADED_ID_ONLY", pluginId);
                 if (notificationService != null) {
                    notificationService.sendNotification("Plugin dengan ID " + pluginId + " dilepas.", (User) null);
                }
            }
            return unloaded;
        } catch (Exception e) {
             if (e instanceof PluginException) throw (PluginException) e;
            throw new PluginException("Gagal melepas plugin dengan ID " + pluginId + ": " + e.getMessage(), e); //
        }
    }

    /**
     * Mendapatkan daftar semua plugin yang saat ini dimuat.
     * @return List Plugin.
     */
    public List<Plugin> getLoadedPlugins() {
        List<Plugin> plugins = pluginManager.getLoadedPlugins(); //
        return plugins != null ? plugins : new ArrayList<>();
    }

    /**
     * Menyimpan pengaturan aplikasi saat ini.
     * (Implementasi ini akan bergantung pada bagaimana appSettings disimpan, misal ke file .properties)
     */
    public void saveSettings() {
        // Contoh penyimpanan ke file properties:
        // try (OutputStream output = new FileOutputStream("config.properties")) {
        //     appSettings.store(output, null);
        //     publishEvent("SETTINGS_SAVED", appSettings);
        //     if (notificationService != null) {
        //         notificationService.sendNotification("Pengaturan aplikasi disimpan.", (User)null);
        //     }
        // } catch (IOException io) {
        //     handleException(new Exception("Gagal menyimpan pengaturan: " + io.getMessage(), io));
        // }
        System.out.println("SettingsController: Metode saveSettings() dipanggil. Implementasi penyimpanan diperlukan.");
        // Untuk sekarang, kita hanya publikasikan event
        publishEvent("SETTINGS_SAVED", new Properties(appSettings)); // Kirim salinan
         if (notificationService != null) {
            notificationService.sendNotification("Pengaturan aplikasi disimpan.", (User) null);
        }
    }

    /**
     * Memuat pengaturan aplikasi.
     * (Implementasi ini akan bergantung pada bagaimana appSettings dimuat)
     */
    public void loadSettings() {
        // Contoh pemuatan dari file properties:
        // try (InputStream input = new FileInputStream("config.properties")) {
        //     appSettings.load(input);
        //     // Setelah memuat, terapkan ke DataStore
        //     dataStore.setBasePath(appSettings.getProperty("datastore.basepath", System.getProperty("user.dir") + "/data"));
        //     dataStore.setFormat(appSettings.getProperty("datastore.format", "json"));
        //     publishEvent("SETTINGS_LOADED", appSettings);
        // } catch (IOException io) {
        //     // Jika file tidak ada, gunakan default dan mungkin buat file saat saveSettings
        //     System.err.println("File konfigurasi tidak ditemukan, menggunakan default. Akan dibuat saat penyimpanan.");
        //     appSettings.setProperty("datastore.basepath", System.getProperty("user.dir") + "/data");
        //     appSettings.setProperty("datastore.format", "json");
        //     // Terapkan default ke DataStore juga
        //     dataStore.setBasePath(appSettings.getProperty("datastore.basepath"));
        //     dataStore.setFormat(appSettings.getProperty("datastore.format"));
        // }
        System.out.println("SettingsController: Metode loadSettings() dipanggil. Implementasi pemuatan diperlukan.");
        // Inisialisasi nilai default jika tidak ada mekanisme load
        appSettings.setProperty("datastore.basepath", dataStore.getBasePath()); // Ambil dari DataStore jika ada
        appSettings.setProperty("datastore.format", dataStore.getFormat()); // Ambil dari DataStore jika ada

        publishEvent("SETTINGS_LOADED", new Properties(appSettings));
    }
}