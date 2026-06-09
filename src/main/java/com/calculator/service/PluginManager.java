package com.calculator.service;

import com.calculator.model.CalculatorOperation;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class PluginManager {

    private static PluginManager instance;

    private final String pluginsDirectory;
    private final Map<String, CalculatorOperation> importedPlugins = new ConcurrentHashMap<>();

    private PluginManager(String pluginsDirectory) {
        this.pluginsDirectory = pluginsDirectory;
    }

    public static synchronized PluginManager getInstance(String pluginsDirectory) {
        if (instance == null) {
            instance = new PluginManager(pluginsDirectory);
        }
        return instance;
    }

    public static synchronized PluginManager getInstance() {
        return instance;
    }

    public List<String> getAvailablePlugins() {
        List<String> available = new ArrayList<>();
        File dir = new File(pluginsDirectory);

        if (!dir.exists() || !dir.isDirectory()) {
            return available;
        }

        File[] jarFiles = dir.listFiles((d, name) -> name.endsWith(".jar"));
        if (jarFiles != null) {
            for (File jar : jarFiles) {
                String name = jar.getName().replace(".jar", "");
                available.add(name);
            }
        }

        Collections.sort(available);
        return available;
    }

    public boolean importPlugin(String pluginName) {
        if (importedPlugins.containsKey(pluginName)) {
            return true;
        }

        File jarFile = new File(pluginsDirectory, pluginName + ".jar");
        if (!jarFile.exists()) {
            return false;
        }

        try {
            URL jarUrl = jarFile.toURI().toURL();
            try (URLClassLoader classLoader = new URLClassLoader(
                    new URL[]{jarUrl}, this.getClass().getClassLoader())) {
                JarFile jar = new JarFile(jarFile);
                Enumeration<JarEntry> entries = jar.entries();

                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (entry.getName().endsWith(".class")) {
                        String className = entry.getName()
                                .replace("/", ".")
                                .replace(".class", "");

                        try {
                            Class<?> clazz = classLoader.loadClass(className);
                            if (CalculatorOperation.class.isAssignableFrom(clazz)
                                    && !clazz.isInterface()) {
                                CalculatorOperation operation =
                                        (CalculatorOperation) clazz.getDeclaredConstructor().newInstance();
                                importedPlugins.put(pluginName, operation);
                                jar.close();
                                return true;
                            }
                        } catch (Exception e) {
                        }
                    }
                }

                jar.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public Map<String, CalculatorOperation> getImportedPlugins() {
        return Collections.unmodifiableMap(importedPlugins);
    }

    public boolean isImported(String pluginName) {
        return importedPlugins.containsKey(pluginName);
    }

    public String getPluginsDirectory() {
        return pluginsDirectory;
    }

    public Double executePlugin(String pluginName, double operand) {
        CalculatorOperation op = importedPlugins.get(pluginName);
        if (op == null) return null;
        return op.execute(operand);
    }
}
