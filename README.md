# Simple Calendar

Simple home-screen calendar widgets for Android — a weekday widget, a lunar calendar widget, and a Gregorian date widget.

A widget app built for my father.

![Simple Calendar widgets on the home screen](docs/home-screen.jpg)

## Download

**[Download Simple Calendar v1.0.0 (APK)](https://github.com/chancsc/lunar_calendar_widget/releases/download/v1.0.0/simple-calendar-v1.0.0.apk)**

This is only a development build — the app installs as "Simple Calendar Dev" and is meant for testing. There is no Play Store release yet. Download the APK, open it on your phone, and allow installing from your browser or files app if asked.

All versions are on the [Releases page](https://github.com/chancsc/lunar_calendar_widget/releases).

## Widgets

| Widget | Small | Medium |
|---|---|---|
| **Weekday** | 2×1 strip, short name (Thu / Kha / 四) | 2×1 strip, full name (Thursday / Khamis / 星期四) |
| **Lunar** | 1×1, month and day | 2×2, month and day |
| **Gregorian** | 1×1, weekday, day, month/year | 2×2, weekday, day, month/year |

- Weekday and Gregorian come in three languages — English, Bahasa Melayu, and Simplified Chinese — picked when you add the widget, and changeable later from the app's info screen.
- The Lunar widget always shows Chinese characters (e.g. 十一月大, 初七). The month line shows 大 for a 30-day month and 小 for a 29-day month, and leap months are shown as 闰月.
- Green for normal days, red for lunar 初一 and 十五, and red for the Gregorian day on Sundays.

![Choosing a widget](docs/widget-picker.jpg)

## How it works

- Transparent background — the wallpaper shows through.
- Follows the phone's light/dark setting.
- Refreshes at midnight, when the date changes, when first added, and after a reboot.
- Tapping a widget does nothing. Tapping the app icon opens a small info screen, where widget languages can be changed.
- No network, no account, no tracking. Everything is calculated on the device.

## Building

- Android 7.0 (API 24) and up — the lunar calendar uses `android.icu.util.ChineseCalendar`.
- Package: `com.skyblue.simplecalendar` (dev flavour `com.skyblue.simplecalendar.dev`).
- Builds run on GitHub Actions (`.github/workflows/build.yml`): pull requests run the unit tests and build a dev debug APK; manual runs can build a signed prod AAB from `main`.
- Locally, with the Android SDK and Gradle 8.5 installed: `gradle :app:assembleDevDebug`

## Fonts

Anton (Gregorian numerals) and Noto Serif SC Black (lunar characters), both under the SIL Open Font License — see `THIRD_PARTY_NOTICES.md`. The widgets draw their text to a bitmap with Canvas, because `RemoteViews` cannot load custom fonts directly.
