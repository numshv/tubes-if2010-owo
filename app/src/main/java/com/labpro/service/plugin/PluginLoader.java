package com.labpro.service.plugin;

import java.io.File; // Pastikan impor ini ada
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import com.labpro.exception.PluginException;

public class PluginLoader {

    private URLClassLoader classLoader; // Untuk memuat kelas dari JAR

    public PluginLoader() {
        // TODO: Implementasi konstruktor default
        // Kemungkinan tidak banyak yang perlu dilakukan di sini,
        // classLoader akan dibuat per pemanggilan loadPluginFromJar
    }

    /**
     * Memuat sebuah plugin dari file JAR yang diberikan.
     * Metode ini akan menggunakan URLClassLoader untuk memuat kelas dari JAR,
     * kemudian menggunakan reflection untuk mencari kelas yang mengimplementasikan
     * interface Plugin dan membuat instance-nya.
     * @param jarPath Path absolut atau relatif menuju file .jar plugin.
     * @return Instance dari Plugin yang berhasil dimuat.
     * @throws PluginException Jika terjadi kesalahan saat memuat plugin (misal, file tidak ditemukan,
     * tidak ada kelas plugin, atau gagal instansiasi).
     */
    public Plugin loadPluginFromJar(String jarPath) throws PluginException { // Mengubah throws Exception menjadi PluginException
        // TODO: Implementasi metode ini
        // 1. Validasi jarPath.
        File jarFile = new File(jarPath);
        if (!jarFile.exists() || !jarFile.isFile()) {
            throw new PluginException("File JAR tidak ditemukan atau bukan file: " + jarPath, null);
        }

        try {
            // 2. Buat URL dari jarPath.
            URL jarUrl = jarFile.toURI().toURL();

            // 3. Buat URLClassLoader baru dengan URL tersebut dan parent class loader aplikasi.
            // Sebaiknya classLoader menjadi instance variabel agar bisa di-close nantinya jika diperlukan
            this.classLoader = new URLClassLoader(new URL[]{jarUrl}, getClass().getClassLoader());

            // 4. Panggil findPluginClass() untuk mencari kelas plugin di dalam JAR.
            Class<? extends Plugin> pluginClass = findPluginClassInJar(jarFile); // Mengubah nama helper method agar lebih spesifik

            if (pluginClass == null) {
                throw new PluginException("Tidak ada kelas yang mengimplementasikan Plugin ditemukan di JAR: " + jarPath, null);
            }

            // 5. Panggil createPluginInstance() untuk membuat objek plugin.
            // 6. Kembalikan objek plugin.
            return createPluginInstance(pluginClass);

        } catch (MalformedURLException e) {
            throw new PluginException("Path JAR tidak valid: " + jarPath, e);
        } catch (IOException e) {
            throw new PluginException("Error I/O saat membaca JAR: " + jarPath, e);
        } catch (PluginException e) { // Melempar kembali PluginException dari helper
            throw e;
        } catch (Exception e) { // Menangkap exception umum lainnya dari helper atau proses instansiasi
            throw new PluginException("Kesalahan tidak terduga saat memuat plugin dari: " + jarPath, e);
        }
    }

    /**
     * Menutup ClassLoader yang terkait dengan plugin yang dimuat.
     * Ini penting untuk melepaskan file JAR sehingga bisa dihapus atau diperbarui jika perlu,
     * meskipun spesifikasi Anda menyebutkan plugin tidak bisa di-unload kecuali di-reset.
     * Namun, memiliki mekanisme unload yang bersih adalah praktik yang baik.
     */
    public void unloadAllPlugins() throws IOException {
        // TODO: Implementasi metode ini
        if (this.classLoader != null) {
            this.classLoader.close();
            this.classLoader = null; // Reset classLoader setelah ditutup
            System.out.println("Plugin ClassLoader telah ditutup.");
        }
    }

    /**
     * (Private Helper Method)
     * Mencari kelas di dalam file JAR yang merupakan implementasi dari interface Plugin.
     * @param jarFile Objek File yang menunjuk ke file JAR.
     * @return Class yang merupakan implementasi dari Plugin, atau null jika tidak ditemukan.
     * @throws IOException Jika terjadi kesalahan saat membaca JAR.
     * @throws ClassNotFoundException Jika kelas dari JAR tidak dapat dimuat.
     */
    private Class<? extends Plugin> findPluginClassInJar(File jarFile) throws IOException, ClassNotFoundException {
        // TODO: Implementasi metode ini (poin dari findPluginClass lama)
        if (this.classLoader == null) {
            // Ini seharusnya tidak terjadi jika loadPluginFromJar dipanggil lebih dulu
            throw new IllegalStateException("URLClassLoader belum diinisialisasi. Panggil loadPluginFromJar terlebih dahulu.");
        }

        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                    continue;
                }

                // 3. Untuk setiap file .class, konversi nama entry menjadi nama kelas fully qualified.
                String className = entry.getName().substring(0, entry.getName().length() - 6);
                className = className.replace('/', '.');

                // 4. Gunakan classLoader.loadClass(className) untuk memuat kelas.
                Class<?> clazz = classLoader.loadClass(className);

                // 5. Cek apakah kelas tersebut mengimplementasikan Plugin.class (Plugin.class.isAssignableFrom(clazz)).
                if (Plugin.class.isAssignableFrom(clazz) && !clazz.isInterface()) {
                    // 6. Jika ya, kembalikan kelas tersebut.
                    return (Class<? extends Plugin>) clazz;
                }
            }
        }
        return null; // Placeholder, kembalikan null jika tidak ada kelas Plugin yang ditemukan
    }

    /**
     * (Private Helper Method)
     * Membuat instance baru dari kelas plugin yang diberikan.
     * @param pluginClass Kelas plugin yang akan diinstansiasi.
     * @return Instance baru dari plugin.
     * @throws PluginException Jika gagal membuat instance.
     */
    private Plugin createPluginInstance(Class<? extends Plugin> pluginClass) throws PluginException {
        // TODO: Implementasi metode ini
        try {
            // 1. Gunakan pluginClass.getConstructor().newInstance() untuk membuat objek baru.
            // Menggunakan getDeclaredConstructor().newInstance() untuk bisa mengakses konstruktor non-public jika ada,
            // namun lebih aman dan umum menggunakan getConstructor().newInstance() untuk konstruktor public.
            return pluginClass.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            throw new PluginException("Kelas plugin '" + pluginClass.getName() + "' tidak memiliki konstruktor default (tanpa argumen).", e);
        } catch (InstantiationException e) {
            throw new PluginException("Gagal membuat instance dari kelas plugin '" + pluginClass.getName() + "'. Kelas mungkin abstract atau interface.", e);
        } catch (IllegalAccessException e) {
            throw new PluginException("Tidak dapat mengakses konstruktor default dari kelas plugin '" + pluginClass.getName() + "'. Pastikan konstruktornya public.", e);
        } catch (Exception e) { // Menangkap InvocationTargetException dan lainnya
            throw new PluginException("Kesalahan saat membuat instance plugin '" + pluginClass.getName() + "'.", e);
        }
    }
}