package com.labpro.service.plugin;

import java.util.HashMap;
import java.util.Map;

import com.labpro.datastore.DataStore; // Asumsi EventBus akan digunakan
import com.labpro.service.threading.ThreadManager; // Untuk inisialisasi sharedData
import com.labpro.util.EventBus;

public class PluginContext {

    private final DataStore dataStore; // Dibuat final karena diinisialisasi di constructor
    private final EventBus eventBus;     // Dibuat final
    private final ThreadManager threadManager; // Dibuat final
    private final Map<String, Object> sharedData; // Dibuat final

    /**
     * Konstruktor untuk PluginContext.
     * Menerima instance dari service inti aplikasi yang akan disediakan untuk plugin.
     * @param dataStore Instance dari DataStore.
     * @param threadManager Instance dari ThreadManager.
     * @param eventBus Instance dari EventBus (bisa null jika tidak semua plugin membutuhkannya).
     */
    public PluginContext(DataStore dataStore, ThreadManager threadManager, EventBus eventBus) {
        // TODO: Implementasi konstruktor default (sekarang menjadi berparameter)
        if (dataStore == null) {
            throw new IllegalArgumentException("DataStore tidak boleh null di PluginContext.");
        }
        if (threadManager == null) {
            throw new IllegalArgumentException("ThreadManager tidak boleh null di PluginContext.");
        }
        // EventBus bisa opsional
        // if (eventBus == null) {
        //     throw new IllegalArgumentException("EventBus tidak boleh null di PluginContext.");
        // }

        this.dataStore = dataStore;
        this.threadManager = threadManager;
        this.eventBus = eventBus; // Bisa null
        this.sharedData = new HashMap<>(); // Inisialisasi Map untuk sharedData
    }

    /**
     * Menyediakan akses ke DataStore.
     * @return Instance DataStore.
     */
    public DataStore getDataStore() {
        // TODO: Implementasi metode ini
        return this.dataStore;
    }

    /**
     * Menyediakan akses ke EventBus.
     * @return Instance EventBus (bisa null jika tidak diinisialisasi).
     */
    public EventBus getEventBus() {
        // TODO: Implementasi metode ini
        return this.eventBus;
    }

    /**
     * Menyediakan akses ke ThreadManager.
     * @return Instance ThreadManager.
     */
    public ThreadManager getThreadManager() {
        // TODO: Implementasi metode ini
        return this.threadManager;
    }

    /**
     * Menyimpan data yang bisa dibagikan antar plugin atau dengan aplikasi.
     * @param key Kunci unik untuk data.
     * @param value Objek data yang akan disimpan.
     */
    public void setSharedData(String key, Object value) {
        // TODO: Implementasi metode ini
        if (key != null && value != null) {
            this.sharedData.put(key, value);
        }
    }

    /**
     * Mengambil data yang dibagikan.
     * @param key Kunci data yang akan diambil.
     * @return Objek data, atau null jika kunci tidak ditemukan.
     */
    public Object getSharedData(String key) {
        // TODO: Implementasi metode ini
        return this.sharedData.get(key);
    }
}