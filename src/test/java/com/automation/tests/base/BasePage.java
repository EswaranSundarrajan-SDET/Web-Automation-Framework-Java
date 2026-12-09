package com.automation.tests.base;
import com.automation.framework.drivers.DriverFactory;
import com.automation.framework.ui.*;
/** Shares scenario-local actions across application pages. */
public abstract class BasePage {
 protected final UiActions ui=new UiActions(DriverFactory.get());
 protected final WaitHelper waits=new WaitHelper(DriverFactory.get());
}