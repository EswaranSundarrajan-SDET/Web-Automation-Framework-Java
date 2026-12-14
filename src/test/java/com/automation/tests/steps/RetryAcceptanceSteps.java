package com.automation.tests.steps;

import io.cucumber.java.en.Then;

import org.testng.Assert;

import java.util.concurrent.atomic.AtomicInteger;

/** Deliberate first-attempt failure for isolated retry acceptance execution. */
public class RetryAcceptanceSteps {
    private static final AtomicInteger ATTEMPTS = new AtomicInteger();

    @Then("the retry acceptance probe succeeds on its second attempt")
    public void probe() {
        int n = ATTEMPTS.incrementAndGet();
        System.out.println("RETRY_ACCEPTANCE_ATTEMPT=" + n);
        Assert.assertEquals(n, 2);
    }
}
