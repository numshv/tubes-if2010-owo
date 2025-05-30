package com.labpro.repository;

import java.util.List;

import com.labpro.model.base.Model;
import com.labpro.datastore.DataStoreAdapter;

public class BaseRepository<T extends Model> {
    protected DataStoreAdapter<T> dataAdapter;
    protected List<T> entities;
}
