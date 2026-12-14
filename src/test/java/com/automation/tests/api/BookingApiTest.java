package com.automation.tests.api;

import com.automation.base.BaseTest;
import io.cucumber.testng.CucumberOptions;

/** Runs the booking API scenarios without starting a browser. */
@CucumberOptions(features = "src/test/resources/features/api")
public class BookingApiTest extends BaseTest {}
