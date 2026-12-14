package com.automation.utils.ui;

import com.automation.utils.ConfigReader;
import com.automation.utils.errors.AutomationException;
import com.automation.utils.errors.ExceptionHandler;
import com.automation.utils.Retry;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

public class UiActions {
    private final WebDriver driver;
    private final WebDriverWait wait;

    /** Creates reusable actions for a scenario browser. */
    public UiActions(WebDriver driver) {
        this.driver = driver;
        this.wait =
                new WebDriverWait(
                        driver, Duration.ofSeconds(Long.parseLong(ConfigReader.get("timeout", "15"))));
        wait.ignoring(StaleElementReferenceException.class);
    }

    /** Finds a visible element using explicit polling. */
    public WebElement visible(By locator) {
        try {
            return visibleWithFallback(locator);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI visible", e);
        }
    }

    /** Tries explicitly supplied locators in order; never guesses a target. */
    public WebElement visibleWithFallback(By primary, By... alternatives) {
        try {
            By[] locators = new By[alternatives.length + 1];
            locators[0] = primary;
            System.arraycopy(alternatives, 0, locators, 1, alternatives.length);
            return locate(primary, locators, false);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap(
                    "UI visibleWithFallback", e);
        }
    }

    /** Re-resolve stale or disabled controls while waiting, then issue exactly one click. */
    private WebElement locate(By primary, By[] locators, boolean requireEnabled) {
        return Retry.run(
                "Locate visible element " + primary,
                Integer.parseInt(ConfigReader.get("ui.retry.attempts", "2")),
                200,
                e -> e instanceof TimeoutException || e instanceof StaleElementReferenceException,
                () ->
                        wait.until(d -> {
                            for (By locator : locators) {
                                for (WebElement element : d.findElements(locator)) {
                                    try {
                                        if (element.isDisplayed()
                                                && (!requireEnabled || element.isEnabled()))
                                            return element;
                                    } catch (StaleElementReferenceException ignored) {
                                    }
                                }
                            }
                            return null;
                        }));
    }

    /** Clicks an enabled and visible element. */
    public void click(By locator) {
        try {
            clickWithFallback(locator);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI click", e);
        }
    }

    /** Retries only lookup, not the click itself, to avoid duplicate side effects. */
    public void clickWithFallback(By primary, By... alternatives) {
        try {
            By[] locators = new By[alternatives.length + 1];
            locators[0] = primary;
            System.arraycopy(alternatives, 0, locators, 1, alternatives.length);
            locate(primary, locators, true).click();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI clickWithFallback", e);
        }
    }

    /** Replaces the text in an input. */
    public void type(By locator, String value) {
        try {
            try {
                WebElement e = visible(locator);
                e.clear();
                e.sendKeys(value);
            } catch (RuntimeException e) {
                throw new AutomationException("Input failed: " + locator, e);
            }
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI type", e);
        }
    }

    /** Reads visible text. */
    public String text(By locator) {
        try {
            return visible(locator).getText();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI text", e);
        }
    }

    /** Selects a native dropdown option. */
    public void select(By locator, String value) {
        try {
            new Select(visible(locator)).selectByVisibleText(value);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI select", e);
        }
    }

    /** Moves the pointer over an element. */
    public void hover(By locator) {
        try {
            new Actions(driver).moveToElement(visible(locator)).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI hover", e);
        }
    }

    /** Switches to a frame when available. */
    public void frame(By locator) {
        try {
            wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI frame", e);
        }
    }

    /** Returns to the main document. */
    public void defaultContent() {
        try {
            driver.switchTo().defaultContent();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI defaultContent", e);
        }
    }

