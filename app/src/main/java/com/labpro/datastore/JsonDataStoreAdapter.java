package com.labpro.datastore;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

public class JsonDataStoreAdapter<T> implements DataStoreAdapter {

    private ObjectMapper objectMapper;
    private Class<T> entityClass;

    public JsonDataStoreAdapter() {
        // TODO: Implementasi konstruktor default
    }

    public List<T> read(String filePath) {
        // TODO: Implementasi metode ini
        return null;
    }

    public write(String filePath, List<T> data) {
        // TODO: Implementasi metode ini
        return null;
    }

    public getFormat() {
        // TODO: Implementasi metode ini
        return null;
    }

    public validateData(List<T> data) {
        // TODO: Implementasi metode ini
        return null;
    }
}
