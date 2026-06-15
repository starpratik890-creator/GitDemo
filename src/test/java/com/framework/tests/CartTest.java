package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.CartPage;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CartTest - Shopping cart management tests.
 */
public class CartTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        inventoryPage = new LoginPage(driver)
                .login(config.getValidUsername(), config.getValidPassword());
    }

    @Test(groups = "regression",
          description = "Cart page should be empty on first visit")
    public void testEmptyCartOnFirstVisit() {
        CartPage cartPage = inventoryPage.goToCart();
        assertThat(cartPage.isPageLoaded()).isTrue();
        assertThat(cartPage.isCartEmpty())
                .as("Cart should be empty initially")
                .isTrue();
    }

    @Test(groups = "regression",
          description = "Added product should appear in cart")
    public void testProductAppearsInCart() {
        String product = "Sauce Labs Backpack";
        inventoryPage.addItemToCartByName(product);

        CartPage cartPage = inventoryPage.goToCart();
        assertThat(cartPage.getCartItemCount()).isEqualTo(1);
        assertThat(cartPage.containsItem(product))
                .as("Cart should contain added item")
                .isTrue();
    }

    @Test(groups = "regression",
          description = "Removing item from cart should clear the cart")
    public void testRemoveItemFromCart() {
        String product = "Sauce Labs Backpack";
        inventoryPage.addItemToCartByName(product);
        CartPage cartPage = inventoryPage.goToCart();

        assertThat(cartPage.getCartItemCount()).isEqualTo(1);

        cartPage.removeItemByName(product);
        assertThat(cartPage.isCartEmpty())
                .as("Cart should be empty after removing item")
                .isTrue();
    }

    @Test(groups = "regression",
          description = "Continue shopping from cart should return to inventory")
    public void testContinueShoppingFromCart() {
        CartPage cartPage = inventoryPage.goToCart();
        InventoryPage returnedInventory = cartPage.continueShopping();

        assertThat(returnedInventory.isPageLoaded())
                .as("Should return to inventory page")
                .isTrue();
    }

    @Test(groups = "regression",
          description = "Multiple products should all appear in cart")
    public void testMultipleProductsInCart() {
        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
        inventoryPage.addItemToCartByName("Sauce Labs Bike Light");

        CartPage cartPage = inventoryPage.goToCart();
        assertThat(cartPage.getCartItemCount()).isEqualTo(2);
        assertThat(cartPage.containsItem("Sauce Labs Backpack")).isTrue();
        assertThat(cartPage.containsItem("Sauce Labs Bike Light")).isTrue();
    }
}
