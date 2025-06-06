package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;

import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ParcelStatus;

public class ParcelRepository extends BaseRepository<Parcel>{

    // Tambahkan konstruktor ini
    public ParcelRepository() {
        super(); // Ini akan memanggil konstruktor BaseRepository() yang membuat ArrayList kosong
    }

    // Konstruktor yang sudah ada sebelumnya biarkan saja jika ada
    public ParcelRepository(List<Parcel> parcels) {
        super(parcels);
    }

    public List<Parcel> findUnassigned() {
        List<Parcel> unassignedParcels = new ArrayList<>();
        for (Parcel parcel : entities) {
            if (!parcel.isAssigned()) {
                unassignedParcels.add(parcel);
            }
        }
        return unassignedParcels;
    }

    public List<Parcel> findByStatus(ParcelStatus status) {
        List<Parcel> parcelsByStatus = new ArrayList<>();
        for (Parcel parcel : entities) {
            if (parcel.getStatus() == status) {
                parcelsByStatus.add(parcel);
            }
        }
        return parcelsByStatus;
    }

    public List<Parcel> findByShipment(Shipment shipment) {
        List<Parcel> parcelsByShipment = new ArrayList<>();
        for (Parcel parcel : entities) {
            if (parcel.getAssociatedShipment() != null && parcel.getAssociatedShipment().equals(shipment)) {
                parcelsByShipment.add(parcel);
            }
        }
        return parcelsByShipment;
    }

    public List<Parcel> findByItemType(String itemType) {
        List<Parcel> parcelsByItemType = new ArrayList<>();
        for (Parcel parcel : entities) {
            if (parcel.getItemType().equalsIgnoreCase(itemType)) {
                parcelsByItemType.add(parcel);
            }
        }
        return parcelsByItemType;
    }
}
