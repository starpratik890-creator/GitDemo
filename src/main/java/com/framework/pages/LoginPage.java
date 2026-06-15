package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage - Page Object for https://www.saucedemo.com (login screen).
 */
public class LoginPage extends BasePage {

    // ─── Locators ──────────────────────────────────────────────────────────────

    @FindBy(id = "user-name")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement logo;

    // ─── Constructor ───────────────────────────────────────────────────────────

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ─── Page Actions ──────────────────────────────────────────────────────────

    /**
     * Perform a full login: enter credentials and click the login button.
     * @return InventoryPage on success
     */
    public InventoryPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new InventoryPage(driver);
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLogin() {
        click(loginButton);
    }

    // ─── Page State ────────────────────────────────────────────────────────────

    public boolean isLogoDisplayed() {
        return isDisplayed(logo);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(By.cssSelector("[data-test='error']"));
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isLoginButtonEnabled() {
        return loginButton.isEnabled();
    }

    /**
     * Returns true when the page is fully loaded (logo visible).
     */
    public boolean isPageLoaded() {
        return isLogoDisplayed();
    }
}
