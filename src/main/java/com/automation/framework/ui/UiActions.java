package com.automation.framework.ui;
import java.time.Duration;
import com.automation.framework.utils.Retry;
import com.automation.framework.errors.AutomationException;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.openqa.selenium.interactions.Actions;
import com.automation.framework.config.Config;
public class UiActions {
 private final WebDriver driver;
 private final WebDriverWait wait;
 /** Creates reusable actions for a scenario browser. */
 public UiActions(WebDriver driver){this.driver=driver;this.wait=new WebDriverWait(driver,Duration.ofSeconds(Long.parseLong(Config.get("timeout","15"))));wait.ignoring(StaleElementReferenceException.class);}
 /** Finds a visible element using explicit polling. */
 public WebElement visible(By locator){return visibleWithFallback(locator);}
 /** Tries explicitly supplied locators in order; never guesses a target. */
 public WebElement visibleWithFallback(By primary,By... alternatives){
 By[] locators=new By[alternatives.length+1];locators[0]=primary;System.arraycopy(alternatives,0,locators,1,alternatives.length);
 return Retry.run("Locate visible element "+primary,Integer.parseInt(Config.get("ui.retry.attempts","2")),200,e->e instanceof TimeoutException||e instanceof StaleElementReferenceException,()->wait.until(d->{
 for(By locator:locators){for(WebElement element:d.findElements(locator)){try{if(element.isDisplayed())return element;}catch(StaleElementReferenceException ignored){}}}return null;
 }));
 }
 /** Clicks an enabled and visible element. */
 public void click(By locator){clickWithFallback(locator);}
 /** Retries only lookup, not the click itself, to avoid duplicate side effects. */
 public void clickWithFallback(By primary,By... alternatives){
 try{WebElement element=visibleWithFallback(primary,alternatives);wait.until(ExpectedConditions.elementToBeClickable(element)).click();}
 catch(RuntimeException e){throw new AutomationException("Click failed: "+primary,e);}
 }
 /** Replaces the text in an input. */
 public void type(By locator,String value){try{WebElement e=visible(locator);e.clear();e.sendKeys(value);}catch(RuntimeException e){throw new AutomationException("Input failed: "+locator,e);}}
 /** Reads visible text. */
 public String text(By locator){return visible(locator).getText();}
 /** Selects a native dropdown option. */
 public void select(By locator,String value){new Select(visible(locator)).selectByVisibleText(value);}
 /** Moves the pointer over an element. */
 public void hover(By locator){new Actions(driver).moveToElement(visible(locator)).perform();}
 /** Switches to a frame when available. */
 public void frame(By locator){wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));}
 /** Returns to the main document. */
 public void defaultContent(){driver.switchTo().defaultContent();}
 /** Accepts an available alert. */
 public void acceptAlert(){wait.until(ExpectedConditions.alertIsPresent()).accept();}
 /** Switches to a known window handle. */
 public void window(String handle){driver.switchTo().window(handle);}
 /** Executes a browser script. */
 public Object script(String script,Object... args){return ((JavascriptExecutor)driver).executeScript(script,args);}
 /** Locates an element inside an open shadow root. */
 public WebElement shadow(By host,By child){return wait.until(d->d.findElement(host).getShadowRoot().findElement(child));}
}