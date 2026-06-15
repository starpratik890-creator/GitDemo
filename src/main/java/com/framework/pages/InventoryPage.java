package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * InventoryPage - Page Object for the SauceDemo products listing page.
 */
public class InventoryPage extends BasePage {

    // ─── Locators ──────────────────────────────────────────────────────────────

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "inventory_item")
    private List<WebElement> inventoryItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> itemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> itemPrices;

    @FindBy(css = "[data-test='product_sort_container']")
    private WebElement sortDropdown;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement burgerMenu;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(id = "inventory_sidebar_link")
    private WebElement allItemsLink;

    // ─── Constructor ───────────────────────────────────────────────────────────

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    // ─── Navigation ────────────────────────────────────────────────────────────

    public CartPage goToCart() {
        click(cartIcon);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(burgerMenu);
        wait.waitForClickable(logoutLink);
        click(logoutLink);
        return new LoginPage(driver);
    }

    public InventoryPage clickAllItems() {
        click(burgerMenu);
        wait.waitForClickable(allItemsLink);
        click(allItemsLink);
        return this;
    }

    // ─── Product Interactions ──────────────────────────────────────────────────

    /**
     * Add the first product to cart and return this page (fluent).
     */
    public InventoryPage addFirstItemToCart() {
        WebElement addBtn = inventoryItems.get(0)
                .findElement(By.cssSelector("[data-test^='add-to-cart']"));
        click(addBtn);
        return this;
    }

    /**
     * Add item by its exact product name.
     */
    public InventoryPage addItemToCartByName(String productName) {
        for (WebElement item : inventoryItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                WebElement addBtn = item.findElement(By.cssSelector("[data-test^='add-to-cart']"));
                click(addBtn);
                return this;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    /**
     * Remove item from cart by product name (if already added).
     */
    public InventoryPage removeItemFromCartByName(String productName) {
        for (WebElement item : inventoryItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                WebElement removeBtn = item.findElement(By.cssSelector("[data-test^='remove']"));
                click(removeBtn);
                return this;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    public ProductDetailPage clickProductByName(String productName) {
        for (WebElement nameEl : itemNames) {
            if (nameEl.getText().equalsIgnoreCase(productName)) {
                click(nameEl);
                return new ProductDetailPage(driver);
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    // ─── Sorting ───────────────────────────────────────────────────────────────

    public InventoryPage sortBy(SortOption option) {
        selectByValue(sortDropdown, option.getValue());
        return this;
    }

    public enum SortOption {
        AZ("az"), ZA("za"), PRICE_LOW_HIGH("lohi"), PRICE_HIGH_LOW("hilo");
        private final String value;
        SortOption(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    // ─── Page State ────────────────────────────────────────────────────────────

    public boolean isPageLoaded() {
        return wait.waitForUrlContains("inventory");
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        return inventoryItems.size();
    }

    public List<String> getAllProductNames() {
        return itemNames.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public List<Double> getAllProductPrices() {
        return itemPrices.stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public int getCartItemCount() {
        try {
            return Integer.parseInt(cartBadge.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isCartBadgeVisible() {
        return isDisplayed(By.cssSelector(".shopping_cart_badge"));
    }
}
