# 2. Findings per Cell

**Run date:** 30 Nov 2026 · **Runner:** `mvn test` (Java, TestNG, Playwright for Java 1.65.1) · **Raw data:** [`results/results.json`](../results/results.json)

Every cell ran the same 6-step scenario:

| Step | Action |
|---|---|
| S1 | Open home page |
| S2 | Go to Products from the menu |
| S3 | Search for "top" |
| S4 | Open the first product |
| S5 | Add to cart |
| S6 | Open the cart |

Each step has a screenshot. The script also runs three automatic checks after each step:

- **Overflow:** page wider than the viewport (horizontal scroll)
- **Clipped:** text cut off inside a box that hides overflow
- **Small tap targets:** links/buttons smaller than 24×24 px on touch screens (WCAG 2.5.8)

Automatic checks only point me where to look. **Every finding below was confirmed by looking at the screenshot.** One check result turned out to be a false positive (C11 S6, see below).

## Summary

| Cell | Setup | Scenario | Breaks found |
|---|---|---|---|
| C01 | Chrome mobile 360×800 | 6/6 pass | D01, D02, D03 |
| C02 | Chrome mobile 384×832 | 6/6 pass | D01, D02, D03 |
| C03 | Safari iPhone 414×896 | 6/6 pass | D01, D02, D03 |
| C04 | Safari iPhone 390×844 | 6/6 pass | D01, D02, D03 |
| C05 | Chrome tablet 768×1024 | 6/6 pass | D03, D04 |
| C06 | Chrome 1920×1080 | 6/6 pass | none |
| C07 | Chrome 1536×864 | 6/6 pass | none |
| C08 | Chrome 1366×768 | 6/6 pass | none |
| C09 | Safari Mac 1440×900 | 6/6 pass | none |
| C10 | Firefox 1920×1080 | **Blocked** | not tested (browser did not start, see [01-matrix.md](01-matrix.md#blocked-cell-c10-firefox)) |
| C11 | Chrome 1280×720, 200% zoom | 6/6 pass | none (one check result was a false positive) |
| C12 | Chrome 1366×768, 200% text | 6/6 pass | A01, A02 |
| C13 | Chrome mobile 360×800, 200% text | 6/6 pass | A01, A03, A04, A05, A06, A07 |

**The checkout flow works everywhere it was tested.** The problems are layout problems: content cut off, covered, or too small to tap.

---

## Normal cells (C01–C09)

### D01: Cart table is cut off on phones, so Total and the delete button are hidden
**Cells:** C01, C02, C03, C04 · **Step:** S6 · **Severity:** High

On every phone width the cart table is wider than the screen. Its container (`#cart_info`) hides the overflow, so it does not scroll sideways either. The **Total** column and the **remove item (×)** button cannot be reached at all.

| C01 Chrome 360 | C05 tablet 768 (for comparison) |
|---|---|
| <img src="../results/C01/S6-cart.jpg" width="260"> | <img src="../results/C05/S6-cart.jpg" width="340"> |

- **Expected:** the table fits the screen, stacks, or scrolls sideways.
- **Actual:** the table is cut at "To…" (Total). The user cannot see the order total or remove an item.
- **Automatic check:** `clipped: div#cart_info` in all four cells.

### D02: "Scroll to top" button covers page content on phones
**Cells:** C01, C02, C03, C04 · **Steps:** S4, S5 · **Severity:** Medium

The fixed orange "scroll up" button sits on top of the content in the bottom right corner. On the product page it covers part of the review text box. In C03 (iPhone 414) it covers half of the review **Submit** button.

| C03 Safari 414, product page | C01 Chrome 360, product page |
|---|---|
| <img src="../results/C03/S4-product.jpg" width="260"> | <img src="../results/C01/S4-product.jpg" width="260"> |

- **Expected:** fixed buttons do not cover controls, or the page leaves space for them.
- **Actual:** the "Submit" button is half hidden behind the scroll button.

### D03: Menu links are too small to tap on touch screens
**Cells:** C01–C05 · **Steps:** all · **Severity:** Low

12–16 links per page are smaller than 24×24 px. The top menu links (Home, Products, Cart, Signup / Login, Test Cases …) are only **20 px tall**, and the logo link is 263×16 px.

- **Rule:** WCAG 2.2, 2.5.8 Target Size (Minimum), level AA: 24×24 CSS px.
- **Data:** `smallTargetSamples` in `results.json`, e.g. `a "Home" 57x20`, `a "Cart" 47x20`.

### D04: Cart page scrolls sideways by 6 px on tablet
**Cell:** C05 · **Step:** S6 · **Severity:** Low

At 768 px the page is 774 px wide. The container that holds **Proceed To Checkout** sticks out by 6 px, so the whole page wiggles left and right when the user scrolls.

- **Automatic check:** `overflowPx: 6`, `div.container "Proceed To Checkout" (right edge at 774px)`.
- Small but visible on a real tablet, and it is the only cell with horizontal page overflow.

### Desktop (C06–C09): no breaks
All four desktop cells (Chrome at 1920, 1536, 1366 and Safari Mac at 1440) look correct in every step: no overflow, no clipping, and all cart columns are visible.

---

## Accessibility cells (C11–C13)

These cells test users who zoom the page or use large text. WCAG 1.4.4 *Resize Text* says text must work at 200% without losing content. WCAG 1.4.10 *Reflow* says content must work at 320 CSS px wide without sideways scrolling.

### C11 (200% page zoom): passes
At 200% zoom the 1280 px window acts like a 640 px screen and the site switches to its tablet layout. Everything is readable and the cart table fits.

- The automatic check flagged `#cart_info` as clipped in S6. The screenshot shows all columns and the delete button **fully visible**, so this is a **false positive**: the box is a few pixels taller than its frame but nothing visible is lost.
- Note only: the first screen is all logo and menu, and the hero text starts below the fold. Not a defect.

<img src="../results/C11/S6-cart.jpg" width="420">

### A01: Hero heading "AutomationExercise" is cut off at 200% text
**Cells:** C12, C13 · **Step:** S1 · **WCAG:** 1.4.4

The big slider heading does not wrap. On desktop it shows "AutomationE"; on mobile it shows "AutomationE" with the rest cut by the slider frame.

| C12 desktop 1366 | C13 mobile 360 |
|---|---|
| <img src="../results/C12/S1-home.jpg" width="380"> | <img src="../results/C13/S1-home.jpg" width="220"> |

### A02: Quantity value does not fit in its box at 200% text
**Cell:** C12 · **Step:** S4 · **WCAG:** 1.4.4

The quantity input keeps its small fixed size while its text doubles. The "1" is cut at the bottom and the box sits squeezed under the "Quantity:" label. On mobile (C13) the same box is too short for the number too.

<img src="../results/C12/S4-product.jpg" width="420">

### A03: Cart table shows only 2 of 5 columns at 200% text on mobile
**Cell:** C13 · **Step:** S6 · **WCAG:** 1.4.4, 1.4.10

This is D01 made worse. With large text only **Item** and **Description** fit; Price, Quantity, Total and the delete button are all hidden.

<img src="../results/C13/S6-cart.jpg" width="240">

### A04: Search box placeholder cut and button out of line at 200% text
**Cell:** C13 · **Step:** S2 · **WCAG:** 1.4.4

The search input does not grow with the text: the placeholder reads "Search Pro…" and the text sits half outside the box. The search button is taller than the input and not aligned with it.

<img src="../results/C13/S2-products.jpg" width="240">

### A05: "Scroll to top" button covers text at 200% text
**Cell:** C13 · **Steps:** S2, S4, S6 · **WCAG:** 1.4.4 (content hidden)

With larger text, more content reaches the right edge, so the fixed button now covers real content: the brand counts in the sidebar (S2), the end of "WRITE YOUR REVIEW" (S4) and "All rights" in the footer (S6).

| S4 product | S6 cart footer |
|---|---|
| <img src="../results/C13/S4-product.jpg" width="220"> | <img src="../results/C13/S6-cart.jpg" width="220"> |

### A06: Subscription email placeholder cut at 200% text
**Cell:** C13 · **Steps:** all (footer) · **WCAG:** 1.4.4

The footer email field reads "Your email addr…". It is a placeholder only, so it is low impact, but it is the same root cause as A04 (fixed-height inputs).

### A07: Menu links still under 24 px tall at 200% text on mobile
**Cell:** C13 · **Step:** S1 · **WCAG:** 2.5.8

6 links (Test Cases, APIs list, WOMEN, MEN, KIDS …) are still only 20 px tall even with double text, because the link boxes do not grow with the text.

---

## What the automatic checks missed

The script did **not** flag A01 on C12, A02, A04 or A05. Those were found only by looking at the screenshots:

- The heading in A01 is cut by the slider's own frame (`overflow: hidden` on `.carousel-inner`), and only on mobile did the check catch it.
- Inputs (A02, A04) clip their text inside the browser's own control, which `scrollWidth` does not report.
- Overlaps (D02, A05) are two elements on top of each other, which none of the three checks look for.

**Lesson:** the automatic checks are good at finding where to look, but every cell still needs a human look at the screenshots.
