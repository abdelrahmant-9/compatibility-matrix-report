package com.automationexercise.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

public class HomePage extends BasePage {

    private final Locator productsLink = page.locator("a[href=\"/products\"]").first();

    public HomePage(Page page, String baseUrl) {
        super(page, baseUrl);
    }

    public HomePage open() {
        open("/");
        return this;
    }

    /**
     * Click "Products" in the menu. If the menu link is hidden on this screen size,
     * write it down as a note and open the page directly, so the rest of the scenario can go on.
     */
    public ProductsPage goToProducts(List<String> notes) {
        if (productsLink.isVisible()) {
            productsLink.click();
        } else {
            notes.add("\"Products\" menu link is not visible, opened /products directly");
            open("/products");
        }
        page.waitForURL("**/products");
        return new ProductsPage(page, baseUrl);
    }

    @Override
    public String focusSelector() {
        return null;
    }
}
