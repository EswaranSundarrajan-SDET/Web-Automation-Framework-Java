package com.automation.tests.frameworkvalidation;

import com.automation.utils.DriverFactory;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.concurrent.*;

/** Proves overlapping Grid sessions and thread-local isolation using a bounded barrier. */
public class ParallelGridTest {
    @Test
    public void independentSessions() throws Exception {
        if (!Boolean.getBoolean("verify.grid.parallel"))
            throw new org.testng.SkipException("Enable with -Dverify.grid.parallel=true");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CyclicBarrier barrier = new CyclicBarrier(2);
        Callable<String> worker =
                () -> {
                    try {
                        DriverFactory.start();
                        var driver = DriverFactory.get();
                        String id = ((RemoteWebDriver) driver).getSessionId().toString();
                        barrier.await(60, TimeUnit.SECONDS);
                        Assert.assertSame(DriverFactory.get(), driver);
                        Assert.assertEquals(
                                ((RemoteWebDriver) driver).getSessionId().toString(), id);
                        barrier.await(60, TimeUnit.SECONDS);
                        return id;
                    } finally {
                        DriverFactory.stop();
                    }
                };
        try {
            Future<String> a = pool.submit(worker), b = pool.submit(worker);
            Assert.assertNotEquals(a.get(120, TimeUnit.SECONDS), b.get(120, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }
}
