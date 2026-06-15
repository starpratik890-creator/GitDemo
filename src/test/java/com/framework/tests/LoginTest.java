package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * LoginTest - Validates authentication scenarios on SauceDemo.
 */
public class LoginTest extends BaseTest {

    // ─── Smoke Tests ───────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"},
          description = "Valid credentials should redirect to the inventory page")
    public void testSuccessfulLogin() {
        log("Navigating to login page");
        LoginPage loginPage = new LoginPage(driver);
        assertThat(loginPage.isPageLoaded())
                .as("Login page should be loaded")
                .isTrue();

        log("Logging in with valid credentials");
        InventoryPage inventoryPage = loginPage.login(
                config.getValidUsername(),
                config.getValidPassword()
        );

        log("Verifying redirect to inventory");
        assertThat(inventoryPage.isPageLoaded())
                .as("Should be redirected to inventory page")
                .isTrue();

        assertThat(inventoryPage.getPageTitle())
                .as("Inventory page title should be 'Products'")
                .isEqualToIgnoringCase("Products");
    }

    @Test(groups = {"smoke", "regression"},
          description = "Locked out user should see an error message")
    public void testLockedOutUserLogin() {
        LoginPage loginPage = new LoginPage(driver);

        log("Attempting login with locked_out_user");
        loginPage.enterUsername(config.get("locked.username"))
                 .enterPassword(config.getValidPassword())
                 .clickLogin();

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should be displayed for locked user")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention 'locked out'")
                .containsIgnoringCase("locked out");
    }

    // ─── Regression Tests ──────────────────────────────────────────────────────

    @Test(groups = "regression",
          description = "Invalid credentials should show error message",
          dataProvider = "invalidCredentials")
    public void testLoginWithInvalidCredentials(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);

        log(String.format("Testing login with username='%s'", username));
        loginPage.enterUsername(username)
                 .enterPassword(password)
                 .clickLogin();

        assertThat(loginPage.isErrorDisplayed())
                .as("Error message should appear for invalid credentials")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error message content")
                .containsIgnoringCase(expectedError);
    }

    @Test(groups = "regression",
          description = "Submitting empty form should show validation error")
    public void testEmptyFormSubmission() {
        LoginPage loginPage = new LoginPage(driver);

        log("Clicking login without entering credentials");
        loginPage.clickLogin();

        assertThat(loginPage.isErrorDisplayed())
                .as("Validation error should appear for empty submission")
                .isTrue();

        assertThat(loginPage.getErrorMessage())
                .as("Error should mention username is required")
                .containsIgnoringCase("Username is required");
    }

    @Test(groups = "regression",
          description = "Submitting password only should show username error")
    public void testMissingUsername() {
        LoginPage loginPage = new LoginPage(driver);

        log("Submitting with password only");
        loginPage.enterPassword(config.getValidPassword())
                 .clickLogin();

        assertThat(loginPage.getErrorMessage())
                .containsIgnoringCase("Username is required");
    }

    @Test(groups = "regression",
          description = "Submitting username only should show password error")
    public void testMissingPassword() {
        LoginPage loginPage = new LoginPage(driver);

        log("Submitting with username only");
        loginPage.enterUsername(config.getValidUsername())
                 .clickLogin();

        assertThat(loginPage.getErrorMessage())
                .containsIgnoringCase("Password is required");
    }

    @Test(groups = "regression",
          description = "User should be able to log out successfully")
    public void testLogout() {
        LoginPage loginPage = new LoginPage(driver);

        log("Logging in");
        InventoryPage inventoryPage = loginPage.login(
                config.getValidUsername(),
                config.getValidPassword()
        );

        assertThat(inventoryPage.isPageLoaded()).isTrue();

        log("Logging out");
        LoginPage loginPageAfterLogout = inventoryPage.logout();

        assertThat(loginPageAfterLogout.isPageLoaded())
                .as("Should return to login page after logout")
                .isTrue();

        assertThat(driver.getCurrentUrl())
                .as("URL should be the login page URL")
                .doesNotContain("inventory");
    }

    // ─── Data Provider ─────────────────────────────────────────────────────────

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][] {
            { "wrong_user",                   "secret_sauce",  "do not match" },
            { "standard_user",                "wrong_password","do not match" },
            { "totally_invalid",              "also_invalid",  "do not match" },
        };
    }
}
