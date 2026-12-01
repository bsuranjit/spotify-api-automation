package com.suranjit.spotify.utils;

import net.datafaker.Faker;

/**
 * Generates unique test data, so parallel tests never use the same playlist name.
 */
public final class FakerUtils {

    private static final Faker FAKER = new Faker();

    private FakerUtils() {
    }

    public static String generateName() {
        return "Automation " + FAKER.regexify("[A-Za-z0-9]{10}");
    }
    public static String generateDescription() {
        return "Automation test playlist " + FAKER.regexify("[A-Za-z0-9]{20}");
    }



}