package com.labpro.service.plugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.labpro.exception.PluginException;

public class PluginManager {

    private static final PluginManager instance = new PluginManager();
    private final Map<String, Plugin> loadedPlugins = new HashMap<>();
    private final PluginLoader pluginLoader = new PluginLoader();
    // private PluginContext context; // Konteks bisa dibuat sesuai kebutuhan

    private PluginManager() {
        // this.context = new PluginContext(...); // Inisialisasi konteks di sini jika perlu
    }

    public static PluginManager getInstance() {
        return instance;
    }

    public void loadPlugins(List<String> jarNames) throws PluginException {
        // Bersihkan plugin lama sebelum memuat yang baru
        unloadAllPlugins(); 
        
        File pluginDir = new File("app/plugins");
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            System.err.println("Direktori 'plugins' tidak ditemukan.");
            return;
        }

        for (String jarName : jarNames) {
            File jarFile = new File(pluginDir, jarName);
            if (jarFile.exists()) {
                System.out.println("Mencoba memuat plugin dari: " + jarFile.getAbsolutePath());
                Plugin plugin = pluginLoader.loadPluginFromJar(jarFile.getAbsolutePath());
                if (plugin != null) {
                    // plugin.initialize(context);
                    plugin.onLoad();
                    loadedPlugins.put(plugin.getId(), plugin);
                    System.out.println("Plugin berhasil dimuat: " + plugin.getName());
                }
            } else {
                System.err.println("File plugin tidak ditemukan: " + jarName);
            }
        }
    }

    public Plugin loadPlugin(String jarName) throws PluginException {
        File pluginDir = new File("app/plugins");
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            System.err.println("Direktori 'plugins' tidak ditemukan.");
        }

        File jarFile = new File(pluginDir, jarName);
        if (jarFile.exists()) {
            System.out.println("Mencoba memuat plugin dari: " + jarFile.getAbsolutePath());
            Plugin plugin = pluginLoader.loadPluginFromJar(jarFile.getAbsolutePath());
            if (plugin != null) {
                // plugin.initialize(context);
                plugin.onLoad();
                loadedPlugins.put(plugin.getId(), plugin);
                System.out.println("Plugin berhasil dimuat: " + plugin.getName());
                return plugin;
            } else {
                System.err.println("Gagal memuat plugin dari file: " + jarName);
            }
        } else {
            System.err.println("File plugin tidak ditemukan: " + jarName);
        }

        return null;
    }

    public boolean unloadPlugin(String pluginId) {
        Plugin plugin = loadedPlugins.remove(pluginId);
        if (plugin != null) {
            plugin.onUnload();
            System.out.println("Plugin " + plugin.getName() + " telah dilepas.");
            return true;
        } else {
            System.err.println("Plugin dengan ID " + pluginId + " tidak ditemukan.");
            return false;
        }
    }

    public void unloadAllPlugins() {
        for (Plugin plugin : loadedPlugins.values()) {
            plugin.onUnload();
        }
        loadedPlugins.clear();
        System.out.println("Semua plugin telah dilepas.");
    }

    public Optional<Plugin> getPlugin(String pluginId) {
        return Optional.ofNullable(loadedPlugins.get(pluginId));
    }

    public List<Plugin> getLoadedPlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }
}