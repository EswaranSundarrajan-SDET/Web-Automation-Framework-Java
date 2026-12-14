package com.automation.tests.frameworkvalidation;

import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.HashSet;

/** Exercise a dedicated Grid and verify that every slot returns to idle after teardown. */
public class GridLifecycleTest {
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient client =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private int awaitIdle() throws Exception {
        String base = ConfigReader.get("grid.url", "http://localhost:4444").replaceFirst("/+$", "");
        var request =
                HttpRequest.newBuilder(URI.create(base + "/status"))
                        .timeout(Duration.ofSeconds(5))
                        .build();
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        do {
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            Assert.assertEquals(response.statusCode(), 200, "Grid status endpoint failed");
            var status = json.readTree(response.body()).path("value");
            int slots = 0;
            int idle = 0;
            for (var node : status.path("nodes")) {
                for (var slot : node.path("slots")) {
                    slots++;
                    if (slot.path("session").isNull()) idle++;
                }
            }
            if (status.path("ready").asBoolean() && slots > 0 && idle == slots) return slots;
            Thread.sleep(250);
        } while (System.nanoTime() < deadline);
        throw new AssertionError("Grid never reported a ready node with all slots free");
    }

    @Test
    public void repeatedCleanup() throws Exception {
        if (!Boolean.getBoolean("verify.grid.lifecycle"))
            throw new org.testng.SkipException("Lifecycle is opt-in");
        Assert.assertEquals(ConfigReader.get("execution.mode", "local"), "grid");
        int cycles = Integer.parseInt(ConfigReader.get("grid.lifecycle.cycles", "20"));
        Assert.assertTrue(cycles > 0, "Use a positive number of cycles");
        int slots = awaitIdle();
        var sessions = new HashSet<String>();
        for (int i = 1; i <= cycles; i++) {
            try {
                DriverFactory.start();
                var driver = (RemoteWebDriver) DriverFactory.get();
                Assert.assertTrue(sessions.add(driver.getSessionId().toString()), "Session reused");
                driver.get("data:text/html,<title>Lifecycle</title>");
                Assert.assertEquals(driver.getTitle(), "Lifecycle");
            } finally {
                DriverFactory.stop();
            }
            Assert.expectThrows(IllegalStateException.class, DriverFactory::get);
            Assert.assertEquals(awaitIdle(), slots, "Grid capacity changed after cycle " + i);
            if (i % 10 == 0 || i == cycles) {
                var usage =
                        java.lang.management.ManagementFactory.getMemoryMXBean()
                                .getHeapMemoryUsage();
                System.out.printf(
                        "cycle=%d idle=%d heapUsedMiB=%d threads=%d%n",
                        i,
                        slots,
                        usage.getUsed() / 1048576,
                        java.lang.management.ManagementFactory.getThreadMXBean().getThreadCount());
            }
        }
        System.out.printf(
                "Lifecycle verified: %d distinct sessions, %d idle slots%n",
                sessions.size(), slots);
    }
}
