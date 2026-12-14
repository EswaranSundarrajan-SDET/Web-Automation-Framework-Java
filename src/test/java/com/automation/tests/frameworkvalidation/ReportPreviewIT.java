package com.automation.tests.frameworkvalidation;

import com.automation.utils.DriverFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.openqa.selenium.*;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/** Load the actual regression report in the same browser family that ran the tests. */
public class ReportPreviewIT {
    @Test
    public void renderRegressionReport() throws Exception {
        Path root = Path.of("regression-target");
        var features = new ObjectMapper().readTree(root.resolve("cucumber.json").toFile());
        int scenarios = 0;
        int steps = 0;
        for (var feature : features) {
            for (var scenario : feature.path("elements")) {
                if ("scenario".equals(scenario.path("type").asText())) {
                    scenarios++;
                    steps += scenario.path("steps").size();
                }
            }
        }
        Assert.assertTrue(
                scenarios > 0 && steps >= scenarios, "Expected populated Cucumber results");
        byte[] report = Files.readAllBytes(root.resolve("extent.html"));
        try {
            DriverFactory.start();
            var browser = DriverFactory.get();
            browser.manage().window().setSize(new Dimension(1280, 900));
            browser.get(
                    "data:text/html;charset=utf-8;base64,"
                            + Base64.getEncoder().encodeToString(report));
            Assert.assertEquals(browser.getTitle(), "Extent Reports");
            Assert.assertTrue(
                    browser.findElements(By.cssSelector("script,iframe,object,embed,link"))
                            .isEmpty());
            Assert.assertEquals(
                    browser.findElements(By.cssSelector("summary .PASS")).size(), scenarios);
            Assert.assertEquals(browser.findElements(By.cssSelector("li .PASS")).size(), steps);
            var summary = browser.findElement(By.tagName("summary"));
            Assert.assertTrue(summary.isDisplayed() && !summary.getText().isBlank());
            summary.click();
            var step = browser.findElement(By.tagName("li"));
            Assert.assertTrue(step.isDisplayed() && !step.getText().isBlank());
            Path preview =
                    Files.createDirectories(Path.of("target", "report-preview"))
                            .resolve("extent.png");
            Files.write(preview, ((TakesScreenshot) browser).getScreenshotAs(OutputType.BYTES));
            System.out.printf("Rendered %d scenarios with %d passing steps%n", scenarios, steps);
        } finally {
            DriverFactory.stop();
        }
    }
}
