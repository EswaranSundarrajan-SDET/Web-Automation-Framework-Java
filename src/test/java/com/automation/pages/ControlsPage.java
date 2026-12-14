package com.automation.pages;

import com.automation.utils.ConfigReader;
import com.automation.utils.DriverFactory;
import com.automation.base.BasePage;

import org.openqa.selenium.*;
import org.testng.Assert;

/** Exercises real demo controls through common framework actions. */
public class ControlsPage extends BasePage {
    public void open(String path) {
        DriverFactory.get()
                .get(ConfigReader.get("web.url", "https://the-internet.herokuapp.com") + "/" + path);
    }

    public void verify(String control) {
        switch (control) {
            case "checkbox" -> {
                By b = By.cssSelector("#checkboxes input");
                ui.check(b, true);
                Assert.assertTrue(ui.selected(b));
                ui.check(b, false);
                Assert.assertFalse(ui.selected(b));
            }
            case "dropdown" -> {
                By b = By.id("dropdown");
                ui.selectValue(b, "2");
                Assert.assertEquals(ui.value(b), "2");
                ui.selectIndex(b, 1);
                Assert.assertEquals(ui.value(b), "1");
            }
            case "alert" -> {
                ui.click(By.xpath("//button[text()='Click for JS Confirm']"));
                ui.dismissAlert();
                Assert.assertTrue(ui.text(By.id("result")).contains("Cancel"));
            }
            case "window" -> {
                var d = DriverFactory.get();
                String parent = ui.currentWindow();
                var handles = d.getWindowHandles();
                ui.click(By.linkText("Click Here"));
                ui.newWindow(handles);
                Assert.assertEquals(ui.text(By.tagName("h3")), "New Window");
                ui.closeAndRestore(parent);
            }
            case "frame" -> {
                ui.frame("mce_0_ifr");
                Assert.assertTrue(ui.displayed(By.id("tinymce")));
                ui.defaultContent();
            }
            case "dynamic" -> {
                ui.click(By.cssSelector("#start button"));
                Assert.assertTrue(waits.text(By.id("finish"), "Hello World!"));
            }
            case "hover" -> {
                ui.hover(By.cssSelector(".figure"));
                Assert.assertTrue(ui.displayed(By.cssSelector(".figcaption")));
            }
            case "table" -> {
                Assert.assertTrue(ui.rows(By.id("table1")).size() > 1);
            }
            case "keyboard" -> {
                ui.click(By.id("target"));
                ui.keys(Keys.ESCAPE);
                Assert.assertTrue(ui.text(By.id("result")).contains("ESCAPE"));
            }
            case "upload" -> {
                try {
                    var p = java.nio.file.Files.createTempFile("automation", ".txt");
                    try {
                        ui.upload(By.id("file-upload"), p);
                        ui.click(By.id("file-submit"));
                        Assert.assertEquals(
                                ui.text(By.id("uploaded-files")), p.getFileName().toString());
                    } finally {
                        java.nio.file.Files.deleteIfExists(p);
                    }
                } catch (java.io.IOException e) {
                    throw new java.io.UncheckedIOException(e);
                }
            }
            default -> throw new IllegalArgumentException(control);
        }
    }
}
