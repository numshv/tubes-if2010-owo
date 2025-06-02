package com.labpro.datastore;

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

public class JsonDataStoreAdapter<T> implements DataStoreAdapter<T> { // Perbaikan: Menggunakan generic T dari interface

    private final ObjectMapper objectMapper;
    private final Class<T> entityClass;

    public JsonDataStoreAdapter(Class<T> entityClass) { // Konstruktor diubah untuk menerima entityClass
        this.entityClass = entityClass;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.registerModule(new JavaTimeModule());
        // Hindari serialisasi timestamp untuk Java Time, gunakan format ISO-8601
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public List<T> read(String filePath) throws DataStoreException {
        File file = new File(filePath);
        if (!file.exists()) {
            // Jika file tidak ada, buat file kosong agar tidak error saat pertama kali run
            try {
                Files.createDirectories(Paths.get(file.getParent())); // Buat direktori jika belum ada
                file.createNewFile();
                // Tulis array JSON kosong agar valid
                Files.write(Paths.get(filePath), "[]".getBytes());
            } catch (IOException e) {
                throw new DataStoreException("Gagal membuat file data baru: " + filePath, e);
            }
            return Collections.emptyList();
        }
        if (file.length() == 0) {
             // Jika file ada tapi kosong, anggap sebagai array JSON kosong
            return Collections.emptyList();
        }

        try {
            return objectMapper.readValue(file, objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass));
        } catch (IOException e) {
            throw new DataStoreException("Gagal membaca file data: " + filePath, e);
        }
    }

    @Override
    public void write(String filePath, List<T> data) throws DataStoreException {
        try {
            objectMapper.writeValue(new File(filePath), data);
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
        // Untuk saat ini, validasi sederhana bahwa data tidak null.
        // Anda bisa menambahkan validasi yang lebih kompleks jika diperlukan.
        return data != null;
    }
}