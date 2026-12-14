package com.automation.pages;

import com.automation.base.BasePage;
import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import org.openqa.selenium.By;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Test-owned read-only view. The browser receives the ID and fetches all data independently. */
public final class BookingPage extends BasePage {
    public void open(int id) {
        if (id <= 0) throw new IllegalArgumentException("A booking ID must be positive");
        // Start at the public health endpoint for a same-origin browser request on remote Grid.
        DriverFactory.get().get(ConfigReader.apiUrl() + "/ping");
        try (var fixture = BookingPage.class.getResourceAsStream("/fixtures/booking.js")) {
            if (fixture == null) throw new IllegalStateException("Missing booking fixture");
            ui.script(new String(fixture.readAllBytes(), StandardCharsets.UTF_8), id);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        waits.text(By.id("status"), "Loaded");
    }

    public String identifier() { return ui.text(By.id("booking-id")); }
    public String guest() { return ui.text(By.id("guest")); }
    public String price() { return ui.text(By.id("price")); }
    public String checkIn() { return ui.text(By.id("check-in")); }
    public String checkOut() { return ui.text(By.id("check-out")); }
}
