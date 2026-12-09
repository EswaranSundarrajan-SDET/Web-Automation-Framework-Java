package com.automation.framework.utils;
import java.nio.file.*;
import java.time.Duration;
import org.openqa.selenium.support.ui.FluentWait;
/** Waits for completed local downloads; remote Grid downloads require a separate transfer. */
public final class FileHelper {
 private FileHelper(){}
 public static Path awaitDownload(Path file,Duration timeout){return new FluentWait<>(file).withTimeout(timeout).pollingEvery(Duration.ofMillis(250)).until(p->Files.isRegularFile(p)&&!Files.exists(p.resolveSibling(p.getFileName()+".crdownload"))&&!Files.exists(p.resolveSibling(p.getFileName()+".part"))?p:null);}
}