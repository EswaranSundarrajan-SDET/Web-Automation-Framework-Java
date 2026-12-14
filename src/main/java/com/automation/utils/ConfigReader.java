package com.automation.utils;

public final class ConfigReader {
    private ConfigReader() {}

    /** Remove trailing slashes so browser and API paths have the same base. */
    public static String apiUrl() {
        return get("api.url", "https://restful-booker.herokuapp.com").replaceFirst("/+$", "");
    }

    /** Reads a runtime setting with a safe default. */
    public static String get(String key, String fallback) {
        return System.getProperty(key, fallback);
    }
}
