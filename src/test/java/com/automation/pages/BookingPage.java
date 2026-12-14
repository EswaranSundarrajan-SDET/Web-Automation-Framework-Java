package com.automation.pages;

import com.automation.base.BasePage;
import com.automation.models.BookingRequest;
import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import org.openqa.selenium.By;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Selenium drives a test-owned form and confirmation view against the configured booking API. */
public final class BookingPage extends BasePage {
    private static final By STATUS = By.id("status");

    /** Use a same-origin page so local browsers and remote Grid nodes can make the same requests. */
    private void mount(Integer bookingId) {
        DriverFactory.get().get(ConfigReader.apiUrl() + "/ping");
        try (var fixture = BookingPage.class.getResourceAsStream("/fixtures/booking.js")) {
            if (fixture == null) throw new IllegalStateException("Missing booking fixture");
            ui.script(new String(fixture.readAllBytes(), StandardCharsets.UTF_8), bookingId);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /** Fetch an existing booking in the browser using only its ID. */
    public void open(int id) {
        if (id <= 0) throw new IllegalArgumentException("A booking ID must be positive");
        mount(id);
        awaitConfirmation();
    }

    /** Enter data via WebDriver. Only the form submits the POST and returns the server-issued ID. */
    public int submit(BookingRequest booking) {
        mount(null);
        ui.type(By.id("firstname"), booking.firstName());
        ui.type(By.id("lastname"), booking.lastName());
        ui.type(By.id("totalprice"), String.valueOf(booking.totalPrice()));
        ui.check(By.id("depositpaid"), booking.depositPaid());
        ui.type(By.id("checkin"), booking.bookingDates().checkIn());
        ui.type(By.id("checkout"), booking.bookingDates().checkOut());
        ui.type(By.id("additionalneeds"), booking.additionalNeeds());
        ui.click(By.id("submit-booking"));
        awaitConfirmation();
        return Integer.parseInt(identifier());
    }

    /** Reload the same ID without passing expected values back into the page. */
    public void reloadBooking() {
        ui.click(By.id("refresh-booking"));
        awaitConfirmation();
    }

    private void awaitConfirmation() {
        waits.count(By.cssSelector("#status[data-state='loaded'], #status[data-state='error']"), 1);
        if (!"loaded".equals(ui.attribute(STATUS, "data-state"))) {
            throw new IllegalStateException("Booking page failed: " + ui.text(STATUS));
        }
    }

    public String identifier() { return ui.text(By.id("booking-id")); }
    public String guest() { return ui.text(By.id("guest")); }
    public String price() { return ui.text(By.id("price")); }
    public String checkIn() { return ui.text(By.id("check-in")); }
    public String checkOut() { return ui.text(By.id("check-out")); }
    public String depositPaid() { return ui.text(By.id("deposit")); }
    public String additionalNeeds() { return ui.text(By.id("needs")); }
}
