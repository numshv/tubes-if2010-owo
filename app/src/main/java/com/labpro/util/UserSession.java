package com.labpro.util;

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

    public login(User user) {
        // TODO: Implementasi metode ini
        return null;
    }

    public logout() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getCurrentUser() {
        // TODO: Implementasi metode ini
        return null;
    }

    public isAdmin() {
        // TODO: Implementasi metode ini
        return null;
    }

    public isCourier() {
        // TODO: Implementasi metode ini
        return null;
    }

    public switchUser(User user) {
        // TODO: Implementasi metode ini
        return null;
    }

    public observeUserChanges() {
        // TODO: Implementasi metode ini
        return null;
    }
}
