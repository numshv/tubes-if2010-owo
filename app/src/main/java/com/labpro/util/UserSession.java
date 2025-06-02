package com.labpro.util;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import java.util.Optional;

import com.labpro.model.user.User;

public class UserSession {

    private static UserSession instance = new UserSession();
    private User currentUser;
    private BehaviorSubject<User> userSubject;

    private UserSession() {
        // TODO: Implementasi konstruktor default
    }

    public static UserSession getInstance() {
        return instance;
    }

    public void login(User user) {
        // TODO: Implementasi metode ini
    }

    public void logout() {
        // TODO: Implementasi metode ini
    }

    public Optional<User> getCurrentUser() {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean isAdmin() {
        // TODO: Implementasi metode ini
        return false;
    }

    public boolean isCourier() {
        // TODO: Implementasi metode ini
        return false;
    }

    public void switchUser(User user) {
        // TODO: Implementasi metode ini
    }

    public Observable<User> observeUserChanges() {
        // TODO: Implementasi metode ini
        return null;
    }
}
