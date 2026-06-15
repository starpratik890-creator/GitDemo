package com.framework.utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.framework.base.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener - TestNG listener that hooks into test lifecycle
 * for automatic Extent report updates and failure screenshots.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("╔══════════════════════════════════════════╗");
        log.info("  Suite: {}", context.getName());
        log.info("╚══════════════════════════════════════════╝");
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = getTestName(result);
        String desc = result.getMethod().getDescription();
        log.info("▶ Starting: {}", testName);

        ExtentTest test = ExtentReportManager.createTest(testName,
                (desc != null && !desc.isEmpty()) ? desc : testName);
        test.assignCategory(getGroups(result));
        test.assignDevice(System.getProperty("browser",
                com.framework.config.ConfigManager.getInstance().getBrowser()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✔ PASSED: {}", getTestName(result));
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed successfully");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = getTestName(result);
        log.error("✘ FAILED: {} | Reason: {}", testName, result.getThrowable().getMessage());

        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.FAIL, "Test failed: " + result.getThrowable().getMessage());
            test.log(Status.FAIL, result.getThrowable());

            // Capture screenshot on failure
            try {
                WebDriver driver = DriverManager.getDriver();
                if (driver != null) {
                    String screenshotPath = ScreenshotUtil.capture(driver, testName + "_FAIL");
                    if (screenshotPath != null) {
                        test.addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
                    }
                }
            } catch (Exception e) {
                log.warn("Could not attach screenshot: {}", e.getMessage());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚠ SKIPPED: {}", getTestName(result));
        ExtentTest test = ExtentReportManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test skipped: " +
                    (result.getThrowable() != null ? result.getThrowable().getMessage() : "No reason given"));
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("Suite finished: passed={}, failed={}, skipped={}",
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────

    private String getTestName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + " :: " + result.getMethod().getMethodName();
    }

    private String[] getGroups(ITestResult result) {
        String[] groups = result.getMethod().getGroups();
        return (groups.length > 0) ? groups : new String[]{"untagged"};
    }
}
