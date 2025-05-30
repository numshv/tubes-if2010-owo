//package com.labpro.datastore;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import java.util.List;
//
//public class JsonDataStoreAdapter<T> implements DataStoreAdapter<T> {
//
//    private ObjectMapper objectMapper;
//    private Class<T> entityClass;
//
//    public JsonDataStoreAdapter() {
//        // TODO: Implementasi konstruktor default
//    }
//
//    // Konstruktor yang mungkin diperlukan
//    public JsonDataStoreAdapter(Class<T> entityClass) {
//        // TODO: Implementasi metode ini
//    }
//
//
//    public List<T> read(String filePath) {
//        // TODO: Implementasi metode ini
//        return null;
//    }
//
//    public void write(String filePath, List<T> data) {
//        // TODO: Implementasi metode ini
//    }
//
//    public String getFormat() {
//        // TODO: Implementasi metode ini
//        return "json";
//    }
//
//    public boolean validateData(List<T> data) {
//        // TODO: Implementasi metode ini
//        return false;
//    }
//}
