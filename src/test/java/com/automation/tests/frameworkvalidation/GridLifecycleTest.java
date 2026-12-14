package com.automation.tests.frameworkvalidation;

import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.ref.WeakReference;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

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

    /** Use a separate stack frame so the test does not itself keep the last driver alive. */
    private WeakReference<RemoteWebDriver> exerciseSession(HashSet<String> sessions) {
        try {
            DriverFactory.start();
            var driver = (RemoteWebDriver) DriverFactory.get();
            Assert.assertTrue(sessions.add(driver.getSessionId().toString()), "Session reused");
            driver.get("data:text/html,<title>Lifecycle</title>");
            Assert.assertEquals(driver.getTitle(), "Lifecycle");
            return new WeakReference<>(driver);
        } finally {
            DriverFactory.stop();
        }
    }

    private long httpSelectors() {
        return Thread.getAllStackTraces().keySet().stream()
                .filter(thread -> thread.getName().matches("HttpClient-[0-9]+-SelectorManager"))
                .count();
    }

    /** Only the isolated lifecycle test requests GC. Wait for asynchronous JDK client shutdown. */
    private void checkRetention(List<WeakReference<RemoteWebDriver>> drivers, long baseline)
            throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(20).toNanos();
        long retained;
        long selectors;
        do {
            System.gc();
            Thread.sleep(500);
            retained = drivers.stream().filter(ref -> ref.get() != null).count();
            selectors = httpSelectors();
            if (retained == 0 && selectors <= baseline) break;
        } while (System.nanoTime() < deadline);
        System.out.printf("After cleanup: retainedDrivers=%d selectors=%d baselineSelectors=%d threads=%d%n",
                retained, selectors, baseline,
                java.lang.management.ManagementFactory.getThreadMXBean().getThreadCount());
        Assert.assertEquals(retained, 0L, "WebDriver objects still reachable");
        Assert.assertTrue(selectors <= baseline, "HTTP selector threads still active after quit");
    }

    @Test
    public void repeatedCleanup() throws Exception {
        if (!Boolean.getBoolean("verify.grid.lifecycle"))
            throw new org.testng.SkipException("Lifecycle is opt-in");
        Assert.assertEquals(ConfigReader.get("execution.mode", "local"), "grid");
        int cycles = Integer.parseInt(ConfigReader.get("grid.lifecycle.cycles", "20"));
        Assert.assertTrue(cycles > 0, "Use a positive number of cycles");
        int slots = awaitIdle();
        long baseline = httpSelectors();
        var drivers = new ArrayList<WeakReference<RemoteWebDriver>>();
        var sessions = new HashSet<String>();
        for (int i = 1; i <= cycles; i++) {
            drivers.add(exerciseSession(sessions));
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
        checkRetention(drivers, baseline);
        System.out.printf(
                "Lifecycle verified: %d distinct sessions, %d idle slots%n",
                sessions.size(), slots);
    }
}
