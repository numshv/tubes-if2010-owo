package com.labpro.model.base;

import com.labpro.exception.LogisticsException;

public interface Model {

    public String getId();

    public boolean equals(Object obj);

    public int hashCode();

    public void validate() throws LogisticsException;
}
