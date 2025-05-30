//package com.labpro.datastore;
//
//import java.util.Map;
//import com.labpro.repository.BaseRepository;
//import com.labpro.model.base.Model; untuk T extends Model
//
//public class DataStore {
//
//    private static DataStore instance = new DataStore();
//    private Map<Class<? extends Model>, DataStoreAdapter<? extends Model>> adapters; // Perbaikan tipe generic
//    private String basePath;
//    private String format;
//
//    private DataStore() {
//        // TODO: Implementasi konstruktor default
//    }
//
//    public static DataStore getInstance() {
//        return instance;
//    }
//
//    public <T extends Model> void register(Class<T> entityClass, DataStoreAdapter<T> adapter) {
//        // TODO: Implementasi metode ini
//    }
//
//    public void load() {
//        // TODO: Implementasi metode ini
//    }
//
//    public void save() {
//        // TODO: Implementasi metode ini
//    }
//
//    public <T extends Model> BaseRepository<T> getRepository(Class<T> entityClass) {
//        // TODO: Implementasi metode ini
//        return null;
//    }
//
//    public void setBasePath(String path) {
//        // TODO: Implementasi metode ini
//    }
//
//    public void setFormat(String format) {
//        // TODO: Implementasi metode ini
//    }
//}
