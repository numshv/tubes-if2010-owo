package com.labpro.repository;

import com.labpro.model.base.Model;
import java.util.ArrayList;
import java.util.List; // Ditambahkan untuk konstruktor dan setAll
import java.util.Optional;


public abstract class BaseRepository<T extends Model> {
    protected List<T> entities;

    public BaseRepository(List<T> entities) {
        assert entities != null : "Entities list cannot be null";
        assert entities.stream().noneMatch(entity -> entity == null) : "Entities list cannot contain null elements";
        this.entities = entities;
    }

    public BaseRepository() {
        this.entities = new ArrayList<>();
    }

    public List<T> getEntities() {
        return entities;
    }

    public void setEntities(List<T> entities) {
        assert entities != null : "Entities list cannot be null";
        this.entities = entities;
    }

    public List<T> findAll(){
        // Mengembalikan salinan untuk mencegah modifikasi eksternal dari list internal
        return new ArrayList<>(this.entities);
    }

    public Optional<T> findById(String id){
        assert id != null : "ID cannot be null";
        if (id.trim().isEmpty()) {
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
        assert entity != null : "Entity cannot be null";
        assert id != null : "ID cannot be null";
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
        assert id != null : "ID cannot be null";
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
        assert id != null : "ID cannot be null";
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return findById(id).isPresent();
    }
    
    public void save(T entity) {
        assert entity != null : "Entity cannot be null";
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