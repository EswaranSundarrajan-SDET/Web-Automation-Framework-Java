package com.automation.utils;

import org.openqa.selenium.support.ui.FluentWait;

import java.nio.file.*;
import java.time.Duration;

/** Waits for completed local downloads; remote Grid downloads require a separate transfer. */
public final class FileHelper {
    private FileHelper() {}

    public static Path awaitDownload(Path file, Duration timeout) {
        return new FluentWait<>(file)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(250))
                .until(p ->
                        Files.isRegularFile(p)
                                        && !Files.exists(
                                                p.resolveSibling(p.getFileName() + ".crdownload"))
                                        && !Files.exists(
                                                p.resolveSibling(p.getFileName() + ".part"))
                                ? p
                                : null);
    }

    /** Transfers a completed managed Grid download into a scenario-specific directory. */
    public static Path gridDownload(
            org.openqa.selenium.WebDriver driver, String name, Path directory, Duration timeout)
            throws java.io.IOException {
        if (!Path.of(name).getFileName().toString().equals(name))
            throw new IllegalArgumentException("Expected filename only");
        if (!(driver instanceof org.openqa.selenium.HasDownloads downloads))
            throw new IllegalStateException("Managed downloads unavailable");
        Files.createDirectories(directory);
        new FluentWait<>(downloads)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(250))
                .until(d ->
                        d.getDownloadedFiles().stream()
                                .anyMatch(file -> name.equals(file.getName())));
        downloads.downloadFile(name, directory);
        return awaitDownload(directory.resolve(name), timeout);
    }
}
