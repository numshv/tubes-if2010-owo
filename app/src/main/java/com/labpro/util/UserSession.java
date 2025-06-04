package com.labpro.util;

import java.util.Optional; // Diperlukan untuk isAdmin/isCourier

import com.labpro.model.enums.UserRole; //
import com.labpro.model.user.User; //

import io.reactivex.rxjava3.core.Observable; //
import io.reactivex.rxjava3.subjects.BehaviorSubject; //

public class UserSession {

    private static final UserSession instance = new UserSession(); //
    private User currentUser; //
    // BehaviorSubject akan memancarkan item terbaru ke subscriber baru,
    // dan null jika tidak ada user yang login.
    private final BehaviorSubject<Optional<User>> userSubject; //

    private UserSession() {
        // Inisialisasi BehaviorSubject dengan Optional.empty() menandakan tidak ada user login
        this.userSubject = BehaviorSubject.createDefault(Optional.empty()); //
    }

    public static UserSession getInstance() {
        return instance; //
    }

    /**
     * Melakukan login user.
     * @param user Objek User yang login.
     */
    public void login(User user) { //
        if (user == null) {
            System.err.println("Cannot login with a null user.");
            return;
        }
        this.currentUser = user;
        this.userSubject.onNext(Optional.of(user)); // Pancarkan user yang baru login
        System.out.println("User logged in: " + user.getUsername());
    }

    /**
     * Melakukan logout user saat ini.
     */
    public void logout() { //
        if (this.currentUser != null) {
            System.out.println("User logged out: " + this.currentUser.getUsername());
            this.currentUser = null;
            this.userSubject.onNext(Optional.empty()); // Pancarkan bahwa tidak ada user yang login
        } else {
            System.out.println("No user was logged in.");
        }
    }

    /**
     * Mendapatkan user yang sedang login saat ini.
     * @return Optional yang berisi User jika ada yang login, atau Optional.empty() jika tidak.
     */
    public Optional<User> getCurrentUser() { //
        return Optional.ofNullable(this.currentUser); //
    }

    /**
     * Mengecek apakah user yang sedang login adalah Admin.
     * @return true jika Admin, false jika tidak atau tidak ada user login.
     */
    public boolean isAdmin() { //
        return this.currentUser != null && this.currentUser.getRole() == UserRole.ADMIN; //
    }

    /**
     * Mengecek apakah user yang sedang login adalah Courier.
     * @return true jika Courier, false jika tidak atau tidak ada user login.
     */
    public boolean isCourier() { //
        return this.currentUser != null && this.currentUser.getRole() == UserRole.COURIER; //
    }

    /**
     * Mengganti user yang sedang login tanpa proses login/logout penuh.
     * Berguna untuk skenario seperti "switch account".
     * @param newUser User baru yang akan menggantikan sesi saat ini.
     */
    public void switchUser(User newUser) { //
        if (newUser == null) {
            System.err.println("Cannot switch to a null user. Use logout() instead.");
            return;
        }
        if (this.currentUser != null) {
            System.out.println("Switching user from " + this.currentUser.getUsername() + " to " + newUser.getUsername());
        } else {
            System.out.println("Switching to user " + newUser.getUsername());
        }
        this.currentUser = newUser;
        this.userSubject.onNext(Optional.of(newUser));
    }

    /**
     * Menyediakan Observable untuk mengamati perubahan pada user yang sedang login.
     * @return Observable yang memancarkan Optional<User> setiap kali status login berubah.
     */
    public Observable<Optional<User>> observeUserChanges() { //
        return this.userSubject.hide(); // hide() untuk mencegah casting ke Subject dari luar.
    }
}