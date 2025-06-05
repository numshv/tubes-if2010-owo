package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional; // Ditambahkan untuk konstruktor dan setAll

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.model.base.Model;


public abstract class BaseRepository<T extends Model> {
    protected DataStoreAdapter<T> dataAdapter;
    protected List<T> entities;

    public BaseRepository(DataStoreAdapter<T> dataAdapter, List<T> entities) {
        this.dataAdapter = dataAdapter;
        // Jika entities null, inisialisasi sebagai ArrayList kosong untuk menghindari NullPointerException
        this.entities = (entities == null) ? new ArrayList<>() : new ArrayList<>(entities);
    }

    /**
     * Mengganti semua entitas di repository dengan list yang baru.
     * @param newEntities List entitas baru.
     */
    public void setAll(List<T> newEntities) {
        if (newEntities == null) {
            this.entities = new ArrayList<>(); // Atau throw IllegalArgumentException
        } else {
            // Membuat salinan untuk memastikan list internal bisa dimodifikasi tanpa mempengaruhi list luar
            // dan juga memastikan tipe listnya adalah ArrayList yang mutable.
            this.entities = new ArrayList<>(newEntities);
        }
    }
    

    public List<T> findAll(){
        // Mengembalikan salinan untuk mencegah modifikasi eksternal dari list internal
        return new ArrayList<>(this.entities);
    }

    public Optional<T> findById(String id){
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        for (T entity : entities) {
            // Perlu dicek apakah entity.getId() null sebelum memanggil equalsIgnoreCase
            if (entity != null && entity.getId() != null && entity.getId().equalsIgnoreCase(id)) {
                return Optional.of(entity);
            }
        }
        return Optional.empty();
    }

    public boolean update(T entity, String id){
        if (entity == null || id == null || id.trim().isEmpty()) {
            return false; // Atau throw IllegalArgumentException
        }
        Optional<T> optionalEntity = findById(id);
        if (optionalEntity.isPresent()) {
            int index = entities.indexOf(optionalEntity.get());
            if (index != -1) { 
                entities.set(index, entity);
                return true;
            }
        }
        return false; 
    }

    public boolean delete(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        Optional<T> optionalEntity = findById(id);
        if (optionalEntity.isPresent()) {
            return entities.remove(optionalEntity.get()); 
        }
        return false; 
    }

    public boolean exists(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return findById(id).isPresent();
    }
    
    public void save(T entity) {
        if (entity == null || entity.getId() == null) { // Pastikan entity dan ID-nya tidak null
            // Pertimbangkan untuk melempar IllegalArgumentException atau mencatat error
            System.err.println("Attempted to save a null entity or an entity with a null ID.");
            return; 
        }
        
        Optional<T> existingEntityOpt = findById(entity.getId());
        if (existingEntityOpt.isPresent()) {
            int index = entities.indexOf(existingEntityOpt.get());
            if (index != -1) {
                entities.set(index, entity); // Update
            } else {
                 // Seharusnya tidak terjadi jika findById dan indexOf konsisten
                 // Untuk keamanan, tambahkan entitas jika tidak ditemukan setelah dicek ada
                 entities.removeIf(e -> e != null && e.getId() != null && e.getId().equals(entity.getId()));
                 entities.add(entity);
            }
        } else {
            entities.add(entity); // Add new
        }
    }
}