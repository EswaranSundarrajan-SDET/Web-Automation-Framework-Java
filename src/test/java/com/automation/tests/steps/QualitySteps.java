package com.automation.tests.steps;
import io.cucumber.java.en.*;
import com.automation.framework.drivers.DriverFactory;
import com.automation.framework.ui.*;
import org.openqa.selenium.*;
import org.testng.Assert;
import java.nio.file.*;
import java.util.*;
/** Uses a deterministic inline fixture to validate controls without external site dependencies. */
public class QualitySteps {
 private UiActions ui;
 @Given("I open the framework validation fixture") public void fixture(){
 WebDriver d=DriverFactory.get();ui=new UiActions(d);
 String html="<html lang='en'><head><title>Fixture</title></head><body><main><h1>Controls</h1><label>Choice<input id='radio' type='radio'></label><button id='replacement'>Action</button><div id='host'></div><script>document.querySelector('#host').attachShadow({mode:'open'}).innerHTML='<button id=inner>Shadow</button>';</script></main></body></html>";
 d.get("data:text/html;base64,"+Base64.getEncoder().encodeToString(html.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
 }
 @Then("fallback locators recover the target") public void fallback(){Assert.assertEquals(ui.visibleWithFallback(By.id("missing"),By.id("replacement")).getText(),"Action");}
 @Then("radio and shadow controls work") public void controls(){ui.radio(By.id("radio"));Assert.assertTrue(ui.selected(By.id("radio")));Assert.assertEquals(ui.shadow(By.id("host"),By.cssSelector("#inner")).getText(),"Shadow");}
 @Then("the fixture passes axe accessibility checks") public void accessibility()throws Exception{String source=Files.readString(Path.of(System.getProperty("axe.path","node_modules/axe-core/axe.min.js")));Map<?,?> result=AccessibilityHelper.scan(DriverFactory.get(),source);Assert.assertTrue(((List<?>)result.get("violations")).isEmpty(),String.valueOf(result.get("violations")));}
 @Then("the fixture matches its approved visual baseline") public void visual()throws Exception{Path baseline=Path.of("visual-baselines",System.getProperty("browser","chrome")+".png");Assert.assertTrue(Files.isRegularFile(baseline),"Approved baseline missing: "+baseline);Assert.assertTrue(VisualHelper.difference(Files.readAllBytes(baseline),ui.screenshot())<=Double.parseDouble(System.getProperty("visual.threshold","0.01")),"Visual difference exceeds threshold");}
}