package com.labpro.controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap; //
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.dto.ShipmentDTO;
import com.labpro.exception.NotFoundException; //
import com.labpro.exception.ShipmentException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.Direction;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
import com.labpro.model.enums.SortOrder; // Import SortOrder
import com.labpro.model.user.User;   // Import Direction
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.SearchCriteria;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.ShipmentSearcher;
import com.labpro.service.factory.DomesticShipmentFactory;
import com.labpro.service.factory.InternationalShipmentFactory;
import com.labpro.service.factory.ShipmentFactory;
import com.labpro.service.notification.NotificationService;
import com.labpro.service.notification.StatusNotifier;
import com.labpro.util.EventBus;
import com.labpro.util.Page;
import com.labpro.util.Pageable;


public class ShipmentController extends BaseController {

    private ShipmentRepository shipmentRepository;
    private ParcelRepository parcelRepository;
    private CourierRepository courierRepository;
    private ShipmentFactory shipmentFactory;
    private StatusNotifier statusNotifier;
    private ShipmentSearcher<Shipment> shipmentSearcher;

    // Konstruktor untuk injeksi dependensi
    public ShipmentController(ShipmentRepository shipmentRepository, ParcelRepository parcelRepository,
                              CourierRepository courierRepository, ShipmentFactory shipmentFactory,
                              StatusNotifier statusNotifier, ShipmentSearcher<Shipment> shipmentSearcher,
                              EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        if (shipmentRepository == null) throw new IllegalArgumentException("ShipmentRepository tidak boleh null.");
        if (parcelRepository == null) throw new IllegalArgumentException("ParcelRepository tidak boleh null.");
        if (courierRepository == null) throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        if (shipmentFactory == null) throw new IllegalArgumentException("ShipmentFactory tidak boleh null.");
        if (statusNotifier == null) throw new IllegalArgumentException("StatusNotifier tidak boleh null.");
        if (shipmentSearcher == null) throw new IllegalArgumentException("ShipmentSearcher tidak boleh null.");

        this.shipmentRepository = shipmentRepository;
        this.parcelRepository = parcelRepository;
        this.courierRepository = courierRepository;
        this.shipmentFactory = shipmentFactory;
        this.statusNotifier = statusNotifier;
        this.shipmentSearcher = shipmentSearcher;
        this.shipmentSearcher.setRepository(this.shipmentRepository);
    }
    
    public ShipmentController() {
        super();
        this.shipmentRepository = new ShipmentRepository();
        this.parcelRepository = new ParcelRepository();
        this.courierRepository = new CourierRepository();
        this.shipmentFactory = null; 
        this.statusNotifier = new StatusNotifier();
        this.shipmentSearcher = new ShipmentSearcher<>(); //
        this.shipmentSearcher.setRepository(this.shipmentRepository);
    }

    // Setters
    public void setShipmentRepository(ShipmentRepository sr) { this.shipmentRepository = sr; if(this.shipmentSearcher!=null) this.shipmentSearcher.setRepository(sr); }
    public void setParcelRepository(ParcelRepository pr) { this.parcelRepository = pr; }
    public void setCourierRepository(CourierRepository cr) { this.courierRepository = cr; }
    public void setShipmentFactory(ShipmentFactory sf) { this.shipmentFactory = sf; }
    public void setStatusNotifier(StatusNotifier sn) { this.statusNotifier = sn; }
    public void setShipmentSearcher(ShipmentSearcher<Shipment> ss) { this.shipmentSearcher = ss; if(this.shipmentRepository!=null) this.shipmentSearcher.setRepository(this.shipmentRepository); }

