package com.labpro.repository;

import java.util.List;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.model.base.Model;


public abstract class BaseRepository<T extends Model> {
    protected DataStoreAdapter<T> dataAdapter;
    protected List<T> entities;
}
