package com.labpro.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.model.base.Model;


public abstract class BaseRepository<T extends Model> {
    protected DataStoreAdapter<T> dataAdapter;
    protected List<T> entities;

    public BaseRepository() {
        this.entities = new ArrayList<>();
    }

    public Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return entities.stream()
                .filter(entity -> id.equals(entity.getId()))
                .findFirst();
    }

    public List<T> findAll() {
        return new ArrayList<>(entities);
    }

    public void save(T entity) {
        if (entity == null) {
            return;
        }
        entities.removeIf(e -> e.getId().equals(entity.getId()));
        entities.add(entity);
    }

    public void deleteById(String id) {
        if (id == null) {
            return;
        }
        entities.removeIf(entity -> entity.getId().equals(id));
    }

    public void loadData(List<T> dataList) {
        this.entities = new ArrayList<>(dataList != null ? dataList : Collections.emptyList());
    }

    public List<T> getAllDataForStorage() {
        return new ArrayList<>(this.entities);
    }
}