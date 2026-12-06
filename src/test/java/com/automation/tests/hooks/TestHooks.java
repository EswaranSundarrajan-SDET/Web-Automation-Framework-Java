package com.automation.tests.hooks;
import io.cucumber.java.*;
import org.openqa.selenium.*;
import com.automation.framework.drivers.DriverFactory;
public class TestHooks {
 /** Starts a browser only for UI scenarios. */
 @Before("@web") public void start(){DriverFactory.start();}
 /** Captures failed UI scenarios and always releases the browser. */
 @After("@web") public void stop(Scenario scenario){try{if(scenario.isFailed())scenario.attach(((TakesScreenshot)DriverFactory.get()).getScreenshotAs(OutputType.BYTES),"image/png","Failure");}finally{DriverFactory.stop();}}
}