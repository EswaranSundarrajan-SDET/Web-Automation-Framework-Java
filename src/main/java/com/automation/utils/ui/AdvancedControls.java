package com.automation.utils.ui;

import com.automation.utils.ConfigReader;
import com.automation.utils.errors.ExceptionHandler;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.*;

/** Reusable controls for native dates, suggestion lists and keyboard-accessible sliders. */
public final class AdvancedControls {
    private final UiActions ui;
    private final WebDriverWait wait;

    public AdvancedControls(WebDriver driver) {
        ui = new UiActions(driver);
        wait =
                new WebDriverWait(
                        driver, Duration.ofSeconds(Long.parseLong(ConfigReader.get("timeout", "15"))));
        wait.ignoring(StaleElementReferenceException.class);
    }

    /**
     * Sets an ISO native date and dispatches input/change events. Custom calendars need
     * page-specific locators.
     */
    public void date(By locator, LocalDate date) {
        ExceptionHandler.execute(
                "Set date " + locator,
                () -> {
                    WebElement e = ui.visible(locator);
                    ui.script(
                            "arguments[0].value=arguments[1]; arguments[0].dispatchEvent(new"
                                + " Event('input',{bubbles:true})); arguments[0].dispatchEvent(new"
                                + " Event('change',{bubbles:true}));",
                            e,
                            date.toString());
                    if (!date.toString().equals(e.getDomProperty("value")))
                        throw new IllegalStateException("Date rejected");
                    return null;
                });
    }

    /** Selects an exact visible suggestion, avoiding ambiguous partial matches. */
    public void autocomplete(By input, By suggestions, String query, String choice) {
        ExceptionHandler.execute(
                "Select suggestion " + suggestions,
                () -> {
                    ui.type(input, query);
                    WebElement option =
                            wait.until(d ->
                                    d.findElements(suggestions).stream()
                                            .filter(e ->
                                                    e.isDisplayed() && e.getText().equals(choice))
                                            .findFirst()
                                            .orElse(null));
                    option.click();
                    return null;
                });
    }

    /** Moves a native range control using keyboard steps. */
    public void slider(By locator, int steps) {
        ExceptionHandler.execute(
                "Move slider " + locator,
                () -> {
                    if (steps < 0) throw new IllegalArgumentException("Steps must be nonnegative");
                    WebElement e = ui.visible(locator);
                    e.sendKeys(Keys.HOME);
                    for (int i = 0; i < steps; i++) e.sendKeys(Keys.ARROW_RIGHT);
                    return null;
                });
    }
}
