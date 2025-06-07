# 🚚 OWO

Paragraf singkat namun informatif tentang aplikasi logistik Anda. Jelaskan tujuan utamanya, untuk siapa aplikasi ini (misalnya, bisnis kecil, penggunaan pribadi), dan masalah utama apa yang dipecahkannya.

---

## 📚 Daftar Isi
- [✨ Fitur](#-fitur)
- [🛠️ Prerequisites](#️-prerequisites)
- [🚀 Instalasi](#-instalasi)
- [▶️ Cara Menjalankan](#️-cara-menjalankan)
- [🤔 Common Problems](#-common-problems)
- [🧩 Struktur Program](#-struktur-program)

---

## ✨ Fitur
* **[Fitur 1]:** [Deskripsi singkat fitur, contoh: "Pelacakan paket secara *real-time* dari asal hingga tujuan."]
* **[Fitur 2]:** [Deskripsi singkat fitur, contoh: "Penugasan kurir otomatis berdasarkan ketersediaan dan lokasi."]
* **[Fitur 3]:** [Deskripsi singkat fitur, contoh: "Dasbor yang mudah digunakan untuk mengelola pengiriman dan melihat analitik."]
* **[Tambahkan fitur lain sesuai kebutuhan]**

---

## 🛠️ Prerequisites

> [!NOTE]  
> Sebelum memulai, pastikan Anda telah menginstal beberapa hal berikut:
> - Java Development Kit (JDK) 8 atau lebih tinggi
> - JavaFX SDK 21
> - Apache Maven

---

## 🚀 Instalasi

1.  **Unduh JavaFX SDK**
    Jalankan perintah berikut di dalam direktori `app/` untuk mengunduh JavaFX SDK yang diperlukan.
    ```bash
    curl -L "[https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip](https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip)" -o javafx-sdk.zip
    ```

2.  **Unzip JavaFX SDK**
    Ekstrak file yang telah diunduh.
    ```bash
    unzip javafx-sdk.zip
    ```

3.  **Atur Variabel Path untuk JavaFX**
    Buat variabel lingkungan yang mengarah ke *library* JavaFX.
    ```bash
    export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"
    ```

4.  **Kompilasi Aplikasi**
    Gunakan Maven untuk membuat file `.jar` yang dapat dijalankan.
    ```bash
    mvn package
    ```
    File JAR hasil kompilasi akan berada di direktori `target/`.

---

## ▶️ Cara Menjalankan
Setelah aplikasi berhasil dikompilasi, jalankan file JAR dengan perintah berikut:
```bash
java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -jar target/owo-logistics-1.0.jar
```

## 🤔 Common Problems

1. Rendering Issue untuk MacOS Apple Silicon (Development)

   Seharusnya ini tidak terjadi karena seharusnya menggunakan lingkungan Linux, tetapi jika kalian ada yang memakai MacOS untuk development (tidak disarankan), ini beberapa fix yang bisa dilakukan, download JavaFX SDK dengan `arch64`.

   **Cek arsitektur sistem:**
   ```bash
   <!-- Cek apakah sistem menggunakan ARM architecture (Apple Silicon) -->
   uname -m
   ```

   ```bash
   <!-- Download JavaFX SDK untuk Apple Silicon (M1/M2/M3) -->
   curl -L "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_osx-aarch64_bin-sdk.zip" -o javafx-sdk.zip

   <!-- Unzip file -->
   unzip javafx-sdk.zip

   <!-- Set path -->
   export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"

   <!-- Jalankan aplikasi dengan tambahan flag berikut -->
   java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -jar target/courier-app-1.0-SNAPSHOT.jar
   ```

## 🧩 Struktur Program
```
.
└── app
    ├── src
    │   ├── main
    │   │   ├── data
    │   │   ├── java
    │   │   │   └── com
    │   │   │       └── labpro
    │   │   │           ├── controller
    │   │   │           ├── datastore
    │   │   │           ├── dto
    │   │   │           ├── exception
    │   │   │           ├── model
    │   │   │           │   ├── base
    │   │   │           │   ├── entity
    │   │   │           │   ├── enums
    │   │   │           │   └── user
    │   │   │           ├── repository
    │   │   │           ├── service
    │   │   │           │   ├── factory
    │   │   │           │   ├── notification
    │   │   │           │   ├── plugin
    │   │   │           │   ├── shipping
    │   │   │           │   └── threading
    │   │   │           ├── util
    │   │   │           └── view
    │   │   │               ├── auth
    │   │   │               ├── base
    │   │   │               ├── courier
    │   │   │               ├── main
    │   │   │               ├── parcel
    │   │   │               ├── settings
    │   │   │               └── shipment
    │   │   └── resources
    │   │       ├── assets
    │   │       ├── css
    │   │       └── fxml
    │   │           ├── auth
    │   │           ├── components
    │   │           ├── confirmation
    │   │           ├── courier
    │   │           ├── main
    │   │           ├── parcel
    │   │           ├── settings
    │   │           └── shipment
    │   └── test
    │       └── java
    │           └── com
    │               └── labpro
    │                   └── model
    │                       ├── entity
    │                       ├── enums
    │                       └── user
    └── target
        ├── classes
        │   ├── assets
        │   ├── com
        │   │   └── labpro
        │   │       ├── controller
        │   │       ├── datastore
        │   │       ├── dto
        │   │       ├── exception
        │   │       ├── model
        │   │       │   ├── base
        │   │       │   ├── entity
        │   │       │   ├── enums
        │   │       │   └── user
        │   │       ├── repository
        │   │       ├── service
        │   │       │   ├── factory
        │   │       │   ├── notification
        │   │       │   ├── plugin
        │   │       │   ├── shipping
        │   │       │   └── threading
        │   │       ├── util
        │   │       └── view
        │   │           ├── auth
        │   │           ├── base
        │   │           ├── courier
        │   │           ├── main
        │   │           ├── parcel
        │   │           ├── settings
        │   │           └── shipment
        │   ├── css
        │   └── fxml
        │       ├── auth
        │       ├── components
        │       ├── confirmation
        │       ├── courier
        │       ├── main
        │       ├── parcel
        │       ├── settings
        │       └── shipment
        ├── generated-sources
        │   └── annotations
        ├── maven-status
        │   └── maven-compiler-plugin
        │       └── compile
        │           └── default-compile
        └── test-classes
            └── com
                └── labpro
                    └── model
                        ├── entity
                        ├── enums
                        └── user

106 directories
```
