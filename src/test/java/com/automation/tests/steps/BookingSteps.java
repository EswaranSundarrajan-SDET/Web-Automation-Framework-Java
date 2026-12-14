package com.automation.tests.steps;

import com.automation.api.ApiClient;
import com.automation.api.AuthApi;
import com.automation.api.BookingApi;
import com.automation.models.BookingRequest;
import com.automation.pages.BookingPage;
import com.automation.utils.ConfigReader;
import com.automation.utils.TestDataFactory;
import io.cucumber.java.en.*;
import org.testng.Assert;

/** Cucumber creates this object per scenario. Parallel workers never share a record ID. */
public class BookingSteps {
    private final ApiClient client = new ApiClient(ConfigReader.apiUrl());
    private final BookingApi bookings = new BookingApi(client);
    private final AuthApi auth = new AuthApi(client);
    private int id;
    private BookingRequest expected;
    private BookingRequest actual;
    private BookingPage page;

    @Given("I create a booking")
    public void create() {
        expected = TestDataFactory.booking();
        var created = bookings.create(expected);
        id = created.bookingId();
        Assert.assertTrue(id > 0, "Booking ID must be positive");
        Assert.assertEquals(created.booking(), expected, "Created booking");
    }

    @Given("I submit a new booking through the browser")
    public void submitInBrowser() {
        expected = TestDataFactory.browserBooking();
        page = new BookingPage();
        id = page.submit(expected);
        Assert.assertTrue(id > 0, "Browser confirmation must contain a positive booking ID");
    }

    @When("I retrieve the booking")
    public void retrieve() {
        actual = bookings.get(id);
    }

    @When("I update the booking name")
    public void update() {
        expected = expected.withFirstName("Jane");
        actual = bookings.updateName(id, expected.firstName(), auth.headers(TestDataFactory.login()));
    }

    @When("I replace the booking")
    public void replace() {
        expected = TestDataFactory.replacement();
        actual = bookings.replace(id, expected, auth.headers(TestDataFactory.login()));
    }

    @Then("the booking name is {string}")
    public void verify(String name) {
        Assert.assertEquals(actual.firstName(), name);
        Assert.assertEquals(actual, expected, "Response fields");
        Assert.assertEquals(bookings.get(id), expected, "Persisted booking");
    }

    @Then("the API returns the booking submitted in the browser")
    public void verifyBrowserSubmission() {
        Assert.assertEquals(actual, expected, "API fields for browser booking " + id);
    }

    @When("I refresh the booking in the browser")
    public void refreshInBrowser() {
        page.reloadBooking();
    }

    @When("I open the booking in the browser fixture")
    public void openInBrowser() {
        page = new BookingPage();
        page.open(id);
    }

    @Then("the browser displays the booking created by the API")
    public void verifyInBrowser() {
        verifyCurrentBooking();
    }

    @Then("the browser shows the current booking")
    public void verifyCurrentBooking() {
        Assert.assertEquals(page.identifier(), String.valueOf(id));
        Assert.assertEquals(page.guest(), expected.firstName() + " " + expected.lastName());
        Assert.assertEquals(page.price(), String.valueOf(expected.totalPrice()));
        Assert.assertEquals(page.checkIn(), expected.bookingDates().checkIn());
        Assert.assertEquals(page.checkOut(), expected.bookingDates().checkOut());
        Assert.assertEquals(page.depositPaid(), expected.depositPaid() ? "Yes" : "No");
        Assert.assertEquals(page.additionalNeeds(), expected.additionalNeeds());
    }
}
