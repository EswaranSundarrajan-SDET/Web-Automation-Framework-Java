package com.automation.base;

import com.automation.utils.DriverFactory;
import com.automation.utils.ui.*;

/** Shares scenario-local actions across application pages. */
public abstract class BasePage {
    protected final UiActions ui = new UiActions(DriverFactory.get());
    protected final WaitHelper waits = new WaitHelper(DriverFactory.get());
}
