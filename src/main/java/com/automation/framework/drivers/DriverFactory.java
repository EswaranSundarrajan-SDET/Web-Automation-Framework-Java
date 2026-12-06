package com.automation.framework.drivers;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.firefox.*;
import org.openqa.selenium.edge.*;
import com.automation.framework.config.Config;
public final class DriverFactory {
 private static final ThreadLocal<WebDriver> DRIVER=new ThreadLocal<>();
 private DriverFactory(){}
 /** Creates one browser per scenario thread. */
 public static void start(){
 if(DRIVER.get()!=null) throw new IllegalStateException("Driver already started");
 boolean headless=Boolean.parseBoolean(Config.get("headless","true"));
 WebDriver driver=switch(Config.get("browser","chrome")){
 case "chrome" -> {ChromeOptions o=new ChromeOptions(); if(headless)o.addArguments("--headless=new"); yield new ChromeDriver(o);}
 case "firefox" -> {FirefoxOptions o=new FirefoxOptions(); if(headless)o.addArguments("-headless"); yield new FirefoxDriver(o);}
 case "edge" -> {EdgeOptions o=new EdgeOptions(); if(headless)o.addArguments("--headless=new"); yield new EdgeDriver(o);}
 default -> throw new IllegalArgumentException("Unsupported browser");};
 DRIVER.set(driver);
 }
 /** Returns the current scenario browser. */
 public static WebDriver get(){WebDriver d=DRIVER.get(); if(d==null)throw new IllegalStateException("No browser"); return d;}
 /** Releases browser resources even if quitting fails. */
 public static void stop(){try{if(DRIVER.get()!=null)DRIVER.get().quit();}finally{DRIVER.remove();}}
}