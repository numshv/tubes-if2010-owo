package com.labpro.model.user;

import com.labpro.model.base.Model;
import com.labpro.model.enums.UserRole;

public abstract class User implements Model {

    private String id;
    private String username;
    private UserRole role;
    private boolean isActive;

    public String getId() {
        // TODO: Implementasi metode ini
        return null;
    }

    public String getUsername() {
        // TODO: Implementasi metode ini
        return null;
    }

    public UserRole getRole() {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean isActive() {
        // TODO: Implementasi metode ini
        return false;
    }

    public boolean authenticate(String credentials) {
        // TODO: Implementasi metode ini
		return false;
    }
}
