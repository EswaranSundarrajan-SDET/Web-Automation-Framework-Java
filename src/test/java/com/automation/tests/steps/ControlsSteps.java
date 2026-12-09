package com.automation.tests.steps;
import io.cucumber.java.en.*;
import com.automation.tests.pages.ControlsPage;
public class ControlsSteps {
 private ControlsPage page;
 @Given("I open the demo control page {string}") public void open(String path){page=new ControlsPage();page.open(path);}
 @Then("the {string} control works") public void verify(String control){page.verify(control);}
}