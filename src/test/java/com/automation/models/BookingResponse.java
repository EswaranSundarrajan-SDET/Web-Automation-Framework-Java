package com.automation.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/** The create endpoint wraps the booking with a server-generated ID. */
public record BookingResponse(@JsonProperty("bookingid") int bookingId, BookingRequest booking) {}
