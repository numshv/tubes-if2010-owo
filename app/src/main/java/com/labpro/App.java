package com.labpro;

import com.labpro.datastore.DataStore;
import com.labpro.exception.DataStoreException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Bagian ini hanya fokus untuk menampilkan UI awal
        Main.initializeDataStore();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/LoginView.fxml"));
        Parent root = loader.load();
        System.out.println(DataStore.getInstance().getRepository(Shipment.class).getEntities().size() + " Shipments loaded.");
        System.out.println(DataStore.getInstance().getRepository(Courier.class).getEntities().size() + " Courier loaded.");
        System.out.println(DataStore.getInstance().getRepository(User.class).getEntities().size() + " User loaded.");
        System.out.println(DataStore.getInstance().getRepository(Parcel.class).getEntities().size() + " Parcel loaded.");

        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setTitle("OWO");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.centerOnScreen();
        
        // --- INI BAGIAN PENTINGNYA ---
        // Menambahkan aksi untuk menyimpan data saat window ditutup
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Menyimpan data sebelum keluar...");
            try {
                Main.loadFormat();
                DataStore.getInstance().save(Main.format);
                System.out.println("Data berhasil disimpan.");
            } catch (DataStoreException e) {
                System.err.println("Gagal menyimpan data saat keluar aplikasi.");
                e.printStackTrace();
            }
        });
        
        primaryStage.show();
    }
    
    // Tidak perlu ada metode main() di sini, tapi jika ada juga tidak masalah.
    // public static void main(String[] args) {
    //     launch(args);
    // }
}
