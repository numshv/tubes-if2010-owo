package com.labpro.datastore;

import java.util.List;

import com.labpro.model.base.Model;

public interface DataStoreAdapter<T extends Model> {

    public List<T> read(String filePath);

    public void write(String filePath, List<T> data);

    public String getFormat();

    public boolean validateData(List<T> data);
}
