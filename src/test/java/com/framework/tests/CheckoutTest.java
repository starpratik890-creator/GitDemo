package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.*;
import com.framework.utils.TestDataUtil;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CheckoutTest - End-to-end purchase flow tests.
 */
public class CheckoutTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndAddProduct() {
        inventoryPage = new LoginPage(driver)
                .login(config.getValidUsername(), config.getValidPassword());
        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
    }

    @Test(groups = "regression",
          description = "Complete end-to-end checkout flow should succeed")
    public void testSuccessfulCheckout() {
        log("Proceeding to cart");
        CartPage cartPage = inventoryPage.goToCart();
        assertThat(cartPage.getCartItemCount()).isEqualTo(1);

        log("Proceeding to checkout step 1");
        CheckoutStepOnePage stepOne = cartPage.proceedToCheckout();
        assertThat(stepOne.isPageLoaded()).isTrue();

        log("Filling in customer information");
        CheckoutStepTwoPage stepTwo = stepOne.fillFormAndContinue(
                TestDataUtil.randomFirstName(),
                TestDataUtil.randomLastName(),
                TestDataUtil.randomZip()
        );

        log("Verifying order summary");
        assertThat(stepTwo.isPageLoaded()).isTrue();
        assertThat(stepTwo.getTotal())
                .as("Total label should be present")
                .contains("Total");

        log("Finishing the order");
        CheckoutCompletePage completePage = stepTwo.clickFinish();

        log("Verifying order confirmation");
        assertThat(completePage.isPageLoaded()).isTrue();
        assertThat(completePage.isConfirmationDisplayed()).isTrue();
        assertThat(completePage.getConfirmationHeader())
                .as("Confirmation header should show success message")
                .containsIgnoringCase("Thank you");
    }

    @Test(groups = "regression",
          description = "Checkout with empty first name should show validation error")
    public void testCheckoutValidation_EmptyFirstName() {
        CheckoutStepOnePage stepOne = inventoryPage.goToCart().proceedToCheckout();

        stepOne.fillForm("", "Smith", "12345").clickContinue();

        assertThat(stepOne.isErrorDisplayed()).isTrue();
        assertThat(stepOne.getErrorMessage()).containsIgnoringCase("First Name is required");
    }

    @Test(groups = "regression",
          description = "Checkout with empty last name should show validation error")
    public void testCheckoutValidation_EmptyLastName() {
        CheckoutStepOnePage stepOne = inventoryPage.goToCart().proceedToCheckout();

        stepOne.fillForm("John", "", "12345").clickContinue();

        assertThat(stepOne.isErrorDisplayed()).isTrue();
        assertThat(stepOne.getErrorMessage()).containsIgnoringCase("Last Name is required");
    }

    @Test(groups = "regression",
          description = "Checkout with empty zip should show validation error")
    public void testCheckoutValidation_EmptyZip() {
        CheckoutStepOnePage stepOne = inventoryPage.goToCart().proceedToCheckout();

        stepOne.fillForm("John", "Smith", "").clickContinue();

        assertThat(stepOne.isErrorDisplayed()).isTrue();
        assertThat(stepOne.getErrorMessage()).containsIgnoringCase("Postal Code is required");
    }

    @Test(groups = "regression",
          description = "Cancelling checkout step 1 should return to cart")
    public void testCancelCheckoutStepOne() {
        CartPage cartPage = inventoryPage.goToCart();
        CheckoutStepOnePage stepOne = cartPage.proceedToCheckout();

        CartPage returnedCart = stepOne.clickCancel();
        assertThat(returnedCart.isPageLoaded()).isTrue();
    }

    @Test(groups = "regression",
          description = "Cancelling order review should return to inventory")
    public void testCancelCheckoutStepTwo() {
        CheckoutStepTwoPage stepTwo = inventoryPage.goToCart()
                .proceedToCheckout()
                .fillFormAndContinue("John", "Smith", "12345");

        InventoryPage returned = stepTwo.clickCancel();
        assertThat(returned.isPageLoaded()).isTrue();
    }

    @Test(groups = "regression",
          description = "Back home from confirmation should return to inventory")
    public void testBackHomeAfterCheckout() {
        CheckoutCompletePage completePage = inventoryPage.goToCart()
                .proceedToCheckout()
                .fillFormAndContinue("John", "Smith", "90210")
                .clickFinish();

        assertThat(completePage.isPageLoaded()).isTrue();

        InventoryPage returnedInventory = completePage.clickBackHome();
        assertThat(returnedInventory.isPageLoaded()).isTrue();
        assertThat(returnedInventory.getCartItemCount())
                .as("Cart should be empty after completing order")
                .isEqualTo(0);
    }
}
