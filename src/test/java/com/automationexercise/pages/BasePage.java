package com.automationexercise.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.LoadState;

/**
 * Shared helpers for all pages.
 * Playwright waits for elements by itself before click/fill, so there is no WebDriverWait here.
 */
public abstract class BasePage {

    protected final Page page;
    protected final String baseUrl;

    protected BasePage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;
    }

    /** The site is sometimes slow: wait for the HTML, give images up to 15 s, and retry once. */
    protected void open(String path) {
        for (int attempt = 1; ; attempt++) {
            try {
                page.navigate(baseUrl + path, new Page.NavigateOptions().setTimeout(45_000)
                        .setWaitUntil(com.microsoft.playwright.options.WaitUntilState.DOMCONTENTLOADED));
                try {
                    page.waitForLoadState(LoadState.LOAD, new Page.WaitForLoadStateOptions().setTimeout(15_000));
                } catch (PlaywrightException slowImages) {
                    // fine: the page is usable, only some images are still loading
                }
                return;
            } catch (PlaywrightException e) {
                if (attempt == 2) throw e;
            }
        }
    }

    /**
     * The part of the page this step is about. The test scrolls it to the top of the screen
     * before the screenshot, so phone screenshots show the content and not only the menu.
     * Null = keep the page where it is.
     */
    public abstract String focusSelector();
}
