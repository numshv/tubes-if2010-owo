package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.labpro.datastore.DataStore;
import com.labpro.exception.CourierException;
import com.labpro.model.base.Model;
import com.labpro.model.base.SoftDeletable;
import com.labpro.model.enums.Gender;
import com.labpro.model.user.User;
import com.labpro.repository.ShipmentRepository;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Courier implements Model, SoftDeletable {

    private String id;
    private String name;
    private Gender gender;
    private String photoPath;
    private LocalDate birthDate;
    private LocalDateTime deletedAt;
    private static long courierEntityIdSequence = 0;

    @JsonProperty("isActive")
    private boolean isActive;

    private String userId;
    @JsonIgnore
    private User user;
    @JsonIgnore
    private transient List<Shipment> shipments = new ArrayList<>();
    private String nomorTelepon;



    private static synchronized String generateNextCourierEntityId() {
        courierEntityIdSequence++;
        String sequencePart = Long.toString(courierEntityIdSequence, 36).toUpperCase();
        if (courierEntityIdSequence > 1679615) { // 36^4 - 1
            throw new IllegalStateException("Courier Entity ID sequence has exceeded the 4-digit base-36 limit.");
        }
        String paddedSequence = String.format("%4s", sequencePart).replace(' ', '0');
        return "CR" + paddedSequence;
    }

    public Courier() {
        this.id = generateNextCourierEntityId();
        this.isActive = true;
        this.deletedAt = null;
        this.shipments = new ArrayList<>();
    }

    public Courier(String name, Gender gender, LocalDate birthDate, String photoPath, String nomorTelepon) throws CourierException {
        this();
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.photoPath = (photoPath == null || photoPath.trim().isEmpty()) ? null : photoPath.trim();
        this.nomorTelepon = nomorTelepon; // <-- Tambahkan baris ini
        // Hapus this.validate() dari sini agar validasi dilakukan di controller setelah semua data di-set
    }

    public void addShipment(Shipment shipment) {
        if (shipment != null && !this.shipments.contains(shipment)) {
            this.shipments.add(shipment);
        }
    }

    @JsonIgnore
    public List<Shipment> getShipments() {
        return this.shipments;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public void initializeObject() {
        this.user = DataStore.getInstance().getRepository(User.class).findById(userId).orElse(null);
        if (this.shipmentIds != null && !this.shipmentIds.isEmpty()) {
            ShipmentRepository repo = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
            if (repo != null) {
                this.shipments.clear(); // Bersihkan list lama sebelum mengisi
                for (String id : this.shipmentIds) {
                    repo.findById(id).ifPresent(this.shipments::add);
                }
            }
        }
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public Gender getGender() {
        return this.gender;
    }

    public void setGender(Gender gender) {
        if (gender == null) {
            throw new IllegalArgumentException("Courier gender cannot be null.");
        }
        this.gender = gender;
    }
    
    public String getPhotoPath() {
        return this.photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = (photoPath == null || photoPath.trim().isEmpty()) ? null : photoPath.trim();
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Courier birth date cannot be null.");
        }
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Courier birth date cannot be in the future.");
        }
        this.birthDate = birthDate;
    }

    // Getter untuk JSON yang konsisten dengan format asli
    @JsonProperty("isActive")
    public boolean getIsActive() {
        return this.isActive;
    }

    @JsonProperty("isActive") 
    public void setIsActive(boolean active) {
        this.isActive = active;
    }

    @Override
    @JsonIgnore // Hindari duplikasi dengan getIsActive()
    public boolean isActive() {
        return this.isActive;
    }

    @Override
    public void setActive(boolean active) {
        this.isActive = active;
    }
    
    @Override
    public void softDelete() {
        this.isActive = false;
        this.deletedAt = LocalDateTime.now();
    }

    @Override
    public LocalDateTime getDeletedAt() {
        return this.deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public User getUser() {
        return this.user;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user.getId();
    }
    
    // Setter untuk ID (diperlukan untuk deserialization)
    public void setId(String id) {
        this.id = id;
    }

    public String getNomorTelepon() {
        return this.nomorTelepon;
    }

    public void setNomorTelepon(String nomorTelepon) {
        // Validasi sederhana bisa diletakkan di sini
        if (nomorTelepon != null && !nomorTelepon.matches("^\\+?[0-9]{10,15}$")) {
            throw new IllegalArgumentException("Format nomor telepon tidak valid. Harus 10-15 digit angka.");
        }
        this.nomorTelepon = nomorTelepon;
    }

     @JsonIgnore // Agar tidak muncul di file JSON
    public boolean isAvailable() {
        // Logika: Kurir tersedia jika ia aktif DAN daftar pengirimannya di memori kosong atau null.
        return this.isActive() && (this.shipments == null || this.shipments.isEmpty());
    }

    public void assignShipment(Shipment shipment) {
        if (shipment == null) return;
        if (this.shipments == null) {
            this.shipments = new java.util.ArrayList<>();
        }
        if (!this.shipments.contains(shipment)) {
            this.shipments.add(shipment);
        }
    }

    public List<Shipment> getShipments() {
        return shipments;
    }

    public void addShipment(Shipment shipment) {
        shipments.add(shipment);
    }

    @Override
    public void validate() throws CourierException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new CourierException("Courier ID cannot be null or empty");
        }
        if (!this.id.matches("^CR[0-9A-Z]{4}$")) {
            throw new CourierException("Courier ID is invalid: " + this.id + ". Expected format: CRXXXX.");
        }
        if (this.name == null || this.name.trim().isEmpty()) {
            throw new CourierException("Courier name cannot be null or empty");
        }
        if (this.name.trim().length() < 3) {
            throw new CourierException("Courier name must be at least 3 characters long");
        }
        if (this.gender == null) {
            throw new CourierException("Courier gender cannot be null");
        }
        if (this.birthDate == null) {
            throw new CourierException("Courier birth date cannot be null");
        }
        if (this.birthDate.isAfter(LocalDate.now())) {
            throw new CourierException("Courier birth date cannot be in the future");
        }
        if (this.nomorTelepon == null || this.nomorTelepon.trim().isEmpty()) {
            throw new CourierException("Nomor telepon tidak boleh kosong.");
        }
        if (!this.nomorTelepon.matches("^\\+?[0-9]{10,15}$")) {
            throw new CourierException("Format nomor telepon tidak valid.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Courier courier = (Courier) o;
        return Objects.equals(id, courier.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static synchronized void initializeCourierEntityIdSequence(long highestCurrentSequence) {
        courierEntityIdSequence = highestCurrentSequence;
    }
}