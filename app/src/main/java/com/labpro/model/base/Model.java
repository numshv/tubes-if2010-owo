package com.labpro.model.base;

public interface Model {

    public String getId();

    public boolean equals(Object obj);

    public int hashCode();

    public void validate();
}
