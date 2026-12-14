package com.automation.tests.integration;

import com.automation.base.BaseTest;
import io.cucumber.testng.CucumberOptions;

/** Runs the booking UI and API integration scenarios in a real browser. */
@CucumberOptions(features = "src/test/resources/features/integration")
public class BookingUiApiTest extends BaseTest {}
