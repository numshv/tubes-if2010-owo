# 🚚 Logistics Program

A brief but informative paragraph about your logistics application. Describe its main purpose, who it's for (e.g., small businesses, personal use), and what key problems it solves.

---

## 📚 Table of Contents
- [✨ Features](#-features)
- [🛠️ Prerequisites](#️-prerequisites)
- [🚀 Installation](#-installation)
- [▶️ How to Run](#️-how-to-run)
- [🧪 Running Tests](#-running-tests)
- [🤔 Common Problems](#-common-problems)
- [🧩 Program Structure](#-program-structure)

---

## ✨ Features
* **[Feature 1]:** [Brief description of the feature, e.g., "Real-time package tracking from origin to destination."]
* **[Feature 2]:** [Brief description of the feature, e.g., "Automated courier assignment based on availability and location."]
* **[Feature 3]:** [Brief description of the feature, e.g., "User-friendly dashboard for managing shipments and viewing analytics."]
* **[Add more features as needed]**

---

## 🛠️ Prerequisites
Before you begin, ensure you have the following installed:
* Java Development Kit (JDK) 8 or higher
* JavaFX SDK 21
* Apache Maven

---

## 🚀 Installation

1.  **Download JavaFX SDK**
    Execute the following command inside the `app/` directory to download the required JavaFX SDK.
    ```bash
    curl -L "[https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip](https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip)" -o javafx-sdk.zip
    ```

2.  **Unzip JavaFX SDK**
    Extract the downloaded file.
    ```bash
    unzip javafx-sdk.zip
    ```

3.  **Set JavaFX Path Variable**
    Create an environment variable that points to the JavaFX libraries.
    ```bash
    export PATH_TO_FX="$PWD/javafx-sdk-21.0.2/lib"
    ```

4.  **Compile the Application**
    Use Maven to build the runnable `.jar` file.
    ```bash
    mvn package
    ```
    The output JAR file will be located in the `target/` directory.

---

## ▶️ How to Run
Once the application is compiled, run the JAR file with the following command:
```bash
java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.fxml -jar target/your-app-name-1.0.jar