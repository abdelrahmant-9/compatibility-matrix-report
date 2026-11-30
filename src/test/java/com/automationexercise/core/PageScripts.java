package com.automationexercise.core;

import com.microsoft.playwright.Page;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Runs the JavaScript files in src/test/resources/js inside the page
 * (like JavascriptExecutor in Selenium).
 */
public class PageScripts {

    private static final String LAYOUT_CHECK = read("/js/layout-check.js");
    private static final String TEXT_SCALE = read("/js/text-scale.js");

    /** Overflow, clipped text and small tap targets. See layout-check.js. */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> checkLayout(Page page, boolean isTouch) {
        return (Map<String, Object>) page.evaluate(LAYOUT_CHECK, isTouch);
    }

    /** Doubles every font size on the page, to test 200% text. */
    public static void applyTextScale(Page page) {
        page.evaluate(TEXT_SCALE);
    }

    private static String read(String resource) {
        try (InputStream in = PageScripts.class.getResourceAsStream(resource)) {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            // Drop the comment lines at the top, Playwright expects the file to start with the function
            return text.lines().filter(l -> !l.startsWith("//")).collect(Collectors.joining("\n"));
        } catch (IOException | NullPointerException e) {
            throw new RuntimeException("Could not read " + resource, e);
        }
    }
}
