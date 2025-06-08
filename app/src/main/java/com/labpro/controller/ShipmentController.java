package com.labpro.controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap; 
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.labpro.datastore.DataStore; 
import com.labpro.dto.ShipmentDTO;
import com.labpro.exception.CourierException;
import com.labpro.exception.NotFoundException; 
import com.labpro.exception.ShipmentException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.Direction;
import com.labpro.model.enums.ParcelStatus;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
import com.labpro.model.enums.SortOrder;
import com.labpro.model.user.User;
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

    public ShipmentController(ShipmentRepository shipmentRepository, ParcelRepository parcelRepository,
                              CourierRepository courierRepository, ShipmentFactory shipmentFactory,
                              StatusNotifier statusNotifier, ShipmentSearcher<Shipment> shipmentSearcher,
                              EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        if (shipmentRepository == null) throw new IllegalArgumentException("ShipmentRepository tidak boleh null.");
        if (parcelRepository == null) throw new IllegalArgumentException("ParcelRepository tidak boleh null.");
        if (courierRepository == null) throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        if (statusNotifier == null) throw new IllegalArgumentException("StatusNotifier tidak boleh null.");
        if (shipmentSearcher == null) throw new IllegalArgumentException("ShipmentSearcher tidak boleh null.");

        this.shipmentRepository = shipmentRepository;
        this.parcelRepository = parcelRepository;
        this.courierRepository = courierRepository;
        this.shipmentFactory = shipmentFactory; // Bisa null jika akan di-set dari luar atau factory konkret dibuat di createShipment
        this.statusNotifier = statusNotifier;
        this.shipmentSearcher = shipmentSearcher;
        if (this.shipmentRepository != null && this.shipmentSearcher != null) {
             this.shipmentSearcher.setRepository(this.shipmentRepository);
        }
    }
    
    public ShipmentController() {
        super();
        DataStore dataStore = DataStore.getInstance();
        // Cast hasil dari getRepository ke tipe repository spesifik
        this.shipmentRepository = (ShipmentRepository) dataStore.getRepository(Shipment.class);
        this.parcelRepository = (ParcelRepository) dataStore.getRepository(Parcel.class);
        this.courierRepository = (CourierRepository) dataStore.getRepository(Courier.class);
        
        this.statusNotifier = new StatusNotifier();

        if (this.shipmentRepository != null) {
            this.shipmentSearcher = new ShipmentSearcher<>(this.shipmentRepository); 
        } else {
            System.err.println("FATAL ERROR: ShipmentRepository tidak dapat diinisialisasi dari DataStore di ShipmentController. ShipmentSearcher tidak akan berfungsi.");
            // Anda mungkin ingin melempar exception di sini atau menangani kasus di mana searcher adalah null
            // this.shipmentSearcher = new ShipmentSearcher<>(null); // Atau biarkan null dan tangani di metode yang menggunakannya
        }

        if (shipmentRepository != null && courierRepository != null) {
        List<Shipment> allShipments = shipmentRepository.findAll();
        List<Courier> allCouriers = courierRepository.findAll();
        Map<String, Courier> courierMap = allCouriers.stream()
            .collect(Collectors.toMap(Courier::getId, Function.identity()));

        for (Shipment shipment : allShipments) {
            String courierId = shipment.getCourierId();
            if (courierId != null && courierMap.containsKey(courierId)) {
                Courier courier = courierMap.get(courierId);
                courier.assignShipment(shipment); // ← Tambahkan ke list shipment milik Courier
                shipment.assignCourier(courier);  // ← Pastikan shipment juga tahu siapa kurirnya
            }
        }
    }
        // shipmentFactory akan dibuat on-the-fly di createShipment
        this.shipmentFactory = null; 
    }

    // Setters
    public void setShipmentRepository(ShipmentRepository sr) { 
        this.shipmentRepository = sr; 
        if(this.shipmentSearcher!=null && sr != null) this.shipmentSearcher.setRepository(sr); 
    }
    public void setParcelRepository(ParcelRepository pr) { this.parcelRepository = pr; }
    public void setCourierRepository(CourierRepository cr) { this.courierRepository = cr; }
    public void setShipmentFactory(ShipmentFactory sf) { this.shipmentFactory = sf; }
    public void setStatusNotifier(StatusNotifier sn) { this.statusNotifier = sn; }
    public void setShipmentSearcher(ShipmentSearcher<Shipment> ss) { 
        this.shipmentSearcher = ss; 
        if(this.shipmentRepository!=null && ss != null) this.shipmentSearcher.setRepository(this.shipmentRepository); 
    }

    public Shipment createShipment(ShipmentDTO shipmentDTO) throws ValidationException, ShipmentException, NotFoundException {
        if (this.shipmentRepository == null) throw new IllegalStateException("ShipmentRepository belum diinisialisasi.");
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (this.courierRepository == null) throw new IllegalStateException("CourierRepository belum diinisialisasi.");

        if (shipmentDTO == null) {
            throw new ValidationException("ShipmentDTO tidak boleh null.");
        }
        
        ShipmentFactory concreteFactory;
        if (shipmentDTO.type == ShipmentType.DOMESTIC) { 
            concreteFactory = new DomesticShipmentFactory(); 
        } else if (shipmentDTO.type == ShipmentType.INTERNATIONAL) { 
            concreteFactory = new InternationalShipmentFactory(); 
        } else {
            throw new ValidationException("Tipe pengiriman tidak didukung: " + shipmentDTO.type); 
        }

        if (shipmentDTO.destination == null || shipmentDTO.destination.trim().isEmpty()) { 
            throw new ValidationException("Destinasi pengiriman tidak boleh kosong.");
        }
        if (shipmentDTO.type == null) { 
            throw new ValidationException("Tipe pengiriman tidak boleh null.");
        }
        if (shipmentDTO.senderName == null || shipmentDTO.senderName.trim().isEmpty()) { 
            throw new ValidationException("Nama pengirim tidak boleh kosong.");
        }
        if (shipmentDTO.recipientName == null || shipmentDTO.recipientName.trim().isEmpty()) { 
            throw new ValidationException("Nama penerima tidak boleh kosong.");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("destination", shipmentDTO.destination); 
        params.put("senderName", shipmentDTO.senderName); 
        params.put("senderPhone", shipmentDTO.senderPhone); 
        params.put("recipientName", shipmentDTO.recipientName); 
        params.put("recipientPhone", shipmentDTO.recipientPhone);

        if (shipmentDTO.type == ShipmentType.INTERNATIONAL) {
            if (shipmentDTO.shipmentCode == null || shipmentDTO.shipmentCode.trim().isEmpty()) {
                throw new ValidationException("Country Code diperlukan untuk pengiriman internasional.");
            }
            params.put("countryCode", shipmentDTO.shipmentCode); // Gunakan kode dari DTO

            if (shipmentDTO.customInformation != null) {
                params.put("customsInformation", shipmentDTO.customInformation);
            } else {
                throw new ValidationException("Informasi pabean (CustomsInformation) diperlukan untuk pengiriman internasional.");
            }

        } else if (shipmentDTO.type == ShipmentType.DOMESTIC) {
            if (shipmentDTO.shipmentCode == null || shipmentDTO.shipmentCode.trim().isEmpty()) {
                throw new ValidationException("Province Code diperlukan untuk pengiriman domestik.");
            }
            params.put("provinceCode", shipmentDTO.shipmentCode); // Gunakan kode dari DTO
        }
        
        Shipment shipment = concreteFactory.createShipment(shipmentDTO.type, params); 
        if (shipment == null) {
            throw new ShipmentException("Gagal membuat objek pengiriman melalui factory."); 
        }

        if (shipmentDTO.parcelIds != null && !shipmentDTO.parcelIds.isEmpty()) { 
            for (String parcelId : shipmentDTO.parcelIds) { 
                if (parcelId == null || parcelId.trim().isEmpty()) continue; // Lewati ID parcel yang kosong
                Optional<Parcel> parcelOpt = parcelRepository.findById(parcelId); 
                if (parcelOpt.isPresent()) {
                    Parcel parcel = parcelOpt.get();
                    if (parcel.isAssigned() && parcel.getAssociatedShipment() != null) { 
                        throw new ValidationException("Parcel ID " + parcelId + " sudah ditugaskan ke pengiriman lain.");
                    }
                    shipment.addParcel(parcel);
                    parcel.updateStatus(ParcelStatus.REGISTERED);
                    parcelRepository.save(parcel);
                } else {
                    throw new NotFoundException("Parcel", parcelId); 
                }
            }
        }

        if (shipmentDTO.courierId != null && !shipmentDTO.courierId.trim().isEmpty()) { 
            Optional<Courier> courierOpt = courierRepository.findById(shipmentDTO.courierId); 
            if (courierOpt.isPresent()) {
                if (!courierOpt.get().isActive()) { 
                    throw new ValidationException("Kurir dengan ID " + shipmentDTO.courierId + " tidak aktif."); 
                }
                shipment.assignCourier(courierOpt.get()); 
            } else {
                throw new NotFoundException("Courier", shipmentDTO.courierId); 
            }
        }
        
        shipment.validate(); 
        shipmentRepository.save(shipment); 

        if (statusNotifier != null) {
            statusNotifier.notifyObservers(shipment, null, shipment.getStatus()); 
        }
        publishEvent("SHIPMENT_CREATED", shipment);
        if (notificationService != null) {
            notificationService.sendNotification("Pengiriman baru dibuat: ID " + shipment.getId(), (User)null); 
        }
        return shipment;
    }

    public Shipment updateShipment(String id, ShipmentDTO shipmentDTO) throws NotFoundException, ValidationException, ShipmentException {
        if (this.shipmentRepository == null) throw new IllegalStateException("ShipmentRepository belum diinisialisasi.");
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (this.courierRepository == null) throw new IllegalStateException("CourierRepository belum diinisialisasi.");

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk pembaruan.");
        }
        if (shipmentDTO == null) {
            throw new ValidationException("ShipmentDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Shipment> optionalShipment = shipmentRepository.findById(id);
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id);
        }
        Shipment shipment = optionalShipment.get();

        if (shipment.getStatus() == ShipmentStatus.SHIPPED || shipment.getStatus() == ShipmentStatus.ARRIVED || shipment.getStatus() == ShipmentStatus.FAILED) {
            throw new ShipmentException("Pengiriman dengan status " + shipment.getStatus() + " tidak dapat diubah detailnya.");
        }

        boolean updated = false;
        if (shipmentDTO.destination != null && !shipmentDTO.destination.trim().isEmpty() && !shipment.getDestination().equals(shipmentDTO.destination.trim())) {
            shipment.setDestination(shipmentDTO.destination.trim());
            updated = true;
        }
        if (shipmentDTO.senderName != null && !shipmentDTO.senderName.trim().isEmpty() && !shipment.getSenderName().equals(shipmentDTO.senderName.trim())) {
            shipment.setSenderName(shipmentDTO.senderName.trim());
            updated = true;
        }
        if (shipmentDTO.senderPhone != null && !shipmentDTO.senderPhone.trim().isEmpty() && (shipment.getSenderPhone() == null || !shipment.getSenderPhone().equals(shipmentDTO.senderPhone.trim()))) {
            shipment.setSenderPhone(shipmentDTO.senderPhone.trim());
            updated = true;
        }
        if (shipmentDTO.recipientName != null && !shipmentDTO.recipientName.trim().isEmpty() && !shipment.getRecipientName().equals(shipmentDTO.recipientName.trim())) {
            shipment.setRecipientName(shipmentDTO.recipientName.trim());
            updated = true;
        }
        if (shipmentDTO.recipientPhone != null && !shipmentDTO.recipientPhone.trim().isEmpty() && (shipment.getRecipientPhone() == null || !shipment.getRecipientPhone().equals(shipmentDTO.recipientPhone.trim()))) {
            shipment.setRecipientPhone(shipmentDTO.recipientPhone.trim());
            updated = true;
        }
        if (shipmentDTO.courierId != null) {
            if (shipmentDTO.courierId.trim().isEmpty()) {
                if (shipment.getAssignedCourier() != null) {
                    shipment.assignCourier(null);
                    updated = true;
                }
            } else if (shipment.getAssignedCourier() == null || !shipment.getAssignedCourier().getId().equals(shipmentDTO.courierId)) {
                Optional<Courier> courierOpt = courierRepository.findById(shipmentDTO.courierId);
                if (courierOpt.isPresent()) {
                    if (!courierOpt.get().isActive()) {
                        throw new ValidationException("Kurir dengan ID " + shipmentDTO.courierId + " tidak aktif.");
                    }
                    shipment.assignCourier(courierOpt.get());
                    updated = true;
                } else {
                    throw new NotFoundException("Courier", shipmentDTO.courierId);
                }
            }
        }


        if (shipmentDTO.parcelIds != null) {
            List<String> newParcelIds = shipmentDTO.parcelIds.stream().filter(pId -> pId != null && !pId.trim().isEmpty()).collect(Collectors.toList());
            List<String> currentParcelIds = shipment.getParcels().stream().map(Parcel::getId).collect(Collectors.toList());

            for (String newParcelId : newParcelIds) {
                if (!currentParcelIds.contains(newParcelId)) {
                    Optional<Parcel> parcelOpt = parcelRepository.findById(newParcelId);
                    if (parcelOpt.isPresent()) {
                        Parcel parcelToAdd = parcelOpt.get();
                        if (parcelToAdd.isAssigned() && (parcelToAdd.getAssociatedShipment() !=null && !parcelToAdd.getAssociatedShipment().getId().equals(shipment.getId()))) {
                            throw new ValidationException("Parcel ID " + newParcelId + " sudah ditugaskan ke pengiriman lain.");
                        }

                        shipment.addParcel(parcelToAdd);

                        parcelToAdd.updateStatus(ParcelStatus.REGISTERED);
                        parcelRepository.save(parcelToAdd);

                        updated = true;
                    } else {
                        throw new NotFoundException("Parcel", newParcelId);
                    }
                }
            }

            List<Parcel> parcelsToRemove = new ArrayList<>();
            for (Parcel currentParcel : shipment.getParcels()) {
                if (!newParcelIds.contains(currentParcel.getId())) {
                    parcelsToRemove.add(currentParcel);
                }
            }
            for (Parcel parcelToRemove : parcelsToRemove) {
                shipment.removeParcel(parcelToRemove);

                parcelToRemove.updateStatus(ParcelStatus.UNREGISTERED);
                parcelRepository.save(parcelToRemove);

                updated = true;
            }
        }


        if (updated) {
            shipment.validate();
            shipmentRepository.save(shipment);
            publishEvent("SHIPMENT_UPDATED", shipment);
            if (notificationService != null) {
                notificationService.sendNotification("Data pengiriman diperbarui: ID " + shipment.getId(), (User)null);
            }
        }
        return shipment;
    }

    public boolean deleteShipment(String id) throws NotFoundException, ShipmentException {
        if (this.shipmentRepository == null) throw new IllegalStateException("ShipmentRepository belum diinisialisasi.");
        if (this.parcelRepository == null) throw new IllegalStateException("ParcelRepository belum diinisialisasi.");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk penghapusan.");
        }
        Optional<Shipment> optionalShipment = shipmentRepository.findById(id); 
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id); 
        }
        Shipment shipment = optionalShipment.get();

        if (!(shipment.getStatus() == ShipmentStatus.WAITING_CONFIRMATION || shipment.getStatus() == ShipmentStatus.FAILED)) { 
             throw new ShipmentException("Pengiriman dengan status " + shipment.getStatus() + " tidak dapat dihapus."); 
        }

        if (shipment.getParcels() != null) { 
            List<Parcel> parcelsInShipment = new ArrayList<>(shipment.getParcels()); 
            for (Parcel parcel : parcelsInShipment) {
                shipment.removeParcel(parcel); // Ini akan setAssociatedShipment di parcel jadi null
                parcelRepository.save(parcel); // Simpan perubahan pada parcel
            }
        }
        
        boolean deleted = shipmentRepository.delete(id); 
        if (deleted) {
            publishEvent("SHIPMENT_DELETED", id);
            if (notificationService != null) {
                notificationService.sendNotification("Pengiriman dihapus: ID " + id, (User)null);
            }
        }
        return deleted;
    }
    
    public Shipment assignCourier(String shipmentId, String courierId) throws NotFoundException, ShipmentException, CourierException {
        // ---- Inisialisasi dan Validasi Awal (Sudah Baik) ----
        if (this.shipmentRepository == null || this.courierRepository == null) {
            throw new IllegalStateException("Repository belum diinisialisasi.");
        }
        if (shipmentId == null || shipmentId.trim().isEmpty() || courierId == null || courierId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman dan ID Kurir tidak boleh kosong.");
        }

        // ---- Pengambilan Entitas (Disederhanakan dengan orElseThrow) ----
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new NotFoundException("Shipment", shipmentId));

        Courier courier = courierRepository.findById(courierId)
                .orElseThrow(() -> new NotFoundException("Courier", courierId));

        // ---- PERBAIKAN LOGIKA INTI ----

        // 1. Validasi Status Entitas
        // Pastikan pengiriman memang sedang menunggu untuk ditugaskan.
        if (shipment.getStatus() != ShipmentStatus.WAITING_COURIER) {
            throw new ShipmentException("Pengiriman dengan ID " + shipmentId + " tidak dalam status 'menunggu kurir'.");
        }
        // Cek apakah kurir tersedia untuk mengambil tugas baru.
        if (!courier.isAvailable()) { // Asumsikan method isAvailable() sudah ada di model Courier
            throw new CourierException("Kurir " + courier.getName() + " tidak tersedia atau sedang menangani pengiriman lain.");
        }

        // 2. Menjalin Hubungan Dua Arah di Memori
        // Ini hanya memengaruhi objek di runtime, bukan file JSON.
        shipment.assignCourier(courier);  // Mengisi shipment.assignedCourier & shipment.courierId
        courier.assignShipment(shipment); // Menambah shipment ke List<Shipment> di objek courier

        // 3. Memperbarui Status Pengiriman
        // Mengubah status menjadi SHIPPED (atau yang sesuai) dan mencatat log.
        String statusMessage = "Kurir " + courier.getName() + " telah ditugaskan.";
        shipment.updateStatus(ShipmentStatus.SHIPPED, statusMessage);

        // 4. Menyimpan HANYA Perubahan pada Shipment
        // Ini adalah langkah kunci. Hanya file shipments.json yang akan diperbarui dengan courierId baru.
        shipmentRepository.save(shipment);
        // courierRepository.save(courier); // <-- BARIS INI DIHAPUS. Tidak ada perubahan pada couriers.json.

        // 5. Publikasi Event (Opsional, sudah baik)
        publishEvent("SHIPMENT_COURIER_ASSIGNED", shipment);

        return shipment;
    }

    public Shipment updateStatus(String id, ShipmentStatus newStatus, String message) throws NotFoundException, ShipmentException, ValidationException {
        if (this.shipmentRepository == null) throw new IllegalStateException("ShipmentRepository belum diinisialisasi.");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Pengiriman tidak boleh kosong untuk update status.");
        }
        if (newStatus == null) {
            throw new ValidationException("Status baru tidak boleh null.");
        }

        Optional<Shipment> optionalShipment = shipmentRepository.findById(id); 
        if (!optionalShipment.isPresent()) {
            throw new NotFoundException("Shipment", id); 
        }
        Shipment shipment = optionalShipment.get();
        ShipmentStatus oldStatus = shipment.getStatus(); 

        validateStatusTransition(shipment, newStatus);
                                
        shipment.updateStatus(newStatus, message); 

        shipmentRepository.save(shipment); 

        if (statusNotifier != null) {
            statusNotifier.notifyObservers(shipment, oldStatus, newStatus); 
        }
        publishEvent("SHIPMENT_STATUS_UPDATED", shipment);
        if (notificationService != null) {
            notificationService.sendNotification("Status pengiriman ID " + shipment.getId() + " diubah menjadi " + newStatus, (User)null); 
        }
        return shipment;
    }

    public Collection<? extends Shipment> searchShipments(SearchCriteria criteria) { 
        if (this.shipmentSearcher == null) {
             if (this.shipmentRepository != null) { 
                this.shipmentSearcher = new ShipmentSearcher<>(this.shipmentRepository);
            } else {
                 System.err.println("WARN: ShipmentSearcher dan ShipmentRepository is null in searchShipments. Returning empty list.");
                 return Collections.emptyList();
            }
        }
        if (criteria == null) {
             // Jika kriteria null, kembalikan semua pengiriman tanpa filter atau sort, tapi mungkin dengan paginasi default jika ada.
            // Atau, buat SearchCriteria default untuk mengambil semua.
            return this.shipmentSearcher.search(new SearchCriteria(0, Integer.MAX_VALUE)); // Ambil semua, tanpa filter, tanpa sort
        }
        return this.shipmentSearcher.search(criteria); 
    }
    
    public Page<Shipment> getShipmentsPaged(Pageable pageable) {
        System.out.println("here");
        if (this.shipmentSearcher == null) {
            System.out.println("there");
             if (this.shipmentRepository != null) {
                this.shipmentSearcher = new ShipmentSearcher<>(this.shipmentRepository);
            } else {
                 System.err.println("WARN: ShipmentSearcher dan ShipmentRepository is null in getShipmentsPaged. Returning empty page.");
                 return new Page<>(Collections.emptyList(), pageable != null ? pageable.getPage() : 0, pageable != null ? pageable.getSize() : 10, 0L);
            }
        }


        if (pageable == null) {
            System.out.println("hhere");
            pageable = new Pageable(0, 10); // Default
        }

        SearchCriteria criteriaForPageContent = new SearchCriteria(pageable.getPage(), pageable.getSize());
        if (pageable.getSort() != null && pageable.getSort().isSorted()) {
            pageable.getSort().getOrders().forEach(order -> {
                SortOrder sortOrder = (order.getDirection() == Direction.ASC) ? SortOrder.ASC : SortOrder.DESC;
                criteriaForPageContent.addSort(order.getProperty(), sortOrder);
            });
        }
        // TODO: Tambahkan filter dari pageable ke criteriaForPageContent jika Pageable memiliki filter
        System.out.println((this.shipmentRepository.countByStatus(ShipmentStatus.WAITING_COURIER)));

        Collection<? extends Shipment> pagedData = this.shipmentSearcher.search(criteriaForPageContent);
        List<Shipment> pageContent = new ArrayList<>(pagedData);

        // Untuk totalElements, kita perlu search lagi tanpa paginasi tapi dengan filter dan sort yang sama
        SearchCriteria criteriaForTotalCount = new SearchCriteria(0, 0); // size 0 untuk indikasi ambil semua
        if (pageable.getSort() != null && pageable.getSort().isSorted()) {
            pageable.getSort().getOrders().forEach(order -> {
                SortOrder sortOrder = (order.getDirection() == Direction.ASC) ? SortOrder.ASC : SortOrder.DESC;
                criteriaForTotalCount.addSort(order.getProperty(), sortOrder);
            });
        }
        // TODO: Tambahkan filter dari pageable ke criteriaForTotalCount jika Pageable memiliki filter
        
        long totalElements = this.shipmentSearcher.search(criteriaForTotalCount).size();
        
        return new Page<>(pageContent, pageable.getPage(), pageable.getSize(), totalElements);
    }

    public void validateStatusTransition(Shipment shipment, ShipmentStatus newStatus) throws ShipmentException {
        if (shipment == null) {
            throw new IllegalArgumentException("Shipment tidak boleh null untuk validasi transisi status.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status baru tidak boleh null untuk validasi transisi.");
        }
        if (!shipment.canTransitionTo(newStatus)) { 
            throw new ShipmentException("Transisi status dari " + shipment.getStatus() + " ke " + newStatus + " tidak valid untuk pengiriman ID " + shipment.getId()); 
        }
        if (newStatus == ShipmentStatus.SHIPPED && shipment.getAssignedCourier() == null) { 
            throw new ShipmentException("Pengiriman tidak dapat berstatus SHIPPED karena belum ada kurir yang ditugaskan."); 
        }
    }
}