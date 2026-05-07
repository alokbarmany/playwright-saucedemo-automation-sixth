package com.playwright.saucedemo.utilities;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration loader that supports environment-specific property overrides.
 * Loads base properties from application.properties and overrides them with
 * environment-specific values from env/{env}/env.properties
 */
public class ConfigLoader {
    private static final String APPLICATION_PROPERTIES = "env/application.properties";
    private static final String ENV_PROPERTIES_TEMPLATE = "env/%s/env.properties";
    private static final String DEFAULT_ENV = "qa";

    private static Properties properties;
    private static final Object LOCK = new Object();

    /**
     * Initialize and load configuration
     * 
     * @param environment environment name (dev, qa, sit, uat)
     */
    public static void load(String environment) {
        synchronized (LOCK) {
            // Prevent reloading if already initialized
            if (properties != null && !properties.isEmpty()) {
                return;
            }

            properties = new Properties();

            // Always load application.properties first (base configuration)
            String defaultEnv = loadApplicationProperties();

            // If environment is not provided, use default from application.properties
            if (environment == null || environment.isEmpty()) {
                environment = defaultEnv != null ? defaultEnv : DEFAULT_ENV;
            }

            // Load environment-specific properties (overrides application.properties)
            loadEnvironmentProperties(environment);

            System.out.println("\n========== Configuration Loaded ==========");
            System.out.println("Environment: " + environment);
            System.out.println("Base URL: " + getProperty("base.url"));
            System.out.println("Browser: " + getProperty("browser.name"));
            System.out.println("Headless: " + getProperty("execution.headless"));
            System.out.println("==========================================\n");
        }
    }

    /**
     * Load application.properties (common properties for all environments)
     * 
     * @return default environment from application.properties
     */
    private static String loadApplicationProperties() {
        try {
            InputStream input = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream(APPLICATION_PROPERTIES);

            if (input == null) {
                System.err.println("WARNING: application.properties not found");
                return null;
            }

            properties.load(input);
            input.close();

            System.out.println("✓ Loaded: " + APPLICATION_PROPERTIES);
            return properties.getProperty("default.env");
        } catch (IOException e) {
            System.err.println("ERROR: Failed to load " + APPLICATION_PROPERTIES);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Load environment-specific properties (overrides application.properties)
     * 
     * @param environment environment name (dev, qa, sit, uat)
     */
    private static void loadEnvironmentProperties(String environment) {
        String envPropertiesPath = String.format(ENV_PROPERTIES_TEMPLATE, environment);

        try {
            InputStream input = ConfigLoader.class.getClassLoader()
                    .getResourceAsStream(envPropertiesPath);

            if (input == null) {
                System.out.println("✗ Environment properties not found: " + envPropertiesPath);
                System.out.println("Using default values from application.properties");
                return;
            }

            Properties envProperties = new Properties();
            envProperties.load(input);
            input.close();

            // Override application.properties with environment-specific values
            properties.putAll(envProperties);

            System.out.println("✓ Loaded: " + envPropertiesPath);
        } catch (IOException e) {
            System.err.println("ERROR: Failed to load " + envPropertiesPath);
            e.printStackTrace();
        }
    }

    /**
     * Get property value
     * 
     * @param key property key
     * @return property value or null if not found
     */
    public static String getProperty(String key) {
        if (properties == null) {
            System.err.println("ERROR: Configuration not loaded. Call load() first.");
            return null;
        }
        return properties.getProperty(key);
    }

    /**
     * Get property value with default fallback
     * 
     * @param key          property key
     * @param defaultValue default value if key not found
     * @return property value or defaultValue
     */
    public static String getProperty(String key, String defaultValue) {
        if (properties == null) {
            System.err.println("ERROR: Configuration not loaded. Call load() first.");
            return defaultValue;
        }
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get property as boolean
     * 
     * @param key property key
     * @return boolean value (false if key not found or value is not a valid
     *         boolean)
     */
    public static boolean getPropertyAsBoolean(String key) {
        String value = getProperty(key, "false");
        return Boolean.parseBoolean(value);
    }

    /**
     * Get property as integer
     * 
     * @param key          property key
     * @param defaultValue default value if key not found
     * @return integer value or defaultValue
     */
    public static int getPropertyAsInt(String key, int defaultValue) {
        String value = getProperty(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.err.println(
                        "WARNING: Property '" + key + "' is not a valid integer. Using default: " + defaultValue);
            }
        }
        return defaultValue;
    }

    /**
     * Get all properties
     * 
     * @return Properties object
     */
    public static Properties getAllProperties() {
        return properties;
    }
}
