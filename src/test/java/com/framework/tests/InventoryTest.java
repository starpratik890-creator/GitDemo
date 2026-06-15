package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.InventoryPage;
import com.framework.pages.LoginPage;
import com.framework.pages.ProductDetailPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * InventoryTest - Tests for the product listing page.
 */
public class InventoryTest extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEachTest() {
        inventoryPage = new LoginPage(driver)
                .login(config.getValidUsername(), config.getValidPassword());
    }

    // ─── Smoke ─────────────────────────────────────────────────────────────────

    @Test(groups = {"smoke", "regression"},
          description = "Inventory page should load with products after login")
    public void testInventoryPageLoads() {
        assertThat(inventoryPage.isPageLoaded()).isTrue();
        assertThat(inventoryPage.getProductCount())
                .as("There should be 6 products")
                .isEqualTo(6);
    }

    // ─── Regression ────────────────────────────────────────────────────────────

    @Test(groups = "regression",
          description = "Products should be sortable A to Z by name")
    public void testSortByNameAZ() {
        inventoryPage.sortBy(InventoryPage.SortOption.AZ);
        List<String> names = inventoryPage.getAllProductNames();
        List<String> sorted = names.stream().sorted().toList();
        assertThat(names).as("Products should be sorted A-Z").isEqualTo(sorted);
    }

    @Test(groups = "regression",
          description = "Products should be sortable Z to A by name")
    public void testSortByNameZA() {
        inventoryPage.sortBy(InventoryPage.SortOption.ZA);
        List<String> names = inventoryPage.getAllProductNames();
        List<String> sorted = names.stream().sorted(java.util.Comparator.reverseOrder()).toList();
        assertThat(names).as("Products should be sorted Z-A").isEqualTo(sorted);
    }

    @Test(groups = "regression",
          description = "Products should be sortable by price low to high")
    public void testSortByPriceLowToHigh() {
        inventoryPage.sortBy(InventoryPage.SortOption.PRICE_LOW_HIGH);
        List<Double> prices = inventoryPage.getAllProductPrices();
        for (int i = 0; i < prices.size() - 1; i++) {
            assertThat(prices.get(i))
                    .as("Price at index %d should be ≤ price at index %d", i, i + 1)
                    .isLessThanOrEqualTo(prices.get(i + 1));
        }
    }

    @Test(groups = "regression",
          description = "Products should be sortable by price high to low")
    public void testSortByPriceHighToLow() {
        inventoryPage.sortBy(InventoryPage.SortOption.PRICE_HIGH_LOW);
        List<Double> prices = inventoryPage.getAllProductPrices();
        for (int i = 0; i < prices.size() - 1; i++) {
            assertThat(prices.get(i))
                    .as("Price at index %d should be ≥ price at index %d", i, i + 1)
                    .isGreaterThanOrEqualTo(prices.get(i + 1));
        }
    }

    @Test(groups = "regression",
          description = "Adding item to cart should update cart badge count")
    public void testAddItemToCart() {
        assertThat(inventoryPage.isCartBadgeVisible())
                .as("Cart badge should not be visible initially")
                .isFalse();

        inventoryPage.addFirstItemToCart();

        assertThat(inventoryPage.isCartBadgeVisible())
                .as("Cart badge should appear after adding item")
                .isTrue();

        assertThat(inventoryPage.getCartItemCount())
                .as("Cart should show 1 item")
                .isEqualTo(1);
    }

    @Test(groups = "regression",
          description = "Clicking a product name should open the product detail page")
    public void testClickProductOpensDetail() {
        String targetProduct = "Sauce Labs Backpack";
        ProductDetailPage detailPage = inventoryPage.clickProductByName(targetProduct);

        assertThat(detailPage.getProductName())
                .as("Product detail should show correct product name")
                .isEqualTo(targetProduct);

        assertThat(detailPage.getProductPriceAsDouble())
                .as("Backpack price should be $29.99")
                .isEqualTo(29.99);
    }

    @Test(groups = "regression",
          description = "Adding multiple products should update cart badge correctly")
    public void testAddMultipleItemsToCart() {
        inventoryPage.addItemToCartByName("Sauce Labs Backpack");
        assertThat(inventoryPage.getCartItemCount()).isEqualTo(1);

        inventoryPage.addItemToCartByName("Sauce Labs Bike Light");
        assertThat(inventoryPage.getCartItemCount()).isEqualTo(2);

        inventoryPage.addItemToCartByName("Sauce Labs Bolt T-Shirt");
        assertThat(inventoryPage.getCartItemCount()).isEqualTo(3);
    }
}
