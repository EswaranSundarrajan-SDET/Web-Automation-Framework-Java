package com.automation.utils;

import com.automation.models.BookingRequest;
import com.automation.models.LoginRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;

/** Creates immutable demo inputs. No credentials are written to the feature files. */
public final class TestDataFactory {
    private static final ObjectMapper JSON = new ObjectMapper();

    private TestDataFactory() {}

    public static BookingRequest booking() {
        return read("testdata/booking.json");
    }

    /** Give each browser submission a unique value that the independent API read must match. */
    public static BookingRequest browserBooking() {
        return booking().withFirstName("Guest" + UUID.randomUUID().toString().substring(0, 8));
    }

    public static BookingRequest replacement() {
        return read("testdata/booking-update.json");
    }

    private static BookingRequest read(String resource) {
        return JSON.convertValue(TestDataReader.json(resource), BookingRequest.class);
    }

    /** Limit the public demo defaults to the demo service. */
    public static LoginRequest login() {
        boolean demo = ConfigReader.apiUrl().equals("https://restful-booker.herokuapp.com");
        String user = System.getenv().getOrDefault("BOOKER_USERNAME", demo ? "admin" : "");
        String password = System.getenv().getOrDefault("BOOKER_PASSWORD", demo ? "password123" : "");
        if (user.isBlank() || password.isBlank()) {
            throw new IllegalStateException("Set BOOKER_USERNAME and BOOKER_PASSWORD for the test service");
        }
        return new LoginRequest(user, password);
    }
}
