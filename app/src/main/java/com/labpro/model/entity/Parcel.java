package com.labpro.model.entity;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.labpro.datastore.DataStore;
import com.labpro.exception.ParcelException;
import com.labpro.model.base.Model;
import com.labpro.model.enums.ParcelStatus;
import com.labpro.repository.ShipmentRepository;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Parcel implements Model {

    private String id;
    private Dimension3D dimensions;
    private double weight;
    private String itemType;
    private ParcelStatus status;
    private String shipmentId;
    
    @JsonIgnore
    private Shipment associatedShipment;
    
    private static long parcelIdSequence = 0;

    public Parcel() {
        this.id = generateNextParcelId();
        this.status = ParcelStatus.UNREGISTERED;
    }

    public Parcel(Dimension3D dimensions, double weight, String itemType) throws ParcelException {
        this.id = generateNextParcelId();
        this.dimensions = dimensions;
        this.weight = weight;
        this.itemType = itemType;
        this.status = ParcelStatus.UNREGISTERED;
        this.validate();
    }

    private static synchronized String generateNextParcelId() {
        parcelIdSequence++;
        String sequencePart = Long.toString(parcelIdSequence, 36).toUpperCase();
        
        if (parcelIdSequence > 2176782335L) { 
            throw new IllegalStateException("Parcel ID sequence has exceeded the 6-digit base-36 limit.");
        }
        String paddedSequence = String.format("%6s", sequencePart).replace(' ', '0');
        return "PC" + paddedSequence;
    }

    @Override
    public void initializeObject() {
        // Implementasi bisa dibiarkan kosong jika tidak ada yang perlu diinisialisasi.
        // Yang penting metode ini ada untuk memenuhi "kontrak" dari interface Model.

        if (this.shipmentId != null && !this.shipmentId.isEmpty()) {
            ShipmentRepository repo = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
            if (repo != null) {
                repo.findById(this.shipmentId).ifPresent(this::setAssociatedShipment);
            }
        }
    }
//    // Properti untuk JSON serialization/deserialization
//    @JsonProperty("associatedShipment")
//    public AssociatedShipmentInfo getAssociatedShipmentInfo() {
//        if (associatedShipment == null) {
//            return null;
//        }
//        return new AssociatedShipmentInfo(associatedShipment.getType().name(), associatedShipment.getId());
//    }
//
//    @JsonProperty("associatedShipment")
//    public void setAssociatedShipmentInfo(AssociatedShipmentInfo info) {
//        // Ini akan digunakan saat deserialization
//        // Actual shipment object akan di-set melalui setAssociatedShipment()
//    }

    @JsonProperty("shipmentId") // Memberitahu Jackson untuk menulis field ini ke JSON
    public String getShipmentId() {
        return this.shipmentId;
    }

    public void setShipmentId(String shipmentId) { // Dibutuhkan Jackson saat membaca JSON
        this.shipmentId = shipmentId;
    }

    public void setAssociatedShipment(Shipment shipment) {
        this.associatedShipment = shipment;
        // Jaga konsistensi antara objek dan ID-nya
        if (shipment != null) {
            this.shipmentId = shipment.getId();
        } else {
            this.shipmentId = null;
        }
    }

    @JsonIgnore
    public Shipment getAssociatedShipment() {
        return this.associatedShipment;
    }


//    // Inner class untuk menyimpan info shipment dalam JSON
//    public static class AssociatedShipmentInfo {
//        private String type;
//        private String id;
//
//        public AssociatedShipmentInfo() {}
//
//        public AssociatedShipmentInfo(String type, String id) {
//            this.type = type;
//            this.id = id;
//        }
//
//        public String getType() { return type; }
//        public void setType(String type) { this.type = type; }
//        public String getId() { return id; }
//        public void setId(String id) { this.id = id; }
//    }

    @Override
    public String getId() {
        return this.id;
    }

    public Dimension3D getDimensions() {
        return this.dimensions;
    }

    public double getWeight() {
        return this.weight;
    }

    public String getItemType() {
        return this.itemType;
    }

    public ParcelStatus getStatus() {
        return this.status;
    }

//    @JsonIgnore
//    public Shipment getAssociatedShipment() {
//        return this.associatedShipment;
//    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Parcel ID cannot be null or empty.");
        }
        this.id = id.trim();
    }

//    public void setAssociatedShipment(Shipment shipment) {
//        this.associatedShipment = shipment;
//    }
//
    public void updateStatus(ParcelStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    @JsonIgnore
    public boolean isAssigned() {
        return this.status == ParcelStatus.REGISTERED;
    }

    public void setDimensions(Dimension3D dimensions) {
        if (dimensions == null) {
            throw new IllegalArgumentException("Parcel dimensions cannot be null.");
        }
        this.dimensions = dimensions;
    }

    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Parcel weight must be greater than zero.");
        }
        this.weight = weight;
    }

    public void setItemType(String itemType) {
        if (itemType == null || itemType.trim().isEmpty()) {
            throw new IllegalArgumentException("Item type cannot be null or empty.");
        }
        this.itemType = itemType.trim();
    }

    public void setStatus(ParcelStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Parcel status cannot be null.");
        }
        this.status = status;
    }

    @Override
    public void validate() throws ParcelException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new ParcelException("parcel ID cannot be null or empty");
        }

        if (this.dimensions == null) {
            throw new ParcelException("parcel dimensions cannot be null");
        }

        if (this.weight <= 0) {
            throw new ParcelException("Parcel weight must be greater than zero");
        }

        if (this.itemType == null || this.itemType.trim().isEmpty()) {
            throw new ParcelException("Item type cannot be null or empty");
        }

        if (this.status == null) {
            throw new ParcelException("Parcel status cannot be null");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Parcel parcel = (Parcel) o;
        return Objects.equals(id, parcel.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static synchronized void initializeParcelIdSequence(long highestCurrentSequence) {
        parcelIdSequence = highestCurrentSequence;
    }
}