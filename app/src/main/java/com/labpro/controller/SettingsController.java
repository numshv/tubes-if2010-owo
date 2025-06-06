package com.labpro.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties; 

import com.labpro.datastore.DataStore;
import com.labpro.exception.PluginException;
import com.labpro.model.user.User;
import com.labpro.service.notification.NotificationService;
import com.labpro.service.plugin.Plugin; 
import com.labpro.service.plugin.PluginManager;
import com.labpro.util.EventBus; 

public class SettingsController extends BaseController {

    private Properties appSettings; 
    private PluginManager pluginManager;
    private DataStore dataStore;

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
        this.appSettings = new Properties(); 
        loadSettings(); 
    }

    public SettingsController() {
        super();
        this.pluginManager = PluginManager.getInstance(); 
        this.dataStore = DataStore.getInstance(); 
        this.appSettings = new Properties();
        loadSettings(); 
    }

    // Setters
    public void setPluginManager(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    public void setDataStore(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public String getDataStorePath() {
        if (dataStore == null) return System.getProperty("user.dir") + "/data"; // Fallback
        return dataStore.getBasePath(); // Langsung dari DataStore
        // return appSettings.getProperty("datastore.basepath", System.getProperty("user.dir") + "/data"); 
    }

    public void setDataStorePath(String path) {
        if (dataStore == null) {System.err.println("DataStore is null in setDataStorePath"); return; }
        if (path == null || path.trim().isEmpty()) {
            System.err.println("Path datastore tidak valid.");
            return;
        }
        appSettings.setProperty("datastore.basepath", path.trim());
        dataStore.setBasePath(path.trim()); 
        publishEvent("SETTINGS_DATASTORE_PATH_CHANGED", path.trim());
    }

    public String getDataStoreFormat() {
        if (dataStore == null) return "json"; // Fallback
        return dataStore.getDefaultFormat(); // Menggunakan getDefaultFormat dari DataStore
        // return appSettings.getProperty("datastore.format", "json"); 
    }

    public void setDataStoreFormat(String format) {
        if (dataStore == null) {System.err.println("DataStore is null in setDataStoreFormat"); return; }
        if (format == null || (!"json".equalsIgnoreCase(format) && !"xml".equalsIgnoreCase(format))) {
            System.err.println("Format datastore tidak valid. Harus 'json' atau 'xml'.");
            return;
        }
        appSettings.setProperty("datastore.format", format.toLowerCase());
        dataStore.setDefaultFormat(format.toLowerCase()); // Menggunakan setDefaultFormat dari DataStore
        publishEvent("SETTINGS_DATASTORE_FORMAT_CHANGED", format.toLowerCase());
    }

    public boolean loadPlugin(String jarPath) throws PluginException {
        if (pluginManager == null) throw new IllegalStateException("PluginManager belum diinisialisasi.");
        if (jarPath == null || jarPath.trim().isEmpty()) {
            throw new PluginException("Path JAR plugin tidak boleh kosong.", null); 
        }
        try {
            Plugin plugin = pluginManager.loadPlugin(jarPath); 
            if (plugin != null) {
                publishEvent("PLUGIN_LOADED", plugin);
                if (notificationService != null) {
                    notificationService.sendNotification("Plugin dimuat: " + plugin.getName(), (User) null); 
                }
                return true;
            }
            return false;
        } catch (Exception e) { 
            if (e instanceof PluginException) throw (PluginException) e;
            throw new PluginException("Gagal memuat plugin dari " + jarPath + ": " + e.getMessage(), e); 
        }
    }

    public boolean unloadPlugin(String pluginId) throws PluginException {
        if (pluginManager == null) throw new IllegalStateException("PluginManager belum diinisialisasi.");
        if (pluginId == null || pluginId.trim().isEmpty()) {
            throw new PluginException("ID Plugin tidak boleh kosong untuk proses unload.", null); 
        }
        try {
            Optional<Plugin> pluginOpt = pluginManager.getPlugin(pluginId); 
            boolean unloaded = pluginManager.unloadPlugin(pluginId); 
            if (unloaded && pluginOpt.isPresent()) {
                publishEvent("PLUGIN_UNLOADED", pluginOpt.get()); 
                if (notificationService != null) {
                    notificationService.sendNotification("Plugin dilepas: " + pluginOpt.get().getName(), (User) null); 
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
            throw new PluginException("Gagal melepas plugin dengan ID " + pluginId + ": " + e.getMessage(), e); 
        }
    }

    public List<Plugin> getLoadedPlugins() {
        if (pluginManager == null) { System.err.println("PluginManager is null in getLoadedPlugins"); return new ArrayList<>(); }
        List<Plugin> plugins = pluginManager.getLoadedPlugins(); 
        return plugins != null ? plugins : new ArrayList<>();
    }

    public void saveSettings() {
        System.out.println("SettingsController: Metode saveSettings() dipanggil. Implementasi penyimpanan diperlukan.");
        publishEvent("SETTINGS_SAVED", new Properties(appSettings)); 
         if (notificationService != null) {
            notificationService.sendNotification("Pengaturan aplikasi disimpan.", (User) null);
        }
    }

    public void loadSettings() {
        System.out.println("SettingsController: Metode loadSettings() dipanggil. Implementasi pemuatan diperlukan.");
        if (dataStore != null) { // Hanya set jika dataStore sudah ada
            appSettings.setProperty("datastore.basepath", dataStore.getBasePath()); 
            appSettings.setProperty("datastore.format", dataStore.getDefaultFormat()); 
        } else {
            // Jika dataStore null (misal saat konstruksi awal sebelum DataStore siap), set nilai default sementara
             appSettings.setProperty("datastore.basepath", System.getProperty("user.dir") + "/data");
             appSettings.setProperty("datastore.format", "json");
        }
        publishEvent("SETTINGS_LOADED", new Properties(appSettings));
    }
}