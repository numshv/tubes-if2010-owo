package com.labpro.controller;

import java.time.LocalDate; // untuk Comparator birthDate
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.dto.CourierDTO;
import com.labpro.exception.AuthenticationException; // Ditambahkan untuk authenticateCourier
import com.labpro.exception.CourierException;
import com.labpro.exception.NotFoundException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.Direction;
import com.labpro.model.user.CourierUser;
import com.labpro.model.user.User; // Diperlukan untuk notifikasi
import com.labpro.repository.CourierRepository;
import com.labpro.repository.UserRepository;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.Order;
import com.labpro.util.Page;
import com.labpro.util.Pageable;
import com.labpro.util.Sort;

public class CourierController extends BaseController {

    private CourierRepository courierRepository;
    private UserRepository userRepository; // Untuk autentikasi kurir

    /**
     * Konstruktor untuk CourierController.
     * @param courierRepository Repository untuk entitas Courier.
     * @param userRepository Repository untuk entitas User.
     * @param eventBus EventBus instance.
     * @param notificationService NotificationService instance.
     */
    public CourierController(CourierRepository courierRepository, UserRepository userRepository,
                             EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        }
        this.courierRepository = courierRepository;
        this.userRepository = userRepository; // userRepository bisa null jika authenticateCourier tidak digunakan
    }
    
    // Konstruktor Default
    public CourierController() {
        super();
        this.courierRepository = new CourierRepository(); // Contoh
        this.userRepository = new UserRepository(); // Contoh
    }

    // Setters
    public void setCourierRepository(CourierRepository courierRepository) {
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        }
        this.courierRepository = courierRepository;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Membuat kurir baru.
     * @param courierDTO DTO dengan data kurir.
     * @return Courier yang baru dibuat.
     * @throws ValidationException jika data tidak valid.
     * @throws CourierException jika ada error spesifik kurir.
     */
    public Courier createCourier(CourierDTO courierDTO) throws ValidationException, CourierException {
        if (courierDTO == null) {
            throw new ValidationException("CourierDTO tidak boleh null.");
        }
        if (courierDTO.name == null || courierDTO.name.trim().isEmpty()) { //
            throw new ValidationException("Nama kurir pada DTO tidak boleh kosong.");
        }
        if (courierDTO.gender == null) { //
            throw new ValidationException("Gender kurir pada DTO tidak boleh null.");
        }
        if (courierDTO.birthDate == null) { //
            throw new ValidationException("Tanggal lahir kurir pada DTO tidak boleh null.");
        }

        Courier courier = new Courier(
            courierDTO.name,
            courierDTO.gender,
            courierDTO.birthDate,
            courierDTO.photoPath //
        );
        // Konstruktor Courier sudah memanggil validate()

        this.courierRepository.save(courier); //
        publishEvent("COURIER_CREATED", courier);
        if (notificationService != null) {
             notificationService.sendNotification("Kurir baru dibuat: " + courier.getName(), (User) null);
        }
        return courier;
    }

    /**
     * Memperbarui data kurir.
     * @param id ID kurir yang akan diperbarui.
     * @param courierDTO DTO dengan data baru.
     * @return Courier yang telah diperbarui.
     * @throws NotFoundException jika kurir tidak ditemukan.
     * @throws ValidationException jika data tidak valid.
     * @throws CourierException jika ada error spesifik kurir.
     */
    public Courier updateCourier(String id, CourierDTO courierDTO) throws NotFoundException, ValidationException, CourierException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Kurir tidak boleh kosong untuk pembaruan.");
        }
        if (courierDTO == null) {
            throw new ValidationException("CourierDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Courier> optionalCourier = this.courierRepository.findById(id); //
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id); //
        }

        Courier courier = optionalCourier.get();
        boolean updated = false;

        if (courierDTO.name != null && !courierDTO.name.trim().isEmpty() && !courier.getName().equals(courierDTO.name.trim())) { //
            courier.setName(courierDTO.name.trim()); //
            updated = true;
        }
        if (courierDTO.gender != null && courier.getGender() != courierDTO.gender) { //
            courier.setGender(courierDTO.gender); //
            updated = true;
        }
        if (courierDTO.birthDate != null && !courier.getBirthDate().equals(courierDTO.birthDate)) { //
            courier.setBirthDate(courierDTO.birthDate); //
            updated = true;
        }
        if (courierDTO.photoPath != null) { //
            if (courier.getPhotoPath() == null || !courier.getPhotoPath().equals(courierDTO.photoPath.trim())) {
                 courier.setPhotoPath(courierDTO.photoPath.trim()); //
                 updated = true;
            }
        } else { // Jika DTO photoPath null, berarti ingin menghapus photoPath
            if (courier.getPhotoPath() != null) {
                courier.setPhotoPath(null); //
                updated = true;
            }
        }

        if (updated) {
            courier.validate(); //
            this.courierRepository.save(courier); //
            publishEvent("COURIER_UPDATED", courier);
            if (notificationService != null) {
                notificationService.sendNotification("Data kurir diperbarui: " + courier.getName(), (User) null);
            }
        }
        return courier;
    }

    /**
     * Melakukan soft delete pada kurir.
     * @param id ID kurir.
     * @throws NotFoundException jika kurir tidak ditemukan.
     */
    public void softDeleteCourier(String id) throws NotFoundException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Kurir tidak boleh kosong untuk soft delete.");
        }
        Optional<Courier> optionalCourier = this.courierRepository.findById(id); //
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id); //
        }

        Courier courier = optionalCourier.get();
        if (courier.isActive()) { //
            courier.softDelete(); //
            this.courierRepository.save(courier); //
            publishEvent("COURIER_SOFT_DELETED", courier);
            if (notificationService != null) {
                notificationService.sendNotification("Kurir di-soft delete: " + courier.getName(), (User) null);
            }
        }
    }
    
    public Optional<Courier> getCourierById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return this.courierRepository.findById(id); //
    }

    public List<Courier> getAllCouriers(boolean includeInactive) {
        List<Courier> all = this.courierRepository.findAll(); //
        if (includeInactive) {
            return all;
        } else {
            return all.stream()
                      .filter(Courier::isActive) //
                      .filter(c -> c.getDeletedAt() == null) // Memastikan tidak soft-deleted
                      .collect(Collectors.toList());
        }
    }

    /**
     * Mengautentikasi kurir berdasarkan nama.
     * @param name Nama kurir (diasumsikan username).
     * @return Optional CourierUser jika autentikasi berhasil.
     * @throws AuthenticationException jika autentikasi gagal.
     */
    public Optional<CourierUser> authenticateCourier(String name) throws AuthenticationException {
        if (name == null || name.trim().isEmpty()) {
            throw new AuthenticationException("Nama kurir tidak boleh kosong untuk autentikasi.");
        }
        if (this.userRepository == null) {
            throw new IllegalStateException("UserRepository tidak dikonfigurasi untuk autentikasi kurir.");
        }

        Optional<User> userOpt = this.userRepository.authenticate(name, name); // Menggunakan nama sebagai kredensial

        if (userOpt.isPresent() && userOpt.get() instanceof CourierUser) {
            CourierUser courierUser = (CourierUser) userOpt.get();
            if (courierUser.getCourierProfile() != null && courierUser.getCourierProfile().isActive()) { //
                 if (courierUser.isActive()) { //
                    publishEvent("COURIER_AUTH_SUCCESS", courierUser);
                    return Optional.of(courierUser);
                } else {
                    throw new AuthenticationException("Akun pengguna kurir '" + name + "' tidak aktif.");
                }
            } else {
                throw new AuthenticationException("Profil kurir untuk '" + name + "' tidak aktif atau tidak terhubung.");
            }
        }
        return Optional.empty(); // Gagal autentikasi atau bukan CourierUser
    }

    /**
     * Mendapatkan daftar kurir dengan paginasi.
     * @param pageable Informasi paginasi.
     * @return Halaman (Page) yang berisi Courier.
     */
    public Page<Courier> getCouriersPaged(Pageable pageable) {
        if (pageable == null) {
            pageable = new Pageable(0, 10); // Default jika null
        }

        List<Courier> allCouriers = this.courierRepository.findAll(); //
                                                                    // Anda mungkin ingin memfilter hanya yang aktif di sini
                                                                    // tergantung kebutuhan view (misal, hanya kurir aktif untuk tugas)
                                                                    // Jika untuk manajemen admin, semua kurir (termasuk non-aktif) mungkin relevan.
                                                                    // Untuk contoh ini, kita ambil semua lalu biarkan view memfilter jika perlu.

        Sort sort = pageable.getSort(); //
        if (sort != null && sort.isSorted()) { //
            List<Courier> sortedCouriers = new ArrayList<>(allCouriers);
            for (Order order : sort.getOrders()) { //
                Comparator<Courier> comparator = null;
                String property = order.getProperty(); //

                switch (property.toLowerCase()) {
                    case "name":
                        comparator = Comparator.comparing(Courier::getName, String.CASE_INSENSITIVE_ORDER); //
                        break;
                    case "birthdate":
                        comparator = Comparator.comparing(Courier::getBirthDate, Comparator.nullsLast(LocalDate::compareTo)); //
                        break;
                    case "isactive":
                        comparator = Comparator.comparing(Courier::isActive); //
                        break;
                    // Tambahkan case lain jika perlu
                }

                if (comparator != null) {
                    if (order.getDirection() == Direction.DESC) { //
                        comparator = comparator.reversed();
                    }
                    sortedCouriers.sort(comparator);
                }
            }
            allCouriers = sortedCouriers;
        }

        int totalElements = allCouriers.size();
        int pageSize = pageable.getSize(); //
        int pageNumber = pageable.getPage(); //

        if (pageSize <= 0) pageSize = (totalElements > 0) ? totalElements : 10;
        if (pageNumber < 0) pageNumber = 0;

        int startIndex = pageNumber * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalElements);

        List<Courier> pageContent;
        if (startIndex >= totalElements) {
            pageContent = Collections.emptyList();
        } else {
            pageContent = allCouriers.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements); //
    }

    /**
     * Mendapatkan daftar kurir yang aktif.
     * @return List Courier yang aktif.
     */
    public List<Courier> getAvailableCouriers() {
        return this.courierRepository.findActive(); //
    }
}