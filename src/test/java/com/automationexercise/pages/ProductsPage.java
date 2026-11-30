package com.automationexercise.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ProductsPage extends BasePage {

    private final Locator searchInput = page.locator("#search_product");
    private final Locator searchButton = page.locator("#submit_search");
    private final Locator firstProductLink = page.locator("a[href^=\"/product_details/\"]").first();

    private boolean searched = false;

    public ProductsPage(Page page, String baseUrl) {
        super(page, baseUrl);
    }

    public ProductsPage search(String text) {
        searchInput.fill(text);
        searchButton.click();
        page.waitForURL("**/products?search=" + text);
        searched = true;
        return this;
    }

    public ProductDetailsPage openFirstProduct() {
        firstProductLink.click();
        page.waitForURL("**/product_details/**");
        return new ProductDetailsPage(page, baseUrl);
    }

    @Override
    public String focusSelector() {
        // Before search: show the search box. After search: show the results title.
        return searched ? ".features_items .title" : "#search_product";
    }
}
