package com.labpro.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.datastore.DataStore;
import com.labpro.dto.CourierDTO;
import com.labpro.exception.AuthenticationException;
import com.labpro.exception.CourierException;
import com.labpro.exception.NotFoundException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.enums.Direction;
import com.labpro.model.user.CourierUser;
import com.labpro.model.user.User;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.UserRepository; // Pastikan UserRepository ada dan benar
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;
import com.labpro.util.Order;
import com.labpro.util.Page;
import com.labpro.util.Pageable;
import com.labpro.util.Sort;

public class CourierController extends BaseController {

    private CourierRepository courierRepository;
    private UserRepository userRepository;

    public CourierController(CourierRepository courierRepository, UserRepository userRepository,
                             EventBus eventBus, NotificationService notificationService) {
        super(eventBus, notificationService);
        
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        }
        this.courierRepository = courierRepository;
        this.userRepository = userRepository;
    }
    
    public CourierController() {
        super();
        DataStore dataStore = DataStore.getInstance();
        // Cast hasil dari getRepository ke tipe repository spesifik
        this.courierRepository = (CourierRepository) dataStore.getRepository(Courier.class);
        this.userRepository = (UserRepository) dataStore.getRepository(User.class); 

        if (this.courierRepository == null) {
            System.err.println("FATAL ERROR: CourierRepository tidak dapat diinisialisasi dari DataStore di CourierController. Pastikan adapter telah diregistrasi.");
            // Pertimbangkan untuk melempar IllegalStateException jika repository adalah krusial
            // throw new IllegalStateException("CourierRepository tidak dapat diinisialisasi.");
        }
        if (this.userRepository == null) {
            System.err.println("FATAL ERROR: UserRepository tidak dapat diinisialisasi dari DataStore di CourierController. Pastikan adapter telah diregistrasi.");
            // throw new IllegalStateException("UserRepository tidak dapat diinisialisasi.");
        }
    }

    // Setters
    public void setCourierRepository(CourierRepository courierRepository) {
        if (courierRepository == null) {
            throw new IllegalArgumentException("CourierRepository tidak boleh null.");
        }
        this.courierRepository = courierRepository;
    }

    public void setUserRepository(UserRepository userRepository) {
        // userRepository bisa null jika tidak semua operasi membutuhkannya,
        // tapi jika selalu dibutuhkan, tambahkan null check.
        this.userRepository = userRepository;
    }

    // di dalam kelas CourierController

    public Courier createCourier(CourierDTO courierDTO) throws ValidationException, CourierException {
        // Validasi awal pada DTO (jika ada)
        if (courierDTO.name == null || courierDTO.name.trim().isEmpty()) {
            throw new ValidationException("Nama kurir tidak boleh kosong.");
        }
        if (courierDTO.username == null || courierDTO.username.trim().isEmpty()) {
            throw new ValidationException("Username tidak boleh kosong.");
        }
        // ... validasi DTO lainnya jika perlu ...

        // Membuat objek Courier dan User baru
        Courier newCourier = new Courier(
            courierDTO.name,
            courierDTO.gender,
            courierDTO.birthDate,
            courierDTO.photoPath,
            courierDTO.nomorTelepon
        );

        CourierUser newUser = new CourierUser(courierDTO.username, newCourier);
        newCourier.setUser(newUser);

        // ================================================================
        //         TAMBAHKAN BARIS PENTING INI DI SINI
        // ================================================================
        newCourier.setNomorTelepon(courierDTO.nomorTelepon);

        // Panggil validasi setelah SEMUA data di-set
        newCourier.validate();

        this.courierRepository.save(newCourier);
        this.userRepository.save(newUser);

        // Publish event
        publishEvent("COURIER_CREATED", newCourier);

        return newCourier;
    }

    public Courier updateCourier(String id, CourierDTO courierDTO) throws NotFoundException, ValidationException, CourierException {
        if (this.courierRepository == null) throw new IllegalStateException("CourierRepository belum diinisialisasi.");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Kurir tidak boleh kosong untuk pembaruan.");
        }
        if (courierDTO == null) {
            throw new ValidationException("CourierDTO tidak boleh null untuk pembaruan.");
        }

        Optional<Courier> optionalCourier = this.courierRepository.findById(id);
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id);
        }

        Courier courier = optionalCourier.get();
        boolean updated = false;

        if (courierDTO.name != null && !courierDTO.name.trim().isEmpty() && !courier.getName().equals(courierDTO.name.trim())) {
            courier.setName(courierDTO.name.trim());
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
        if (courierDTO.photoPath != null) {
            if (courier.getPhotoPath() == null || !courier.getPhotoPath().equals(courierDTO.photoPath.trim())) {
                 courier.setPhotoPath(courierDTO.photoPath.trim());
                 updated = true;
            }
        } else { 
            if (courier.getPhotoPath() != null) {
                courier.setPhotoPath(null);
                updated = true;
            }
        }

        if (updated) {
            courier.validate();
            this.courierRepository.save(courier);
            publishEvent("COURIER_UPDATED", courier);
            if (notificationService != null) {
                notificationService.sendNotification("Data kurir diperbarui: " + courier.getName(), (User) null);
            }
        }
        return courier;
    }

    public void softDeleteCourier(String id) throws NotFoundException {
        if (this.courierRepository == null) throw new IllegalStateException("CourierRepository belum diinisialisasi.");

        Optional<Courier> optionalCourier = this.courierRepository.findById(id);
        if (!optionalCourier.isPresent()) {
            throw new NotFoundException("Courier", id);
        }

        Courier courier = optionalCourier.get();
        if (courier.isActive()) {
            // Panggil metode softDelete dari entitas Courier
            courier.softDelete();

            // Simpan perubahan ke repository
            this.courierRepository.save(courier);

            publishEvent("COURIER_SOFT_DELETED", courier);
        }
    }
    
    public Optional<Courier> getCourierById(String id) {
        if (this.courierRepository == null) { System.err.println("WARN: CourierRepository is null in getCourierById"); return Optional.empty(); }
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return this.courierRepository.findById(id);
    }

    public List<Courier> getAllCouriers(boolean includeInactive) {
        if (this.courierRepository == null) { System.err.println("WARN: CourierRepository is null in getAllCouriers"); return Collections.emptyList(); }
        List<Courier> all = this.courierRepository.findAll();
        if (includeInactive) {
            return all;
        } else {
            return all.stream()
                      .filter(Courier::isActive)
                      .filter(c -> c.getDeletedAt() == null)
                      .collect(Collectors.toList());
        }
    }

    public Optional<CourierUser> authenticateCourier(String name) throws AuthenticationException {
        if (this.userRepository == null) throw new IllegalStateException("UserRepository belum diinisialisasi.");
        if (name == null || name.trim().isEmpty()) {
            throw new AuthenticationException("Nama kurir tidak boleh kosong untuk autentikasi.");
        }
        // userRepository null check sudah ada di atas

        Optional<User> userOpt = this.userRepository.authenticate(name, name);

        if (userOpt.isPresent() && userOpt.get() instanceof CourierUser) {
            CourierUser courierUser = (CourierUser) userOpt.get();
            if (courierUser.getCourierProfile() != null && courierUser.getCourierProfile().isActive()) {
                 if (courierUser.isActive()) {
                    publishEvent("COURIER_AUTH_SUCCESS", courierUser);
                    return Optional.of(courierUser);
                } else {
                    throw new AuthenticationException("Akun pengguna kurir '" + name + "' tidak aktif.");
                }
            } else {
                throw new AuthenticationException("Profil kurir untuk '" + name + "' tidak aktif atau tidak terhubung.");
            }
        }
        return Optional.empty();
    }

    public Page<Courier> getCouriersPaged(Pageable pageable) {
        if (this.courierRepository == null) { 
            System.err.println("WARN: CourierRepository is null in getCouriersPaged. Returning empty page.");
            return new Page<>(Collections.emptyList(), pageable != null ? pageable.getPage() : 0, pageable != null ? pageable.getSize() : 10, 0L);
        }
        if (pageable == null) {
            pageable = new Pageable(0, 10); 
        }

        List<Courier> allCouriers = this.courierRepository.findAll();

        Sort sort = pageable.getSort();
        if (sort != null && sort.isSorted()) {
            List<Courier> sortedCouriers = new ArrayList<>(allCouriers);
            for (Order order : sort.getOrders()) {
                Comparator<Courier> comparator = null;
                String property = order.getProperty();

                switch (property.toLowerCase()) {
                    case "name":
                        comparator = Comparator.comparing(Courier::getName, String.CASE_INSENSITIVE_ORDER);
                        break;
                    case "birthdate":
                        comparator = Comparator.comparing(Courier::getBirthDate, Comparator.nullsLast(LocalDate::compareTo));
                        break;
                    case "isactive":
                        comparator = Comparator.comparing(Courier::isActive);
                        break;
                }

                if (comparator != null) {
                    if (order.getDirection() == Direction.DESC) {
                        comparator = comparator.reversed();
                    }
                    try { // Tambahkan try-catch untuk mengatasi potensi error saat sorting jika data tidak konsisten
                        sortedCouriers.sort(comparator);
                    } catch (Exception e) {
                        System.err.println("Error sorting couriers by " + property + ": " + e.getMessage());
                        // Lanjutkan tanpa sorting jika error
                    }
                }
            }
            allCouriers = sortedCouriers;
        }

        int totalElements = allCouriers.size();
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
            pageContent = allCouriers.subList(startIndex, endIndex);
        }
        
        return new Page<>(pageContent, pageNumber, pageSize, totalElements);
    }

    public List<Courier> getAvailableCouriers() {
        if (this.courierRepository == null) { System.err.println("WARN: CourierRepository is null in getAvailableCouriers"); return Collections.emptyList(); }
        return this.courierRepository.findActive();
    }
}