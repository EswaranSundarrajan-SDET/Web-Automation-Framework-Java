package com.automation.utils;


import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.edge.*;
import org.openqa.selenium.firefox.*;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URI;
import java.util.Locale;

public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    /** Creates one browser per scenario thread. */
    public static void start() {
        if (DRIVER.get() != null) throw new IllegalStateException("Driver already started");
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless", "true"));
        String mode = ConfigReader.get("execution.mode", "local");
        if (!mode.equals("local") && !mode.equals("grid"))
            throw new IllegalArgumentException("Unsupported execution mode: " + mode);
        boolean remote = mode.equals("grid");
        WebDriver driver =
                switch (ConfigReader.get("browser", "chrome").toLowerCase(Locale.ROOT)) {
                    case "chrome" -> {
                        ChromeOptions o = new ChromeOptions();
                        if (headless) o.addArguments("--headless=new");
                        yield remote ? remote(o) : new ChromeDriver(o);
                    }
                    case "firefox" -> {
                        FirefoxOptions o = new FirefoxOptions();
                        if (headless) o.addArguments("-headless");
                        yield remote ? remote(o) : new FirefoxDriver(o);
                    }
                    case "edge" -> {
                        EdgeOptions o = new EdgeOptions();
                        if (headless) o.addArguments("--headless=new");
                        yield remote ? remote(o) : new EdgeDriver(o);
                    }
                    default -> throw new IllegalArgumentException("Unsupported browser");
                };
        DRIVER.set(driver);
        System.out.printf(
                "Browser started: thread=%d session=%s mode=%s%n",
                Thread.currentThread().getId(), ((RemoteWebDriver) driver).getSessionId(), mode);
    }

    /** Creates a separate remote session on the configured Selenium Grid. */
    private static WebDriver remote(Capabilities options) {
        try {
            org.openqa.selenium.MutableCapabilities capabilities =
                    new org.openqa.selenium.MutableCapabilities(options);
            capabilities.setCapability("se:downloadsEnabled", true);
            return new RemoteWebDriver(
                    URI.create(ConfigReader.get("grid.url", "http://localhost:4444")).toURL(),
                    capabilities);
        } catch (java.net.MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Grid URL", e);
        }
    }

    /** Returns the current scenario browser. */
    public static WebDriver get() {
        WebDriver d = DRIVER.get();
        if (d == null) throw new IllegalStateException("No browser");
        return d;
    }

    /** Releases browser resources even if quitting fails. */
    public static void stop() {
        try {
            if (DRIVER.get() != null) DRIVER.get().quit();
        } finally {
            DRIVER.remove();
        }
    }
}
