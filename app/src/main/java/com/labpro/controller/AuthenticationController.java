package com.labpro.controller;

import java.util.List;
import java.util.Optional;

import com.labpro.exception.AuthenticationException;
import com.labpro.model.enums.UserRole;
import com.labpro.model.user.CourierUser;
import com.labpro.model.user.User;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.UserRepository;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.UserSession;

public class AuthenticationController extends BaseController {

    private UserRepository userRepository;
    private CourierRepository courierRepository; // Untuk validasi profil kurir saat login kurir
    private UserSession userSession;

    // Konstruktor untuk injeksi dependensi
    public AuthenticationController(UserRepository userRepository, CourierRepository courierRepository,
                                    UserSession userSession, EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        if (userRepository == null) {
            throw new IllegalArgumentException("UserRepository tidak boleh null untuk AuthenticationController.");
        }
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository tidak boleh null untuk AuthenticationController.");
        }
        if (userSession == null) {
            throw new IllegalArgumentException("UserSession tidak boleh null untuk AuthenticationController.");
        }
        this.userRepository = userRepository;
        this.courierRepository = courierRepository;
        this.userSession = userSession;
    }
    
    // Konstruktor default (jika dependensi dikelola secara berbeda)
    public AuthenticationController() {
        super();
        // Inisialisasi default atau tunggu setter dipanggil
        this.userRepository = new UserRepository(); // Contoh: instansiasi langsung (kurang ideal)
        this.courierRepository = new CourierRepository(); // Contoh
        this.userSession = UserSession.getInstance();
        // Asumsikan repository akan diisi data dari DataStore di tempat lain
    }

    // Setter untuk dependensi
    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void setCourierRepository(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    public void setUserSession(UserSession userSession) {
        this.userSession = userSession;
    }

    /**
     * Melakukan login user dengan username dan kredensial.
     * @param username Username pengguna.
     * @param credentials Kredensial pengguna (misalnya password).
     * @return Objek User yang berhasil login.
     * @throws AuthenticationException jika login gagal.
     */
    public User login(String username, String credentials) throws AuthenticationException {
        if (username == null || username.trim().isEmpty() || credentials == null || credentials.trim().isEmpty()) {
            throw new AuthenticationException("Username dan kredensial tidak boleh kosong.");
        }

        Optional<User> userOptional = userRepository.authenticate(username, credentials); //
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (user.isActive()) { //
                userSession.login(user); //
                publishEvent("USER_LOGIN_SUCCESS", user);
                if (notificationService != null) {
                    notificationService.sendNotification("Login berhasil untuk " + user.getUsername(), user);
                }
                return user;
            } else {
                publishEvent("USER_LOGIN_FAILED_INACTIVE", username);
                throw new AuthenticationException("Akun pengguna " + username + " tidak aktif.");
            }
        } else {
            publishEvent("USER_LOGIN_FAILED_INVALID", username);
            throw new AuthenticationException("Username atau kredensial tidak valid.");
        }
    }

    /**
     * Melakukan login sebagai Admin.
     * @return true jika login admin berhasil.
     * @throws AuthenticationException jika login admin gagal.
     */
    public boolean loginAsAdmin() throws AuthenticationException {
        // Cari user dengan peran ADMIN
        List<User> adminUsers = userRepository.findByRole(UserRole.ADMIN); //
        if (adminUsers.isEmpty()) {
            publishEvent("ADMIN_LOGIN_FAILED_NO_ADMIN_ACCOUNT", null);
            throw new AuthenticationException("Tidak ada akun admin yang terdaftar.");
        }

        // Asumsi ada satu Admin utama atau kita ambil yang pertama
        User admin = adminUsers.get(0);
        // Admin mungkin memiliki mekanisme login khusus atau menggunakan username default
        // Untuk contoh ini, kita coba autentikasi dengan username-nya sebagai kredensial
        if (admin.authenticate(admin.getUsername())) { //
            if (admin.isActive()) { //
                userSession.login(admin); //
                publishEvent("ADMIN_LOGIN_SUCCESS", admin);
                if (notificationService != null) {
                    notificationService.sendNotification("Login admin berhasil.", admin);
                }
                return true;
            } else {
                 publishEvent("ADMIN_LOGIN_FAILED_INACTIVE", admin.getUsername());
                throw new AuthenticationException("Akun admin " + admin.getUsername() + " tidak aktif.");
            }
        }
        publishEvent("ADMIN_LOGIN_FAILED_AUTH", admin.getUsername());
        throw new AuthenticationException("Autentikasi admin gagal.");
    }

    /**
     * Melakukan login sebagai Courier berdasarkan nama kurir.
     * @param courierName Nama kurir (diasumsikan sebagai username untuk CourierUser).
     * @return Optional CourierUser jika berhasil.
     * @throws AuthenticationException jika login kurir gagal.
     */
    public Optional<CourierUser> loginAsCourier(String courierName) throws AuthenticationException {
        if (courierName == null || courierName.trim().isEmpty()) {
            throw new AuthenticationException("Nama kurir tidak boleh kosong.");
        }

        // 1. Cari profil Courier (entity) berdasarkan nama untuk memastikan kurir ada dan aktif.
        Optional<com.labpro.model.entity.Courier> courierProfileOpt = courierRepository.findByName(courierName); //
        if (!courierProfileOpt.isPresent()) {
            publishEvent("COURIER_LOGIN_FAILED_PROFILE_NOT_FOUND", courierName);
            throw new AuthenticationException("Profil kurir dengan nama '" + courierName + "' tidak ditemukan.");
        }
        com.labpro.model.entity.Courier courierProfile = courierProfileOpt.get();
        if (!courierProfile.isActive()) { //
            publishEvent("COURIER_LOGIN_FAILED_PROFILE_INACTIVE", courierName);
            throw new AuthenticationException("Profil kurir '" + courierName + "' tidak aktif.");
        }

        // 2. Autentikasi User (CourierUser) dengan nama kurir sebagai username.
        //    Diasumsikan kredensial juga sama dengan courierName untuk kesederhanaan.
        Optional<User> userOptional = userRepository.authenticate(courierName, courierName); //

        if (userOptional.isPresent() && userOptional.get() instanceof CourierUser) {
            CourierUser courierUser = (CourierUser) userOptional.get();
            // Pastikan CourierUser yang diautentikasi memiliki profil yang benar
            if (courierUser.getCourierProfile() != null && courierUser.getCourierProfile().getId().equals(courierProfile.getId())) { //
                if (courierUser.isActive()) { //
                    userSession.login(courierUser); //
                    publishEvent("COURIER_LOGIN_SUCCESS", courierUser);
                    if (notificationService != null) {
                        notificationService.sendNotification("Login kurir berhasil untuk " + courierUser.getUsername(), courierUser);
                    }
                    return Optional.of(courierUser);
                } else {
                    publishEvent("COURIER_LOGIN_FAILED_USER_INACTIVE", courierName);
                    throw new AuthenticationException("Akun pengguna kurir '" + courierName + "' tidak aktif.");
                }
            } else {
                // Inkonsistensi data jika User.authenticate berhasil tapi profil tidak cocok
                publishEvent("COURIER_LOGIN_FAILED_PROFILE_MISMATCH", courierName);
                throw new AuthenticationException("Profil kurir tidak cocok untuk pengguna '" + courierName + "'.");
            }
        }
        publishEvent("COURIER_LOGIN_FAILED_AUTH", courierName);
        throw new AuthenticationException("Autentikasi kurir gagal untuk '" + courierName + "'.");
    }

    /**
     * Melakukan logout untuk pengguna saat ini.
     * @param user Objek User yang akan logout (untuk verifikasi atau logging).
     */
    public void logout(User user) {
        Optional<User> currentUserOpt = userSession.getCurrentUser(); //
        if (currentUserOpt.isPresent()) {
            String loggedOutUsername = currentUserOpt.get().getUsername();
            userSession.logout(); //
            publishEvent("USER_LOGOUT_SUCCESS", loggedOutUsername); // Kirim username atau objek User
            if (notificationService != null) {
                // Notifikasi bisa dikirim ke null (sistem) atau ke user tertentu jika relevan
                notificationService.sendNotification(loggedOutUsername + " telah logout.", (User) null);
            }
        } else {
            publishEvent("USER_LOGOUT_NO_ACTIVE_SESSION", null);
        }
    }

    /**
     * Mendapatkan pengguna yang saat ini login dari sesi.
     * @return Optional<User> yang berisi pengguna saat ini, atau kosong jika tidak ada.
     */
    public Optional<User> getCurrentUser() {
        return userSession.getCurrentUser(); //
    }

    /**
     * Mengganti sesi pengguna saat ini ke pengguna lain.
     * @param username Username pengguna target.
     * @return true jika berhasil diganti.
     * @throws AuthenticationException jika pengguna target tidak ditemukan atau tidak aktif.
     */
    public boolean switchUser(String username) throws AuthenticationException {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthenticationException("Username untuk penggantian tidak boleh kosong.");
        }

        List<User> users = userRepository.findByUsername(username); //
        if (users.isEmpty()) {
            publishEvent("USER_SWITCH_FAILED_NOT_FOUND", username);
            throw new AuthenticationException("Pengguna '" + username + "' tidak ditemukan untuk diganti.");
        }
        User targetUser = users.get(0); // Asumsi username unik

        if (!targetUser.isActive()) { //
            publishEvent("USER_SWITCH_FAILED_INACTIVE", username);
            throw new AuthenticationException("Akun pengguna '" + username + "' tidak aktif, tidak dapat diganti.");
        }

        userSession.switchUser(targetUser); //
        publishEvent("USER_SWITCH_SUCCESS", targetUser);
        if (notificationService != null) {
            notificationService.sendNotification("Berhasil beralih ke pengguna " + targetUser.getUsername(), targetUser);
        }
        return true;
    }
}