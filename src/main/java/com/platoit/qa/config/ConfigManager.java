package com.platoit.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Unable to find " + CONFIG_FILE + " on the classpath.");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load " + CONFIG_FILE + ": " + e.getMessage());
        }
    }

    private ConfigManager() {
        // Utility class
    }

    public static String get(String key) {
        String systemProp = System.getProperty(key);
        if (systemProp != null && !systemProp.isBlank()) {
            return systemProp.trim();
        }
        String value = PROPERTIES.getProperty(key);
        return value != null ? value.trim() : "";
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return value.isEmpty() ? defaultValue : value;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static String getUiBaseUrl() {
        return get("ui.base.url", "https://automationintesting.online");
    }

    public static String getApiBaseUrl() {
        return get("api.base.url", "https://automationintesting.online");
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return getBoolean("headless", true);
    }

    public static int getImplicitWaitSeconds() {
        return getInt("implicit.wait.seconds", 5);
    }

    public static int getExplicitWaitSeconds() {
        return getInt("explicit.wait.seconds", 15);
    }

    public static int getPageLoadTimeoutSeconds() {
        return getInt("page.load.timeout.seconds", 30);
    }
}
