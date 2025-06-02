package com.labpro.datastore;

import java.util.List;

public interface DataStoreAdapter<T> {

    public List<T> read(String filePath);

    public void write(String filePath, List<T> data);

    public String getFormat();

    public boolean validateData(List<T> data);
}
