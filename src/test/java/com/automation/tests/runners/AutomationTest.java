package com.automation.tests.runners;

import com.automation.base.BaseTest;
import io.cucumber.testng.CucumberOptions;

/** Combined entry point. Use cucumber.filter.tags to select an optional suite. */
@CucumberOptions(features = "src/test/resources/features", tags = "@web or @api or @hybrid or @integration")
public class AutomationTest extends BaseTest {}
