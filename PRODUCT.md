# PRODUCT.md — Chrona

## Summary
**Chrona** is a free, open-source (MIT), 100% offline, ad-free Android time calculator and shift tracker built with Kotlin, Jetpack Compose, and Material 3. It replaces proprietary ad-supported time calculators (`com.teaxapp.hourcal` / TimeCalc) with every capability unlocked locally on-device—plus a built-in Work Shift / Pay Rate & Overtime calculator.

## Platform & Distribution
- **Platform:** Android (`minSdk 26`, `targetSdk 35`, `compileSdk 35`)
- **Package ID:** `app.chrona.oss`
- **License:** MIT
- **Privacy:** Zero network permissions, zero telemetry, zero ads, zero accounts. All records live in a local Room SQLite database and DataStore Preferences.

## Core Modules (v1.0)
1. **Time Calculator** — Sequential time arithmetic (`+`, `-`, `×`, `÷`, parentheses) across days, hours, minutes, seconds, and decimals. Instant live result, multi-unit conversion strip (`HH:MM:SS`, decimal hours, total minutes, total seconds, days), auto-saved searchable/pinned history with one-tap reuse.
2. **Time Between** — Start and end time/date duration with automatic overnight wrap handling, unpaid break deduction, unlimited custom color-coded categories, category summary totals, and PDF report export.
3. **Date Calculator** — Calendar-accurate add/subtract (`years`, `months`, `weeks`, `days`, `hours`, `minutes`) plus date-difference mode reporting total days, weeks, weekdays (business days), and weekends.
4. **Age Calculator** — Exact breakdown (`years`, `months`, `days`, total weeks/days/hours), next birthday countdown, birth weekday, zodiac sign, saved birthday tracker sorted by upcoming date, and PDF report export.
5. **Work Shift & Pay** — Clock-in / clock-out / unpaid break, daily regular threshold, hourly rate with currency selection, overtime multiplier (`1.5×`, `2×`, custom), optional differential, live earnings split, saved shift log, and PDF/CSV pay sheet export.
6. **Settings & Data** — Light / Dark / System / AMOLED black theme, optional Material You dynamic color (Android 12+), 12h/24h format, haptic feedback toggle, decimal precision (`2`–`4`), JSON backup & restore, clear data controls.
