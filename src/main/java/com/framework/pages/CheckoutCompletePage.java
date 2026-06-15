package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * CheckoutCompletePage - Order confirmation / thank you page.
 */
public class CheckoutCompletePage extends BasePage {

    @FindBy(className = "complete-header")
    private WebElement confirmationHeader;

    @FindBy(className = "complete-text")
    private WebElement confirmationText;

    @FindBy(id = "back-to-products")
    private WebElement backHomeButton;

    @FindBy(css = ".pony_express")
    private WebElement confirmationImage;

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage clickBackHome() {
        click(backHomeButton);
        return new InventoryPage(driver);
    }

    public String getConfirmationHeader()   { return getText(confirmationHeader); }
    public String getConfirmationText()     { return getText(confirmationText); }
    public boolean isConfirmationDisplayed(){ return isDisplayed(confirmationHeader); }
    public boolean isImageDisplayed()       { return isDisplayed(confirmationImage); }

    public boolean isPageLoaded() {
        return wait.waitForUrlContains("checkout-complete");
    }
}
