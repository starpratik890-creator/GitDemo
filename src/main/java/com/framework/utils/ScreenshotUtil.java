package com.framework.utils;

import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil - Captures and saves WebDriver screenshots.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {}

    /**
     * Capture a screenshot and save to the configured path.
     * @return absolute path to the saved screenshot, or null on failure.
     */
    public static String capture(WebDriver driver, String name) {
        if (driver == null) {
            log.warn("Driver is null, cannot capture screenshot");
            return null;
        }
        try {
            String dir = ConfigManager.getInstance().getScreenshotPath();
            Files.createDirectories(Paths.get(dir));

            String timestamp = LocalDateTime.now().format(TIMESTAMP);
            String safeName = name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
            String fileName = safeName + "_" + timestamp + ".png";
            Path dest = Paths.get(dir, fileName);

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(srcFile.toPath(), dest);

            log.info("Screenshot saved: {}", dest.toAbsolutePath());
            return dest.toAbsolutePath().toString();

        } catch (IOException e) {
            log.error("Failed to save screenshot '{}': {}", name, e.getMessage());
            return null;
        }
    }

    /**
     * Capture screenshot as Base64 (useful for embedding in reports).
     */
    public static String captureAsBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture screenshot as base64: {}", e.getMessage());
            return null;
        }
    }
}
