package com.labpro.datastore;

import java.io.File;
import java.util.ArrayList; // SOLUSI 2: Menambahkan import yang hilang
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.labpro.exception.DataStoreException;
import com.labpro.model.base.Model;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;
import com.labpro.repository.BaseRepository;


//Singleton
public class DataStore {

    private static final DataStore instance = new DataStore();
    private Map<Class<? extends Model>, BaseRepository<? extends Model>> repositories;
    private String basePath;
    private String defaultFormat; // SOLUSI 1: Mengganti nama variabel dari 'format'

    private DataStore() {
        this.repositories = new HashMap<>();
        this.basePath = "app/src/main/data/"; // SOLUSI 3: Menambahkan separator di akhir
        this.defaultFormat = "json"; // SOLUSI 1: Menyesuaikan dengan nama variabel baru
    }

    public static DataStore getInstance() {
        return instance;
    }

    public <T extends Model> void register(Class<T> entityClass, BaseRepository<T> repository) {
        this.repositories.put(entityClass, repository);
    }

    public void load(String fileType) throws DataStoreException {
        loadEntity(Parcel.class, fileType);
        loadEntity(Courier.class, fileType);
        loadEntity(Shipment.class, fileType);
        loadEntity(User.class, fileType);
    }

    private <T extends Model> void loadEntity(Class<T> entityClass, String fileType) throws DataStoreException {
        DataStoreAdapter<T> adapter;

        if ("json".equalsIgnoreCase(fileType)) adapter = new JsonDataStoreAdapter<>(entityClass);
        else if ("xml".equalsIgnoreCase(fileType)) adapter = new XmlDataStoreAdapter<>(entityClass);
        else {
            System.err.println("Unsupported format type: " + fileType + " for entity " + entityClass.getSimpleName());
            return;
        }

        BaseRepository<T> repository = getRepository(entityClass);
        if (repository == null) {
            System.err.println("Repository not found for: " + entityClass.getSimpleName() + ". Cannot load data.");
            return;
        }

        String fileName = entityClass.getSimpleName().toLowerCase() + "s";
        String filePath = this.basePath + fileName + "." + fileType.toLowerCase();

        List<T> loadedData = adapter.read(filePath);

        if (loadedData != null) {
            repository.setEntities(loadedData);
        } else {
            repository.setEntities(new ArrayList<>());
            System.err.println("No data loaded (or error) for: " + entityClass.getSimpleName() + " from " + filePath + ". Repository entities set to empty.");
        }
    }

    public void save(String fileType) throws DataStoreException {
        saveEntity(Parcel.class, fileType);
        saveEntity(Courier.class, fileType);
        saveEntity(Shipment.class, fileType);
        saveEntity(User.class, fileType);
    }

    private <T extends Model> void saveEntity(Class<T> entityClass, String fileType) throws DataStoreException{
        DataStoreAdapter<T> adapter;

        if ("json".equalsIgnoreCase(fileType)) adapter = new JsonDataStoreAdapter<>(entityClass);
        else if ("xml".equalsIgnoreCase(fileType)) adapter = new XmlDataStoreAdapter<>(entityClass);
        else {
            System.err.println("Unsupported format type: " + fileType + " for entity " + entityClass.getSimpleName());
            return;
        }

        BaseRepository<T> repository = getRepository(entityClass);
        if (repository == null) {
            System.err.println("Repository not found for: " + entityClass.getSimpleName() + ". Cannot load data.");
            return;
        }

        String fileName = entityClass.getSimpleName().toLowerCase() + "s";
        String filePath = this.basePath + fileName + "." + fileType.toLowerCase();

        adapter.write(filePath, repository.getEntities());

    }

    @SuppressWarnings ("unchecked")
    public <T extends Model>  BaseRepository<T> getRepository(Class<T> entityClass) {
        return (BaseRepository<T>) this.repositories.get(entityClass) ;
    }

    public void setBasePath(String path) {
        if (path != null && !path.trim().isEmpty()) {
            this.basePath = path.trim();
            if (!this.basePath.endsWith(File.separator)) {
                this.basePath += File.separator;
            }
            // Buat direktori jika belum ada
            File dataDir = new File(this.basePath);
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
        } else {
            System.err.println("Base path tidak valid, menggunakan path default.");
        }
    }
    
    public String getBasePath() {
        return this.basePath;
    }

    public void setDefaultFormat(String format) {
        if ("json".equalsIgnoreCase(format) || "xml".equalsIgnoreCase(format)) {
            this.defaultFormat = format.toLowerCase();
            this.defaultFormat = format.toLowerCase(); // SOLUSI 1: Menggunakan nama variabel yang benar
        } else {
            System.err.println("Format default tidak valid, harus 'json' atau 'xml'. Menggunakan default saat ini: " + this.defaultFormat);
            System.err.println("Format default tidak valid, harus 'json' atau 'xml'. Menggunakan default saat ini: " + this.defaultFormat); // SOLUSI 1
        }
    }

    public String getDefaultFormat() { // Mengganti nama method getFormat menjadi getDefaultFormat
        return this.defaultFormat;
    }
}