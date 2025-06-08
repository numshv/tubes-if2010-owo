package com.labpro.datastore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.labpro.exception.DataStoreException;
import com.labpro.model.base.Model;

public class JsonDataStoreAdapter<T extends Model> implements DataStoreAdapter<T> {

    private final ObjectMapper objectMapper;
    private final Class<T> entityClass;

    public JsonDataStoreAdapter(Class<T> entityClass) {
        this.entityClass = entityClass;
        this.objectMapper = new ObjectMapper();
        
        // Konfigurasi ObjectMapper untuk konsistensi format
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Konfigurasi tambahan untuk konsistensi
        this.objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        this.objectMapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, false);
        this.objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
    }

    @Override
    public List<T> read(String filePath) throws DataStoreException {
        File file = new File(filePath);

        if (!file.exists()) {
            try {
                File parentDir = file.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    Files.createDirectories(parentDir.toPath());
                }
                Files.write(Paths.get(filePath), "[]".getBytes());
            } catch (IOException e) {
                throw new DataStoreException("Failed to create new data file: " + filePath, e);
            }
            return Collections.emptyList();
        }
        
        if (file.length() == 0) {
            return Collections.emptyList();
        }

        try {
            List<T> result = objectMapper.readValue(file, objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass));
            return result == null ? Collections.emptyList() : result;
        } catch (JsonProcessingException e) {
            throw new DataStoreException("Error parsing JSON data from file: " + filePath + ". File content may be invalid or not match expected structure.", e);
        } catch (IOException e) {
            throw new DataStoreException("Error reading JSON data file: " + filePath, e);
        }
    }

    @Override
    public void write(String filePath, List<T> data) throws DataStoreException {
        try {
            // Pastikan direktori ada sebelum menulis file
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // Tulis data dengan format yang konsisten
            objectMapper.writeValue(file, data);
        } catch (IOException e) {
            throw new DataStoreException("Failed to write to file: " + filePath, e);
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