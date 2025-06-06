package com.labpro.service.plugin;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

import com.labpro.exception.PluginException;

/**
 * Bertanggung jawab untuk memuat kelas-kelas plugin dari file .jar eksternal.
 */
public class PluginLoader {

    public List<Plugin> loadPlugins(File pluginDir, PluginContext context) throws PluginException {
        List<Plugin> loadedPlugins = new ArrayList<>();
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            System.err.println("Direktori plugin tidak ditemukan: " + pluginDir.getAbsolutePath());
            return loadedPlugins;
        }

        File[] jarFiles = pluginDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jarFiles == null) return loadedPlugins;

        for (File jarFile : jarFiles) {
            try {
                URL jarUrl = jarFile.toURI().toURL();
                URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, getClass().getClassLoader());
                
                // Dapatkan main class dari manifest JAR
                String mainClassName = getMainClassName(jarFile);
                if (mainClassName == null) {
                    System.err.println("Tidak ada 'Main-Class' di manifest untuk " + jarFile.getName());
                    continue;
                }

                Class<?> pluginClass = Class.forName(mainClassName, true, classLoader);
                
                if (Plugin.class.isAssignableFrom(pluginClass)) {
                    Plugin plugin = (Plugin) pluginClass.getDeclaredConstructor().newInstance();
                    plugin.onLoad(context); // Inisialisasi plugin dengan konteks
                    loadedPlugins.add(plugin);
                    System.out.println("Plugin berhasil dimuat: " + plugin.getName());
                }

            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | java.lang.reflect.InvocationTargetException | java.net.MalformedURLException | NoSuchMethodException e) {
                throw new PluginException("Gagal memuat plugin dari " + jarFile.getName(), e);
            }
        }
        return loadedPlugins;
    }
    
    private String getMainClassName(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            Manifest manifest = jar.getManifest();
            if (manifest != null) {
                return manifest.getMainAttributes().getValue("Main-Class");
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca manifest dari " + jarFile.getName());
        }
        return null;
    }
}
