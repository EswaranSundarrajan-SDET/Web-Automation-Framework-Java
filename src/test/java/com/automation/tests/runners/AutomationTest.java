package com.automation.tests.runners;
import io.cucumber.testng.*;
import org.testng.annotations.DataProvider;
@CucumberOptions(features="src/test/resources/features",glue={"com.automation.tests.steps","com.automation.tests.hooks"},plugin={"pretty","html:target/cucumber.html","json:target/cucumber.json","com.automation.tests.reporting.ExtentListener"})
public class AutomationTest extends AbstractTestNGCucumberTests {
 /** Enables independent scenario execution. */
 @Override @DataProvider(parallel=true) public Object[][] scenarios(){return super.scenarios();}
}