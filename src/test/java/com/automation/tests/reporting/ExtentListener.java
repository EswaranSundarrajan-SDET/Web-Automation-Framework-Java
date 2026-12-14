package com.automation.tests.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;

import java.nio.file.Path;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Keep separate Extent records for parallel scenarios and for each retry attempt. */
public final class ExtentListener implements ConcurrentEventListener {
    private final ExtentReports report = new ExtentReports();
    private final ConcurrentHashMap<UUID, ExtentTest> running = new ConcurrentHashMap<>();

    @Override
    public void setEventPublisher(EventPublisher events) {
        events.registerHandlerFor(
                TestCaseStarted.class,
                e -> {
                    var scenario = e.getTestCase();
                    running.put(scenario.getId(), report.createTest(scenario.getName()));
                });
        events.registerHandlerFor(
                TestStepFinished.class,
                e -> {
                    if (!(e.getTestStep() instanceof PickleStepTestStep step)) return;
                    var test = running.get(e.getTestCase().getId());
                    String label = step.getStep().getKeyword() + step.getStep().getText();
                    switch (e.getResult().getStatus()) {
                        case PASSED -> test.pass(label);
                        case SKIPPED -> test.skip(label);
                        default -> test.fail(label + " (" + e.getResult().getStatus() + ")");
                    }
                });
        events.registerHandlerFor(
                EmbedEvent.class,
                e -> {
                    if ("image/png".equals(e.getMediaType())) {
                        running.get(e.getTestCase().getId())
                                .addScreenCaptureFromBase64String(
                                        Base64.getEncoder().encodeToString(e.getData()));
                    }
                });
        events.registerHandlerFor(
                TestCaseFinished.class,
                e -> {
                    var test = running.remove(e.getTestCase().getId());
                    var result = e.getResult();
                    if (result.getStatus() == Status.SKIPPED) test.skip("Scenario skipped");
                    else if (result.getStatus() != Status.PASSED) {
                        test.fail(result.getStatus() + " " + result.getError());
                    }
                });
        events.registerHandlerFor(
                TestRunFinished.class,
                e -> {
                    report.flush();
                    ExtentHtml.write(report, Path.of("target", "extent.html"));
                });
    }
}
