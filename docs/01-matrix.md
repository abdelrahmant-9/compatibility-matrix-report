# 1. Device / Browser Matrix and Rationale

**Site under test:** https://automationexercise.com
**Traffic data:** StatCounter Global Stats, worldwide, **October 2026** (raw numbers in [`data/traffic-share.csv`](../data/traffic-share.csv)).

## How I picked the cells
A full matrix (3 engines × 10+ viewports × 3 modes) is 90+ cells. Most of them would repeat the same result. I picked cells with three rules:

1. **Cover the traffic first.** Mobile is 59.9% of all traffic, desktop 38.5%, tablet 1.6%. So mobile gets the most cells.
2. **Test engines, not brand names.** Chrome, Edge, Samsung Internet, Opera and Brave all use **Chromium**. If a layout works in Chrome it almost always works in Edge, so one Chromium cell covers them. Safari = **WebKit**, Firefox = **Gecko**, and those need their own cells.
3. **Pick viewports at real breakpoints.** Use the most common real resolutions, plus sizes that sit on CSS breakpoints (768 px tablet, 1366 px small laptop), because that is where layouts usually break.

## Traffic weight per engine and platform
`weight = platform share × share of that engine's browsers on the platform`

| Segment | Calculation | Weight |
|---|---|---|
| Mobile · Chromium | 59.90% × (70.37 + 3.16 + 1.88)% | **45.17%** |
| Mobile · WebKit | 59.90% × 21.91% | **13.12%** |
| Desktop · Chromium | 38.51% × (66.98 + 13.24 + 2.65 + 1.01)% | **32.30%** |
| Desktop · WebKit | 38.51% × 7.83% | **3.02%** |
| Desktop · Gecko | 38.51% × 5.72% | **2.20%** |
| Tablet · Chromium | 1.59% × (54.77 + 12.24 + 1.47 + 1.15 + 0.99)% | **1.12%** |

## The matrix (13 cells)
| Cell | Engine | Viewport (CSS px) | Mode | Represents | Weight | Why this cell |
|---|---|---|---|---|---|---|
| C01 | Chromium | 360×800 | normal | Android Chrome | 45.17% | #2 mobile resolution (8.57%), narrowest common phone |
| C02 | Chromium | 384×832 | normal | Android Chrome | 45.17% | #3 mobile resolution (7.24%) |
| C03 | WebKit | 414×896 | normal | iPhone Safari | 13.12% | #1 mobile resolution (12.67%), iPhone size |
| C04 | WebKit | 390×844 | normal | iPhone Safari | 13.12% | #4 mobile resolution (5.33%), current iPhone size |
| C05 | Chromium | 768×1024 | normal | Android tablet | 1.12% | Sits exactly on the common 768 px breakpoint |
| C06 | Chromium | 1920×1080 | normal | Chrome / Edge desktop | 32.30% | #1 desktop resolution (27.82%) |
| C07 | Chromium | 1536×864 | normal | Chrome / Edge laptop | 32.30% | #2 desktop (9.13%), 1920 screen at 125% Windows scaling |
| C08 | Chromium | 1366×768 | normal | Chrome / Edge | 32.30% | #4 desktop (7.48%), smallest common laptop |
| C09 | WebKit | 1440×900 | normal | Mac Safari | 3.02% | Default MacBook viewport |
| C10 | Gecko | 1920×1080 | normal | Firefox | 2.20% | Only Gecko cell, most common desktop size. **Blocked in this run**, see below |
| C11 | Chromium | 1280×720 @ **200% zoom** | zoom | Low-vision desktop users | — | WCAG 1.4.10 Reflow; acts like a 640 px window |
| C12 | Chromium | 1366×768 + **200% text** | text | Low-vision desktop users | — | WCAG 1.4.4 Resize Text |
| C13 | Chromium | 360×800 + **200% text** | text | Android "Font size: Largest" users | — | WCAG 1.4.4 on the most common phone |

Cells C11–C13 have no traffic weight: StatCounter does not publish how many people use zoom or large text. Their defects are ranked separately as accessibility defects (see [03-defect-ranking.md](03-defect-ranking.md)).

## What I left out, and why
| Left out | Reason |
|---|---|
| Edge, Opera, Samsung Internet, Brave | Same Chromium engine as Chrome, covered by C01–C08 |
| Firefox mobile | 0.61% of mobile = 0.37% of all traffic |
| iPad Safari | 1.59% × 28.51% = 0.45% of all traffic |
| 800×600 desktop | 8.85% in the data, but this size is almost always bots and old VMs, not real users |
| 2560×1440 | Wider than the site's max content width. The extra space is empty, so it does not add risk |
| Real devices | No device lab. See limitations below |

## Limitations (read before trusting the results)
- I use **Playwright's browser engines**, not real phones. "iPhone Safari" here is **WebKit with a mobile viewport, touch and user agent**. It catches layout and CSS problems, but not iOS-only bugs (e.g. the iOS keyboard, safe areas).
- Chrome on iPhone uses WebKit, but StatCounter counts it as "Chrome". So the real WebKit mobile share is a bit **higher** than 13.12%.
- **200% page zoom** (C11) is emulated as a 640×360 CSS viewport at 2× pixel density. That is what the browser does when you zoom a 1280×720 window to 200%.
- **200% text** (C12, C13) is emulated by doubling the computed font size of every element and keeping the page width. This is the same effect as Firefox "Zoom text only" or Android "Font size".
- Ads are blocked during the run so screenshots are repeatable. Ad slots can cause their own layout problems that this run will not show.

## Blocked cell: C10 (Firefox)

C10 was planned but could not be run. Playwright's Firefox build (firefox-1572) does not start on this machine: it stops with *"Could not find profile folder"* before opening any page. I tried a fresh reinstall, a different temp folder, a persistent profile and headed mode, and none of them worked. The runner now records the cell as **blocked** instead of crashing, so the rest of the matrix still runs.

What this means for the report: Gecko traffic (2.20%) is **not covered**. No defect in the ranking is marked as affecting Firefox, but that is "not tested", not "passed". Next step is to run C10 on another machine or in CI on Linux.