    public Shipment createShipment(ShipmentDTO shipmentDTO) throws ValidationException, ShipmentException, NotFoundException {
        if (shipmentDTO == null) {
            throw new ValidationException("ShipmentDTO tidak boleh null.");
        }
        if (shipmentFactory == null) {
            throw new IllegalStateException("ShipmentFactory tidak terinisialisasi di ShipmentController.");
        }

        if (shipmentDTO.destination == null || shipmentDTO.destination.trim().isEmpty()) { //
            throw new ValidationException("Destinasi pengiriman tidak boleh kosong.");
        }
        if (shipmentDTO.type == null) { //
            throw new ValidationException("Tipe pengiriman tidak boleh null.");
        }
        if (shipmentDTO.senderName == null || shipmentDTO.senderName.trim().isEmpty()) { //
            throw new ValidationException("Nama pengirim tidak boleh kosong.");
        }
        if (shipmentDTO.recipientName == null || shipmentDTO.recipientName.trim().isEmpty()) { //
            throw new ValidationException("Nama penerima tidak boleh kosong.");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("destination", shipmentDTO.destination); //
        params.put("senderName", shipmentDTO.senderName); //
        params.put("senderPhone", shipmentDTO.senderPhone); //
        params.put("recipientName", shipmentDTO.recipientName); //
        params.put("recipientPhone", shipmentDTO.recipientPhone); //
        
        if (shipmentDTO.type == ShipmentType.INTERNATIONAL) { //
            if (shipmentDTO.customInformation != null) { //
                params.put("customsInformation", shipmentDTO.customInformation); //
                // Anda mungkin perlu menambahkan countryCode ke params jika factory membutuhkannya
                // params.put("countryCode", shipmentDTO.getCountryCode()); // Jika ada di DTO
            } else {
                throw new ValidationException("Informasi pabean (CustomsInformation) diperlukan untuk pengiriman internasional.");
            }
        }
        // Untuk DOMESTIC, mungkin perlu provinceCode
        // else if (shipmentDTO.type == ShipmentType.DOMESTIC) {
        // params.put("provinceCode", shipmentDTO.getProvinceCode()); // Jika ada di DTO
        // }


        ShipmentFactory concreteFactory;
        if (shipmentDTO.type == ShipmentType.DOMESTIC) { //
            concreteFactory = new DomesticShipmentFactory(); //
        } else if (shipmentDTO.type == ShipmentType.INTERNATIONAL) { //
            concreteFactory = new InternationalShipmentFactory(); //
        } else {
            throw new ValidationException("Tipe pengiriman tidak didukung: " + shipmentDTO.type); //
        }
        
        Shipment shipment = concreteFactory.createShipment(shipmentDTO.type, params); //
        if (shipment == null) {
            throw new ShipmentException("Gagal membuat objek pengiriman melalui factory."); //
        }

        if (shipmentDTO.parcelIds != null && !shipmentDTO.parcelIds.isEmpty()) { //
            for (String parcelId : shipmentDTO.parcelIds) { //
                Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId); //
                if (parcelOpt.isPresent()) {
                    Parcel parcel = parcelOpt.get();
                    if (parcel.isAssigned()) { //
                        throw new ValidationException("Parcel ID " + parcelId + " sudah ditugaskan ke pengiriman lain.");
                    }
                    shipment.addParcel(parcel); //
                } else {
                    throw new NotFoundException("Parcel", parcelId); //
                }
            }
        }

        if (shipmentDTO.courierId != null && !shipmentDTO.courierId.trim().isEmpty()) { //
            Optional<Courier> courierOpt = courierRepository.findById(shipmentDTO.courierId); //
            if (courierOpt.isPresent()) {
                if (!courierOpt.get().isActive()) { //
                    throw new ValidationException("Kurir dengan ID " + shipmentDTO.courierId + " tidak aktif."); //
                }
                shipment.assignCourier(courierOpt.get()); //
            } else {
                throw new NotFoundException("Courier", shipmentDTO.courierId); //
            }
        }
        
        shipment.validate(); //
        shipmentRepository.save(shipment); //

        if (statusNotifier != null) {
            statusNotifier.notifyObservers(shipment, null, shipment.getStatus()); //
        }
        publishEvent("SHIPMENT_CREATED", shipment);
        if (notificationService != null) {
            notificationService.sendNotification("Pengiriman baru dibuat: ID " + shipment.getId(), (User)null); //
        }
        return shipment;
    }

