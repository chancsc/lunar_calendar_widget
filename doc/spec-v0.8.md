# Simple Calendar — Spec v0.8

Changes on top of v0.7 (Fei, 11 Dec 2026).

## Small widgets (new size)

Fei, 11 Dec 2026: the Big widget seems too big, Medium is just nice —
add a Small size. Decision (Fei, 11 Dec 2026): **Small keeps Medium's
content, just smaller** — same pieces, rearranged to fit a smaller box.

- **Weekday Small:** 2×1 strip (110dp × 40dp) — changed 11 Dec 2026:
  Fei asked for the same 1 × 0.5 proportion as the other Smalls, so
  it is a strip, not a 1×1 square. Shows the weekday in the chosen
  language, shortened to fit the strip:
  - English: Sun, Mon, Tue, Wed, Thu, Fri, Sat
  - Bahasa Melayu: Aha, Isn, Sel, Rab, Kha, Jum, Sab
  - Simplified Chinese: 日, 一, 二, 三, 四, 五, 六
  - Neutral text, system default font, same as Medium/Big. (It is the
    same size as the Weekday Medium strip — the difference is the
    short name.)
- **Lunar Small:** 2×1 strip (110dp × 40dp). Same content as Medium —
  month line (e.g. 十二月小) and day (e.g. 十七) — side by side instead
  of stacked. Same green/red colour rule (red on 初一 / 十五).
- **Gregorian Small:** 2×1 strip (110dp × 40dp). Same content as
  Medium — weekday name, day number, month/year — with the big day on
  the left and weekday + month/year stacked on the right. Day green
  Mon–Sat, red on Sunday; weekday and month label neutral, system font.

All three Small widgets are resizable (min 1×1, up to 2×1 for Lunar /
Gregorian strips, 1×1 for Weekday). Picker previews use the same
Thursday 16 Jan 2025 sample, on a white background like the other
previews (v0.7 white-background rule). Weekday and Gregorian Small
show the language picker on add; Lunar Small adds straight away, like
the other Lunar widgets.

## Config size fix

The config screen used to decide Medium vs Big from the widget's
`minWidth` (≥200dp = Big). That misclassifies Small — a 2×1 Small strip
is as wide as a Medium strip. Size now comes from the provider class
itself (`kindAndSizeForProviderName`), so all nine widgets
(3 kinds × Small / Medium / Big) resolve correctly.

## App icon (design B)

Fei picked design B on 11 Dec 2026 from four designs (A Big 16, B
Calendar page, C Lunar, D White + JAN): a white calendar page with a
green header, binder rings, and a big green "16", on the green
background. Implemented as a PNG foreground
(`res/mipmap-xxxhdpi/ic_launcher_foreground.png`, 432×432, transparent
outside the page) because vector drawables cannot draw the "16" as
text; the adaptive-icon XMLs (`ic_launcher.xml`,
`ic_launcher_round.xml`) point at `@mipmap/ic_launcher_foreground`.
The old vector foreground is left unused. Uploaded to GitHub
11 Dec 2026, commit `b9d6f8d`.

## White-background previews

Fei, 11 Dec 2026: the picker preview was showing but not obvious —
put it on a white background. All six v0.7 preview PNGs were
regenerated on white and the six preview layouts got a white
background (uploaded 11 Dec 2026, commit `6586e5e`). The widgets
themselves stay transparent on the home screen; only the picker
preview is white.

## Sizes summary

| Widget | Small | Medium | Big |
|---|---|---|---|
| Weekday | 2×1 strip (110×40dp), short name | 2×1 strip (110×40dp) | 4×1 strip (250×40dp) |
| Lunar | 2×1 strip (110×40dp), month + day side by side | 2×2 (110×110dp), month top, day below | 4×2 (250×110dp), same stacked |
| Gregorian | 2×1 strip (110×40dp), day left, weekday + month right | 2×2 (110×110dp), weekday top, day, month below | 4×2 (250×110dp), day left, weekday + month right |
