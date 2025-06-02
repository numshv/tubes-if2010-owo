// package com.labpro.datastore;

// import com.labpro.model.base.Model;
// import com.labpro.model.entity.Courier;
// import com.labpro.repository.BaseRepository;
// import com.labpro.repository.CourierRepository;

// import java.util.HashMap;
// import java.util.Map;

// public class DataStore {

//     // Instance tunggal dari DataStore
//     private static final DataStore instance = new DataStore();

//     // Peta untuk menyimpan semua repository yang terdaftar
//     private final Map<Class<? extends Model>, BaseRepository<? extends Model>> repositories;

//     // Konstruktor privat untuk mencegah pembuatan instance dari luar
//     private DataStore() {
//         this.repositories = new HashMap<>();
//         // Daftarkan semua repository yang ada di sini
//         registerInitialRepositories();
//     }

//     // Metode publik untuk mendapatkan instance tunggal
//     public static DataStore getInstance() {
//         return instance;
//     }

//     private void registerInitialRepositories() {
//         // Membuat adapter JSON khusus untuk Courier
//         JsonDataStoreAdapter<Courier> courierAdapter = new JsonDataStoreAdapter<>(Courier.class);
//         // Membuat repository Courier dengan adapter tersebut
//         CourierRepository courierRepository = new CourierRepository(courierAdapter);
//         // Mendaftarkan repository ke DataStore
//         repositories.put(Courier.class, courierRepository);

//         // TODO: Daftarkan repository lain (Shipment, Parcel) di sini dengan cara yang sama
//     }

//     // Metode untuk mendapatkan repository berdasarkan kelas modelnya
//     @SuppressWarnings("unchecked")
//     public <T extends Model> BaseRepository<T> getRepository(Class<T> entityClass) {
//         BaseRepository<?> repo = repositories.get(entityClass);
//         if (repo == null) {
//             throw new IllegalArgumentException("Repository tidak ditemukan untuk kelas: " + entityClass.getSimpleName());
//         }
//         return (BaseRepository<T>) repo;
//     }
// }