package com.automationexercise.pages;

import com.microsoft.playwright.Page;

public class CartPage extends BasePage {

    public CartPage(Page page, String baseUrl) {
        super(page, baseUrl);
    }

    @Override
    public String focusSelector() {
        return "#cart_info";
    }
}
