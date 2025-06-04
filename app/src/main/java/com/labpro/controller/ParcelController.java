package com.labpro.controller;

import java.util.Collections;
import java.util.List; // Diperlukan untuk assignToShipment
import java.util.Optional;

import com.labpro.dto.ParcelDTO;
import com.labpro.exception.NotFoundException;
import com.labpro.exception.ParcelException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel; // Diperlukan untuk assignToShipment
import com.labpro.model.entity.Shipment; // Diperlukan untuk validasi/update status
import com.labpro.model.enums.ParcelStatus;
import com.labpro.model.enums.ShipmentStatus; // Diperlukan untuk notifikasi
import com.labpro.model.user.User;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.Page;
import com.labpro.util.Pageable; // Untuk sorting di getParcelsPaged

public class ParcelController extends BaseController {

    private ParcelRepository parcelRepository;
    private ShipmentRepository shipmentRepository; // Ditambahkan

    // Konstruktor untuk injeksi dependensi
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

    // Konstruktor default
    public ParcelController() {
        super();
        // Inisialisasi default atau tunggu setter
        this.parcelRepository = new ParcelRepository(); // Contoh
        this.shipmentRepository = new ShipmentRepository(); // Contoh
    }

    // Setters
    public void setParcelRepository(ParcelRepository parcelRepository) {
        this.parcelRepository = parcelRepository;
    }

    public void setShipmentRepository(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    /**
     * Membuat parcel baru berdasarkan data dari DTO.
     * @param parcelDTO DTO yang berisi informasi parcel.
     * @return Objek Parcel yang telah dibuat.
     * @throws ValidationException jika data DTO tidak valid.
     * @throws ParcelException jika terjadi kesalahan spesifik saat pembuatan Parcel.
     */
    public Parcel createParcel(ParcelDTO parcelDTO) throws ValidationException, ParcelException {
        if (parcelDTO == null) {
            throw new ValidationException("ParcelDTO tidak boleh null.");
        }
        // Validasi field DTO
        if (parcelDTO.length <= 0 || parcelDTO.width <= 0 || parcelDTO.height <= 0) {
            throw new ValidationException("Dimensi parcel (panjang, lebar, tinggi) harus lebih besar dari nol.");
        }
        if (parcelDTO.weight <= 0) {
            throw new ValidationException("Berat parcel harus lebih besar dari nol.");
        }
        if (parcelDTO.itemType == null || parcelDTO.itemType.trim().isEmpty()) {
            throw new ValidationException("Jenis barang tidak boleh kosong.");
        }

        Dimension3D dimensions = new Dimension3D(parcelDTO.length, parcelDTO.width, parcelDTO.height); //
        Parcel parcel = new Parcel(dimensions, parcelDTO.weight, parcelDTO.itemType); //
        // Konstruktor Parcel sudah memanggil validate()

        parcelRepository.save(parcel); //
        publishEvent("PARCEL_CREATED", parcel);
        if (notificationService != null) {
            notificationService.sendNotification("Parcel baru dibuat: ID " + parcel.getId(), (User) null);
        }
        return parcel;
    }

    /**
     * Memperbarui data parcel yang ada.
     * @param id ID dari parcel yang akan diperbarui.
     * @param parcelDTO DTO yang berisi informasi pembaruan.
     * @return Objek Parcel yang telah diperbarui.
     * @throws NotFoundException jika parcel dengan ID tersebut tidak ditemukan.
     * @throws ValidationException jika data DTO tidak valid.
     * @throws ParcelException jika terjadi kesalahan spesifik saat pembaruan Parcel.
     */
    public Parcel updateParcel(String id, ParcelDTO parcelDTO) throws NotFoundException, ValidationException, ParcelException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel tidak boleh kosong untuk pembaruan.");
        }
        if (parcelDTO == null) {
            throw new ValidationException("ParcelDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Parcel> optionalParcel = parcelRepository.findById(id); //
        if (!optionalParcel.isPresent()) {
            throw new NotFoundException("Parcel", id); //
        }

        Parcel parcel = optionalParcel.get();
        boolean updated = false;

        // Validasi dan update dimensi
        if (parcelDTO.length > 0 || parcelDTO.width > 0 || parcelDTO.height > 0) {
            Dimension3D currentDimensions = parcel.getDimensions(); //
            double newLength = parcelDTO.length > 0 ? parcelDTO.length : currentDimensions.getLength(); //
            double newWidth = parcelDTO.width > 0 ? parcelDTO.width : currentDimensions.getWidth(); //
            double newHeight = parcelDTO.height > 0 ? parcelDTO.height : currentDimensions.getHeight(); //
            
            if (newLength != currentDimensions.getLength() || newWidth != currentDimensions.getWidth() || newHeight != currentDimensions.getHeight()) {
                parcel.setDimensions(new Dimension3D(newLength, newWidth, newHeight)); //
                updated = true;
            }
        }

        if (parcelDTO.weight > 0 && parcel.getWeight() != parcelDTO.weight) { //
            parcel.setWeight(parcelDTO.weight); //
            updated = true;
        }
        if (parcelDTO.itemType != null && !parcelDTO.itemType.trim().isEmpty() && !parcel.getItemType().equals(parcelDTO.itemType.trim())) { //
            parcel.setItemType(parcelDTO.itemType.trim()); //
            updated = true;
        }
        // Update status jika diperlukan (biasanya status parcel tidak diubah manual di sini, tapi oleh sistem)
        // Jika ada parcelDTO.status, Anda bisa menambahkannya:
        // if (parcelDTO.status != null && parcel.getStatus() != parcelDTO.status) {
        // parcel.updateStatus(parcelDTO.status);
        // updated = true;
        // }


        if (updated) {
            parcel.validate(); //
            parcelRepository.save(parcel); //
            publishEvent("PARCEL_UPDATED", parcel);
            if (notificationService != null) {
                notificationService.sendNotification("Data parcel diperbarui: ID " + parcel.getId(), (User) null);
            }
        }
        return parcel;
    }

    /**
     * Menghapus parcel berdasarkan ID.
     * @param id ID dari parcel yang akan dihapus.
     * @return true jika penghapusan berhasil.
     * @throws NotFoundException jika parcel dengan ID tersebut tidak ditemukan.
     * @throws ParcelException jika parcel sudah terkait dengan pengiriman.
     */
    public boolean deleteParcel(String id) throws NotFoundException, ParcelException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel tidak boleh kosong untuk penghapusan.");
        }
        Optional<Parcel> optionalParcel = parcelRepository.findById(id); //
        if (!optionalParcel.isPresent()) {
            throw new NotFoundException("Parcel", id); //
        }

