# Architecture Document — Note Calculator (Android)

> **App Name:** Note Calculator (used across launcher, branding, and UI)  
> **Package Name:** `com.notecalculator.app`  
> **Status:** Finalized v1.0 (Architecture, Tech Stack, Branding & UI System Locked)  
> **Platform:** Android Only (Kotlin + Jetpack Compose, Offline-First)  
> **Distribution:** Private / Direct Release APK (Personal use & sharing with friends/known contacts; not for Google Play Store)  
> **Supported Denominations:** Bangladeshi Taka (BDT) Notes — `1000, 500, 200, 100, 50, 20, 10, 5, 2` (Coins excluded)  
> **Languages:** Dual Language — Bangla (`bn`) & English (`en`)

---

## 1. Project Overview & Scope

**Note Calculator** is an offline-first Android utility application designed for shopkeepers, cashiers, business owners, and everyday personal use to count Bangladeshi bank notes quickly, accurately, and without errors.

### Scope Boundaries

- **Target Platform:** Android only (no iOS support planned).
- **Distribution Model:** Direct signed Release `.apk` for personal use and sharing with friends/known contacts (no Google Play Store release or store-compliance overhead required).
- **Connectivity:** 100% offline. No backend server, user authentication, or network dependency.
- **Denominations:** Only bank notes `1000, 500, 200, 100, 50, 20, 10, 5, 2`. Coins and 1 Taka notes are explicitly excluded.
- **Localization:** Full dual-language UI (Bangla and English) with South Asian/Bangladeshi numbering format (e.g., `1,00,000` / `১,০০,০০০`).

---

## 2. Finalized v1.0 Feature Set

All features listed below are **finalized** for the first release (v1.0):

1. **Real-Time Note Calculator**
   - Rows for `1000, 500, 200, 100, 50, 20, 10, 5, 2` BDT notes.
   - Direct numeric input + `+` / `-` stepper buttons per denomination.
   - Smooth keyboard `"Next"` action to jump focus sequentially from one note field to the next.
   - Live per-note subtotal (`denomination × count`), **Grand Total (৳)**, and **Total Note Count**.
   - **Reset / Clear All** action protected by a confirmation dialog to prevent accidental loss.

2. **Amount in Words (Bangla & English)**
   - Automatically converts the Grand Total into words in the active language (e.g., _সাতাশ হাজার চারশত টাকা মাত্র_ / _Twenty-seven thousand four hundred Taka only_).
   - Supports Bangladeshi numbering scale (হাজার / লাখ / কোটি and Thousand / Lakh / Crore).

3. **Bundle / Packet Mode**
   - Allows users to input or add notes in bundles (default `100` notes per bundle, or configurable custom bundle size) alongside loose notes.

4. **Target Amount / Cash Matching Check**
   - Optional target/expected cash field (e.g., ledger balance).
   - Displays real-time variance: exact match, surplus (`+৳`), or shortage (`-৳`).

5. **Save & History**
   - Save any calculation session locally with an auto-generated timestamp and an optional user note/label (e.g., _"Shop Cash - Night"_).
   - View past sessions, inspect full denomination breakdowns, reload a saved session back into the calculator, or delete entries.

6. **Share & Copy Summary**
   - One-tap copy to clipboard or share via WhatsApp/Messenger/other apps.
   - Supports formatted plain-text breakdown (and optionally a clean summary card/image).

7. **Dual-Language Support (Bangla & English)**
   - Instant in-app language toggle between Bangla and English.
   - Includes localized digits/numerals option and South Asian comma grouping (`##,##,###`).

8. **Visual Polish, Design System & UX**
   - **Non-Material Fintech / Neo-Bank Minimal Look:** Custom design system built on **Compose Unstyled** and `compose.foundation` (no Google Material Theme or Material Icons). Uses subtle `1dp` hairline borders (`#E5E7EB` in Light mode, `#27272A` in Dark mode) and soft background contrast instead of heavy drop shadows.
   - **High-Contrast Total Card:** Dark/rich gradient or solid high-contrast sticky summary card prioritizing Grand Total and Amount in Words.
   - **BDT Note Color Identity:** Each note row includes a small color pill/badge on the left matching real Bangladeshi bank note colors (e.g., `1000` purple, `500` blue-green, `200` yellow, `100` blue, etc.) for instant visual recognition.
   - **Custom Iconography:** **Phosphor Icons** imported selectively as custom Android Vector Drawables (`res/drawable`)—only icons used in the app are bundled.
   - **App Icon & Logo:** Finalized Option 2 (Taka Sign `৳` & 2×2 Calculator Grid on Emerald & Charcoal Fintech palette), stored in `design/assets/app_icon.png` and `design/assets/app_logo.png`.
   - **Typography:** **Plus Jakarta Sans** for English UI, **JetBrains Mono** for numbers (tabular clarity), and **Hind Siliguri / Noto Sans Bengali** for Bangla.
   - **Color Theme (Emerald & Charcoal Fintech):**
     - _Light Mode:_ Background `#F8FAFC`, Card `#FFFFFF`, Hairline Border `#E5E7EB`, Primary Accent `#059669` (Emerald Green).
     - _Dark Mode:_ Background `#09090B`, Card `#18181B`, Hairline Border `#27272A`, Primary Accent `#10B981`.
     - _Total Card (Light & Dark):_ Deep Slate-Emerald gradient (`#0F172A` to `#064E3B`) with crisp white totals and emerald-tinted Amount in Words.
   - **Light & Dark Mode:** System-aware theme with manual override.
   - **Zero Distraction:** No unnecessary micro-interactions or haptic feedback; instant, clean, predictable responses.

---

## 3. Logical System Architecture

Regardless of the final UI framework, the app follows a **3-Layer Clean Architecture** (MVVM / Unidirectional Data Flow) to keep business logic decoupled from UI and storage.

