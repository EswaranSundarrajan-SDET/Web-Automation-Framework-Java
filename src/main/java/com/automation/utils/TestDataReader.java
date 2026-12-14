package com.automation.utils;

import com.fasterxml.jackson.databind.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Reads independent resource data for each scenario. */
public final class TestDataReader {
    private TestDataReader() {}

    private static InputStream open(String name) {
        InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(name);
        if (in == null) throw new IllegalArgumentException("Missing resource: " + name);
        return in;
    }

    public static JsonNode json(String name) {
        try (InputStream in = open(name)) {
            return new ObjectMapper().readTree(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Properties properties(String name) {
        try (InputStream in = open(name)) {
            Properties p = new Properties();
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return p;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
