package com.automationexercise.tests;

import com.automationexercise.core.BrowserFactory;
import com.automationexercise.core.PageScripts;
import com.automationexercise.core.ResultStore;
import com.automationexercise.model.Cell;
import com.automationexercise.model.CellResult;
import com.automationexercise.model.Matrix;
import com.automationexercise.model.StepResult;
import com.automationexercise.pages.BasePage;
import com.automationexercise.pages.CartPage;
import com.automationexercise.pages.HomePage;
import com.automationexercise.pages.ProductDetailsPage;
import com.automationexercise.pages.ProductsPage;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Runs the same 6-step shopping scenario in every cell of data/matrix.json.
 * One TestNG test per cell (DataProvider). Every step gets a screenshot and layout checks.
 *
 * The test FAILS only when the scenario itself breaks (a step cannot be done).
 * Layout problems (overflow, clipped text, small targets) do not fail the test:
 * they are saved to results/results.json and reviewed with the screenshots.
 *
 * Run all cells:   mvn test
 * Run some cells:  mvn test -Dcells=C03,C13
 */
public class CompatibilityMatrixTest {

    private static final String MATRIX_FILE = "data/matrix.json";
    private static final String RESULTS_DIR = "results";

    private Matrix matrix;
    private Playwright playwright;
    private ResultStore store;

    @BeforeClass
    public void setUp() {
        matrix = Matrix.load(MATRIX_FILE);
        playwright = Playwright.create();
        List<String> ids = cellsToRun().stream().map(c -> c.id).toList();
        store = new ResultStore(RESULTS_DIR + "/results.json", ids);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (playwright != null) playwright.close();
    }

    @DataProvider(name = "cells")
    public Object[][] cells() {
        if (matrix == null) matrix = Matrix.load(MATRIX_FILE);
        return cellsToRun().stream().map(c -> new Object[]{c}).toArray(Object[][]::new);
    }

    /** All cells, or only the ones given with -Dcells=C01,C02 */
    private List<Cell> cellsToRun() {
        String only = System.getProperty("cells", "").trim();
        if (only.isEmpty()) return matrix.cells;
        List<String> ids = Arrays.asList(only.split("\\s*,\\s*"));
        return matrix.cells.stream().filter(c -> ids.contains(c.id)).toList();
    }

    @Test(dataProvider = "cells")
    public void shoppingScenarioWorks(Cell cell) {
        CellResult result = new CellResult(cell);

        // If the browser itself will not start, record the cell as blocked instead of stopping the whole run
        Browser browser;
        try {
            browser = BrowserFactory.launch(playwright, cell);
        } catch (Exception e) {
            String reason = launchError(e.getMessage());
            result.blocked = true;
            result.blockedReason = cell.engine + " did not launch: " + reason;
            store.save(result);
            System.out.println(cell.id + " BLOCKED  " + result.blockedReason);
            throw new SkipException(result.blockedReason);
        }

        try (BrowserContext context = BrowserFactory.newContext(browser, cell)) {
            Page page = context.newPage();
            Runner run = new Runner(cell, page, result);

            HomePage home = new HomePage(page, matrix.site);
            ProductsPage[] products = new ProductsPage[1];
            ProductDetailsPage[] details = new ProductDetailsPage[1];

            run.step("S1-home", "Open home page", notes -> home.open());
            run.step("S2-products", "Go to Products from the menu", notes -> products[0] = home.goToProducts(notes));
            run.step("S3-search", "Search for \"top\"", notes -> products[0].search("top"));
            run.step("S4-product", "Open the first product", notes -> details[0] = products[0].openFirstProduct());
            run.step("S5-add-to-cart", "Add to cart", notes -> details[0].addToCart());
            run.step("S6-cart", "Open the cart", notes -> details[0].viewCart());

            store.save(result);
            Assert.assertNull(run.firstError, cell.id + " scenario failed");
        } finally {
            browser.close();
        }
    }

    /** Browser launch errors are long logs. Keep the one line that explains the problem. */
    private static String launchError(String message) {
        List<String> lines = message.lines().map(String::trim).filter(l -> !l.isEmpty()).toList();
        for (String hint : List.of("Could not find", "Failed to launch", "Executable doesn't exist")) {
            for (String line : lines) {
                if (line.contains(hint)) return line.replaceAll("^(message=)?(\\[pid=\\d+\\])?(\\[err\\])?\\s*", "");
            }
        }
        return lines.isEmpty() ? "unknown error" : lines.get(0);
    }

    /** Runs the steps of one cell in order. After the first failed step, the rest are skipped. */
    private static class Runner {
        private final Cell cell;
        private final Page page;
        private final CellResult result;
        private String firstError;

        Runner(Cell cell, Page page, CellResult result) {
            this.cell = cell;
            this.page = page;
            this.result = result;
        }

        void step(String id, String name, Function<List<String>, BasePage> action) {
            StepResult step = new StepResult(id, name);
            result.steps.add(step);

            if (firstError != null) {
                step.status = "skipped";
                step.notes.add("earlier step failed");
                return;
            }

            BasePage current = null;
            try {
                current = action.apply(step.notes);
                if (cell.isText200()) PageScripts.applyTextScale(page);
            } catch (Exception e) {
                step.status = "fail";
                step.error = e.getMessage().lines().findFirst().orElse("");
                firstError = id + ": " + step.error;
            }

            scrollToFocus(current);

            Path shot = Paths.get(RESULTS_DIR, cell.id, id + ".jpg");
            try {
                page.screenshot(new Page.ScreenshotOptions().setPath(shot)
                        .setType(com.microsoft.playwright.options.ScreenshotType.JPEG).setQuality(72));
                step.screenshot = shot.toString();
            } catch (Exception ignored) {
                // no screenshot if the page is gone, the error is already recorded
            }

            try {
                step.checks = PageScripts.checkLayout(page, cell.isTouch());
            } catch (Exception e) {
                step.checks = Map.of("error", String.valueOf(e.getMessage()));
            }

            System.out.printf("%s %-15s %s%s  overflow=%spx clipped=%s small=%s%n",
                    cell.id, id, step.status, step.error == null ? "" : "  " + step.error,
                    step.checks.getOrDefault("overflowPx", "?"),
                    step.checks.get("clipped") instanceof List<?> l ? l.size() : "?",
                    step.checks.getOrDefault("smallTargets", "-"));
        }

        /** Scroll the important part of the step to the top, so the screenshot shows it. */
        private void scrollToFocus(BasePage current) {
            if (current == null || current.focusSelector() == null) return;
            try {
                page.locator(current.focusSelector()).first().evaluate(
                        "el => window.scrollTo(0, Math.max(0, el.getBoundingClientRect().top + window.scrollY - 16))");
                page.waitForTimeout(300);
            } catch (Exception ignored) {
                // element not there: keep the page where it is
            }
        }
    }
}
