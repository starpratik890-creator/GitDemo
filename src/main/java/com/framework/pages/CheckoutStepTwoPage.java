package com.framework.pages;

import com.framework.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * CheckoutStepTwoPage - Order summary / review page (step 2 of checkout).
 */
public class CheckoutStepTwoPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".summary_total_label")
    private WebElement totalLabel;

    @FindBy(css = ".summary_tax_label")
    private WebElement taxLabel;

    @FindBy(css = ".summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    public CheckoutStepTwoPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutCompletePage clickFinish() {
        click(finishButton);
        return new CheckoutCompletePage(driver);
    }

    public InventoryPage clickCancel() {
        click(cancelButton);
        return new InventoryPage(driver);
    }

    public String getTotal()    { return getText(totalLabel); }
    public String getTax()      { return getText(taxLabel); }
    public String getSubtotal() { return getText(subtotalLabel); }
    public String getPageTitle(){ return getText(pageTitle); }

    public boolean isPageLoaded() {
        return wait.waitForUrlContains("checkout-step-two");
    }
}
