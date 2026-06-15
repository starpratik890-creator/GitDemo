package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CartPage - Page Object for the shopping cart.
 */
public class CartPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "cart_item")
    private List<WebElement> cartItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> cartItemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> cartItemPrices;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutStepOnePage proceedToCheckout() {
        click(checkoutButton);
        return new CheckoutStepOnePage(driver);
    }

    public InventoryPage continueShopping() {
        click(continueShoppingButton);
        return new InventoryPage(driver);
    }

    public CartPage removeItemByName(String productName) {
        for (WebElement item : cartItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                click(item.findElement(By.cssSelector("[data-test^='remove']")));
                return this;
            }
        }
        throw new RuntimeException("Product not found in cart: " + productName);
    }

    public boolean isPageLoaded() {
        return wait.waitForUrlContains("cart");
    }

    public String getPageTitle() { return getText(pageTitle); }

    public int getCartItemCount() { return cartItems.size(); }

    public boolean isCartEmpty() { return cartItems.isEmpty(); }

    public List<String> getCartItemNames() {
        return cartItemNames.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public boolean containsItem(String productName) {
        return getCartItemNames().stream()
                .anyMatch(n -> n.equalsIgnoreCase(productName));
    }
}
