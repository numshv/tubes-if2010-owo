package com.labpro.model.base;

import com.labpro.exception.LogisticsException;

public interface Model {

    public String getId();

    public void initializeObject();

    @Override
    public boolean equals(Object obj);

    @Override
    public int hashCode();

    public void validate() throws LogisticsException;
}
