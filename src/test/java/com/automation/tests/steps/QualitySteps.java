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
 d.manage().window().setSize(new Dimension(1280,900));
 String html="<html lang='en'><head><title>Fixture</title></head><body><main><h1>Controls</h1><label>Choice<input id='radio' type='radio'></label><button id='replacement'>Action</button><div id='host'></div><label>Date<input id='date' type='date'></label><label>Search<input id='search'></label><button id='suggestion' onclick=\"document.getElementById('search').value='Apple'\">Apple</button><label>Range<input id='range' type='range' min='0' max='10' value='0'></label><a id='download' download='fixture.txt' href='data:text/plain,fixture'>Download</a><script>document.querySelector('#host').attachShadow({mode:'open'}).innerHTML='<button id=inner>Shadow</button>';</script></main></body></html>";
 d.get("data:text/html;base64,"+Base64.getEncoder().encodeToString(html.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
 }
 @Then("fallback locators recover the target") public void fallback(){Assert.assertEquals(ui.visibleWithFallback(By.id("missing"),By.id("replacement")).getText(),"Action");}
 @Then("radio and shadow controls work") public void controls(){ui.radio(By.id("radio"));Assert.assertTrue(ui.selected(By.id("radio")));Assert.assertEquals(ui.shadow(By.id("host"),By.cssSelector("#inner")).getText(),"Shadow");}
 @Then("the fixture passes axe accessibility checks") public void accessibility()throws Exception{String source=Files.readString(Path.of(System.getProperty("axe.path","node_modules/axe-core/axe.min.js")));Map<?,?> result=AccessibilityHelper.scan(DriverFactory.get(),source);Assert.assertTrue(((List<?>)result.get("violations")).isEmpty(),String.valueOf(result.get("violations")));}
 @Then("the fixture matches its visual reference") public void visual()throws Exception{Path baseline=Path.of(System.getProperty("visual.reference.dir","visual-baselines"),System.getProperty("browser","chrome")+".png");Assert.assertTrue(Files.isRegularFile(baseline),"Visual reference missing: "+baseline);
 double threshold=Double.parseDouble(System.getProperty("visual.threshold","0.01"));
 if(!(threshold>=0 && threshold<1))throw new IllegalArgumentException("visual.threshold must be in [0,1)");
 byte[] actual=ui.screenshot();
 double difference=VisualHelper.difference(Files.readAllBytes(baseline),actual);
 System.out.printf("Visual difference for %s = %.6f%n",baseline,difference);
 if(difference>threshold){
     Files.createDirectories(Path.of("target","visual-diffs"));
     Files.write(Path.of("target","visual-diffs").resolve(baseline.getFileName()),actual);
     Assert.fail("Changed pixel fraction "+difference+" exceeds "+threshold);
 }
 }
 @Then("date autocomplete and slider controls work") public void advanced(){AdvancedControls controls=new AdvancedControls(DriverFactory.get());controls.date(By.id("date"),java.time.LocalDate.of(2026,12,12));Assert.assertEquals(ui.value(By.id("date")),"2026-12-12");controls.autocomplete(By.id("search"),By.id("suggestion"),"App","Apple");Assert.assertEquals(ui.value(By.id("search")),"Apple");controls.slider(By.id("range"),3);Assert.assertEquals(ui.value(By.id("range")),"3");}
 @Then("the Grid download contains the expected content") public void download()throws Exception{Path dir=Files.createTempDirectory("grid-download-");try{ui.click(By.id("download"));Path file=com.automation.framework.utils.FileHelper.gridDownload(DriverFactory.get(),"fixture.txt",dir,java.time.Duration.ofSeconds(20));Assert.assertEquals(Files.readString(file),"fixture");}finally{try(var paths=Files.walk(dir)){for(Path path:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(path);}}}
 @Then("I capture a visual baseline candidate") public void candidate()throws Exception{Path path=Path.of("target","visual-candidates",System.getProperty("browser","chrome")+".png");Files.createDirectories(path.getParent());Files.write(path,ui.screenshot());}
}
