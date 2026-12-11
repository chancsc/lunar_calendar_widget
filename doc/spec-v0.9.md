# Simple Calendar — Spec v0.9

Changes on top of v0.8 (Fei, 11 Dec 2026).

## Big sizes removed

Fei, 11 Dec 2026: remove the 4×2 and 4×1 sizes. All three Big
widgets are gone — Weekday Big (4×1), Lunar Big (4×2), Gregorian Big
(4×2). Their provider classes, manifest receivers, labels, provider
XMLs and preview layouts are removed from the code. The old Big
preview PNGs stay on GitHub unused (snapshot push cannot delete
files); they do not show in the picker and do not affect the build.

## Lunar Small becomes 1×1

Fei, 11 Dec 2026: remove the Lunar 2×1 size, and create a 1×1 based
on the 2×2. Lunar Small is now a 1×1 square (40dp × 40dp) with the
same stacked layout as Lunar Medium — month line small on top, day
large below — just drawn smaller. Same green/red colour rule.

## Gregorian Small becomes 1×1

Fei, 11 Dec 2026: create a 1×1 Gregorian version from the 2×2
version. Gregorian Small is now a 1×1 square (40dp × 40dp) with the
same stacked layout as Gregorian Medium — weekday name on top, big
day, month/year below — just drawn smaller. The text is small at this
size; `fit()` shrinks the weekday and month label to fit the square.

## Weekday unchanged

Weekday keeps Small 2×1 strip (short name) and Medium 2×1 strip
(full name). Only its Big (4×1) was removed.

## Sizes summary (v0.9)

| Widget | Small | Medium | Big |
|---|---|---|---|
| Weekday | 2×1 strip (110×40dp), short name | 2×1 strip (110×40dp), full name | — removed |
| Lunar | 1×1 (40×40dp), month top, day below | 2×2 (110×110dp), same stacked | — removed |
| Gregorian | 1×1 (40×40dp), weekday / day / month stacked | 2×2 (110×110dp), same stacked | — removed |

Six widgets in the picker now (3 kinds × Small / Medium). Picker
previews use the same Thursday 16 Jan 2025 sample, on a white
background. Weekday and Gregorian Small show the language picker on
add; Lunar Small adds straight away.
