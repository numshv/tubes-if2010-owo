package com.labpro.util;

// Asumsi Dimension3D ada di package yang benar jika digunakan
// import com.labpro.model.entity.Dimension3D; 
import java.util.regex.Pattern;

public class ValidationUtils {

    // Pola regex umum
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );
    // Regex sederhana untuk nomor telepon: 10-15 digit angka, bisa dimulai dengan + atau 0.
    private static final Pattern PHONE_PATTERN_SIMPLE = Pattern.compile("^\\+?[0-9]{10,15}$");
    // Regex untuk ID sederhana (misal: alfanumerik, panjang tertentu)
    // Ini contoh, sesuaikan dengan format ID Anda jika ada aturan umum
    private static final Pattern GENERIC_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+$");


    /**
     * Konstruktor privat untuk mencegah instansiasi kelas utilitas.
     */
    private ValidationUtils() {
        // Kelas ini tidak seharusnya diinstansiasi
        throw new IllegalStateException("Utility class");
    }

    /**
     * Memvalidasi format nomor telepon.
     * Contoh: 10-15 digit, bisa ada + di depan.
     * @param phone Nomor telepon yang akan divalidasi.
     * @return true jika valid, false jika tidak.
     */
    public static boolean validatePhoneNumber(String phone) { //
        if (phone == null || phone.trim().isEmpty()) {
            return false; //
        }
        return PHONE_PATTERN_SIMPLE.matcher(phone.trim()).matches();
    }

    /**
     * Memvalidasi nama (misalnya, tidak kosong dan tidak terlalu pendek).
     * @param name Nama yang akan divalidasi.
     * @return true jika valid, false jika tidak.
     */
    public static boolean validateName(String name) { //
        if (name == null || name.trim().isEmpty()) {
            return false; //
        }
        // Contoh: nama minimal 3 karakter, tidak mengandung angka atau simbol khusus (sesuaikan)
        return name.trim().length() >= 3 && name.trim().matches("^[a-zA-Z\\s'-]+$");
    }

    /**
     * Memvalidasi format ID generik.
     * @param id ID yang akan divalidasi.
     * @return true jika valid, false jika tidak.
     */
    public static boolean validateId(String id) { //
        if (id == null || id.trim().isEmpty()) {
            return false; //
        }
        // Contoh: ID harus alfanumerik dengan underscore atau hyphen
        return GENERIC_ID_PATTERN.matcher(id.trim()).matches();
    }

    /**
     * Memvalidasi objek Dimension3D (jika ada).
     * Asumsi Dimension3D memiliki getter untuk length, width, height.
     * @param dimensions Objek Dimension3D.
     * @return true jika valid, false jika tidak.
     */
    public static boolean validateDimensions(com.labpro.model.entity.Dimension3D dimensions) { //
        if (dimensions == null) {
            return false; //
        }
        // Asumsi validasi dasar adalah dimensi harus lebih besar dari 0
        // Kelas Dimension3D Anda mungkin sudah melakukan ini di konstruktornya.
        // return dimensions.getLength() > 0 && dimensions.getWidth() > 0 && dimensions.getHeight() > 0;
        // Jika konstruktor Dimension3D sudah memastikan nilai positif, maka cek null sudah cukup.
        // Namun, jika Dimension3D bisa dibuat dengan nilai invalid pasca-konstruksi (melalui setter),
        // maka validasi di sini menjadi penting.
        // Berdasarkan file Dimension3D.java Anda, konstruktor sudah memvalidasi > 0.
        // Jadi, di sini kita hanya perlu cek null.
        return true; // Jika konstruktor sudah menjamin, maka objek yang ada pasti valid.
    }

    /**
     * Memvalidasi format alamat email.
     * @param email Alamat email yang akan divalidasi.
     * @return true jika valid, false jika tidak.
     */
    public static boolean isValidEmail(String email) { //
        if (email == null || email.trim().isEmpty()) {
            return false; //
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
}