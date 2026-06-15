package com.framework.base;

import com.framework.config.ConfigManager;
import com.framework.utils.ExtentReportManager;
import com.framework.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.WebDriver;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;


/**
 * BaseTest - Abstract parent for all test classes.
 * Handles driver lifecycle, reporting, and screenshots.
 */
public abstract class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);
    protected static final ConfigManager config = ConfigManager.getInstance();

    // Thread-local ExtentTest so parallel tests each write to their own node
    protected static final ThreadLocal<ExtentTest> extentTestThread = new ThreadLocal<>();

    protected WebDriver driver;

    // ─── Suite-Level Setup / Teardown ─────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        ExtentReportManager.initReports();
        log.info("═══════════════════════════════════════════════");
        log.info("  TEST SUITE STARTED");
        log.info("═══════════════════════════════════════════════");
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flushReports();
        log.info("═══════════════════════════════════════════════");
        log.info("  TEST SUITE FINISHED");
        log.info("═══════════════════════════════════════════════");
    }

    // ─── Test-Level Setup / Teardown ──────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser", "env"})
    public void setUp(ITestResult result,
                      @Optional String browser,
                      @Optional String env) {
        // Override config from TestNG parameters if provided
        if (browser != null) System.setProperty("browser", browser);
        if (env != null)     System.setProperty("env", env);

        driver = DriverManager.initDriver();
        driver.get(config.getBaseUrl());
        log.info("▶ Test started: {}", result.getMethod().getMethodName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("✘ Test FAILED: {}", testName);
            String path = ScreenshotUtil.capture(driver, testName + "_FAILED");
            ExtentTest test = extentTestThread.get();
            if (test != null && path != null) {
                try {
                    test.addScreenCaptureFromPath(path, "Failure Screenshot");
                } catch (Exception e) {
                    log.warn("Could not attach screenshot to report: {}", e.getMessage());
                }
            }
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            log.info("✔ Test PASSED: {}", testName);
        } else {
            log.warn("⚠ Test SKIPPED: {}", testName);
        }

        DriverManager.quitDriver();
    }

    // ─── Helpers for subclasses ───────────────────────────────────────────────

    protected ExtentTest getExtentTest() {
        return extentTestThread.get();
    }

    protected void log(String message) {
        ExtentTest test = extentTestThread.get();
        if (test != null) test.info(message);
        log.info(message);
    }
}
