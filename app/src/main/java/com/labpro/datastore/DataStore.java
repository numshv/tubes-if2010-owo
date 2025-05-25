package com.labpro.datastore;

import java.util.Map;

public class DataStore {

    private static DataStore instance;
    private Map<Class, DataStoreAdapter> adapters;
    private String basePath;
    private String format;

    public DataStore() {
        // TODO: Implementasi konstruktor default
    }

    public getInstance() {
        // TODO: Implementasi metode ini
        return null;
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
