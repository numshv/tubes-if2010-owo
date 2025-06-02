package com.labpro.datastore;

import java.util.List;

import com.labpro.exception.DataStoreException; // Pastikan impor ini ada

public interface DataStoreAdapter<T> {
    List<T> read(String filePath) throws DataStoreException; // throws
    void write(String filePath, List<T> data) throws DataStoreException; // throws
    String getFormat();
    boolean validateData(List<T> data);
}