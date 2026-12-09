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

 /** Clears or appends input without replaying side effects. */
 public void clear(By by){visible(by).clear();}
 public void append(By by,String value){visible(by).sendKeys(value);}
 public String value(By by){return visible(by).getDomProperty("value");}
 public String attribute(By by,String name){return visible(by).getDomAttribute(name);}
 public boolean selected(By by){return visible(by).isSelected();}
 public boolean enabled(By by){return visible(by).isEnabled();}
 public boolean displayed(By by){return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed);}
 /** Changes checkbox state only when needed. */
 public void check(By by,boolean selected){if(selected(by)!=selected)click(by);}
 public void radio(By by){check(by,true);}
 public void selectIndex(By by,int index){new Select(visible(by)).selectByIndex(index);}
 public void selectValue(By by,String value){new Select(visible(by)).selectByValue(value);}
 public void deselectAll(By by){new Select(visible(by)).deselectAll();}
 public java.util.List<String> options(By by){return new Select(visible(by)).getOptions().stream().map(WebElement::getText).toList();}
 public void choose(By trigger,By option){click(trigger);click(option);}
 public void doubleClick(By by){new Actions(driver).doubleClick(visible(by)).perform();}
 public void rightClick(By by){new Actions(driver).contextClick(visible(by)).perform();}
 public void drag(By from,By to){new Actions(driver).dragAndDrop(visible(from),visible(to)).perform();}
 public void hold(By by){new Actions(driver).clickAndHold(visible(by)).perform();}
 public void release(){new Actions(driver).release().perform();}
 public void keys(CharSequence... keys){new Actions(driver).sendKeys(keys).perform();}
 public void dismissAlert(){wait.until(ExpectedConditions.alertIsPresent()).dismiss();}
 public String alertText(){return wait.until(ExpectedConditions.alertIsPresent()).getText();}
 public void alertInput(String text){wait.until(ExpectedConditions.alertIsPresent()).sendKeys(text);}
 public void frame(int index){wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));}
 public void frame(String name){wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(name));}
 public void parentFrame(){driver.switchTo().parentFrame();}
 public String currentWindow(){return driver.getWindowHandle();}
 public void newWindow(java.util.Set<String> previous){String handle=wait.until(d->d.getWindowHandles().stream().filter(h->!previous.contains(h)).findFirst().orElse(null));window(handle);}
 public void closeAndRestore(String parent){driver.close();window(parent);}
 public void scroll(By by){script("arguments[0].scrollIntoView({block:'center'})",visible(by));}
 public void scrollTop(){script("window.scrollTo(0,0)");}
 public void scrollBottom(){script("window.scrollTo(0,document.body.scrollHeight)");}
 public void jsClick(By by){script("arguments[0].click()",visible(by));}
 public void upload(By by,java.nio.file.Path file){if(driver instanceof org.openqa.selenium.remote.RemoteWebDriver remote && "grid".equals(Config.get("execution.mode","local")))remote.setFileDetector(new org.openqa.selenium.remote.LocalFileDetector());driver.findElement(by).sendKeys(file.toAbsolutePath().toString());}
 public java.util.List<java.util.List<String>> rows(By table){return visible(table).findElements(By.cssSelector("tr")).stream().map(row->row.findElements(By.cssSelector("th,td")).stream().map(WebElement::getText).toList()).toList();}
 public WebElement nestedShadow(By child,By... hosts){return wait.until(d->{try{SearchContext context=d;for(By host:hosts)context=context.findElement(host).getShadowRoot();return context.findElement(child);}catch(NoSuchElementException|NoSuchShadowRootException|StaleElementReferenceException e){return null;}});}
 public void refresh(){driver.navigate().refresh();}
 public void back(){driver.navigate().back();}
 public void forward(){driver.navigate().forward();}
 public void clearCookies(){driver.manage().deleteAllCookies();}
 public byte[] screenshot(){return ((TakesScreenshot)driver).getScreenshotAs(OutputType.BYTES);}
 public byte[] screenshot(By by){return visible(by).getScreenshotAs(OutputType.BYTES);}
}
