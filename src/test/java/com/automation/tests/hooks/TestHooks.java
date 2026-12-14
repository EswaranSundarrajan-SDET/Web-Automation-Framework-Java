package com.automation.tests.hooks;

import com.automation.utils.DriverFactory;

import io.cucumber.java.*;

import org.openqa.selenium.*;

public class TestHooks {
    private static final org.apache.logging.log4j.Logger LOG =
            org.apache.logging.log4j.LogManager.getLogger(TestHooks.class);

    /** Starts one browser per UI scenario. */
    @Before("@web or @integration or @visual or @grid-download or @visual-candidate")
    public void start() {
        DriverFactory.start();
    }

    /** Diagnostics must not mask the original scenario failure. */
    @After("@web or @integration or @visual or @grid-download or @visual-candidate")
    public void stop(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                try {
                    scenario.attach(
                            ((TakesScreenshot) DriverFactory.get())
                                    .getScreenshotAs(OutputType.BYTES),
                            "image/png",
                            "Failure");
                } catch (RuntimeException e) {
                    LOG.warn("Screenshot unavailable", e);
                }
            }
        } finally {
            try {
                DriverFactory.stop();
            } catch (RuntimeException e) {
                if (!scenario.isFailed()) throw e;
                LOG.warn("Cleanup failed", e);
            }
        }
    }
}
