package com.framework.utils;

import com.framework.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * WaitUtil - Centralized explicit wait helper.
 * Wraps WebDriverWait for all common wait scenarios.
 */
public class WaitUtil {

    private static final Logger log = LogManager.getLogger(WaitUtil.class);
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;
    private final WebDriver driver;

    public WaitUtil(WebDriver driver) {
        this.driver = driver;
        int timeout = ConfigManager.getInstance().getExplicitWait();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    // ─── Visibility ────────────────────────────────────────────────────────────

    public WebElement waitForVisible(By locator) {
        log.debug("Waiting for visibility: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisible(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ─── Clickability ──────────────────────────────────────────────────────────

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    // ─── Presence ──────────────────────────────────────────────────────────────

    public WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ─── Invisibility ──────────────────────────────────────────────────────────

    public boolean waitForInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForInvisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.invisibilityOf(element));
        } catch (StaleElementReferenceException e) {
            return true; // Element gone from DOM = invisible
        }
    }

    // ─── Text ──────────────────────────────────────────────────────────────────

    public boolean waitForTextPresent(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public boolean waitForTextPresent(WebElement element, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    // ─── URL / Title ───────────────────────────────────────────────────────────

    public boolean waitForUrlContains(String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    public boolean waitForTitleContains(String title) {
        return wait.until(ExpectedConditions.titleContains(title));
    }

    // ─── Alert ─────────────────────────────────────────────────────────────────

    public Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    // ─── Number of Elements ────────────────────────────────────────────────────

    public boolean waitForElementCount(By locator, int count) {
        return wait.until(driver -> driver.findElements(locator).size() == count);
    }

    public boolean waitForMinElementCount(By locator, int min) {
        return wait.until(driver -> driver.findElements(locator).size() >= min);
    }

    // ─── Attribute ─────────────────────────────────────────────────────────────

    public boolean waitForAttributeContains(WebElement element, String attribute, String value) {
        return wait.until(ExpectedConditions.attributeContains(element, attribute, value));
    }

    // ─── Custom ────────────────────────────────────────────────────────────────

    public <T> T waitFor(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }

    public <T> T waitFor(Function<WebDriver, T> condition, int timeoutSeconds) {
        WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return customWait.until(condition);
    }

    // ─── Staleness ─────────────────────────────────────────────────────────────

    public boolean waitForStaleness(WebElement element) {
        return wait.until(ExpectedConditions.stalenessOf(element));
    }

    // ─── Short Waits ───────────────────────────────────────────────────────────

    public boolean isQuicklyVisible(By locator) {
        try {
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator)) != null;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ─── Static Sleep (use sparingly) ─────────────────────────────────────────

    public void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
