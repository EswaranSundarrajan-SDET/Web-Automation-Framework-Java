package com.automation.utils.ui;

import org.openqa.selenium.*;

import java.util.*;

/** Runs a caller-supplied, pinned axe-core script without fetching remote code at runtime. */
public final class AccessibilityHelper {
    private AccessibilityHelper() {}

    public static Map<?, ?> scan(WebDriver driver, String axeSource) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(axeSource);
        Object result =
                js.executeAsyncScript(
                        "const done=arguments[arguments.length-1];"
                            + " window.axe.run().then(done).catch(e=>done({error:String(e)}));");
        if (!(result instanceof Map<?, ?> map)
                || map.containsKey("error")
                || !map.containsKey("violations"))
            throw new IllegalStateException("axe scan failed: " + result);
        return map;
    }
}
