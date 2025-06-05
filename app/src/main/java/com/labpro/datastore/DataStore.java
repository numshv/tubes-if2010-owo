package com.labpro.datastore;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList; // Ditambahkan untuk inisialisasi list kosong pada repository
import java.io.File;
import com.labpro.model.base.Model;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;
import com.labpro.repository.BaseRepository;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.UserRepository;
import com.labpro.exception.DataStoreException;

public class DataStore {

    private static final DataStore instance = new DataStore();
    private Map<Class<? extends Model>, DataStoreAdapter<? extends Model>> adapters;
    private Map<Class<? extends Model>, BaseRepository<? extends Model>> repositories; // Untuk menyimpan instance repository
    private String basePath = "data/"; // Path default, bisa diubah
    private String defaultFormat = "json";

    private DataStore() {
        this.adapters = new HashMap<>();
        this.repositories = new HashMap<>();
        // Inisialisasi path default yang lebih aman
        File dataDir = new File(basePath);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
    }

    public static DataStore getInstance() {
        return instance;
    }

    @SuppressWarnings("unchecked")
    public <T extends Model> void registerAdapter(Class<T> entityClass, DataStoreAdapter<T> adapter) {
        this.adapters.put(entityClass, adapter);
        // Saat adapter diregistrasi, kita juga bisa langsung membuat dan menyimpan instance repository-nya.
        // Ini mengasumsikan bahwa BaseRepository memiliki metode setAll.
        // Jika tidak, kita perlu menangani inisialisasi data repository saat loadAll.
        BaseRepository<T> repository;
        List<T> initialEmptyList = new ArrayList<>(); // List kosong awal untuk repository

        if (entityClass.equals(Courier.class)) {
            repository = (BaseRepository<T>) new CourierRepository((DataStoreAdapter<Courier>) adapter, (List<Courier>) initialEmptyList);
        } else if (entityClass.equals(Parcel.class)) {
            repository = (BaseRepository<T>) new ParcelRepository((DataStoreAdapter<Parcel>) adapter, (List<Parcel>) initialEmptyList);
        } else if (entityClass.equals(Shipment.class)) {
            repository = (BaseRepository<T>) new ShipmentRepository((DataStoreAdapter<Shipment>) adapter, (List<Shipment>) initialEmptyList);
        } else if (entityClass.equals(User.class)) {
            repository = (BaseRepository<T>) new UserRepository((DataStoreAdapter<User>) adapter, (List<User>) initialEmptyList);
        } else {
            System.err.println("Peringatan: Tidak ada konstruktor repository spesifik yang cocok untuk " + entityClass.getSimpleName() + " saat registrasi adapter.");
            // Untuk tipe generik yang tidak diketahui secara spesifik, mungkin perlu pendekatan lain atau error.
            // Untuk sementara, kita tidak akan membuat repository jika tidak ada case yang cocok.
            return;
        }
        this.repositories.put(entityClass, repository);
    }


    @SuppressWarnings("unchecked")
    public void loadAll() throws DataStoreException {
        System.out.println("Memuat semua data dari datastore...");
        if (adapters.isEmpty()) {
            System.out.println("Tidak ada adapter yang terdaftar. Tidak ada data untuk dimuat.");
            return;
        }
        for (Map.Entry<Class<? extends Model>, DataStoreAdapter<? extends Model>> entry : adapters.entrySet()) {
            Class<Model> entityClass = (Class<Model>) entry.getKey();
            DataStoreAdapter<Model> adapter = (DataStoreAdapter<Model>) entry.getValue();
            
            String filePath = basePath + entityClass.getSimpleName().toLowerCase() + "." + adapter.getFormat();
            System.out.println("Mencoba memuat: " + filePath + " untuk " + entityClass.getSimpleName());

            try {
                List<Model> data = adapter.read(filePath); // Ini sudah throws DataStoreException jika gagal
                if (data != null) {
                    BaseRepository<Model> repository = getRepository(entityClass);
                    if (repository != null) {
                        // Asumsi BaseRepository memiliki metode setAll(List<T> items)
                        // Jika tidak, ini akan menjadi error kompilasi.
                        // Anda perlu menambahkan metode ini ke BaseRepository.java
                        repository.setAll(data); 
                        System.out.println("Memuat " + data.size() + " item ke " + entityClass.getSimpleName() + " Repository.");
                    } else {
                        System.err.println("Peringatan: Tidak ada repository ditemukan atau terdaftar untuk " + entityClass.getSimpleName() + " saat loadAll.");
                    }
                }
            } catch (DataStoreException e) {
                System.err.println("Gagal memuat data untuk " + entityClass.getSimpleName() + " dari " + filePath + ": " + e.getMessage());
                // Lanjutkan memuat entitas lain, atau throw exception tergantung kebutuhan
            }
        }
        System.out.println("Semua data selesai dimuat.");
    }

