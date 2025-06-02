package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException; // Diperlukan untuk validasi
import com.labpro.model.base.Model;
import com.labpro.model.enums.UserRole;

public abstract class User implements Model {

    protected String id;
    protected String username;
    protected UserRole role;
    protected boolean isActive; // Akan diinisialisasi di constructor

    // Static counter untuk ID generation, dimulai dari 0 agar ID pertama menggunakan angka 1
    private static long idSequence = 0;

    /**
     * Konstruktor protected untuk kelas User.
     * Menginisialisasi atribut dasar termasuk ID yang digenerate otomatis,
     * username, role, dan menyetel isActive ke true.
     * @param username Username untuk user. Tidak boleh null atau kosong.
     * @param role Peran user (UserRole). Tidak boleh null.
     * @throws IllegalArgumentException jika username atau role null.
     */
    protected User(String username, UserRole role) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty during User construction.");
        }
        if (role == null) {
            throw new IllegalArgumentException("UserRole cannot be null during User construction.");
        }
        this.id = generateNextUserId(); // Panggil generator ID
        this.username = username;
        this.role = role;
        this.isActive = true; // Inisialisasi isActive ke true
    }

    // Metode statis dan synchronized untuk menghasilkan User ID yang unik
    private static synchronized String generateNextUserId() {
        idSequence++; // Increment sequence
        // Konversi sequence ke base-36 (0-9, A-Z) dan ubah ke huruf besar
        String sequencePart = Long.toString(idSequence, 36).toUpperCase();
        
        // Pastikan panjang sequence tidak melebihi kapasitas 4 digit base-36
        // 36^4 = 1,679,616. Jadi, nilai sequence maksimum adalah 1,679,615 (untuk ZZZZ).
        if (idSequence > 1679615) { 
            throw new IllegalStateException("User ID sequence has exceeded the 4-digit base-36 limit.");
        }

        // Pad dengan angka '0' di depan hingga panjangnya 4 karakter
        String paddedSequence = String.format("%4s", sequencePart).replace(' ', '0');
        
        return "US" + paddedSequence;
    }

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

    /**
     * Setter untuk isActive.
     * @param active status keaktifan user.
     */
    public void setActive(boolean active) {
        // Perbaikan: parameter 'active' harus digunakan.
        this.isActive = active;
    }

    // Metode setNotActive(boolean active) dihapus karena setActive(false) sudah mencakup fungsionalitasnya.
    // Jika memang sengaja ada dua metode, pastikan logikanya sesuai.
    // Untuk saat ini, saya asumsikan setActive(boolean) sudah cukup.

    public boolean authenticate(String credentials) {
        // Implementasi dasar, bisa disesuaikan jika ada mekanisme password
        // Sebaiknya credentials dibandingkan dengan password, bukan username.
        // Namun, mengikuti implementasi yang ada:
        return this.username.equals(credentials);
    }

    @Override
    public abstract boolean equals(Object obj); // Tetap abstract, diserahkan ke subclass

    @Override
    public int hashCode() {
        return Objects.hash(this.id); // Berdasarkan ID unik
    }

    /**
     * Validasi dasar untuk atribut User.
     * Subclass disarankan memanggil super.validate() dan menambahkan validasi spesifik.
     * @throws LogisticsException jika validasi gagal.
     */
    @Override
    public void validate() throws LogisticsException {
        if (this.id == null || !this.id.matches("^US[0-9A-Z]{4}$")) {
            throw new ValidationException("User ID is invalid: " + this.id + ". Expected format: USXXXX where X is alphanumeric.");
        }
        if (this.username == null || this.username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be null or empty.");
        }
        if (this.username.trim().length() < 3) { 
            throw new ValidationException("Username must be at least 3 characters long.");
        }
        if (this.role == null) {
            throw new ValidationException("User role cannot be null.");
        }
        // Atribut isActive (boolean) akan selalu memiliki nilai (true/false defaultnya).
    }

    /**
     * (Opsional) Metode untuk me-reset atau menginisialisasi sequence ID,
     * misalnya saat memuat data dari persistent storage.
     * @param highestCurrentSequence Nilai sequence tertinggi yang sudah ada.
     */
    public static synchronized void initializeIdSequence(long highestCurrentSequence) {
        idSequence = highestCurrentSequence;
    }
}