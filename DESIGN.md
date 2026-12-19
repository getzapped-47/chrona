# DESIGN.md — Chrona Design System

## Design Direction
Chrona blends **Material 3 Expressive** (tonal surfaces, shape-morphing press states, spring physics, dynamic color compatibility) with **Apple's Liquid Glass minimalism** (whisper-clean neutral canvas, crisp tabular numerals, floating frosted pill navigation bar, restrained hairline borders, generous macro-whitespace).

Mode: **Operate** — precision, speed, and zero visual fatigue outweigh ornament.

## Color System
### Light Mode (Alabaster)
- Canvas Background: `#F5F5F7`
- Surface Card (Primary): `#FFFFFF`
- Surface Tonal (Keys / Inputs): `#ECECEF`
- Floating Glass Pill: `rgba(255, 255, 255, 0.78)` with `1px` inner specular border `rgba(255, 255, 255, 0.85)` + outer hairline `rgba(0, 0, 0, 0.06)`
- Text Primary: `#111114`
- Text Secondary: `#5C5C66`
- Text Tertiary: `#8A8A96`
- Hairline Divider: `rgba(17, 17, 20, 0.08)`

### Dark Mode (Obsidian)
- Canvas Background: `#0A0A0C` (True AMOLED toggle: `#000000`)
- Surface Card (Primary): `#141418`
- Surface Tonal (Keys / Inputs): `#1E1E24`
- Floating Glass Pill: `rgba(24, 24, 30, 0.76)` with hairline border `rgba(255, 255, 255, 0.10)`
- Text Primary: `#F4F4F7`
- Text Secondary: `#A1A1AD`
- Text Tertiary: `#6E6E7A`
- Hairline Divider: `rgba(255, 255, 255, 0.09)`

### Semantic Accents (Restrained, High-Contrast)
- Primary Accent (Cobalt): Light `#2451E6` / Dark `#6C90FF`
- Regular / Earnings (Sage): Light `#16794B` / Dark `#4CD495`
- Overtime / Highlight (Amber): Light `#B46900` / Dark `#F5B041`
- Destructive / Birthdays (Coral): Light `#C83546` / Dark `#FF7484`
- Dates / Secondary (Violet): Light `#5F45C2` / Dark `#A692FF`

## Typography
- **Font pairing:** Clean geometric neo-grotesque display/body (`Plus Jakarta Sans` / system SF-like sans fallback) + strict **tabular numerals** (`font-variant-numeric: tabular-nums` / `tnum`) on every time expression, countdown, picker, and currency figure so digits never jitter while updating.
- **Scale:**
  - Display Result: `44sp`–`52sp`, Medium/SemiBold (`500`–`600`), tracking `-0.035em`
  - Screen Title: `28sp`, SemiBold (`600`), tracking `-0.025em`
  - Section Title: `15sp`, SemiBold (`600`)
  - Body: `15sp`, Regular (`400`), line-height `1.45`
  - Meta / Caption: `12sp`, Medium (`500`)
  - Keypad Numeral: `22sp`, Medium (`500`), tabular

## Geometry & Motion
- **Card radius:** `20dp`–`24dp` continuous squircle feel; never nest bordered cards inside cards.
- **Calculator keys:** `20dp` rounded rectangle resting state morphing to `28dp` pill/squircle + `0.94` spring scale on press (M3 Expressive shape morphing).
- **Navigation bar:** Floating pill (`999dp` radius) anchored `12dp` above the bottom gesture bar, with frosted translucency and an animated sliding indicator capsule.
- **Elevation:** Single declaration rule — use either a crisp hairline border or a subtle offset soft shadow (`0 10px 30px rgba(0,0,0,0.08)`), never heavy glow halos.
- **Spring curve:** Damping ratio `0.78f`, stiffness `460f` (snappy, calm, Apple-like settle with zero rubbery wobble).
- **Haptics:** Subtle tick (`CLOCK_TICK` / `KEYBOARD_TAP`) on keypad input, crisp confirm on `=` and Save, double-pulse warning on clear/delete.

## Iconography
- Single-weight (`1.75dp` stroke) rounded vector icons matching Material Symbols Rounded / SF Symbols visual balance. No emoji placeholders inside UI controls.
