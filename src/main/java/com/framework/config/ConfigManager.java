package com.framework.config;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigManager - Singleton for loading and accessing config.properties.
 * Thread-safe via double-checked locking.
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static final String CONFIG_FILE = "config.properties";

    private static volatile ConfigManager instance;
    private final Properties properties;

    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new RuntimeException("Cannot find " + CONFIG_FILE + " on classpath");
            }
            properties.load(input);
            log.info("Configuration loaded from {}", CONFIG_FILE);
        } catch (IOException e) {
            log.error("Failed to load config: {}", e.getMessage());
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    /**
     * Get a property value; system properties override config file.
     */
    public String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        String value = properties.getProperty(key);
        if (value == null) {
            log.warn("Property '{}' not found in config", key);
        }
        return value;
    }

    public String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null) ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        try {
            return (value != null) ? Integer.parseInt(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            log.warn("Cannot parse '{}' as int for key '{}', using default {}", value, key, defaultValue);
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return (value != null) ? Boolean.parseBoolean(value.trim()) : defaultValue;
    }

    // --- Convenience getters ---
    public String getBrowser()      { return get("browser", "chrome"); }
    public String getBaseUrl()      { return get("base.url"); }
    public boolean isHeadless()     { return getBoolean("headless", false); }
    public int getImplicitWait()    { return getInt("implicit.wait", 10); }
    public int getExplicitWait()    { return getInt("explicit.wait", 20); }
    public int getPageLoadTimeout() { return getInt("page.load.timeout", 30); }
    public String getScreenshotPath() { return get("screenshot.path", "screenshots/"); }
    public String getReportPath()   { return get("report.path", "reports/"); }
    public String getValidUsername() { return get("valid.username"); }
    public String getValidPassword() { return get("valid.password"); }
}
