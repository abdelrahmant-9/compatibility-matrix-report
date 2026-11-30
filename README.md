# Compatibility Matrix Report

Where does [automationexercise.com](https://automationexercise.com) break across browsers, screen sizes and large text, and how many users does each break affect?

**Java · Maven · TestNG · Playwright · Page Objects**

## Results

- **13 cells** (Chrome, Safari and Firefox engines on phone, tablet and desktop, plus 200% zoom and 200% text). **12 ran**; Firefox was blocked on this machine.
- The shopping flow (home → search → product → cart) **passed in every cell**.
- **11 layout and accessibility defects**, all on phones and tablets. Desktop is clean.

| # | Top defects | Users affected | Severity |
|---|---|---|---|
| 1 | Cart table cut off on phones, so the Total and delete button are hidden | 58% | High |
| 2 | "Scroll to top" button covers the review Submit button on phones | 58% | Medium |
| 3 | Menu links too small to tap (under 24 px) | 59% | Low |

<img src="results/C01/S6-cart.jpg" width="240" alt="Cart table cut off on a 360px phone">

## Report

1. [Matrix](docs/01-matrix.md): which 13 cells, and why, based on StatCounter traffic data
2. [Findings](docs/02-findings.md): every break with its screenshot
3. [Defect ranking](docs/03-defect-ranking.md): defects ranked by share of traffic × severity

## Run it

```bash
mvn test                    # all cells
mvn test -Dcells=C03,C13    # some cells
```

Screenshots go to `results/<cell>/`, and the check results go to `results/results.json`.

## Notes

- **Why Playwright and not Selenium:** Selenium can only emulate phones in Chrome. Playwright can also emulate Safari on iPhone, which is about a quarter of mobile traffic.
- **Every defect was confirmed by eye.** The automatic checks only point to where to look.
- **Limits:** emulated devices, not real phones. Firefox not tested (Playwright's Firefox does not start on this macOS version).
