package com.labpro.datastore;

import java.util.Map;

public class DataStore {

    private static DataStore instance = new DataStore();
    private Map<Class, DataStoreAdapter> adapters;
    private String basePath;
    private String format;

    private DataStore() {
        // TODO: Implementasi konstruktor default
    }

    public static DataStore getInstance() {
        return instance;
    }

    public register(Class<T> entityClass, DataStoreAdapter<T> adapter) {
        // TODO: Implementasi metode ini
        return null;
    }

    public load() {
        // TODO: Implementasi metode ini
        return null;
    }

    public save() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getRepository(Class<T> entityClass) {
        // TODO: Implementasi metode ini
        return null;
    }

    public setBasePath(String path) {
        // TODO: Implementasi metode ini
        return null;
    }

    public setFormat(String format) {
        // TODO: Implementasi metode ini
        return null;
    }
}
