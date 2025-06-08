package com.labpro.controller;

import java.util.Collections;
import java.util.List; 
import java.util.Optional;

import com.labpro.datastore.DataStore; // Ditambahkan
import com.labpro.dto.ParcelDTO;
import com.labpro.exception.NotFoundException;
import com.labpro.exception.ParcelException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment; 
import com.labpro.model.enums.ParcelStatus;
import com.labpro.model.enums.ShipmentStatus; 
import com.labpro.model.user.User;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.Page;
import com.labpro.util.Pageable; 

public class ParcelController extends BaseController {

    private ParcelRepository parcelRepository;
    private ShipmentRepository shipmentRepository; 

    public ParcelController(ParcelRepository parcelRepository, ShipmentRepository shipmentRepository,
                            EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        if (parcelRepository == null) {
            throw new IllegalArgumentException("ParcelRepository tidak boleh null untuk ParcelController.");
        }
        if (shipmentRepository == null) {
            throw new IllegalArgumentException("ShipmentRepository tidak boleh null untuk ParcelController.");
        }
        this.parcelRepository = parcelRepository;
        this.shipmentRepository = shipmentRepository;
    }

    public ParcelController() {
        super();
        DataStore dataStore = DataStore.getInstance();
        // Cast hasil dari getRepository ke tipe repository spesifik
        this.parcelRepository = (ParcelRepository) dataStore.getRepository(Parcel.class); 
        this.shipmentRepository = (ShipmentRepository) dataStore.getRepository(Shipment.class); 

        if (this.parcelRepository == null) {
            System.err.println("FATAL ERROR: ParcelRepository tidak dapat diinisialisasi dari DataStore di ParcelController. Pastikan adapter telah diregistrasi.");
            // throw new IllegalStateException("ParcelRepository tidak dapat diinisialisasi.");
        }
        if (this.shipmentRepository == null) {
            System.err.println("FATAL ERROR: ShipmentRepository tidak dapat diinisialisasi dari DataStore di ParcelController. Pastikan adapter telah diregistrasi.");
            // throw new IllegalStateException("ShipmentRepository tidak dapat diinisialisasi.");
        }
    }

    // Setters
    public void setParcelRepository(ParcelRepository parcelRepository) {
        this.parcelRepository = parcelRepository;
    }

    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public Parcel createParcel(ParcelDTO parcelDTO) throws ValidationException, ParcelException {
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (parcelDTO == null) {
            throw new ValidationException("ParcelDTO tidak boleh null.");
        }
        if (parcelDTO.length <= 0 || parcelDTO.width <= 0 || parcelDTO.height <= 0) {
            throw new ValidationException("Dimensi parcel (panjang, lebar, tinggi) harus lebih besar dari nol.");
        }
        if (parcelDTO.weight <= 0) {
            throw new ValidationException("Berat parcel harus lebih besar dari nol.");
        }
        if (parcelDTO.itemType == null || parcelDTO.itemType.trim().isEmpty()) {
            throw new ValidationException("Jenis barang tidak boleh kosong.");
        }

        Dimension3D dimensions = new Dimension3D(parcelDTO.length, parcelDTO.width, parcelDTO.height); 
        Parcel parcel = new Parcel(dimensions, parcelDTO.weight, parcelDTO.itemType); 
        
        parcelRepository.save(parcel); 
        publishEvent("PARCEL_CREATED", parcel);
        if (notificationService != null) {
            notificationService.sendNotification("Parcel baru dibuat: ID " + parcel.getId(), (User) null);
        }
        return parcel;
    }

    public Parcel updateParcel(String id, ParcelDTO parcelDTO) throws NotFoundException, ValidationException, ParcelException {
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel tidak boleh kosong untuk pembaruan.");
        }
        if (parcelDTO == null) {
            throw new ValidationException("ParcelDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Parcel> optionalParcel = parcelRepository.findById(id);
        if (!optionalParcel.isPresent()) {
            throw new NotFoundException("Parcel", id);
        }

        Parcel parcel = optionalParcel.get();
        boolean updated = false;
        
        if (parcelDTO.length > 0 || parcelDTO.width > 0 || parcelDTO.height > 0) {
            Dimension3D currentDimensions = parcel.getDimensions();
            double newLength = parcelDTO.length > 0 ? parcelDTO.length : currentDimensions.getLength();
            double newWidth = parcelDTO.width > 0 ? parcelDTO.width : currentDimensions.getWidth();
            double newHeight = parcelDTO.height > 0 ? parcelDTO.height : currentDimensions.getHeight();

            if (newLength != currentDimensions.getLength() || newWidth != currentDimensions.getWidth() || newHeight != currentDimensions.getHeight()) {
                parcel.setDimensions(new Dimension3D(newLength, newWidth, newHeight));
                updated = true;
            }
        }
        
        // Cek perubahan pada berat
        if (parcelDTO.weight > 0 && parcel.getWeight() != parcelDTO.weight) {
            parcel.setWeight(parcelDTO.weight);
            updated = true;
        }

        // Cek perubahan pada tipe barang
        if (parcelDTO.itemType != null && !parcelDTO.itemType.trim().isEmpty() && !parcel.getItemType().equals(parcelDTO.itemType.trim())) {
            parcel.setItemType(parcelDTO.itemType.trim());
            updated = true;
        }

        // Jika ada perubahan, validasi dan simpan ke repository (memori)
        if (updated) {
            parcel.validate();
            parcelRepository.save(parcel); // Ini akan meng-update atau menambahkan jika belum ada
            publishEvent("PARCEL_UPDATED", parcel);
            if (notificationService != null) {
                notificationService.sendNotification("Data parcel diperbarui: ID " + parcel.getId(), (User) null);
            }
        }
        return parcel;
    }

    public boolean deleteParcel(String id) throws NotFoundException, ParcelException {
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel tidak boleh kosong untuk penghapusan.");
        }
        
        Optional<Parcel> optionalParcel = parcelRepository.findById(id);
        if (!optionalParcel.isPresent()) {
            throw new NotFoundException("Parcel", id);
        }

        Parcel parcel = optionalParcel.get();
        // Aturan Bisnis: Jangan hapus parsel yang sudah terikat ke pengiriman
        if (parcel.isAssigned()) {
            throw new ParcelException("Parsel dengan ID " + id + " sudah terkait dengan pengiriman dan tidak dapat dihapus.");
        }

        // Hapus dari repository di memori
        boolean deleted = parcelRepository.delete(id);
        
        if (deleted) {
            publishEvent("PARCEL_DELETED", id);
            if (notificationService != null) {
                notificationService.sendNotification("Parsel dihapus: ID " + id, (User) null);
            }
        }
        return deleted;
    }

