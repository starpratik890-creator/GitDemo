package com.framework.base;

import com.framework.config.ConfigManager;
import com.framework.utils.ScreenshotUtil;
import com.framework.utils.WaitUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * BasePage - Abstract parent for all Page Objects.
 * Provides reusable, safe wrappers around WebDriver actions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtil wait;
    protected final Actions actions;
    private static final Logger log = LogManager.getLogger(BasePage.class);
    private static final ConfigManager config = ConfigManager.getInstance();

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtil(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // ─── Navigation ────────────────────────────────────────────────────────────

    public void navigateTo(String url) {
        log.debug("Navigating to: {}", url);
        driver.get(url);
    }

    public void navigateToBaseUrl() {
        navigateTo(config.getBaseUrl());
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public void refreshPage() {
        driver.navigate().refresh();
        log.debug("Page refreshed");
    }

    // ─── Element Actions ────────────────────────────────────────────────────────

    public void click(WebElement element) {
        try {
            wait.waitForClickable(element);
            element.click();
            log.debug("Clicked element: {}", getElementDescription(element));
        } catch (ElementClickInterceptedException e) {
            log.warn("Direct click intercepted, trying JS click");
            jsClick(element);
        }
    }

    public void click(By locator) {
        click(wait.waitForVisible(locator));
    }

    public void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        log.debug("JS clicked element");
    }

    public void type(WebElement element, String text) {
        wait.waitForClickable(element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    public void type(By locator, String text) {
        type(wait.waitForVisible(locator), text);
    }

    public void clearAndType(WebElement element, String text) {
        wait.waitForClickable(element);
        element.sendKeys(Keys.CONTROL + "a");
        element.sendKeys(Keys.DELETE);
        element.sendKeys(text);
    }

    public String getText(WebElement element) {
        wait.waitForVisible(element);
        return element.getText().trim();
    }

    public String getAttributeValue(WebElement element, String attribute) {
        return element.getAttribute(attribute);
    }

    public boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        return element.isEnabled();
    }

    // ─── Dropdown ──────────────────────────────────────────────────────────────

    public void selectByVisibleText(WebElement dropdown, String text) {
        new Select(dropdown).selectByVisibleText(text);
        log.debug("Selected '{}' from dropdown", text);
    }

    public void selectByValue(WebElement dropdown, String value) {
        new Select(dropdown).selectByValue(value);
    }

    public String getSelectedOption(WebElement dropdown) {
        return new Select(dropdown).getFirstSelectedOption().getText();
    }

    // ─── Scroll ────────────────────────────────────────────────────────────────

    public void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    public void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // ─── Hover / Drag ──────────────────────────────────────────────────────────

    public void hoverOver(WebElement element) {
        actions.moveToElement(element).perform();
        log.debug("Hovered over element");
    }

    public void dragAndDrop(WebElement source, WebElement target) {
        actions.dragAndDrop(source, target).perform();
    }

    // ─── Frame / Alert ─────────────────────────────────────────────────────────

    public void switchToFrame(WebElement frameElement) {
        driver.switchTo().frame(frameElement);
    }

    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    public void acceptAlert() {
        wait.waitForAlert();
        driver.switchTo().alert().accept();
    }

    public String getAlertText() {
        wait.waitForAlert();
        return driver.switchTo().alert().getText();
    }

    // ─── Table Utilities ───────────────────────────────────────────────────────

    public int getRowCount(WebElement table) {
        List<WebElement> rows = table.findElements(By.tagName("tr"));
        return rows.size();
    }

    public String getCellText(WebElement table, int row, int col) {
        List<WebElement> rows = table.findElements(By.tagName("tr"));
        List<WebElement> cells = rows.get(row).findElements(By.tagName("td"));
        return cells.get(col).getText().trim();
    }

    // ─── JavaScript Utilities ──────────────────────────────────────────────────

    public Object executeScript(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    public void highlightElement(WebElement element) {
        executeScript("arguments[0].style.border='3px solid red'", element);
    }

    // ─── Screenshot ────────────────────────────────────────────────────────────

    public String takeScreenshot(String name) {
        return ScreenshotUtil.capture(driver, name);
    }

    // ─── Private Helpers ───────────────────────────────────────────────────────

    private String getElementDescription(WebElement element) {
        try {
            String tag = element.getTagName();
            String id = element.getAttribute("id");
            String text = element.getText();
            return String.format("<%s id='%s' text='%s'>", tag,
                    id != null ? id : "N/A",
                    text != null && text.length() > 30 ? text.substring(0, 30) + "..." : text);
        } catch (Exception e) {
            return "[element description unavailable]";
        }
    }
}
