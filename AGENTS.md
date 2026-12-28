---
description: Project-specific engineering, coding style, testing, and communication rules for Note Calculator (Android Kotlin).
---

# Project Agent Rules — Note Calculator

Follow these rules strictly for all work in `c:\Projects\cash-calculator`.

---

## 1. Communication

- **Always respond in Bangla** in user-facing messages (unless the user explicitly asks for another language for a specific document or file).

---

## 2. Locked Architecture & Design Constraints

Refer to [ARCHITECTURE.md](./ARCHITECTURE.md) as the single source of truth. Never deviate from these finalized decisions:

- **App & Package:** `Note Calculator` | `com.notecalculator.app` | Android-only (`minSdk = 26`, `compileSdk = 37.1`, `targetSdk = 35`) | Offline-first.
- **Pinned Toolchain & Libraries:** JDK `17`, Gradle `9.9.4`, AGP `9.5.3` (built-in Kotlin), Kotlin `2.5.0`, KSP `2.3.16`, Compose BOM `2026.12.00`, Compose Unstyled `2.11.0`, Room `2.8.5`, DataStore `1.3.0`, Lifecycle `2.11.1`.
- **Tech Stack:** Kotlin + Jetpack Compose + **Compose Unstyled** (`com.composables:composeunstyled-*`) + `androidx.compose.foundation`.
- **Forbidden Defaults:** Do **NOT** use Google Material Theme / Material 3 visual styling, Material Icons, Lucide Icons, or the `Inter` font.
- **Icons:** **Phosphor Icons** only, imported selectively as custom Android Vector Drawables in `res/drawable/` (bundle only icons actually used).
- **Typography:** `Plus Jakarta Sans` (English UI), `JetBrains Mono` (numbers), `Hind Siliguri` / `Noto Sans Bengali` (Bangla UI).
- **Theme:** **Emerald & Charcoal Fintech** (`1dp` hairline borders `#E5E7EB` light / `#27272A` dark, high-contrast Total Card, BDT note color pills).
- **UX:** No micro-interactions and no haptic feedback.
- **DI & Persistence:** Manual DI via `AppContainer` (no Hilt/Koin/Dagger), Room (SQLite) for history, Jetpack DataStore for preferences.
- **Input & Math:** BDT notes `1000, 500, 200, 100, 50, 20, 10, 5, 2` only (no coins); max 6 digits (`0..999_999`) per `looseCount`/`bundleCount`; `bundleSize` validated to `1..1000` (default `100`); exact overflow-safe `Long` arithmetic (`bundleCount.toLong() * bundleSize.toLong() + looseCount.toLong()` for `totalNotes: Long`, and `denomination.toLong() * totalNotes` for `subtotal: Long`).

---

## 3. Folder Structure & Coding Standards

- Follow **single-module (`:app`) package-based Clean Architecture + MVVM (Unidirectional Data Flow with `StateFlow`)** (do not split into multi-module Gradle subprojects):
  - `di/` — Manual `AppContainer`
  - `domain/` — **100% pure Kotlin (zero `android.*` imports; JVM-testable without Robolectric/emulator)**: models, calculation engine, number-to-words converter, pure string formatters, repository interfaces
  - `data/` — Room entities/DAOs/database, DataStore preferences, entity-to-domain mappers, repository implementations
  - `ui/` — Screens, reusable components, ViewModels, state classes, and Android platform actions (`ClipboardManager`, `Intent.ACTION_SEND`)
  - `ui/theme/` — Custom Design System tokens (colors, typography, shapes, spacing)
- **Clean & Concise Code:**
  - Write idiomatic, readable Kotlin with shallow nesting and early returns.
  - **Zero** verbose/boilerplate code, **zero** unused imports/symbols, **zero** dead code, and **zero** duplicate logic.
  - Properly extract reusable business helpers and Compose UI components and reuse them everywhere applicable.

---

## 4. Testing, Lint & Zero-Warning Policy

- **Unit Tests Required:** Every domain module, utility, and ViewModel implementation must have thorough unit tests covering normal flows, edge cases (e.g., 6-digit limit, zero/empty inputs, `bundleSize` bounds `1..1000`, `Int.MAX_VALUE`-exceeding `subtotal` / `totalNotes` overflow protection, Bangla & English number-to-words up to Crore, bundle calculations, target variance), and error handling.
- **Verify Everything:** Run unit tests after changes and confirm all tests pass.
- **0 Errors, 0 Warnings:** Run `./gradlew qualityCheck` (Android Lint with `warningsAsErrors = true` + `compose-lint-checks` `1.6.1`, Kotlin compiler `allWarningsAsErrors = true`, `ktlint` `14.2.0`, `dev.detekt` `2.0.0-alpha.8`, and unit tests) and fix **every** error and warning before finishing any task.
