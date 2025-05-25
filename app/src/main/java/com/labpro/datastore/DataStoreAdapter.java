package com.labpro.datastore;

import java.util.List;

public interface DataStoreAdapter<T> {

    public read(String filePath) {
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
