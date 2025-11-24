package com.example.snowpark.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility class to load and access properties from config.properties.
 * This class follows the singleton pattern to ensure properties are loaded only once.
 */
public class PropertyUtil {
    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties properties = new Properties();
    private static final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();
    private static volatile boolean isInitialized = false;

    // Private constructor to prevent instantiation
    private PropertyUtil() {
        // Prevent instantiation
    }

    /**
     * Initializes the properties by loading them from the config file.
     * This method is thread-safe and idempotent.
     */
    private static synchronized void initialize() {
        if (!isInitialized) {
            try (InputStream input = PropertyUtil.class.getResourceAsStream(CONFIG_FILE)) {
                if (input == null) {
                    throw new RuntimeException("config.properties not found in classpath");
                }
                properties.load(input);
                isInitialized = true;
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load config.properties", ex);
            }
        }
    }

    /**
     * Gets a property value by key with caching.
     *
     * @param key the property key
     * @return the property value, or null if not found
     */
    public static String getProperty(String key) {
        if (!isInitialized) {
            initialize();
        }
        return cache.computeIfAbsent(key, k -> properties.getProperty(k));
    }

    /**
     * Gets a property value by key with a default value if the key is not found.
     *
     * @param key          the property key
     * @param defaultValue the default value to return if the key is not found
     * @return the property value or the default value if the key is not found
     */
    public static String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return (value != null) ? value : defaultValue;
    }

    /**
     * Gets a boolean property value by key.
     *
     * @param key the property key
     * @return the boolean value of the property, or false if the key is not found
     */
    public static boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key, "false"));
    }

    /**
     * Gets an integer property value by key.
     *
     * @param key the property key
     * @param defaultValue the default value to return if the key is not found or not a number
     * @return the integer value of the property, or the default value if the key is not found or not a number
     */
    public static int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Gets a long property value by key.
     *
     * @param key the property key
     * @param defaultValue the default value to return if the key is not found or not a number
     * @return the long value of the property, or the default value if the key is not found or not a number
     */
    public static long getLongProperty(String key, long defaultValue) {
        try {
            return Long.parseLong(getProperty(key));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
