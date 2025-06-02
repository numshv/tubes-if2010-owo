// package com.labpro.datastore;

// import com.fasterxml.jackson.core.type.TypeReference;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import com.fasterxml.jackson.databind.SerializationFeature;
// import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
// import com.labpro.exception.DataStoreException;

// import java.io.File;
// import java.io.IOException;
// import java.util.Collections;
// import java.util.List;

// public class JsonDataStoreAdapter<T> implements DataStoreAdapter<T> {

//     private final ObjectMapper objectMapper;
//     private final Class<T> entityClass; // Meskipun tidak terpakai di read/write, ini praktik yang baik

//     public JsonDataStoreAdapter(Class<T> entityClass) {
//         this.entityClass = entityClass;
//         this.objectMapper = new ObjectMapper();
//         // Register module untuk handle tipe data Java 8 seperti LocalDate, LocalDateTime
//         this.objectMapper.registerModule(new JavaTimeModule());
//         // Konfigurasi agar JSON yang ditulis rapi (pretty print)
//         this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
//     }

//     @Override
//     public List<T> read(String filePath) {
//         File file = new File(filePath);
//         if (!file.exists()) {
//             // Jika file tidak ada, kembalikan list kosong daripada error
//             return Collections.emptyList();
//         }

//         // try {
//             // Baca file JSON dan konversi ke List<T>
//         return objectMapper.readValue(file, new TypeReference<List<T>>() {});
//         // } 
//         // catch (IOException e) {
//         //     // Bungkus exception asli ke dalam exception custom kita
//         //     throw new DataStoreException("Gagal membaca file JSON: " + filePath, e);
//         // }
//     }

//     @Override
//     public void write(String filePath, List<T> data) {
//         // try {
//             // Tulis data (List<T>) ke dalam file JSON
//         objectMapper.writeValue(new File(filePath), data);
//         // } catch (IOException e) {
//         //     throw new DataStoreException("Gagal menulis ke file JSON: " + filePath, e);
//         // }
//     }

//     @Override
//     public String getFormat() {
//         return "json";
//     }

//     @Override
//     public boolean validateData(List<T> data) {
//         // Untuk saat ini, kita anggap semua data valid
//         // Implementasi validasi bisa ditambahkan di sini nanti
//         return true;
//     }
// }