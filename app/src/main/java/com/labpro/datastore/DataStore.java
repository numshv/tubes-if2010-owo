package com.labpro.datastore;

import java.util.HashMap;
import java.util.Map;

import com.labpro.model.base.Model; 
import com.labpro.repository.BaseRepository; 

import com.labpro.model.base.Model;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;
import com.labpro.repository.BaseRepository;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.UserRepository;


//Singleton
public class DataStore {

    private static final DataStore instance = new DataStore();
    private Map<Class<? extends Model>, DataStoreAdapter<? extends Model>> adapters; // Perbaikan tipe generic
    private String basePath;
    private String format;

    private DataStore() {
        this.adapters = new HashMap<>();
        this.basePath = "/";
        this.format = "json";
    }

    public static DataStore getInstance() {
        return instance;
    }

    public <T extends Model> void register(Class<T> entityClass, DataStoreAdapter<T> adapter) {
        this.adapters.put(entityClass, adapter);
    }

    public void load() {
        // TODO: Implementasi metode ini
    }

    public void save() {
        // TODO: Implementasi metode ini
    }

    @SuppressWarnings ("unchecked")
    public <T extends Model>  BaseRepository<T> getRepository(Class<T> entityClass) {
        if (entityClass == Courier.class) return (BaseRepository<T>) new CourierRepository();
        if (entityClass == Parcel.class) return (BaseRepository<T>) new ParcelRepository();
        if (entityClass == Shipment.class) return (BaseRepository<T>) new ShipmentRepository();
        if (entityClass == User.class) return (BaseRepository<T>) new UserRepository();
        return null;
    }

    public void setBasePath(String path) {
        this.basePath = path;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getBasePath() {
        return this.basePath;
    }

    public String getFormat() {
        return this.format;
    }
}
