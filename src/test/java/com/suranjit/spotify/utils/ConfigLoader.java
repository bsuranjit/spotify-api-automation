package com.suranjit.spotify.utils;

import java.util.Properties;

/**
 * Reads configuration values.
 * Lookup order for each key:
 *   1. System property   (-DCLIENT_ID=... from Maven, Jenkins or GitHub Actions)
 *   2. Environment variable (docker run -e CLIENT_ID=...)
 *   3. config.properties  (local runs only, git-ignored)
 *   4. A default value, if the key has one
 */
public final class ConfigLoader {

    private static ConfigLoader instance;
    private final Properties properties;

    // Private constructor: other classes can't call "new ConfigLoader()".
    private ConfigLoader() {
        properties = PropertyUtils.load("config.properties");
    }

    // Singleton: always returns the same single instance.
    // synchronized makes it safe when tests run in parallel threads.
    public static synchronized ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }

    private String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key);
        }
        if (isBlank(value)) {
            value = properties.getProperty(key);
        }
        if (isBlank(value)) {
            value = defaultValue;
        }
        if (isBlank(value)) {
            throw new IllegalStateException("Missing configuration value: " + key
                    + ". Set it as a system property, an environment variable, or in config.properties.");
        }
        return value.trim();
    }

    private String get(String key) {
        return get(key, null);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public String getBaseUri() {
        return get("BASE_URI", "https://api.spotify.com");
    }

    public String getAccountBaseUri() {
        return get("ACCOUNT_BASE_URI", "https://accounts.spotify.com");
    }

    public String getClientId() {
        return get("CLIENT_ID");
    }

    public String getClientSecret() {
        return get("CLIENT_SECRET");
    }

    public String getRefreshToken() {
        return get("REFRESH_TOKEN");
    }

    public String getUserId() {
        return get("USER_ID");
    }

    public String getGrantType() {
        return get("GRANT_TYPE", "refresh_token");
    }
}