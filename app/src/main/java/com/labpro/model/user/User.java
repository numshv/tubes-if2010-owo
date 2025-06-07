package com.labpro.model.user;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.base.Model;
import com.labpro.model.enums.UserRole;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "role", // Gunakan field 'role' yang sudah ada sebagai pembeda
    defaultImpl = CourierUser.class // Tipe default jika 'role' tidak ada
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = AdminUser.class, name = "ADMIN"),
    @JsonSubTypes.Type(value = CourierUser.class, name = "COURIER")
})

@JsonIgnoreProperties(ignoreUnknown = true) // Ignore unknown properties during deserialization
public abstract class User implements Model {

    protected String id;
    protected String username;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    protected UserRole role;
    @JsonIgnore // Tidak disimpan di JSON asli
    protected boolean isActive;

    // Sequence untuk ID User umum (prefix "US")
    private static long generalUserIdSequence = 0;

    protected User() {
        // Konstruktor ini bisa kosong.
        // Disediakan agar subclass seperti CourierUser bisa memanggil super()
        // dan agar library JSON (Jackson) bisa membuat instance objek.
        this.isActive = true; // Set nilai default jika perlu
    }

    /**
     * Konstruktor untuk User umum yang akan mendapatkan ID dengan prefix "US".
     * Dipanggil oleh subclass yang tidak memiliki strategi ID spesifik sendiri.
     * @param username Username untuk user.
     * @param role Peran user.
     */
    protected User(String username, UserRole role) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty during User construction.");
        }
        if (role == null) {
            throw new IllegalArgumentException("UserRole cannot be null during User construction.");
        }
        this.id = generateNextGeneralUserId(); // Generate ID "US"
        this.username = username;
        this.role = role;
        this.isActive = true;
    }

    /**
     * Konstruktor untuk User yang ID-nya disediakan oleh subclass (misalnya AdminUser, CourierUser).
     * @param id ID yang sudah digenerate/ditentukan oleh subclass.
     * @param username Username untuk user.
     * @param role Peran user.
     */
    protected User(String id, String username, UserRole role) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty during User construction.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty during User construction.");
        }
        if (role == null) {
            throw new IllegalArgumentException("UserRole cannot be null during User construction.");
        }
        this.id = id;
        this.username = username;
        this.role = role;
        this.isActive = true;
    }

    // Generator untuk ID User umum (prefix "US")
    private static synchronized String generateNextGeneralUserId() {
        generalUserIdSequence++;
        String sequencePart = Long.toString(generalUserIdSequence, 36).toUpperCase();
        if (generalUserIdSequence > 1679615) { // 36^4 - 1 untuk 4 digit
            throw new IllegalStateException("General User ID sequence has exceeded the 4-digit base-36 limit.");
        }
        String paddedSequence = String.format("%4s", sequencePart).replace(' ', '0');
        return "US" + paddedSequence;
    }

    @Override
    public void initializeObject() {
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

    @JsonIgnore
    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public boolean authenticate(String credentials) {
        return this.username.equals(credentials);
    }

    @Override
    public abstract boolean equals(Object obj);

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public void validate() throws LogisticsException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new ValidationException("User ID cannot be null or empty.");
        }
        // Validasi format ID spesifik (misalnya prefix US, AD, CR)
        // akan dilakukan di metode validate() masing-masing subclass.
        if (this.username == null || this.username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be null or empty.");
        }
        if (this.username.trim().length() < 3) {
            throw new ValidationException("Username must be at least 3 characters long.");
        }
        if (this.role == null) {
            throw new ValidationException("User role cannot be null.");
        }
    }

    public static synchronized void initializeGeneralUserIdSequence(long highestCurrentSequence) {
        generalUserIdSequence = highestCurrentSequence;
    }
}