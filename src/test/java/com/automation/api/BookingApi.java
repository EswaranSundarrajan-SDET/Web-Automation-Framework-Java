package com.automation.api;

import com.automation.models.BookingRequest;
import com.automation.models.BookingResponse;
import java.util.Map;

/** Booking endpoints and response contracts belong to the test application. */
public final class BookingApi {
    private final ApiClient client;

    public BookingApi(ApiClient client) {
        this.client = client;
    }

    public BookingResponse create(BookingRequest request) {
        return client.post("/booking", Map.of(), request)
                .then().statusCode(200).extract().as(BookingResponse.class);
    }

    public BookingRequest get(int id) {
        return client.get("/booking/" + id, Map.of())
                .then().statusCode(200).extract().as(BookingRequest.class);
    }

    public BookingRequest updateName(int id, String name, Map<String, String> auth) {
        return client.patch("/booking/" + id, auth, Map.of("firstname", name))
                .then().statusCode(200).extract().as(BookingRequest.class);
    }

    public BookingRequest replace(int id, BookingRequest booking, Map<String, String> auth) {
        return client.put("/booking/" + id, auth, booking)
                .then().statusCode(200).extract().as(BookingRequest.class);
    }
}
