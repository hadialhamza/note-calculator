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

- **Module Layout:** Single Android application module (`:app`) organized by strict package boundaries (`di/`, `domain/`, `data/`, `ui/`, `ui/theme/`). Dependency direction is strictly unidirectional: `ui` → `domain`, `data` → `domain`, `di` → `data` / `domain` / `ui`.
- **Presentation Layer (`ui/`):** Renders UI, handles user input/focus traversal, observes reactive state, and triggers domain use cases. Handles Android platform integrations such as `ClipboardManager` (Copy) and `Intent.ACTION_SEND` (Share) using formatted strings produced by the domain layer.
- **Domain Layer (`domain/`):** **100% pure Kotlin with zero `android.*` imports** (`Context`, `Intent`, `ClipboardManager`, `Resources`, `R.string`, etc. are forbidden) so all business logic runs on pure JVM unit tests without Robolectric or an emulator. Accepts domain `Language` / numeral flags directly, uses `java.time` (`minSdk = 26`) if formatting timestamps, handles overflow-safe `Long` integer arithmetic, Bangladeshi number-to-words conversion, and returns plain formatted strings from `SummaryFormatter`.
- **Data Layer (`data/`):** Manages offline persistence via Room (`@Entity`, `@Dao`, `@Database`) and Jetpack DataStore (`Context`-dependent) behind domain repository interfaces, mapping database entities to and from pure domain models.

---

## 4. Core Data Models

### `NoteDenomination` (Fixed Enum / Constant List)

Ordered descending: `1000, 500, 200, 100, 50, 20, 10, 5, 2`.
Each entry holds:

- `value: Int` (e.g., `1000`)
- `colorHex: String` (representative BDT note accent color)

### `NoteEntry`

- `denomination: Int`
- `looseCount: Int` (default `0`, validated `0..999_999`)
- `bundleCount: Int` (default `0`, validated `0..999_999`)
- `bundleSize: Int` (default `100`, validated `1..1000`)
- `totalNotes: Long` = `(bundleCount.toLong() * bundleSize.toLong()) + looseCount.toLong()`
- `subtotal: Long` = `denomination.toLong() * totalNotes` *(always multiply in `Long` to prevent `Int * Int` overflow)*

### `CashSession` (Saved History Record)

- `id: Long` (Primary Key)
- `title: String?` (Optional user label)
- `createdAt: Long` (Unix timestamp)
- `entries: List<NoteEntry>` (Serialized JSON or normalized child table)
- `totalNotes: Long`
- `grandTotal: Long`
- `targetAmount: Long?` (Optional target for cash matching)

### `AppSettings`

- `language: Language` (`BN` | `EN`)
- `themeMode: ThemeMode` (`SYSTEM` | `LIGHT` | `DARK`)
- `defaultBundleSize: Int` (default `100`, validated `1..1000`)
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
- **Reliability:** Overflow-safe `Long` integer arithmetic only (`bundleCount.toLong() * bundleSize.toLong() + looseCount.toLong()`, `denomination.toLong() * totalNotes`)—never multiply counts as 32-bit `Int`, and enforce `1..1000` bounds on `bundleSize` alongside `0..999_999` per note input so neither subtotals nor multi-row sums can overflow.
- **App Size:** Keep APK lightweight (especially important for utility apps in Bangladesh).
- **Privacy:** Zero permissions required beyond basic OS needs; no analytics or tracking required for core functionality.

---

## 7. Finalized Technology Stack & Pinned Versions

- **Language & Platform:** Kotlin `2.5.0` (Android Native, Android-only; `minSdk = 26`, `compileSdk = 37.1`, `targetSdk = 35`)
- **Toolchain & Build System:** JDK `17`, Gradle `9.9.4` (Kotlin DSL), Android Gradle Plugin (AGP) `9.5.3` (built-in Kotlin support), KSP `2.3.16`, R8/ProGuard enabled; distributed as a lightweight signed Release `.apk` for direct sharing
- **Dependency Injection:** Manual DI (`AppContainer` in `Application` class — zero DI framework overhead, single `:app` module)
- **Input Limits & Overflow Guards:** Max 6 digits (`0..999_999`) per note count field (`looseCount` / `bundleCount`) and `1..1000` for `bundleSize`, enforced in both UI input sanitization and domain validation
- **UI Engine & Components:** Jetpack Compose BOM `2026.12.00` (`androidx.compose.foundation`) + **Compose Unstyled** `2.11.0` (`com.composables:composeunstyled-*`) with a fully custom Design System (no Material Theme / Material3 look)
- **Icons:** **Phosphor Icons** (imported individually as custom Vector Drawables in `res/drawable` for minimal APK size)
- **App Icon & Logo:** Option 2 (`design/assets/app_icon.png`, `design/assets/app_logo.png`) + Android WebP Adaptive & Monochrome launcher assets (`mipmap-anydpi/`, `mipmap-*/ic_launcher_foreground.webp`, `drawable-*/ic_adaptive_monochrome.webp`, `drawable/ic_launcher_background.xml`)
- **Typography:** Plus Jakarta Sans (English UI), **JetBrains Mono** (numbers), Hind Siliguri (Bangla UI) — all bundled offline as static `.ttf` files in `res/font/`
- **Color Palette:** **Emerald & Charcoal Fintech** (Light: `#F8FAFC` / `#FFFFFF` / `#E5E7EB` / `#059669`; Dark: `#09090B` / `#18181B` / `#27272A` / `#10B981`; Total Card: `#0F172A` → `#064E3B`) + per-note BDT color pills
- **Architecture Pattern:** Clean Architecture + MVVM / Unidirectional Data Flow (`StateFlow`)
- **Lifecycle & State:** AndroidX Lifecycle / ViewModel `2.11.1`
- **Local Persistence:**
  - **Room (SQLite)** `2.8.5` (`androidx.room` + KSP) for `CashSession` calculation history
  - **Jetpack DataStore (Preferences)** `1.3.0` for `AppSettings` (language, theme, bundle size, numeral style)
- **Lint & Quality Gates:** Kotlin `allWarningsAsErrors = true`, Android Lint (`warningsAsErrors = true`, `abortOnError = true`, `checkAllWarnings = true`) + `compose-lint-checks` `1.6.1`, `ktlint` `14.2.0` (`.editorconfig`), and `dev.detekt` `2.0.0-alpha.8` (`config/detekt/detekt.yml`), unified via `./gradlew qualityCheck`
