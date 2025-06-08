# 🚚 OWO

<div align="center">
    <img src="https://github.com/user-attachments/assets/0b08e85a-90ee-4c2d-bb57-2927d73f27bf" alt="Screen" width="500" style="border-radius: 120px;">
    <br>
    <br>
</div>
OWO Logistics adalah aplikasi manajemen logistik yang memungkinkan pengelolalan pengiriman dan pelacakan parsel oleh kurir. Aplikasi ini dirancang untuk memberikan kemudahan dalam mengelola pengiriman secara real-time dan  efisien. Aplikasi ditulis dalam bahasa pemrograman Java dan memanfaatkan JavaFX untuk GUI yang interaktif, serta mendukung instalasi plugin untuk fungsionalitas tambahan dari aplikasi.

---

## 👨‍💻 Authors

<div align="center">
  <table>
    <tr>
      <th>NIM</th>
      <th>Nama</th>
      <th>Github</th>
    </tr>
    <tr>
      <td>13523035</td>
      <td>M. Rayhan Farrukh</td>
      <td><a href="https://github.com/grwna">grwna</a></td>
    </tr>
    <tr>
      <td>13523058</td>
      <td>Noumisyifa Nabila Nareswari</td>
      <td><a href="https://github.com/numshv">numshv</a></td>
    </tr>
    <tr>
      <td>13523096</td>
      <td>Muhammad Edo Raduputu Aprima</td>
      <td><a href="https://github.com/poetoeee">poetoeee</a></td>
    </tr>
    <tr>
      <td>13523106</td>
      <td>Athian Nugraha Muarajuang</td>
      <td><a href="https://github.com/Starath">Starath</a></td>
    </tr>
    <tr>
      <td>13523117</td>
      <td>Ferdin Arsenarendra Purtadi</td>
      <td><a href="https://github.com/Ferdin-Arsenic">Ferdin-Arsenic</a></td>
    </tr>
  </table>
</div>

</body>
</html>

## 📚 Daftar Isi
- [✨ Fitur](#-fitur)
- [🛠️ Prerequisites](#️-prerequisites)
- [🚀 Instalasi dan Menjalankan](#-instalasi-dan-menjalankan)
- [🤔 Common Problems](#-common-problems)
- [🧩 Struktur Program](#-struktur-program)

---

## ✨ Fitur
* **Manajemen Shipment oleh Kurir:** Kurir dapat mengelola shipment lolololool
* **Plugin aplikasi:** Aplikasi dapat menggunakan plugin custom.
* **Multithreading pada Clock:** Aplikasi memiliki jam yang menunjukkan waktu dengan memanfaatkan multithreading
* **Multithreading pada Clock:** Aplikasi memiliki jam yang menunjukkan waktu dengan memanfaatkan multithreading
* **[Tambahkan fitur lain sesuai kebutuhan]**

---

## 🛠️ Prerequisites

> [!NOTE]  
> Sebelum memulai, pastikan Anda telah menginstal beberapa hal berikut:
> - Java Development Kit (JDK) 8 atau lebih tinggi
> - JavaFX SDK 21
> - Apache Maven

---

## 🚀 Instalasi dan Menjalankan

1.  **Clone Repository**
    ```bash
    git clone https://github.com/Labpro-21/if2010-tubes-2-2425-owo.git
    ```
    Setelah di clone, masuk ke direktory `app/` dengan command: `cd app`

2.  **Kompilasi Aplikasi**
    Pertama, jalankan perintah berikut untuk mengunduh dependensi yang diperlukan:
    ```bash
    make setup
    ```
    Jalankan command
    ```bash
    make package
    ```

4.  **Jalankan Aplikasi**
    Setelah aplikasi berhasil dikompilasi, Anda dapat menjalankan aplikasi dengan perintah berikut:
    ```bash
    make run-jar
    ```

---

## 🤔 Common Problems

1. Rendering Issue untuk MacOS Apple Silicon (Development)

> [!TIP]
> Bagi pengguna MacOS Apple Silicon, download JavaFX SKD dengan `arch64`
>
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
   java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -Dprism.order=sw -jar target/owo-logistics-1.0.jar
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