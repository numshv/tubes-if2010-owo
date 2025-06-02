package com.labpro.repository;

import java.util.List;
import java.util.Optional;

import com.labpro.model.enums.UserRole;
import com.labpro.model.user.User;

public class UserRepository extends BaseRepository<User> {

    public UserRepository() {
        // TODO: Implementasi konstruktor default
    }

    public Optional<User> findByName(String name) {
        // TODO: Implementasi metode ini
        return null;
    }

    public List<User> findByUsername(String username) {
        // TODO: Implementasi metode ini
        return null;
    }

    public List<User>  findByRole(UserRole role) {
        // TODO: Implementasi metode ini
        return null;
    }

    public Optional<User> authenticate(String username, String credentials) {
        // TODO: Implementasi metode ini
        return null;
    }
}
