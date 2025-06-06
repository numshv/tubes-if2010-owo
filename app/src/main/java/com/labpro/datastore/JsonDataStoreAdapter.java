package com.labpro.datastore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths; // Pastikan exception ini sudah dibuat
import java.util.Collections; // Ditambahkan
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.labpro.exception.DataStoreException; // Pastikan exception ini sudah dibuat
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import com.labpro.model.base.Model;

public class JsonDataStoreAdapter<T extends Model> implements DataStoreAdapter<T> { // Perbaikan: Menggunakan generic T dari interface

    private final ObjectMapper objectMapper;
    private final Class<T> entityClass;

    public JsonDataStoreAdapter(Class<T> entityClass) { 
        this.entityClass = entityClass;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public List<T> read(String filePath) throws DataStoreException { // Ditambahkan throws DataStoreException
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                Files.createDirectories(Paths.get(file.getParent())); 
                file.createNewFile();
                Files.write(Paths.get(filePath), "[]".getBytes());
            } catch (IOException e) {
                throw new DataStoreException("Gagal membuat file data baru: " + filePath, e);
            }
            return Collections.emptyList();
        }
        if (file.length() == 0) {
            return Collections.emptyList();
        }

        try {
            return objectMapper.readValue(file, objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass));
        } catch (IOException e) {
            throw new DataStoreException("Gagal membaca file data: " + filePath, e);
        }
    }

    @Override
    public void write(String filePath, List<T> data) throws DataStoreException { // Ditambahkan throws DataStoreException
        try {
            // Pastikan direktori ada sebelum menulis file
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            objectMapper.writeValue(file, data);
        } catch (IOException e) {
            throw new DataStoreException("Gagal menulis ke file data: " + filePath, e);
        }
    }

    @Override
    public String getFormat() {
        return "json";
    }

    @Override
    public boolean validateData(List<T> data) {
        return data != null;
    }
}
