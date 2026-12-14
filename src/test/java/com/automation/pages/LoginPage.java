package com.automation.pages;

import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import com.automation.utils.locators.LocatorDefinition;

import org.openqa.selenium.By;

import java.util.List;

public class LoginPage extends com.automation.base.BasePage {
    private static final LocatorDefinition SUBMIT =
            new LocatorDefinition(
                    By.cssSelector("button[type=submit]"),
                    List.of(By.xpath("//form[@id='login']//button")));

    /** Opens the login page. */
    public void open() {
        DriverFactory.get()
                .get(ConfigReader.get("web.url", "https://the-internet.herokuapp.com") + "/login");
    }

    /** Submits credentials. */
    public void login(String user, String password) {
        ui.type(By.id("username"), user);
        ui.type(By.id("password"), password);
        ui.clickWithFallback(SUBMIT.primary(), SUBMIT.fallback());
    }

    /** Reads the result message. */
    public String message() {
        return ui.text(By.id("flash"));
    }
}
