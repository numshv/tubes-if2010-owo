package com.labpro;

import com.labpro.model.entity.Courier;
import com.labpro.model.user.User;

public class AppSession {
    private static User currentUser;
    private static Courier currentCourier;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentCourier(Courier courier) {
        currentCourier = courier;
    }

    public static Courier getCurrentCourier() {
        return currentCourier;
    }

    public static void clearSession() {
        currentUser = null;
        currentCourier = null;
    }
}
