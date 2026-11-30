# 3. Defect Ranking by Traffic Share

**Data:** [`data/defects.csv`](../data/defects.csv) · weights from [01-matrix.md](01-matrix.md) · findings from [02-findings.md](02-findings.md)

## How the ranking works

A defect that hits 58% of visitors matters more than one that hits 1%, even if both look the same in a screenshot. So each defect gets two numbers:

1. **Exposure (%)**: the share of traffic that would see it. It is the sum of the weights of the **segments** it affects. A segment is a platform + engine pair (for example *mobile-chromium = 45.17%*). If a defect shows up in two Chromium phone cells, that segment is counted **once**, not twice.
2. **Severity**: how badly it hurts the user.

| Severity | Weight | Meaning |
|---|---|---|
| High | 3 | User cannot see or do something needed to finish the task |
| Medium | 2 | Content or a control is partly hidden, but there is a workaround |
| Low | 1 | Cosmetic, or a guideline is missed without blocking anyone |

**Score = exposure × severity weight.** Higher score = fix first.

Segment weights used:

| Segment | Weight |
|---|---|
| mobile-chromium | 45.17% |
| desktop-chromium | 32.30% |
| mobile-webkit | 13.12% |
| desktop-webkit | 3.02% |
| desktop-gecko | 2.20% (not tested, C10 blocked) |
| tablet-chromium | 1.12% |

## Ranking 1: Layout defects (normal settings)

| Rank | ID | Defect | Segments | Exposure | Severity | Score |
|---|---|---|---|---|---|---|
| 1 | **D01** | Cart table cut off on phones; Total and delete hidden | mobile-chromium + mobile-webkit | **58.29%** | High | **174.87** |
| 2 | D02 | Scroll-to-top button covers content and review Submit on phones | mobile-chromium + mobile-webkit | 58.29% | Medium | 116.58 |
| 3 | D03 | Menu links under 24×24 px on touch screens | mobile-chromium + mobile-webkit + tablet-chromium | 59.41% | Low | 59.41 |
| 4 | D04 | Cart page 6 px horizontal overflow on tablet | tablet-chromium | 1.12% | Low | 1.12 |

Example: D01 appears in C01 and C02 (both mobile-chromium) and C03 and C04 (both mobile-webkit). Exposure = 45.17 + 13.12 = **58.29%**. Score = 58.29 × 3 = **174.87**.

**What this tells the team:** every layout defect is on touch screens. Desktop (38.5% of traffic) is clean. Fixing D01 and D02, both in the mobile cart/product CSS, removes the two highest-scoring problems for almost 6 in 10 visitors.

## Ranking 2: Accessibility defects (200% zoom / 200% text)

StatCounter does not publish how many people zoom or use large text, so these cannot share a real traffic number with the layout defects. I rank them **separately** with the same formula, using the traffic of the platform where the setting was tested as a stand-in. Read the scores only against each other, never against Ranking 1.

| Rank | ID | Defect | Tested in | Base traffic | Severity | Score | WCAG |
|---|---|---|---|---|---|---|---|
| 1 | **A01** | Hero heading cut off | C12 + C13 (desktop + mobile) | 77.47% | Medium | **154.94** | 1.4.4 |
| 2 | **A03** | Cart shows 2 of 5 columns on mobile | C13 | 45.17% | High | 135.51 | 1.4.4, 1.4.10 |
| 3 | A05 | Scroll-to-top button covers text | C13 | 45.17% | Medium | 90.34 | 1.4.4 |
| 4 | A02 | Quantity value does not fit its box | C12 | 32.30% | Medium | 64.60 | 1.4.4 |
| 5 | A04 | Search placeholder cut, button misaligned | C13 | 45.17% | Low | 45.17 | 1.4.4 |
| 5 | A06 | Subscription email placeholder cut | C13 | 45.17% | Low | 45.17 | 1.4.4 |
| 5 | A07 | Menu links still under 24 px | C13 | 45.17% | Low | 45.17 | 2.5.8 |

**My call over the formula:** A03 should be fixed before A01. The formula puts A01 first because it shows up on two platforms, but A03 blocks the cart (High), while A01 only cuts a heading. Fixing D01 will most likely fix A03 too, since they share the same cart table.

C11 (200% page zoom) has no accessibility defects. The site switches to its tablet layout and stays usable.

## Not covered

- **Firefox (2.20%)**: C10 blocked, see [01-matrix.md](01-matrix.md#blocked-cell-c10-firefox).
- **Edge, Opera, Samsung, Brave**: covered by Chromium cells, not tested by name.
- **Real devices**: all cells are emulated in Playwright. D01 and D02 should be checked once on a real iPhone and Android phone before filing.
