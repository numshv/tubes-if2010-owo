package com.labpro.repository;

public class BaseRepository<T extends Model> {
    protected DataStoreAdapter<T> dataAdapter
    protected List<T> entities
}
