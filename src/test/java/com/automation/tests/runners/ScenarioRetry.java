package com.automation.tests.runners;

import io.cucumber.testng.PickleWrapper;

import org.testng.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Retries only explicitly opted-in scenarios, once by default when enabled. */
public class ScenarioRetry implements IRetryAnalyzer {
    private final ConcurrentHashMap<String, AtomicInteger> attempts = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        int max = Math.max(0, Math.min(2, Integer.getInteger("scenario.retry.count", 0)));
        if (max == 0) return false;
        for (Object parameter : result.getParameters())
            if (parameter instanceof PickleWrapper wrapper) {
                var pickle = wrapper.getPickle();
                if (!pickle.getTags().contains("@retryable")) return false;
                String key = pickle.getUri() + ":" + pickle.getLine();
                int attempt =
                        attempts.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet();
                if (attempt <= max) {
                    System.out.println("Retrying scenario " + key + " attempt " + attempt);
                    return true;
                }
            }
        return false;
    }
}
