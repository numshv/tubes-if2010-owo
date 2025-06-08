package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.labpro.model.enums.UserRole;
import com.labpro.model.user.User;

public class UserRepository extends BaseRepository<User> {

    public UserRepository() {
        super(); // Ini akan memanggil konstruktor BaseRepository() yang membuat ArrayList kosong
    }

    public UserRepository(List<User> entities) {
        super(entities);
    }

    public List<User> findByUsername(String username) {
        assert username != null : "Username must not be null";
        List<User> usersByUsername = new ArrayList<>();
        for (User user : entities) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                usersByUsername.add(user);
            }
        }
        return usersByUsername;
    }

    public List<User>  findByRole(UserRole role) {
        assert role != null : "UserRole must not be null";
        List<User> usersByRole = new ArrayList<>();
        for (User user : entities) {
            if (user.getRole() == role) {
                usersByRole.add(user);
            }
        }
        return usersByRole;
    }

    public Optional<User> authenticate(String username, String credentials) {
        assert username != null : "Username must not be null";
        assert credentials != null : "Credentials must not be null";
        for (User user : entities) {
            if (user.getUsername().equalsIgnoreCase(username) && user.authenticate(credentials)) {
                return Optional.of(user);
            }
        }
        return Optional.empty();
    }
}
