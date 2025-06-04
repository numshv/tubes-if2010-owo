package com.labpro.controller;

import java.util.ArrayList;
import java.util.Collections; //
import java.util.Comparator; //
import java.util.List; //
import java.util.Optional;
import java.util.stream.Collectors; //

import com.labpro.dto.CourierDTO;
import com.labpro.exception.CourierException; //
import com.labpro.exception.NotFoundException; //
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.Direction;
import com.labpro.model.user.CourierUser;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.UserRepository;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.Order;
import com.labpro.util.Page; //
import com.labpro.util.Pageable; //
import com.labpro.util.Sort;

public class CourierController extends BaseController {

    private CourierRepository courierRepository; //
    private UserRepository userRepository; //

    /**
     * Konstruktor untuk CourierController.
     * @param courierRepository Repository untuk entitas Courier.
     * @param userRepository Repository untuk entitas User (opsional, bisa null).
     * @param eventBus EventBus instance, diteruskan ke BaseController.
     * @param notificationService NotificationService instance, diteruskan ke BaseController.
     */
    public CourierController(CourierRepository courierRepository, UserRepository userRepository,
                             EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService); 
        
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository cannot be null.");
        }
        this.courierRepository = courierRepository;
        this.userRepository = userRepository; 
    }

    /**
     * Membuat kurir baru berdasarkan data dari DTO.
     * @param courierDTO Data Transfer Object yang berisi informasi kurir baru.
     * @return Objek Courier yang telah dibuat dan disimpan.
     * @throws ValidationException jika data DTO tidak valid atau validasi Courier gagal.
     * @throws CourierException jika terjadi kesalahan spesifik saat pembuatan Courier.
     */
    public Courier createCourier(CourierDTO courierDTO) throws ValidationException, CourierException { //
        if (courierDTO == null) {
            throw new ValidationException("CourierDTO cannot be null.");
        }
        // Validasi field wajib di DTO
        if (courierDTO.name == null || courierDTO.name.trim().isEmpty()) {
            throw new ValidationException("Courier name in DTO cannot be null or empty.");
        }
        if (courierDTO.gender == null) {
            throw new ValidationException("Courier gender in DTO cannot be null.");
        }
        if (courierDTO.birthDate == null) {
            throw new ValidationException("Courier birth date in DTO cannot be null.");
        }

        Courier courier = new Courier(
            courierDTO.name,
            courierDTO.gender,
            courierDTO.birthDate,
            courierDTO.photoPath
        );

        try {
            courier.validate(); 
        } catch (CourierException e) {
            throw new ValidationException("Courier data validation failed: " + e.getUserMessage());
        }

        this.courierRepository.save(courier);
        publishEvent("COURIER_CREATED", courier); 
        return courier;
    }

    /**
     * Memperbarui data kurir yang ada.
     * @param id ID dari kurir yang akan diperbarui.
     * @param courierDTO Data Transfer Object yang berisi informasi pembaruan.
     * @return Objek Courier yang telah diperbarui.
     * @throws NotFoundException jika kurir dengan ID tersebut tidak ditemukan.
     * @throws ValidationException jika data DTO tidak valid atau validasi Courier gagal.
     * @throws CourierException jika terjadi kesalahan spesifik saat pembaruan Courier.
     */
    public Courier updateCourier(String id, CourierDTO courierDTO) throws NotFoundException, ValidationException, CourierException { //
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Courier ID cannot be null or empty for update.");
        }
        if (courierDTO == null) {
            throw new ValidationException("CourierDTO cannot be null for update.");
        }

        Optional<Courier> optionalCourier = this.courierRepository.findById(id);
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id);
        }

        Courier courier = optionalCourier.get();
        boolean updated = false;

        if (courierDTO.name != null && !courierDTO.name.trim().isEmpty() && !courier.getName().equals(courierDTO.name)) {
            courier.setName(courierDTO.name); 
            updated = true;
        }
        if (courierDTO.gender != null && courier.getGender() != courierDTO.gender) {
            courier.setGender(courierDTO.gender); 
            updated = true;
        }
        if (courierDTO.birthDate != null && !courier.getBirthDate().equals(courierDTO.birthDate)) {
            courier.setBirthDate(courierDTO.birthDate); 
            updated = true;
        }
        if (courierDTO.photoPath != null && (courier.getPhotoPath() == null || !courier.getPhotoPath().equals(courierDTO.photoPath))) {
             courier.setPhotoPath(courierDTO.photoPath); 
             updated = true;
        }

        if (updated) {
            try {
                courier.validate();
            } catch (CourierException e) {
                throw new ValidationException("Updated courier data validation failed: " + e.getUserMessage());
            }
            this.courierRepository.save(courier);
            publishEvent("COURIER_UPDATED", courier); 
        }
        return courier;
    }

    /**
     * Melakukan soft delete pada kurir berdasarkan ID.
     * @param id ID dari kurir yang akan di-soft delete.
     * @throws NotFoundException jika kurir dengan ID tersebut tidak ditemukan.
     */
    public void softDeleteCourier(String id) throws NotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Courier ID cannot be null or empty for soft delete.");
        }
        Optional<Courier> optionalCourier = this.courierRepository.findById(id);
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id);
        }

        Courier courier = optionalCourier.get();
        if (courier.isActive()) { 
            courier.softDelete(); 
            this.courierRepository.save(courier); 
            publishEvent("COURIER_DELETED", courier); 
        }
    }
    
    /**
     * Mengambil kurir berdasarkan ID.
     * @param id ID kurir.
     * @return Optional yang berisi Courier jika ditemukan, atau Optional kosong jika tidak.
     */
    public Optional<Courier> getCourierById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return this.courierRepository.findById(id);
    }

    /**
     * Mengambil semua kurir.
     * @param includeInactive Jika true, sertakan kurir yang tidak aktif (telah di-soft delete).
     * Jika false, hanya kembalikan kurir yang aktif.
     * @return Daftar Courier.
     */
    public List<Courier> getAllCouriers(boolean includeInactive) {
        if (includeInactive) {
            return this.courierRepository.findAll();
        } else {
            return this.courierRepository.findAll().stream()
                              .filter(Courier::isActive) 
                              .collect(Collectors.toList());
        }
    }

    /**
     * Mengautentikasi kurir berdasarkan nama (atau username).
     * @param name Nama atau username kurir.
     * @return Optional CourierUser jika autentikasi berhasil.
     */
    public Optional<CourierUser> authenticateCourier(String name) { //
        if (this.userRepository != null && name != null && !name.trim().isEmpty()) {
            Optional<Courier> courierOpt = this.courierRepository.findByName(name); 
            if (courierOpt.isPresent()) {
                // Menggunakan findByUsername (n kecil) dari UserRepository
                List<com.labpro.model.user.User> users = this.userRepository.findByUsername(name); //
                for (com.labpro.model.user.User user : users) {
                    if (user instanceof CourierUser) {
                        CourierUser courierUser = (CourierUser) user;
                        if (courierUser.getCourierProfile() != null && 
                            courierUser.getCourierProfile().getId().equals(courierOpt.get().getId())) {
                            // TODO: Tambahkan validasi kredensial jika ada (misalnya password)
                            // Asumsi jika user ditemukan dan profil kurir cocok, autentikasi berhasil untuk contoh ini
                            if (courierUser.authenticate(name)) { // Atau credentials yang sesuai
                                return Optional.of(courierUser);
                            }
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Mengambil daftar kurir dengan paginasi.
     * @param pageable Informasi paginasi (nomor halaman, ukuran halaman, sorting).
     * @return Halaman (Page) yang berisi daftar Courier.
     */
    public Page<Courier> getCouriersPaged(Pageable pageable) { //
        if (pageable == null) {
            pageable = new Pageable(0, 10); 
        }

        List<Courier> allRelevantCouriers = this.courierRepository.findAll(); 

        Sort sort = pageable.getSort(); 
        if (sort != null && sort.isSorted()) {
            List<Courier> sortedCouriers = new ArrayList<>(allRelevantCouriers); 
            for (Order order : sort.getOrders()) { 
                Comparator<Courier> comparator = null;
                String property = order.getProperty(); 

                if ("name".equalsIgnoreCase(property)) {
                    comparator = Comparator.comparing(Courier::getName, String.CASE_INSENSITIVE_ORDER);
                } else if ("birthDate".equalsIgnoreCase(property)) {
                    comparator = Comparator.comparing(Courier::getBirthDate);
                }
                // Tambahkan properti lain untuk sorting jika perlu

                if (comparator != null) {
                    if (order.getDirection() == Direction.DESC) { 
                        comparator = comparator.reversed();
                    }
                    sortedCouriers.sort(comparator);
                }
            }
            allRelevantCouriers = sortedCouriers;
        }

        int totalElements = allRelevantCouriers.size();
        int pageSize = pageable.getSize(); 
        int pageNumber = pageable.getPage(); 

        if (pageSize <= 0) pageSize = (totalElements > 0 && totalElements < Integer.MAX_VALUE) ? totalElements : 10; 
        if (pageNumber < 0) pageNumber = 0;

        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Courier> pageContent;
        if (startIndex >= totalElements || startIndex < 0) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = allRelevantCouriers.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements);
    }

    /**
     * Mengambil daftar kurir yang tersedia (aktif).
     * @return Daftar Courier yang aktif.
     */
    public List<Courier> getAvailableCouriers() { //
        return this.courierRepository.findActive(); 
    }
}