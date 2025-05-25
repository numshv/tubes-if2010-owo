package com.labpro.service.plugin;

import java.util.Map;

public class PluginManager {

    private static PluginManager instance = new PluginManager();
    private Map<String, Plugin> loadedPlugins;
    private PluginLoader pluginLoader;
    private PluginContext context;

    private PluginManager() {
        // TODO: Implementasi konstruktor default
    }

    public static PluginManager getInstance() {
        return instance;
    }

    public loadPlugin(String jarPath) {
        // TODO: Implementasi metode ini
        return null;
    }

    public unloadPlugin(String pluginId) {
        // TODO: Implementasi metode ini
        return null;
    }

    public getLoadedPlugins() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getPlugin(String pluginId) {
        // TODO: Implementasi metode ini
        return null;
    }

    public isPluginLoaded(String pluginId) {
        // TODO: Implementasi metode ini
        return null;
    }
}
