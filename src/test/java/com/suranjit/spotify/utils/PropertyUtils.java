package com.suranjit.spotify.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads a .properties file from the test classpath (src/test/resources).
 */
public final class PropertyUtils {

    // Private constructor: this is a utility class, so nobody should create objects of it.
    private PropertyUtils() {
    }

    public static Properties load(String fileName) {
        Properties properties = new Properties();

        // try-with-resources: the stream is closed automatically, even if an error happens.
        try (InputStream input = PropertyUtils.class.getClassLoader().getResourceAsStream(fileName)) {
            if (input != null) {
                properties.load(input);
            }
            // If the file doesn't exist (for example in GitHub Actions), we return empty properties.
            // ConfigLoader will then look for values in system properties and environment variables.
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + fileName, e);
        }
        return properties;
    }
}