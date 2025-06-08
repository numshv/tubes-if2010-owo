package com.labpro.model.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.labpro.datastore.DataStore;
import com.labpro.exception.ParcelException;
import com.labpro.exception.ShipmentException;
import com.labpro.model.base.Model;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
import com.labpro.repository.CourierRepository;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type" // Properti di JSON untuk menyimpan info tipe
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = DomesticShipment.class, name = "DOMESTIC"),
    @JsonSubTypes.Type(value = InternationalShipment.class, name = "INTERNATIONAL")
})
public abstract class Shipment implements Model {

    protected String id;
    protected String destination;
    protected int noResi; // Atribut noResi
    @JsonIgnore
    protected ShipmentType type;
    protected ShipmentStatus status;
    protected LocalDateTime createdDate;
    protected LocalDateTime updatedDate;
    protected String senderName;
    protected String senderPhone;
    protected String recipientName;
    protected String recipientPhone;
    @JsonIgnore // Tidak disimpan di JSON asli
    protected List<Parcel> parcels;
    @JsonIgnore // Tidak disimpan di JSON asli
    protected Courier assignedCourier;
    @JsonIgnore // Tidak disimpan di JSON asli
    protected List<StatusLog> statusLogs;

    protected String courierId;

    // Static counter untuk ID Shipment
    private static long shipmentIdSequence = 0;
    // Static counter untuk No Resi
    private static int noResiSequence = 0; // Dimulai dari 0, resi pertama akan 1

    // Metode statis dan synchronized untuk menghasilkan Shipment ID yang unik
    private static synchronized String generateNextShipmentId() {
        shipmentIdSequence++;
        String sequencePart = Long.toString(shipmentIdSequence, 36).toUpperCase();
        
        if (shipmentIdSequence > 2176782335L) { 
            throw new IllegalStateException("Shipment ID sequence has exceeded the 6-digit base-36 limit.");
        }
        String paddedSequence = String.format("%6s", sequencePart).replace(' ', '0');
        return "SH" + paddedSequence;
    }

    // Metode statis dan synchronized untuk menghasilkan No Resi integer yang unik
    private static synchronized int generateNextNoResi() {
        noResiSequence++;
        if (noResiSequence == Integer.MAX_VALUE) {
            // Handle jika sequence mencapai batas maksimum integer
            // Bisa melempar exception atau mereset (jika sistem memperbolehkan noResi berulang setelah siklus panjang)
            // Untuk sekarang, kita anggap tidak akan mencapai MAX_VALUE dalam waktu dekat.
            System.err.println("Warning: noResiSequence is approaching Integer.MAX_VALUE.");
        }
        return noResiSequence;
    }

    protected Shipment() {
        this.id = generateNextShipmentId();
        this.noResi = generateNextNoResi(); // Generate noResi di sini
        this.status = ShipmentStatus.WAITING_CONFIRMATION;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = LocalDateTime.now();
        this.parcels = new ArrayList<>();
        this.statusLogs = new ArrayList<>();
    }

