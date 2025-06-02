package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.model.base.Model;
import com.labpro.model.enums.UserRole;

public abstract class User implements Model {

    protected String id;
    protected String username;
    protected UserRole role;
    protected boolean isActive;

    @Override
    public String getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public UserRole getRole() {
        return this.role;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public boolean authenticate(String credentials) {
		return this.username.equals(credentials);
    }

    @Override
    public abstract boolean equals(Object obj);

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public abstract void validate() throws LogisticsException;
}
