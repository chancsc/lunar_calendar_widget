# Simple Calendar: Spec (v0.7)

## Overview
An Android app with three home-screen widgets: a weekday widget, a lunar calendar widget, and a Gregorian calendar widget. Each comes in medium and big sizes.

App name: **Simple Calendar**
Package: `com.skyblue.simplecalendar` (dev flavour `com.skyblue.simplecalendar.dev`)
Repo: `chancsc/lunar_calendar_widget`
First version: **1.0.0** (dev build 1.0.0-dev)
Min SDK: **API 24** (Android 7.0 and up, as `ChineseCalendar` needs)
Google / Firebase side: not created yet. Test on device first — lean widget-only build, no backend, no billing, no network.
Builds: via GitHub Actions, like Macro Stack.

## Shared rules
- **Sizes:** Medium 2×2 cells and Big 4×2 cells as a starting point for all three widgets. Confirm exact sizes on a real device before finalising layouts.
- **Background:** Transparent. The home wallpaper shows through.
- **Theme:** All widgets follow the phone's light/dark setting. Neutral text is black in light mode, white in dark mode. Green and red stay the same in both modes.
- **Colours** (sampled from Fei's calendar photos, 10 Dec 2026):
  - Green: ~`#04A44A`
  - Red: ~`#F5260F`
  - Judge both on a real phone once built.
- **Fonts:** Noto Serif SC Black for lunar Chinese characters. Anton for Gregorian numerals. System default font for all other text (weekday lines, Gregorian month label). All are SIL Open Font License where applicable; download Noto Serif SC Black and Anton from Google Fonts and bundle them in `assets/`.
- **Rendering:** Each widget draws its text to a `Bitmap` with `Canvas` and `Typeface.createFromAsset()`, then shows it in an `ImageView`. Widgets cannot load custom fonts through `RemoteViews` directly.
- **Picker preview:** Each widget has its own preview layout (`widget_preview_<kind>_<size>`) showing a sample — Thursday 16 Jan 2025 (lunar 十二月小, 十七) — so the widget picker shows what the widget will look like. The preview uses the system font, so the typeface differs slightly from the real widget (Anton / Noto Serif SC Black). `previewLayout` shows on Android 12 and up; each widget also has a `previewImage` PNG in `res/drawable-xxxhdpi/` (same sample) so the picker shows a preview on older phones too.
- **Refresh:** Update at midnight, on `ACTION_DATE_CHANGED`, when the widget is first added, and after a reboot (`BOOT_COMPLETED`).
- **Tap:** Tapping a widget does nothing in v0.1.
- **Long-press:** A long-press on a widget belongs to the launcher (resize / remove menu). The app cannot pop up its own config menu from a long-press.

## Info screen
Tapping the app icon opens a simple info screen showing:
- App name and version
- How to add a widget
- The added widgets, with their language settings — language can be changed from here later, without removing and re-adding the widget.

## Configuration
- Weekday and Gregorian widgets show a language picker when added. Pick a language, then tap Add.
- Lunar widget has no config screen. Adding it goes straight to the home screen.
- Language is stored per widget instance, so widgets can differ.

## Widget 1: Weekday
- Shows the day of the week in the chosen language only — one line (changed in v0.5, Fei 10 Dec 2026; v0.4 showed all three languages stacked).
- Names:
  - English: Monday to Sunday
  - Bahasa Melayu: Isnin, Selasa, Rabu, Khamis, Jumaat, Sabtu, Ahad
  - Simplified Chinese: 星期一 to 星期日
- Language set per widget instance in the configuration screen (see Configuration above), and changeable later from the info screen.
- **Colour:** Neutral text — black in light mode, white in dark mode.
- **Font:** System default font.
- **Medium:** one line in a 2×1 strip (110dp × 40dp) — changed in v0.7, Fei 10 Dec 2026; v0.6 had it as a 2×2 square, which looked too tall for one line.
- **Big:** one line in a 4×1 strip (250dp × 40dp), same change.
- Both are resizable (drag to make taller if wanted); minimum height is 1 row.

## Widget 2: Lunar
- **Lunar date:** Calculated with `android.icu.util.ChineseCalendar` (Android 7.0 / API 24 and later).
- **Month line:** Chinese month name followed by 大 (30 days) or 小 (29 days), for example 十二月小.
- **Leap month:** Shown as a leap month, for example 闰六月大.
- **Day:** Shown in Chinese characters, following the sample calendar pages:
  - 初一 to 初十 for days 1 to 10
  - 十一 to 十九 for days 11 to 19
  - 二十 for day 20
  - 廿一 to 廿九 for days 21 to 29
  - 三十 for day 30
- **Colour:**
  - Green for every lunar day
  - Red for lunar day 1 (初一) and lunar day 15 (十五)
  - The month line uses the same colour as the day.
- **Medium:** month line small at top, day large below.
- **Big:** same structure with a larger day.
- No language setting. Characters are always Chinese. No config screen on add.

## Widget 3: Gregorian
- **Day number:** Large Anton numerals, the focal point.
- **Month and year:** Small label, neutral text (black in light mode, white in dark mode), system default font. Examples:
  - English: "January 2025"
  - Bahasa Melayu: "Januari 2025"
  - Simplified Chinese: "2025年1月" (year first)
- **Weekday name:** Shown in the widget's chosen language (English, Bahasa Melayu, or Simplified Chinese), system default font, neutral text. It replaces the lunar day, which was removed from this widget in v0.6 (Fei, 10 Dec 2026) — the Lunar widget still shows the lunar date on its own.
- **Day number colour:** Green Monday to Saturday, red on Sunday.
- **Month label language:** Set in the widget's own configuration screen, with the same options as the weekday widget (English, Bahasa Melayu, Simplified Chinese). Each widget instance stores its own setting. Default: copy the weekday widget's setting when both are added; if no weekday widget exists yet, default to the phone's language.
- **Medium:** weekday name on top, day number, month label underneath.
- **Big:** big day number on the left, weekday name and month/year stacked on the right.

## Open questions
None for v0.7. Exact Medium / Big sizes to be confirmed on a real device.

## Out of scope for v0.1
- Festivals, solar terms, almanac details (宜/忌), and tap actions.
- Any network access. Everything is calculated on the device.
