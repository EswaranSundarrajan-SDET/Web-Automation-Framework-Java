package com.automation.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The JSON contract shared by the create, retrieve and full replacement operations. */
public record BookingRequest(
        @JsonProperty("firstname") String firstName,
        @JsonProperty("lastname") String lastName,
        @JsonProperty("totalprice") int totalPrice,
        @JsonProperty("depositpaid") boolean depositPaid,
        @JsonProperty("bookingdates") Dates bookingDates,
        @JsonProperty("additionalneeds") String additionalNeeds) {
    public record Dates(@JsonProperty("checkin") String checkIn, @JsonProperty("checkout") String checkOut) {}

    /** A partial update leaves every other booking field unchanged. */
    public BookingRequest withFirstName(String name) {
        return new BookingRequest(name, lastName, totalPrice, depositPaid, bookingDates, additionalNeeds);
    }
}
