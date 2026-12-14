package com.automation.tests.pages;
import org.openqa.selenium.By;
import com.automation.framework.locators.LocatorDefinition;
import java.util.List;
import com.automation.framework.drivers.DriverFactory;
import com.automation.framework.config.Config;
public class LoginPage extends com.automation.tests.base.BasePage {
 private static final LocatorDefinition SUBMIT=new LocatorDefinition(By.cssSelector("button[type=submit]"), List.of(By.xpath("//form[@id='login']//button")));
 /** Opens the login page. */
 public void open(){DriverFactory.get().get(Config.get("web.url","https://the-internet.herokuapp.com")+"/login");}
 /** Submits credentials. */
 public void login(String user,String password){ui.type(By.id("username"),user);ui.type(By.id("password"),password);ui.clickWithFallback(SUBMIT.primary(),SUBMIT.fallback());}
 /** Reads the result message. */
 public String message(){return ui.text(By.id("flash"));}
}
