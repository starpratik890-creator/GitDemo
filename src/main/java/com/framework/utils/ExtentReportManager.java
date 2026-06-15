package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager - Singleton manager for Extent HTML reports.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized void initReports() {
        if (extentReports != null) return;

        try {
            String reportDir = config.getReportPath();
            Files.createDirectories(Paths.get(reportDir));

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String reportPath = reportDir + "TestReport_" + timestamp + ".html";

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle(config.get("report.title", "Test Report"));
            spark.config().setReportName(config.get("report.name", "Automation Results"));
            spark.config().setTimeStampFormat("MMM d, yyyy HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("Browser", config.getBrowser());
            extentReports.setSystemInfo("Environment", config.get("env", "QA"));
            extentReports.setSystemInfo("Base URL", config.getBaseUrl());

            log.info("Extent report initialized: {}", reportPath);
        } catch (Exception e) {
            log.error("Failed to init Extent Reports: {}", e.getMessage());
        }
    }

    public static synchronized ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        testThread.set(test);
        return test;
    }

    public static synchronized ExtentTest createTest(String testName) {
        return createTest(testName, "");
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent report flushed.");
        }
    }
}
