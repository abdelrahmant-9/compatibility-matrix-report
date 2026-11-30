package com.automationexercise.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ProductDetailsPage extends BasePage {

    private final Locator addToCartButton = page.locator("button.cart");
    private final Locator cartModal = page.locator("#cartModal");
    private final Locator viewCartLink = page.locator("#cartModal a[href=\"/view_cart\"]");

    private boolean modalOpen = false;

    public ProductDetailsPage(Page page, String baseUrl) {
        super(page, baseUrl);
    }

    public ProductDetailsPage addToCart() {
        addToCartButton.click();
        cartModal.waitFor(new Locator.WaitForOptions().setState(com.microsoft.playwright.options.WaitForSelectorState.VISIBLE));
        page.waitForTimeout(500); // the modal fades in, wait so the screenshot is not half transparent
        modalOpen = true;
        return this;
    }

    public CartPage viewCart() {
        viewCartLink.click();
        page.waitForURL("**/view_cart");
        return new CartPage(page, baseUrl);
    }

    @Override
    public String focusSelector() {
        // With the "Added!" modal open, keep the view as it is
        return modalOpen ? null : ".product-information";
    }
}
