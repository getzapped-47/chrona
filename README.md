# Chrona

**Open-source, ad-free, 100% offline Time Calculator & Shift Tracker for Android.**

Built with **Kotlin**, **Jetpack Compose**, and a custom design system blending **Material 3 Expressive** (tonal hierarchy, shape-morphing spring keys, dynamic color) with **Apple's Liquid Glass minimalism** (alabaster/obsidian neutrals, floating translucent pill navigation, tabular numerals, crisp hairlines).

Zero ads. Zero accounts. Zero internet permissions. Everything unlocked locally.

## Features

- **Time Calculator** — Add, subtract, multiply, divide sequential time values (`d`, `h`, `m`, `s`, `HH:MM:SS`, parentheses). Live multi-unit conversion chips (`clock`, `decimal hours`, `minutes`, `seconds`, `days`), one-tap copy, searchable/pinned local history, and PDF export.
- **Time Between** — Overnight-aware start/end duration calculator with unpaid break deduction, unlimited custom color-coded categories, category filter totals, and PDF report export.
- **Date Calculator** — Calendar-accurate add/subtract (`years`, `months`, `weeks`, `days`, `hours`, `minutes`) and date-difference mode reporting total days, weeks, business days, and weekend days.
- **Age Calculator** — Exact age breakdown (`years`, `months`, `days`, total months/weeks/days/hours), next birthday countdown, birth weekday, zodiac sign, saved birthday list, and PDF report export.
- **Work Shift & Pay** — Clock-in/clock-out/unpaid break, regular vs overtime split (`1.5×`, `2×`, custom), hourly rate with currency picker, optional shift differential, live visual regular/OT bar, saved shift log, and **PDF + CSV** pay sheet export.
- **Settings** — Light / Dark / System / AMOLED black modes, optional Material You dynamic color (Android 12+), 12h/24h format, haptic feedback toggle, decimal precision (`1–4`), and local data management.

## Interactive UI Preview

Open [`preview/index.html`](preview/index.html) in any browser to test all 5 screens, live time expression parsing, Light/Dark/AMOLED themes, 12h/24h clocks, History, and Settings right now—no Android emulator required.

## Building the APK

### Option 1: GitHub Actions (No Local Setup)
Push this repository to GitHub. The workflow in [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) automatically runs unit tests and uploads downloadable `chrona-debug-apk` and `chrona-release-apk` artifacts. Tag a release (e.g. `git tag v1.0.0 && git push --tags`) to auto-publish APKs to GitHub Releases.

### Option 2: Android Studio / Local CLI
1. Install **Android Studio** (or JDK 17 + Android SDK Platform 35).
2. Open this folder in Android Studio and sync Gradle, **or** run:
   ```bash
   gradle testDebugUnitTest
   gradle assembleDebug
   ```
3. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Architecture

- `core/calc/` — Pure Kotlin calculation engines (`TimeDuration`, `TimeExpressionEngine`, `DurationCalculator`, `DateCalculator`, `AgeCalculator`, `ShiftPayCalculator`) with zero Android dependencies and JUnit coverage.
- `core/export/` — Native `PdfDocument` and CSV exporter using `FileProvider`.
- `data/local/` — Room SQLite database (`calculation_history`, `duration_categories`, `duration_entries`, `saved_birthdays`, `work_shifts`).
- `data/prefs/` — DataStore Preferences for theme, dynamic color, 12h/24h, haptics, precision, and currency.
- `ui/` — Jetpack Compose screens, floating glass pill navigation bar, shape-morphing expressive keypad, and reactive `StateFlow` ViewModel.

## License

MIT License — see [`LICENSE`](LICENSE).
