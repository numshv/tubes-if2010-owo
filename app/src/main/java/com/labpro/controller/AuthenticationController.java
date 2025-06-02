package com.labpro.controller;

import java.util.Optional;

import com.labpro.model.user.CourierUser;
import com.labpro.model.user.User;
import com.labpro.repository.UserRepository;
import com.labpro.util.UserSession;

public class AuthenticationController extends BaseController {

    private UserRepository userRepository;
    private UserSession userSession;

    public AuthenticationController() {
        // TODO: Implementasi konstruktor default
    }

    public User login(String username, String credentials) {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean loginAsAdmin() {
        // TODO: Implementasi metode ini
        return false;
    }

    public Optional<CourierUser> loginAsCourier(String courierName) {
        // TODO: Implementasi metode ini
        return null;
    }

    public void logout(User user) { // Tambahkan parameter User user
        // TODO: Implementasi metode ini
    }

    public Optional<User> getCurrentUser() {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean switchUser(String username) {
        // TODO: Implementasi metode ini
        return false;
    }
}
