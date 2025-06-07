package com.labpro;

import com.labpro.datastore.DataStore;
import com.labpro.exception.DataStoreException; // Tambahkan import ini
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.UserRepository;

public class Main {
    public static void main(String[] args) {
        initializeDataStore();
        App.main(args);
    }

    private static void initializeDataStore() {
        System.out.println("Initializing DataStore and registering repositories...");
        DataStore dataStore = DataStore.getInstance();

        dataStore.register(Parcel.class, new ParcelRepository());
        dataStore.register(Shipment.class, new ShipmentRepository());
        dataStore.register(Courier.class, new CourierRepository());
        dataStore.register(User.class, new UserRepository());
        
        System.out.println("All repositories have been registered successfully.");

        try {
            System.out.println("Loading data from JSON files...");
            dataStore.load("json");
            System.out.println("Data successfully loaded from JSON.");
        } catch (DataStoreException e) {
            System.err.println("Failed to load data from JSON files. Check file paths and content.");
            e.printStackTrace();
        }
    }
}