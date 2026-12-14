package com.automation.base;

import com.automation.tests.runners.ScenarioRetry;

import io.cucumber.testng.*;

import org.testng.ITestContext;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@CucumberOptions(
        glue = {"com.automation.tests.steps", "com.automation.tests.hooks"},
        plugin = {
            "pretty",
            "html:target/cucumber.html",
            "json:target/cucumber.json",
            "com.automation.tests.reporting.ExtentListener"
        })
public abstract class BaseTest extends AbstractTestNGCucumberTests {
    /** Let TestNG retry only scenarios whose tags permit it. */
    @Override
    @Test(
            groups = "cucumber",
            description = "Runs Cucumber Scenarios",
            dataProvider = "scenarios",
            retryAnalyzer = ScenarioRetry.class)
    public void runScenario(PickleWrapper pickle, FeatureWrapper feature) {
        super.runScenario(pickle, feature);
    }

    /** A misspelled tag must never produce a green run with zero scenarios. */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios(ITestContext context) {
        Object[][] selected = super.scenarios(context);
        if (selected.length == 0) {
            throw new IllegalArgumentException(
                    "No scenarios matched " + System.getProperty("cucumber.filter.tags"));
        }
        return selected;
    }
}