        Parcel parcel = optionalParcel.get();
        if (parcel.isAssigned()) { //
            throw new ParcelException("Parcel dengan ID " + id + " sudah terkait dengan pengiriman dan tidak dapat dihapus."); //
        }

        boolean deleted = parcelRepository.delete(id); //
        if (deleted) {
            publishEvent("PARCEL_DELETED", id); // Kirim ID atau objek parcel yang dihapus
            if (notificationService != null) {
                notificationService.sendNotification("Parcel dihapus: ID " + id, (User) null);
            }
        }
        return deleted;
    }

    /**
     * Mendapatkan daftar parcel yang belum ditugaskan ke pengiriman.
     * @return List Parcel yang belum ditugaskan.
     */
    public List<Parcel> getUnassignedParcels() {
        return parcelRepository.findUnassigned(); //
    }

    /**
     * Mendapatkan daftar parcel dengan paginasi.
     * @param pageable Informasi paginasi (nomor halaman, ukuran halaman, sorting).
     * @return Halaman (Page) yang berisi daftar Parcel.
     */
    public Page<Parcel> getParcelsPaged(Pageable pageable) {
        if (pageable == null) {
            pageable = new Pageable(0, 10); // Default
        }

        List<Parcel> allParcels = parcelRepository.findAll(); //

        // Implementasi sorting jika diperlukan (mirip CourierController)
        // Untuk contoh, kita tidak implementasikan sorting di sini, tapi bisa ditambahkan
        // if (pageable.getSort() != null && pageable.getSort().isSorted()) { ... }

        int totalElements = allParcels.size();
        int pageSize = pageable.getSize(); //
        int pageNumber = pageable.getPage(); //

        if (pageSize <= 0) pageSize = (totalElements > 0) ? totalElements : 10;
        if (pageNumber < 0) pageNumber = 0;

        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Parcel> pageContent;
        if (startIndex >= totalElements) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = allParcels.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements); //
    }

    /**
     * Menugaskan parcel ke sebuah pengiriman.
     * @param parcelId ID parcel.
     * @param shipmentId ID pengiriman.
     * @return Parcel yang telah diperbarui.
     * @throws NotFoundException jika parcel atau pengiriman tidak ditemukan.
     * @throws ParcelException jika parcel sudah ditugaskan atau status pengiriman tidak valid.
     */
    public Parcel assignToShipment(String parcelId, String shipmentId) throws NotFoundException, ParcelException {
        if (parcelId == null || parcelId.trim().isEmpty() || shipmentId == null || shipmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Parcel dan ID Pengiriman tidak boleh kosong.");
        }

        Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId); //
        if (!parcelOpt.isPresent()) {
            throw new NotFoundException("Parcel", parcelId); //
        }
        Parcel parcel = parcelOpt.get();

        if (parcel.isAssigned()) { //
            throw new ParcelException("Parcel dengan ID " + parcelId + " sudah ditugaskan ke pengiriman lain (ID: " + parcel.getAssociatedShipment().getId() + ")."); //
        }

        Optional<Shipment> shipmentOpt = shipmentRepository.findById(shipmentId); //
        if (!shipmentOpt.isPresent()) {
            throw new NotFoundException("Shipment", shipmentId); //
        }
        Shipment shipment = shipmentOpt.get();

        // Validasi status pengiriman (misalnya, hanya bisa tambah parcel jika statusnya WAITING_CONFIRMATION atau PROCESSING)
        if (shipment.getStatus() != ShipmentStatus.WAITING_CONFIRMATION && shipment.getStatus() != ShipmentStatus.PROCESSING) { //
            throw new ParcelException("Tidak dapat menugaskan parcel ke pengiriman dengan status " + shipment.getStatus() + "."); //
        }

        // Lakukan penugasan
        try {
            shipment.addParcel(parcel); // Ini akan mengatur associatedShipment di parcel juga
        } catch (IllegalArgumentException e) {
            throw new ParcelException("Gagal menambahkan parcel ke pengiriman: " + e.getMessage(), e); //
        }
        
        // Update status parcel menjadi REGISTERED (jika sebelumnya UNREGISTERED) atau status lain yang relevan
        if (parcel.getStatus() == ParcelStatus.UNREGISTERED) { //
             parcel.updateStatus(ParcelStatus.REGISTERED); //
        }
        // Atau bisa jadi status parcel tidak diubah di sini, tergantung alur bisnis

        parcelRepository.save(parcel); //
        shipmentRepository.save(shipment); //

        publishEvent("PARCEL_ASSIGNED_TO_SHIPMENT", parcel); // kirim parcel atau Map berisi parcelId dan shipmentId
        if (notificationService != null) {
            notificationService.sendNotification("Parcel ID " + parcel.getId() + " ditugaskan ke Pengiriman ID " + shipment.getId(), (User) null);
        }
        return parcel;
    }
}