    protected Shipment(String destination, 
                      String senderName, 
                      String senderPhone, 
                      String recipientName, 
                      String recipientPhone) throws ShipmentException {
        this(); // Memanggil konstruktor default di atas yang sudah meng-generate ID dan noResi
        this.destination = destination;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @JsonProperty("courierId") // Anotasi agar ditulis/dibaca dari JSON
    public String getCourierId() {
        return this.courierId;
    }

    public void setCourierId(String courierId) { // Dibutuhkan Jackson saat membaca JSON
        this.courierId = courierId;
    }

    public String getDestination() {
        return this.destination;
    }

    public ShipmentType getType() {
        return this.type;
    }

    // Getter untuk JSON serialization dengan nama field yang konsisten
    @JsonProperty("type")
    public String getTypeForJson() {
        return this.type != null ? this.type.name() : null;
    }

    // Setter untuk JSON deserialization
    @JsonProperty("type")
    public void setTypeFromJson(String typeName) {
        if (typeName != null) {
            this.type = ShipmentType.valueOf(typeName);
        }
    }
    
    protected void setType(ShipmentType type) {
        this.type = type;
    }

    public ShipmentStatus getStatus() {
        return this.status;
    }

    // Getter untuk JSON serialization dengan nama field yang konsisten
    @JsonProperty("status")
    public String getStatusForJson() {
        return this.status != null ? this.status.name() : null;
    }

    // Setter untuk JSON deserialization
    @JsonProperty("status")
    public void setStatusFromJson(String statusName) {
        if (statusName != null) {
            this.status = ShipmentStatus.valueOf(statusName);
        }
    }

    public int getNoResi() {
        return this.noResi; // Getter untuk noResi
    }

    public LocalDateTime getCreatedDate() {
        return this.createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return this.updatedDate;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public String getSenderPhone() {
        return this.senderPhone;
    }

    public String getRecipientName() {
        return this.recipientName;
    }

    public String getRecipientPhone() {
        return this.recipientPhone;
    }

    @JsonIgnore
    public List<Parcel> getParcels() {
        return this.parcels;
    }

    @JsonIgnore
    public Courier getAssignedCourier() {
        return this.assignedCourier;
    }

    @JsonIgnore
    public List<StatusLog> getStatusLogs() {
        return this.statusLogs;
    }

    // Setter untuk ID (diperlukan untuk deserialization)
    public void setId(String id) {
        this.id = id;
    }

    public void setDestination(String destination) {
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be null or empty.");
        }
        this.destination = destination.trim();
        this.updatedDate = LocalDateTime.now();
    }

    public void setNoResi(int noResi) {
        this.noResi = noResi;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    public void setSenderName(String senderName) {
        if (senderName == null || senderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Sender name cannot be null or empty.");
        }
        if (senderName.trim().length() < 3) {
            throw new IllegalArgumentException("Sender name must be at least 3 characters long.");
        }
        this.senderName = senderName.trim();
        this.updatedDate = LocalDateTime.now();
    }

    public void setSenderPhone(String senderPhone) {
        if (senderPhone == null || senderPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Sender phone number cannot be null or empty.");
        }
        if (!senderPhone.matches("^\\d{10,15}$")) {
            throw new IllegalArgumentException("Sender phone number must be 10-15 digits and contain only numbers.");
        }
        this.senderPhone = senderPhone.trim();
        this.updatedDate = LocalDateTime.now();
    }

    public void setRecipientName(String recipientName) {
        if (recipientName == null || recipientName.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient name cannot be null or empty.");
        }
        if (recipientName.trim().length() < 3) {
            throw new IllegalArgumentException("Recipient name must be at least 3 characters long.");
        }
        this.recipientName = recipientName.trim();
        this.updatedDate = LocalDateTime.now();
    }

    public void setRecipientPhone(String recipientPhone) {
        if (recipientPhone == null || recipientPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient phone number cannot be null or empty.");
        }
        if (!recipientPhone.matches("^\\d{10,15}$")) {
            throw new IllegalArgumentException("Recipient phone number must be 10-15 digits and contain only numbers.");
        }
        this.recipientPhone = recipientPhone.trim();
        this.updatedDate = LocalDateTime.now();
    }

    public void updateStatus(ShipmentStatus newStatus, String message) {
        if (newStatus == null || !canTransitionTo(newStatus)) {
            throw new IllegalArgumentException("Invalid status transition from " + this.status + " to " + newStatus);
        }
        String courierName = (this.assignedCourier != null) ? this.assignedCourier.getName() : "SYSTEM";
        
        this.status = newStatus;
        StatusLog log = new StatusLog(LocalDateTime.now(), newStatus, message, courierName);
        this.statusLogs.add(log);
        this.updatedDate = LocalDateTime.now();
    }

    public void addParcel(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel cannot be null");
        }
        parcels.add(parcel);
        parcel.setAssociatedShipment(this);
    }

    public void removeParcel(Parcel parcel) {
        if (parcel == null || parcels == null || !parcels.contains(parcel)) {
            throw new IllegalArgumentException("Parcel not found in this shipment or parcel is null");
        }
        parcels.remove(parcel);
        parcel.setAssociatedShipment(null); 
    }

    public void assignCourier(Courier courier) {
        if (this.assignedCourier != null && !this.assignedCourier.equals(courier)) {
        }

        this.assignedCourier = courier;
        if (courier != null) {
            this.courierId = courier.getId();
        } else {
            this.courierId = null;
        }
        this.updatedDate = LocalDateTime.now();
    }

    public boolean canTransitionTo(ShipmentStatus newStatus) {
        if (this.status == null) return true; 
        return this.status.canTransitionTo(newStatus);
    }

    @Override
    public void validate() throws ShipmentException {
        if (this.id == null || !this.id.matches("^SH[0-9A-Z]{6}$")) {
            throw new ShipmentException("Shipment ID is invalid: " + this.id + ". Expected format: SHXXXXXX.");
        }
        // Validasi NoResi jika ada aturan khusus (misal > 0)
        if (this.noResi <= 0) {
            throw new ShipmentException("No Resi is invalid (must be > 0). Current: " + this.noResi);
        }
        if (this.destination == null || this.destination.trim().isEmpty()) {
            throw new ShipmentException("Destination cannot be null or empty.");
        }
        if (this.type == null) { 
            throw new ShipmentException("Shipment type cannot be null.");
        }
        if (this.status == null) {
            throw new ShipmentException("Shipment status cannot be null.");
        }
        if (this.createdDate == null) {
            throw new ShipmentException("Creation date cannot be null.");
        }
        if (this.updatedDate == null) {
            throw new ShipmentException("Update date cannot be null.");
        }
        if (this.senderName == null || this.senderName.trim().isEmpty()) {
            throw new ShipmentException("Sender name cannot be null or empty.");
        }
        if (this.senderName.trim().length() < 3) {
            throw new ShipmentException("Sender name must be at least 3 characters long.");
        }
        if (this.senderPhone == null || this.senderPhone.trim().isEmpty()) {
            throw new ShipmentException("Sender phone number cannot be null or empty.");
        }
        if (!this.senderPhone.matches("^\\d{10,15}$")) {
            throw new ShipmentException("Sender phone number must be 10-15 digits and contain only numbers.");
        }
        if (this.recipientName == null || this.recipientName.trim().isEmpty()) {
            throw new ShipmentException("Recipient name cannot be null or empty.");
        }
        if (this.recipientName.trim().length() < 3) {
            throw new ShipmentException("Recipient name must be at least 3 characters long.");
        }
        if (this.recipientPhone == null || this.recipientPhone.trim().isEmpty()) {
            throw new ShipmentException("Recipient phone number cannot be null or empty.");
        }
        if (!this.recipientPhone.matches("^\\d{10,15}$")) {
            throw new ShipmentException("Recipient phone number must be 10-15 digits and contain only numbers.");
        }
        if (this.parcels == null) { 
            throw new ShipmentException("Parcel list cannot be null (can be empty).");
        }
        for (Parcel parcel : this.parcels) {
            if (parcel == null) {
                throw new ShipmentException("Shipment contains a null parcel entry.");
            }
            try {
                parcel.validate();
            } catch (ParcelException e) {
                throw new ShipmentException("Shipment contains an invalid parcel (ID: " + parcel.getId() + "): " + e.getMessage(), e);
            }
        }
        if (this.statusLogs == null) { 
            throw new ShipmentException("Status log list cannot be null (can be empty).");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Shipment shipment = (Shipment) o;
        return Objects.equals(id, shipment.id);
    }

    @Override
    public void initializeObject() {
        System.out.println("heeeee");
        if (this.courierId != null && !this.courierId.isEmpty()) {
            System.out.println("hrr");
            CourierRepository repo = (CourierRepository) DataStore.getInstance().getRepository(Courier.class);
            if (repo != null) {
                System.out.println(this.courierId);
                repo.findById(this.courierId).ifPresent(this::assignCourier);
            }
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static synchronized void initializeShipmentIdSequence(long highestCurrentSequence) {
        shipmentIdSequence = highestCurrentSequence;
    }
    
    public static synchronized void initializeNoResiSequence(int highestCurrentNoResi) {
        noResiSequence = highestCurrentNoResi;
    }
}