    public Shipment updateShipment(String id, ShipmentDTO shipmentDTO) throws NotFoundException, ValidationException, ShipmentException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk pembaruan.");
        }
        if (shipmentDTO == null) {
            throw new ValidationException("ShipmentDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Shipment> optionalShipment = shipmentRepository.findById(id); //
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id); //
        }
        Shipment shipment = optionalShipment.get();

        if (shipment.getStatus() == ShipmentStatus.SHIPPED || shipment.getStatus() == ShipmentStatus.ARRIVED || shipment.getStatus() == ShipmentStatus.FAILED) { //
            throw new ShipmentException("Pengiriman dengan status " + shipment.getStatus() + " tidak dapat diubah detailnya."); //
        }

        boolean updated = false;
        if (shipmentDTO.destination != null && !shipmentDTO.destination.trim().isEmpty() && !shipment.getDestination().equals(shipmentDTO.destination.trim())) { //
            shipment.setDestination(shipmentDTO.destination.trim()); //
            updated = true;
        }
        if (shipmentDTO.senderName != null && !shipmentDTO.senderName.trim().isEmpty() && !shipment.getSenderName().equals(shipmentDTO.senderName.trim())) { //
            shipment.setSenderName(shipmentDTO.senderName.trim()); //
            updated = true;
        }
         if (shipmentDTO.senderPhone != null && !shipmentDTO.senderPhone.trim().isEmpty() && !shipment.getSenderPhone().equals(shipmentDTO.senderPhone.trim())) { //
            shipment.setSenderPhone(shipmentDTO.senderPhone.trim()); //
            updated = true;
        }
        if (shipmentDTO.recipientName != null && !shipmentDTO.recipientName.trim().isEmpty() && !shipment.getRecipientName().equals(shipmentDTO.recipientName.trim())) { //
            shipment.setRecipientName(shipmentDTO.recipientName.trim()); //
            updated = true;
        }
        if (shipmentDTO.recipientPhone != null && !shipmentDTO.recipientPhone.trim().isEmpty() && !shipment.getRecipientPhone().equals(shipmentDTO.recipientPhone.trim())) { //
            shipment.setRecipientPhone(shipmentDTO.recipientPhone.trim()); //
            updated = true;
        }

        if (shipmentDTO.courierId != null) { //
            if (shipmentDTO.courierId.trim().isEmpty()) { 
                if (shipment.getAssignedCourier() != null) { //
                    shipment.assignCourier(null); //
                    updated = true;
                }
            } else if (shipment.getAssignedCourier() == null || !shipment.getAssignedCourier().getId().equals(shipmentDTO.courierId)) { //
                Optional<Courier> courierOpt = courierRepository.findById(shipmentDTO.courierId); //
                if (courierOpt.isPresent()) {
                     if (!courierOpt.get().isActive()) { //
                        throw new ValidationException("Kurir dengan ID " + shipmentDTO.courierId + " tidak aktif."); //
                    }
                    shipment.assignCourier(courierOpt.get()); //
                    updated = true;
                } else {
                    throw new NotFoundException("Courier", shipmentDTO.courierId); //
                }
            }
        }

        if (shipmentDTO.parcelIds != null) { //
            List<String> newParcelIds = shipmentDTO.parcelIds.stream().filter(pId -> pId != null && !pId.trim().isEmpty()).collect(Collectors.toList()); //
            List<String> currentParcelIds = shipment.getParcels().stream().map(Parcel::getId).collect(Collectors.toList()); //

            for (String newParcelId : newParcelIds) {
                if (!currentParcelIds.contains(newParcelId)) {
                    Optional<Parcel> parcelOpt = parcelRepository.findById(newParcelId); //
                    if (parcelOpt.isPresent()) {
                        Parcel parcelToAdd = parcelOpt.get();
                        if (parcelToAdd.isAssigned() && !parcelToAdd.getAssociatedShipment().getId().equals(shipment.getId())) { //
                             throw new ValidationException("Parcel ID " + newParcelId + " sudah ditugaskan ke pengiriman lain.");
                        }
                        shipment.addParcel(parcelToAdd); //
                        updated = true;
                    } else {
                        throw new NotFoundException("Parcel", newParcelId); //
                    }
                }
            }
            List<Parcel> parcelsToRemove = new ArrayList<>();
            for (Parcel currentParcel : shipment.getParcels()) { //
                if (!newParcelIds.contains(currentParcel.getId())) { //
                    parcelsToRemove.add(currentParcel);
                }
            }
            for (Parcel parcelToRemove : parcelsToRemove) {
                shipment.removeParcel(parcelToRemove); //
                updated = true;
            }
        }


        if (updated) {
            shipment.validate(); //
            shipmentRepository.save(shipment); //
            publishEvent("SHIPMENT_UPDATED", shipment);
            if (notificationService != null) {
                notificationService.sendNotification("Data pengiriman diperbarui: ID " + shipment.getId(), (User)null); //
            }
        }
        return shipment;
    }

    public boolean deleteShipment(String id) throws NotFoundException, ShipmentException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk penghapusan.");
        }
        Optional<Shipment> optionalShipment = shipmentRepository.findById(id); //
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id); //
        }
        Shipment shipment = optionalShipment.get();

        if (!(shipment.getStatus() == ShipmentStatus.WAITING_CONFIRMATION || shipment.getStatus() == ShipmentStatus.FAILED)) { //
             throw new ShipmentException("Pengiriman dengan status " + shipment.getStatus() + " tidak dapat dihapus."); //
        }

        if (shipment.getParcels() != null) { //
            List<Parcel> parcelsInShipment = new ArrayList<>(shipment.getParcels()); //
            for (Parcel parcel : parcelsInShipment) {
                shipment.removeParcel(parcel); //
                parcelRepository.save(parcel); //
            }
        }
        
        boolean deleted = shipmentRepository.delete(id); //
        if (deleted) {
            publishEvent("SHIPMENT_DELETED", id);
            if (notificationService != null) {
                notificationService.sendNotification("Pengiriman dihapus: ID " + id, (User)null);
            }
        }
        return deleted;
    }

    public Shipment assignCourier(String shipmentId, String courierId) throws NotFoundException, ShipmentException {
        if (shipmentId == null || shipmentId.trim().isEmpty() || courierId == null || courierId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman dan ID Kurir tidak boleh kosong.");
        }

        Optional<Shipment> optionalShipment = shipmentRepository.findById(shipmentId); //
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", shipmentId); //
        }
        Shipment shipment = optionalShipment.get();

        Optional<Courier> optionalCourier = courierRepository.findById(courierId); //
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", courierId); //
        }
        Courier courier = optionalCourier.get();

        if (!courier.isActive()) { //
            throw new ShipmentException("Kurir dengan ID " + courierId + " tidak aktif."); //
        }
        
        if (shipment.getStatus() != ShipmentStatus.PROCESSING && shipment.getStatus() != ShipmentStatus.WAITING_COURIER) { //
            // throw new ShipmentException("Tidak dapat menugaskan kurir ke pengiriman dengan status " + shipment.getStatus());
        }


        ShipmentStatus oldStatus = shipment.getStatus(); //
        shipment.assignCourier(courier); //
        
        if (oldStatus == ShipmentStatus.PROCESSING && shipment.getStatus() == ShipmentStatus.PROCESSING) { //
             if (shipment.canTransitionTo(ShipmentStatus.WAITING_COURIER)) { //
                // String updatedBy = UserSession.getInstance().getCurrentUser().map(User::getUsername).orElse("SYSTEM"); //
                shipment.updateStatus(ShipmentStatus.WAITING_COURIER, "Kurir " + courier.getName() + " ditugaskan."); //
                if (statusNotifier != null) {
                    statusNotifier.notifyObservers(shipment, oldStatus, shipment.getStatus()); //
                }
             }
        }


        shipmentRepository.save(shipment); //
        publishEvent("SHIPMENT_COURIER_ASSIGNED", shipment);
        if (notificationService != null) {
            notificationService.sendNotification("Kurir " + courier.getName() + " ditugaskan ke pengiriman ID " + shipment.getId(), (User)null); //
        }
        return shipment;
    }

    public Shipment updateStatus(String id, ShipmentStatus newStatus, String message) throws NotFoundException, ShipmentException, ValidationException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk update status.");
        }
        if (newStatus == null) {
            throw new ValidationException("Status baru tidak boleh null.");
        }

        Optional<Shipment> optionalShipment = shipmentRepository.findById(id); //
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id); //
        }
        Shipment shipment = optionalShipment.get();
        ShipmentStatus oldStatus = shipment.getStatus(); //

        validateStatusTransition(shipment, newStatus);

        // String updatedBy = UserSession.getInstance().getCurrentUser() //
        //                         .map(User::getUsername) //
        //                         .orElse("SYSTEM"); 
                                
        shipment.updateStatus(newStatus, message); //

        shipmentRepository.save(shipment); //

        if (statusNotifier != null) {
            statusNotifier.notifyObservers(shipment, oldStatus, newStatus); //
        }
        publishEvent("SHIPMENT_STATUS_UPDATED", shipment);
        if (notificationService != null) {
            notificationService.sendNotification("Status pengiriman ID " + shipment.getId() + " diubah menjadi " + newStatus, (User)null); //
        }
        return shipment;
    }

    public Collection<? extends Shipment> searchShipments(SearchCriteria criteria) { //
        if (criteria == null) {
            return Collections.emptyList();
        }
        if (shipmentSearcher == null) {
            throw new IllegalStateException("ShipmentSearcher tidak terinisialisasi.");
        }
        return shipmentSearcher.search(criteria); //
    }

    public Page<Shipment> getShipmentsPaged(Pageable pageable) {
        if (pageable == null) {
            pageable = new Pageable(0, 10); // Default
        }

        SearchCriteria criteria = new SearchCriteria(pageable.getPage(), pageable.getSize()); //
        if (pageable.getSort() != null && pageable.getSort().isSorted()) { //
            pageable.getSort().getOrders().forEach(order -> { //
                // Konversi Direction ke SortOrder
                SortOrder sortOrder;
                if (order.getDirection() == Direction.ASC) { //
                    sortOrder = SortOrder.ASC;
                } else {
                    sortOrder = SortOrder.DESC;
                }
                criteria.addSort(order.getProperty(), sortOrder); //
            });
        }
        
        // Asumsi SearchCriteria juga bisa menerima filter lain jika ada di Pageable
        // Jika Pageable memiliki Map<String, Object> untuk filter:
        // if (pageable.getFilters() != null) { // Asumsi ada metode getFilters()
        //     pageable.getFilters().forEach(criteria::addCriteria);
        // }

        // Menggunakan ShipmentSearcher untuk mendapatkan data yang sudah difilter, disortir, dan dipaginasi.
        // ShipmentSearcher.search() seharusnya mengembalikan Collection yang sudah dipaginasi jika
        // page dan size di SearchCriteria > 0.
        // Jika ShipmentSearcher.search() tidak menangani paginasi secara internal,
        // kita perlu paginasi manual setelah mendapatkan hasil search.
        
        // Untuk saat ini, asumsikan ShipmentSearcher tidak melakukan paginasi, hanya filter dan sort.
        // Kita akan melakukan paginasi manual di sini.
        
        // Buat SearchCriteria untuk mengambil SEMUA data yang cocok (tanpa paginasi dari searcher)
        SearchCriteria fullSearchCriteria = new SearchCriteria(0,0); // page 0, size 0 (atau Integer.MAX_VALUE) untuk semua
        if (pageable.getSort() != null && pageable.getSort().isSorted()) { //
             pageable.getSort().getOrders().forEach(order -> { //
                SortOrder sortOrder = (order.getDirection() == Direction.ASC) ? SortOrder.ASC : SortOrder.DESC; //
                fullSearchCriteria.addSort(order.getProperty(), sortOrder); //
            });
        }
        // Tambahkan filter lain ke fullSearchCriteria jika ada

        Collection<? extends Shipment> allMatchingShipmentsCollection = searchShipments(fullSearchCriteria);
        List<Shipment> allMatchingShipments = new ArrayList<>(allMatchingShipmentsCollection);


        int totalElements = allMatchingShipments.size();
        int pageSize = pageable.getSize(); //
        int pageNumber = pageable.getPage(); //

        if (pageSize <= 0) pageSize = (totalElements > 0 && totalElements < Integer.MAX_VALUE) ? totalElements : 10;
        if (pageNumber < 0) pageNumber = 0;

        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Shipment> pageContent;
        if (startIndex >= totalElements || startIndex < 0) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = allMatchingShipments.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements); //
    }

    public void validateStatusTransition(Shipment shipment, ShipmentStatus newStatus) throws ShipmentException {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment tidak boleh null untuk validasi transisi status.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status baru tidak boleh null untuk validasi transisi.");
        }
        if (!shipment.canTransitionTo(newStatus)) { //
            throw new ShipmentException("Transisi status dari " + shipment.getStatus() + " ke " + newStatus + " tidak valid untuk pengiriman ID " + shipment.getId()); //
        }
        if (newStatus == ShipmentStatus.SHIPPED && shipment.getAssignedCourier() == null) { //
            throw new ShipmentException("Pengiriman tidak dapat berstatus SHIPPED karena belum ada kurir yang ditugaskan."); //
        }
    }
}
