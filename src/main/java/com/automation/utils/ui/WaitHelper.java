package com.automation.utils.ui;

import com.automation.utils.ConfigReader;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

/** Central explicit waits; no implicit waits. */
public class WaitHelper {
    private final WebDriverWait wait;

    public WaitHelper(WebDriver driver) {
        wait =
                new WebDriverWait(
                        driver, Duration.ofSeconds(Long.parseLong(ConfigReader.get("timeout", "15"))));
        wait.ignoring(StaleElementReferenceException.class);
    }

    public WebElement clickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    public boolean invisible(By by) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public boolean text(By by, String value) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(by, value));
    }

    public boolean url(String value) {
        return wait.until(ExpectedConditions.urlContains(value));
    }

    public boolean count(By by, int count) {
        return wait.until(d -> d.findElements(by).size() == count);
    }

    public boolean ready() {
        return wait.until(d ->
                "complete"
                        .equals(
                                ((JavascriptExecutor) d)
                                        .executeScript("return document.readyState")));
    }
}
