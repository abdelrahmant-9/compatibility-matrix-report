package com.automationexercise.core;

import com.automationexercise.model.Cell;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Starts the right browser for a cell and sets up the screen it should pretend to be.
 * Same idea as ChromeOptions + mobileEmulation in Selenium, but for three engines.
 */
public class BrowserFactory {

    // Ads change on every load and make screenshots impossible to compare, so I block them.
    private static final Pattern BLOCKED = Pattern.compile(
            "(googlesyndication|doubleclick|googleadservices|adservice|fundingchoices|googletagservices|googletagmanager|google-analytics)");

    private static final Map<String, String> MOBILE_UA = Map.of(
            "chromium", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Mobile Safari/537.36",
            "webkit", "Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Mobile/15E148 Safari/604.1");

    public static Browser launch(Playwright playwright, Cell cell) {
        BrowserType type = switch (cell.engine) {
            case "chromium" -> playwright.chromium();
            case "webkit" -> playwright.webkit();
            case "firefox" -> playwright.firefox();
            default -> throw new IllegalArgumentException("Unknown engine: " + cell.engine);
        };
        return type.launch();
    }

    public static BrowserContext newContext(Browser browser, Cell cell) {
        Browser.NewContextOptions options = new Browser.NewContextOptions();

        if (cell.isZoom200()) {
            // 200% page zoom = the browser lays out the page in half the CSS pixels, drawn 2x bigger
            options.setViewportSize(cell.width / 2, cell.height / 2).setDeviceScaleFactor(2);
        } else {
            options.setViewportSize(cell.width, cell.height).setDeviceScaleFactor(cell.dpr);
        }

        // Phones and tablets: touch screen + mobile user agent (Firefox does not support isMobile)
        if (cell.isTouch() && !cell.engine.equals("firefox")) {
            options.setIsMobile(cell.platform.equals("mobile"))
                    .setHasTouch(true)
                    .setUserAgent(MOBILE_UA.get(cell.engine));
        }

        BrowserContext context = browser.newContext(options);
        context.route(BLOCKED, route -> route.abort());
        return context;
    }
}
