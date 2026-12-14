package com.automation.tests.steps;

import com.automation.pages.LoginPage;

import io.cucumber.java.en.*;

import org.testng.Assert;

public class LoginSteps {
    private LoginPage page;

    @Given("the login page is open")
    public void open() {
        page = new LoginPage();
        page.open();
    }

    @When("I login with {string} and {string}")
    public void login(String user, String password) {
        page.login(user, password);
    }

    @Then("the message contains {string}")
    public void verify(String message) {
        Assert.assertTrue(page.message().contains(message));
    }
}
