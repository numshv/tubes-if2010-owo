package com.labpro.service.plugin;

import java.io.File; // Pastikan impor ini ada
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.Attributes;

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
    public Plugin loadPluginFromJar(String jarPath) throws PluginException {
        File jarFile = new File(jarPath);
        if (!jarFile.exists() || !jarFile.isFile()) {
            throw new PluginException("File JAR tidak ditemukan atau bukan file: " + jarPath, null);
        }

        try (URLClassLoader classLoader = new URLClassLoader(new URL[]{jarFile.toURI().toURL()}, getClass().getClassLoader())) {
            
            // LOGIKA BARU: BACA MANIFEST UNTUK MENEMUKAN KELAS UTAMA
            Manifest manifest = new JarFile(jarFile).getManifest();
            if (manifest == null) {
                throw new PluginException("Tidak ada MANIFEST.MF di dalam JAR: " + jarPath, null);
            }
            Attributes attributes = manifest.getMainAttributes();
            String mainClassName = attributes.getValue("Main-Class");

            if (mainClassName == null || mainClassName.trim().isEmpty()) {
                throw new PluginException("Atribut 'Main-Class' tidak ditemukan di MANIFEST.MF pada JAR: " + jarPath, null);
            }

            System.out.println("Membaca Main-Class dari manifest: " + mainClassName);
            Class<?> loadedClass = classLoader.loadClass(mainClassName);

            if (Plugin.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                @SuppressWarnings("unchecked")
                Class<? extends Plugin> pluginClass = (Class<? extends Plugin>) loadedClass;
                return createPluginInstance(pluginClass);
            } else {
                throw new PluginException("Kelas utama '" + mainClassName + "' tidak mengimplementasikan interface Plugin.", null);
            }

        } catch (MalformedURLException e) {
            throw new PluginException("Path JAR tidak valid: " + jarPath, e);
        } catch (IOException | ClassNotFoundException e) {
            throw new PluginException("Error saat membaca JAR atau memuat kelas: " + jarPath, e);
        } catch (Exception e) {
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
        try {
            return pluginClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new PluginException("Gagal membuat instance dari kelas plugin '" + pluginClass.getName() + "'.", e);
        }
    }
}