```text
+-------------------------------------------------------------------+
|                        Presentation Layer                         |
|  - Calculator Screen   - History Screen   - Settings / Preferences|
|  - State Holders (ViewModels / Stores)                            |
|  - Localization (EN / BN) & Theme (Light / Dark)                  |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                           Domain Layer                            |
|  - CashCalculationEngine (subtotals, grand total, note count)     |
|  - NumberToWordsConverter (Bangla & English Lakh/Crore rules)     |
|  - TargetVarianceCalculator (surplus / shortage / match)          |
|  - SummaryFormatter (plain text / shareable output)               |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                            Data Layer                             |
|  - HistoryRepository (CRUD for saved cash sessions)               |
|  - PreferencesStore (language, theme, bundle size, numeral style) |
|  - Local SQLite Database & Key-Value Storage                      |
+-------------------------------------------------------------------+
```

### Layer Responsibilities

- **Presentation Layer:** Renders UI, handles user input/focus traversal, observes reactive state, and triggers domain use cases.
- **Domain Layer:** Pure, testable business logic with zero platform dependencies. Handles exact integer arithmetic (avoiding floating-point issues), Bangladeshi number-to-words conversion, and text formatting.
- **Data Layer:** Manages offline persistence using a local relational database (for calculation history) and lightweight key-value storage (for user preferences).

---

## 4. Core Data Models

### `NoteDenomination` (Fixed Enum / Constant List)

Ordered descending: `1000, 500, 200, 100, 50, 20, 10, 5, 2`.
Each entry holds:

- `value: Int` (e.g., `1000`)
- `colorHex: String` (representative BDT note accent color)

### `NoteEntry`

- `denomination: Int`
- `looseCount: Int` (default `0`)
- `bundleCount: Int` (default `0`)
- `bundleSize: Int` (default `100`)
- `totalNotes: Int` = `(bundleCount * bundleSize) + looseCount`
- `subtotal: Long` = `denomination * totalNotes`

### `CashSession` (Saved History Record)

- `id: String / Long` (Primary Key)
- `title: String?` (Optional user label)
- `createdAt: Long` (Unix timestamp)
- `entries: List<NoteEntry>` (Serialized JSON or normalized child table)
- `totalNotes: Int`
- `grandTotal: Long`
- `targetAmount: Long?` (Optional target for cash matching)

### `AppSettings`

- `language: Language` (`BN` | `EN`)
- `themeMode: ThemeMode` (`SYSTEM` | `LIGHT` | `DARK`)
- `defaultBundleSize: Int` (default `100`)
- `useBengaliNumerals: Boolean`

---

## 5. Screen & Navigation Flow

1. **Calculator Screen (Home / Default)**
   - **Top Sticky Summary Card:** Grand Total (`৳`), Amount in Words, Total Notes, and Target Difference badge (when target is set).
   - **Action Bar:** Bundle Mode toggle, Set Target button, Save button, Share/Copy button, Reset All button.
   - **Note List:** Scrollable list of `1000` down to `2` with note color badge, `-` / input / `+` controls, and live subtotal.
2. **History Screen**
   - Chronological list of saved `CashSession` items with search/filter by label or date.
   - Tapping an item opens a **Session Detail Modal/Screen** with options to **Load into Calculator**, **Share**, or **Delete**.
3. **Settings Screen / Bottom Sheet**
   - Language switcher (`বাংলা` / `English`).
   - Theme selector (`Light` / `Dark` / `System`).
   - Default bundle size configuration (e.g., `100`, `50`, custom).

---

## 6. Non-Functional Requirements

- **Performance:** Input-to-total update latency must be `< 16ms` (instantaneous feel).
- **Reliability:** Integer (`Long`) arithmetic only—no precision loss for large totals.
- **App Size:** Keep APK lightweight (especially important for utility apps in Bangladesh).
- **Privacy:** Zero permissions required beyond basic OS needs; no analytics or tracking required for core functionality.

---

## 7. Finalized Technology Stack

- **Language & Platform:** Kotlin (Android Native, Android-only; `minSdk = 26`, `targetSdk = 35`)
- **Dependency Injection:** Manual DI (`AppContainer` in `Application` class — zero DI framework overhead)
- **Input Limits:** Max 6 digits (`999,999`) per note count field to prevent overflow and preserve layout integrity
- **UI Engine & Components:** Jetpack Compose (`androidx.compose.foundation`) + **Compose Unstyled** (`com.composables:compose-unstyled`) with a fully custom Design System (no Material Theme / Material3 look)
- **Icons:** **Phosphor Icons** (imported individually as custom Vector Drawables in `res/drawable` for minimal APK size)
- **App Icon & Logo:** Option 2 (`design/assets/app_icon.png`, `design/assets/app_logo.png`)
- **Typography:** Plus Jakarta Sans (English UI), **JetBrains Mono** (numbers), Hind Siliguri / Noto Sans Bengali (Bangla UI)
- **Color Palette:** **Emerald & Charcoal Fintech** (Light: `#F8FAFC` / `#FFFFFF` / `#E5E7EB` / `#059669`; Dark: `#09090B` / `#18181B` / `#27272A` / `#10B981`; Total Card: `#0F172A` → `#064E3B`) + per-note BDT color pills
- **Architecture Pattern:** Clean Architecture + MVVM / Unidirectional Data Flow (`StateFlow`)
- **Local Persistence:**
  - **Room (SQLite)** for `CashSession` calculation history
  - **Jetpack DataStore (Preferences)** for `AppSettings` (language, theme, bundle size, numeral style)
- **Build & Distribution:** Gradle (Kotlin DSL) + R8/ProGuard enabled; distributed as a lightweight signed Release `.apk` for direct sharing
