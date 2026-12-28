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

- **App & Package:** `Note Calculator` | `com.notecalculator.app` | Android-only (`minSdk = 26`, `targetSdk = 35`) | Offline-first.
- **Tech Stack:** Kotlin + Jetpack Compose + **Compose Unstyled** (`com.composables:compose-unstyled`) + `androidx.compose.foundation`.
- **Forbidden Defaults:** Do **NOT** use Google Material Theme / Material 3 visual styling, Material Icons, Lucide Icons, or the `Inter` font.
- **Icons:** **Phosphor Icons** only, imported selectively as custom Android Vector Drawables in `res/drawable/` (bundle only icons actually used).
- **Typography:** `Plus Jakarta Sans` (English UI), `JetBrains Mono` (numbers), `Hind Siliguri` / `Noto Sans Bengali` (Bangla UI).
- **Theme:** **Emerald & Charcoal Fintech** (`1dp` hairline borders `#E5E7EB` light / `#27272A` dark, high-contrast Total Card, BDT note color pills).
- **UX:** No micro-interactions and no haptic feedback.
- **DI & Persistence:** Manual DI via `AppContainer` (no Hilt/Koin/Dagger), Room (SQLite) for history, Jetpack DataStore for preferences.
- **Input & Math:** BDT notes `1000, 500, 200, 100, 50, 20, 10, 5, 2` only (no coins); max 6 digits (`999,999`) per note input; exact `Long` integer arithmetic.

---

## 3. Folder Structure & Coding Standards

- Follow **industry-standard Android Kotlin Clean Architecture + MVVM (Unidirectional Data Flow with `StateFlow`)**:
  - `di/` — Manual `AppContainer`
  - `domain/` — Pure Kotlin models, calculation engine, number-to-words converter, formatters, repository interfaces
  - `data/` — Room entities/DAOs/database, DataStore preferences, repository implementations
  - `ui/` — Screens, reusable components, ViewModels, state classes
  - `ui/theme/` — Custom Design System tokens (colors, typography, shapes, spacing)
- **Clean & Concise Code:**
  - Write idiomatic, readable Kotlin with shallow nesting and early returns.
  - **Zero** verbose/boilerplate code, **zero** unused imports/symbols, **zero** dead code, and **zero** duplicate logic.
  - Properly extract reusable business helpers and Compose UI components and reuse them everywhere applicable.

---

## 4. Testing, Lint & Zero-Warning Policy

- **Unit Tests Required:** Every domain module, utility, and ViewModel implementation must have thorough unit tests covering normal flows, edge cases (e.g., 6-digit limit, zero/empty inputs, Bangla & English number-to-words up to Crore, bundle calculations, target variance), and error handling.
- **Verify Everything:** Run unit tests after changes and confirm all tests pass.
- **0 Errors, 0 Warnings:** Run Android Lint, Kotlin compiler checks, and configured static analysis (`ktlint` / `detekt` if present) and fix **every** error and warning before finishing any task.
