package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.labpro.model.base.Model;


public abstract class BaseRepository<T extends Model> {
    protected List<T> entities;

    public BaseRepository(List<T> entities) {
        this.entities = entities;
    }

    public BaseRepository() {
        this.entities = new ArrayList<>();
    }

    public List<T> getEntities() {
        return entities;
    }

    public void setEntities(List<T> entities) {
        this.entities = entities;
    }

    public List<T> findAll(){
        return this.entities;
    }

    public Optional<T> findById(String id){
        for (T entity : entities) {
            if (entity.getId().equalsIgnoreCase(id)) {
                return Optional.of(entity);
            }
        }
        return Optional.empty();
    }

    public boolean update(T entity, String id){
        Optional<T> optionalEntity = findById(id);
        if (optionalEntity.isPresent()) {
            int index = entities.indexOf(optionalEntity.get());
            entities.set(index, entity);
            return true;
        }
        return false; // Not found 
    }

    public boolean delete(String id) {
        Optional<T> optionalEntity = findById(id);
        if (optionalEntity.isPresent()) {
            entities.remove(optionalEntity.get());
            return true;
        }
        return false; // Not found
    }

    public boolean exists(String id) {
        return findById(id).isPresent();
    }
    
    public void save(T entity) {
        if (entity == null) {
            return;
        }
        // Logika untuk menghapus entitas lama jika ID sama, lalu menambahkan entitas baru
        entities.removeIf(e -> e.getId().equals(entity.getId()));
        entities.add(entity);
    }
}
