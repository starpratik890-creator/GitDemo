package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * ProductDetailPage - Individual product detail view.
 */
public class ProductDetailPage extends BasePage {

    @FindBy(css = ".inventory_details_name")
    private WebElement productName;

    @FindBy(css = ".inventory_details_desc")
    private WebElement productDescription;

    @FindBy(css = ".inventory_details_price")
    private WebElement productPrice;

    @FindBy(css = "[data-test^='add-to-cart']")
    private WebElement addToCartButton;

    @FindBy(css = "[data-test^='remove']")
    private WebElement removeButton;

    @FindBy(id = "back-to-products")
    private WebElement backButton;

    public ProductDetailPage(WebDriver driver) {
        super(driver);
    }

    public ProductDetailPage addToCart() {
        click(addToCartButton);
        return this;
    }

    public InventoryPage goBack() {
        click(backButton);
        return new InventoryPage(driver);
    }

    public String getProductName()        { return getText(productName); }
    public String getProductDescription() { return getText(productDescription); }
    public String getProductPrice()       { return getText(productPrice); }
    public double getProductPriceAsDouble() {
        return Double.parseDouble(getProductPrice().replace("$", ""));
    }
    public boolean isAddToCartVisible()   { return isDisplayed(addToCartButton); }
    public boolean isRemoveVisible()      { return isDisplayed(removeButton); }
}