    public List<Parcel> getUnassignedParcels() {
        if (this.parcelRepository == null) { System.err.println("WARN: ParcelRepository is null in getUnassignedParcels"); return Collections.emptyList(); }
        return parcelRepository.findUnassigned(); 
    }

    public Page<Parcel> getParcelsPaged(Pageable pageable) {
        if (this.parcelRepository == null) { 
             System.err.println("WARN: ParcelRepository is null in getParcelsPaged. Returning empty page.");
            return new Page<>(Collections.emptyList(), pageable != null ? pageable.getPage() : 0, pageable != null ? pageable.getSize() : 10, 0L);
        }
        if (pageable == null) {
            pageable = new Pageable(0, 10); 
        }

        List<Parcel> allParcels = parcelRepository.findAll(); 

        int totalElements = allParcels.size();
        int pageSize = pageable.getSize(); 
        int pageNumber = pageable.getPage(); 

        if (pageSize <= 0) pageSize = (totalElements > 0 && totalElements < Integer.MAX_VALUE) ? totalElements : 10; // Handle Integer.MAX_VALUE
        if (pageNumber < 0) pageNumber = 0;

        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Parcel> pageContent;
        if (startIndex >= totalElements || startIndex < 0) { // Tambahkan cek startIndex < 0
            pageContent = Collections.emptyList();
        } else {
            pageContent = allParcels.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements); 
    }

    public Parcel assignToShipment(String parcelId, String shipmentId) throws NotFoundException, ParcelException {
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (this.shipmentRepository == null) throw new IllegalStateException("ShipmentRepository belum diinisialisasi.");

        if (parcelId == null || parcelId.trim().isEmpty() || shipmentId == null || shipmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel dan ID Pengiriman tidak boleh kosong.");
        }

        Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId); 
        if (!parcelOpt.isPresent()) {
            throw new NotFoundException("Parcel", parcelId); 
        }
        Parcel parcel = parcelOpt.get();

        if (parcel.isAssigned() && parcel.getAssociatedShipment() != null) { 
            // Cek apakah sudah diassign ke shipment yang sama, jika iya, tidak masalah.
            if (parcel.getAssociatedShipment().getId().equals(shipmentId)) {
                System.out.println("Info: Parcel " + parcelId + " sudah ditugaskan ke shipment " + shipmentId + ".");
                return parcel; // Tidak perlu proses ulang jika sudah benar
            }
            throw new ParcelException("Parcel dengan ID " + parcelId + " sudah ditugaskan ke pengiriman lain (ID: " + parcel.getAssociatedShipment().getId() + ")."); 
        }

        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId); 
        if (!shipmentOpt.isPresent()) {
            throw new NotFoundException("Shipment", shipmentId); 
        }
        Shipment shipment = shipmentOpt.get();

        if (shipment.getStatus() != ShipmentStatus.WAITING_CONFIRMATION && shipment.getStatus() != ShipmentStatus.PROCESSING) { 
            throw new ParcelException("Tidak dapat menugaskan parcel ke pengiriman dengan status " + shipment.getStatus() + "."); 
        }

        try {
            shipment.addParcel(parcel); 
        } catch (IllegalArgumentException e) {
            throw new ParcelException("Gagal menambahkan parcel ke pengiriman: " + e.getMessage(), e); 
        }
        
        if (parcel.getStatus() == ParcelStatus.UNREGISTERED) { 
             parcel.updateStatus(ParcelStatus.REGISTERED); 
        }

        parcelRepository.save(parcel); 
        shipmentRepository.save(shipment); 

        publishEvent("PARCEL_ASSIGNED_TO_SHIPMENT", parcel); 
        if (notificationService != null) {
            notificationService.sendNotification("Parcel ID " + parcel.getId() + " ditugaskan ke Pengiriman ID " + shipment.getId(), (User) null);
        }
        return parcel;
    }
}