    /** Accepts an available alert. */
    public void acceptAlert() {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).accept();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI acceptAlert", e);
        }
    }

    /** Switches to a known window handle. */
    public void window(String handle) {
        try {
            driver.switchTo().window(handle);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI window", e);
        }
    }

    /** Executes a browser script. */
    public Object script(String script, Object... args) {
        try {
            return ((JavascriptExecutor) driver).executeScript(script, args);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI script", e);
        }
    }

    /** Locates an element inside an open shadow root. */
    public WebElement shadow(By host, By child) {
        try {
            return wait.until(d -> d.findElement(host).getShadowRoot().findElement(child));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI shadow", e);
        }
    }

    /** Clears or appends input without replaying side effects. */
    public void clear(By by) {
        try {
            visible(by).clear();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI clear", e);
        }
    }

    public void append(By by, String value) {
        try {
            visible(by).sendKeys(value);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI append", e);
        }
    }

    public String value(By by) {
        try {
            return visible(by).getDomProperty("value");
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI value", e);
        }
    }

    public String attribute(By by, String name) {
        try {
            return visible(by).getDomAttribute(name);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI attribute", e);
        }
    }

    public boolean selected(By by) {
        try {
            return visible(by).isSelected();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI selected", e);
        }
    }

    public boolean enabled(By by) {
        try {
            return visible(by).isEnabled();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI enabled", e);
        }
    }

    public boolean displayed(By by) {
        try {
            return driver.findElements(by).stream().anyMatch(WebElement::isDisplayed);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI displayed", e);
        }
    }

    /** Changes checkbox state only when needed. */
    public void check(By by, boolean selected) {
        try {
            if (selected(by) != selected) click(by);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI check", e);
        }
    }

    public void radio(By by) {
        try {
            check(by, true);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI radio", e);
        }
    }

    public void selectIndex(By by, int index) {
        try {
            new Select(visible(by)).selectByIndex(index);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI selectIndex", e);
        }
    }

    public void selectValue(By by, String value) {
        try {
            new Select(visible(by)).selectByValue(value);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI selectValue", e);
        }
    }

    public void deselectAll(By by) {
        try {
            new Select(visible(by)).deselectAll();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI deselectAll", e);
        }
    }

    public java.util.List<String> options(By by) {
        try {
            return new Select(visible(by)).getOptions().stream().map(WebElement::getText).toList();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI options", e);
        }
    }

    public void choose(By trigger, By option) {
        try {
            click(trigger);
            click(option);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI choose", e);
        }
    }

    public void doubleClick(By by) {
        try {
            new Actions(driver).doubleClick(visible(by)).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI doubleClick", e);
        }
    }

    public void rightClick(By by) {
        try {
            new Actions(driver).contextClick(visible(by)).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI rightClick", e);
        }
    }

    public void drag(By from, By to) {
        try {
            new Actions(driver).dragAndDrop(visible(from), visible(to)).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI drag", e);
        }
    }

    public void hold(By by) {
        try {
            new Actions(driver).clickAndHold(visible(by)).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI hold", e);
        }
    }

    public void release() {
        try {
            new Actions(driver).release().perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI release", e);
        }
    }

    public void keys(CharSequence... keys) {
        try {
            new Actions(driver).sendKeys(keys).perform();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI keys", e);
        }
    }

    public void dismissAlert() {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).dismiss();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI dismissAlert", e);
        }
    }

    public String alertText() {
        try {
            return wait.until(ExpectedConditions.alertIsPresent()).getText();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI alertText", e);
        }
    }

    public void alertInput(String text) {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).sendKeys(text);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI alertInput", e);
        }
    }

    public void frame(int index) {
        try {
            wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI frame", e);
        }
    }

    public void frame(String name) {
        try {
            wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(name));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI frame", e);
        }
    }

    public void parentFrame() {
        try {
            driver.switchTo().parentFrame();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI parentFrame", e);
        }
    }

    public String currentWindow() {
        try {
            return driver.getWindowHandle();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI currentWindow", e);
        }
    }

    public void newWindow(java.util.Set<String> previous) {
        try {
            String handle =
                    wait.until(d ->
                            d.getWindowHandles().stream()
                                    .filter(h -> !previous.contains(h))
                                    .findFirst()
                                    .orElse(null));
            window(handle);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI newWindow", e);
        }
    }

    public void closeAndRestore(String parent) {
        try {
            driver.close();
            window(parent);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI closeAndRestore", e);
        }
    }

    public void scroll(By by) {
        try {
            script("arguments[0].scrollIntoView({block:'center'})", visible(by));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI scroll", e);
        }
    }

    public void scrollTop() {
        try {
            script("window.scrollTo(0,0)");
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI scrollTop", e);
        }
    }

    public void scrollBottom() {
        try {
            script("window.scrollTo(0,document.body.scrollHeight)");
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI scrollBottom", e);
        }
    }

    public void jsClick(By by) {
        try {
            script("arguments[0].click()", visible(by));
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI jsClick", e);
        }
    }

    public void upload(By by, java.nio.file.Path file) {
        try {
            if (driver instanceof org.openqa.selenium.remote.RemoteWebDriver remote
                    && "grid".equals(ConfigReader.get("execution.mode", "local")))
                remote.setFileDetector(new org.openqa.selenium.remote.LocalFileDetector());
            wait.until(ExpectedConditions.presenceOfElementLocated(by))
                    .sendKeys(file.toAbsolutePath().toString());
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI upload", e);
        }
    }

    public java.util.List<java.util.List<String>> rows(By table) {
        try {
            return visible(table).findElements(By.cssSelector("tr")).stream()
                    .map(row ->
                            row.findElements(By.cssSelector("th,td")).stream()
                                    .map(WebElement::getText)
                                    .toList())
                    .toList();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI rows", e);
        }
    }

    public WebElement nestedShadow(By child, By... hosts) {
        try {
            return wait.until(d -> {
                try {
                    SearchContext context = d;
                    for (By host : hosts) context = context.findElement(host).getShadowRoot();
                    return context.findElement(child);
                } catch (NoSuchElementException
                        | NoSuchShadowRootException
                        | StaleElementReferenceException e) {
                    return null;
                }
            });
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI nestedShadow", e);
        }
    }

    public void refresh() {
        try {
            driver.navigate().refresh();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI refresh", e);
        }
    }

    public void back() {
        try {
            driver.navigate().back();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI back", e);
        }
    }

    public void forward() {
        try {
            driver.navigate().forward();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI forward", e);
        }
    }

    public void clearCookies() {
        try {
            driver.manage().deleteAllCookies();
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI clearCookies", e);
        }
    }

    public byte[] screenshot() {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI screenshot", e);
        }
    }

    public byte[] screenshot(By by) {
        try {
            return visible(by).getScreenshotAs(OutputType.BYTES);
        } catch (RuntimeException e) {
            throw ExceptionHandler.wrap("UI screenshot", e);
        }
    }
}