    @SuppressWarnings("unchecked")
    public void saveAll() throws DataStoreException {
        System.out.println("Menyimpan semua data ke datastore...");
        if (adapters.isEmpty()) {
            System.out.println("Tidak ada adapter yang terdaftar. Tidak ada data untuk disimpan.");
            return;
        }
        for (Map.Entry<Class<? extends Model>, DataStoreAdapter<? extends Model>> entry : adapters.entrySet()) {
            Class<Model> entityClass = (Class<Model>) entry.getKey();
            DataStoreAdapter<Model> adapter = (DataStoreAdapter<Model>) entry.getValue();
            
            String filePath = basePath + entityClass.getSimpleName().toLowerCase() + "." + adapter.getFormat();
             System.out.println("Mencoba menyimpan: " + filePath + " untuk " + entityClass.getSimpleName());

            BaseRepository<Model> repository = getRepository(entityClass);
            if (repository != null) {
                try {
                    List<Model> dataToSave = repository.findAll(); 
                    if (adapter.validateData(dataToSave)) { 
                        adapter.write(filePath, dataToSave);
                        System.out.println(dataToSave.size() + " item dari " + entityClass.getSimpleName() + " disimpan ke " + filePath);
                    } else {
                        System.err.println("Data tidak valid untuk " + entityClass.getSimpleName() + ", tidak disimpan.");
                    }
                } catch (DataStoreException e) { // Tangkap DataStoreException dari adapter.write
                     System.err.println("Gagal menyimpan data untuk " + entityClass.getSimpleName() + " ke " + filePath + ": " + e.getMessage());
                }
            } else {
                 System.err.println("Peringatan: Tidak ada repository ditemukan atau terdaftar untuk " + entityClass.getSimpleName() + " untuk disimpan.");
            }
        }
        System.out.println("Semua data selesai disimpan.");
    }
    
    @SuppressWarnings("unchecked")
    public <T extends Model> BaseRepository<T> getRepository(Class<T> entityClass) {
        // Mengambil repository yang sudah dibuat saat registrasi adapter
        BaseRepository<T> repo = (BaseRepository<T>) this.repositories.get(entityClass);
        if (repo == null) {
            // Jika repository belum ada (misalnya adapter diregistrasi tanpa otomatis membuat repo,
            // atau adapter belum diregistrasi sama sekali), coba buat di sini atau log error.
            // Ini memerlukan adapter untuk sudah terdaftar.
            DataStoreAdapter<T> adapter = (DataStoreAdapter<T>) this.adapters.get(entityClass);
            if (adapter != null) {
                 List<T> initialEmptyList = new ArrayList<>();
                if (entityClass.equals(Courier.class)) {
                    repo = (BaseRepository<T>) new CourierRepository((DataStoreAdapter<Courier>) adapter, (List<Courier>) initialEmptyList);
                } else if (entityClass.equals(Parcel.class)) {
                    repo = (BaseRepository<T>) new ParcelRepository((DataStoreAdapter<Parcel>) adapter, (List<Parcel>) initialEmptyList);
                } else if (entityClass.equals(Shipment.class)) {
                    repo = (BaseRepository<T>) new ShipmentRepository((DataStoreAdapter<Shipment>) adapter, (List<Shipment>) initialEmptyList);
                } else if (entityClass.equals(User.class)) {
                    repo = (BaseRepository<T>) new UserRepository((DataStoreAdapter<User>) adapter, (List<User>) initialEmptyList);
                }
                if (repo != null) {
                    this.repositories.put(entityClass, repo);
                } else {
                     System.err.println("Peringatan: Tidak dapat membuat instance repository untuk " + entityClass.getName() + " di getRepository.");
                }
            } else {
                 System.err.println("Peringatan: Tidak ada adapter yang terdaftar untuk " + entityClass.getName() + ", tidak dapat membuat repository.");
            }
        }
        return repo;
    }

    public void setBasePath(String path) {
        if (path != null && !path.trim().isEmpty()) {
            this.basePath = path.trim();
            if (!this.basePath.endsWith(File.separator)) {
                this.basePath += File.separator;
            }
            // Buat direktori jika belum ada
            File dataDir = new File(this.basePath);
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
        } else {
            System.err.println("Base path tidak valid, menggunakan path default.");
        }
    }
    
    public String getBasePath() {
        return this.basePath;
    }

    public void setDefaultFormat(String format) { // Mengganti nama method setFormat menjadi setDefaultFormat
        if ("json".equalsIgnoreCase(format) || "xml".equalsIgnoreCase(format)) {
            this.defaultFormat = format.toLowerCase();
        } else {
            System.err.println("Format default tidak valid, harus 'json' atau 'xml'. Menggunakan default saat ini: " + this.defaultFormat);
        }
    }

    public String getDefaultFormat() { // Mengganti nama method getFormat menjadi getDefaultFormat
        return this.defaultFormat;
    }
}