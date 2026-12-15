# Pomodoro Timer (Modern Android)

A distraction-free Pomodoro Timer built with **Jetpack Compose**, **Clean Architecture**, and a **Pragmatic Multi-Module** structure.

## Features (v1.0.0 - Phase 1)
- **Drift-Free Timer Engine:** Uses `SystemClock.elapsedRealtime()` so countdowns stay accurate even in Doze mode.
- **Background Execution:** `ForegroundService` with a live ongoing notification and Pause / Resume / Skip actions.
- **Customizable Sessions:** Configure Focus, Short Break, Long Break durations, cycle count, auto-start toggles, and alarm volume via Preferences DataStore.
- **Daily Tracking:** Persists completed sessions locally with Room (schema prepped with UUIDs and sync flags for future cloud backup).
- **Dynamic Material 3 UI:** Session-aware color tokens and smooth Compose `Canvas` progress ring.

## Architecture & Module Graph
- `:app` — Entry point, Hilt `@HiltAndroidApp`, and Type-Safe Navigation Compose.
- `:core:model` — Pure Kotlin domain models (`SessionType`, `TimerState`, `UserSettings`, `SessionLog`).
- `:core:data` — Room database, Preferences DataStore, Repositories, and Hilt bindings.
- `:core:ui` — Material 3 theme, typography, and session color tokens.
- `:feature:timer` — Timer engine, `ForegroundService`, notifications, `TimerViewModel`, and `TimerScreen`.
- `:feature:settings` — `SettingsViewModel` and `SettingsScreen`.

## Tech Stack
- **UI:** Jetpack Compose, Material 3, Compose `Canvas`
- **Architecture:** Clean Architecture, MVVM, Unidirectional Data Flow (`StateFlow`)
- **DI:** Hilt + KSP
- **Persistence:** Room, Preferences DataStore
- **Navigation:** Type-Safe Jetpack Navigation Compose
- **Testing & CI:** JUnit, `kotlinx-coroutines-test`, Turbine, GitHub Actions

## Roadmap
- [x] **Phase 1 (`v1.0.0`):** Core Timer MVP, Foreground Service, Settings, Daily Tracking
- [ ] **Phase 2 (`v1.5.0`):** Task Management (CRUD, Priority, Status) & End-of-Session Notes
- [ ] **Phase 3 (`v2.0.0`):** Analytics, Daily Growth Charts, & Monthly Focus Streak Calendar
- [ ] **Phase 4 (`v2.5.0`):** Analog/Digital Clock Themes, Background Audio (Media3), & Localization
- [ ] **Phase 5 (`v3.0.0`):** Do Not Disturb Mode, Jetpack Glance Widget, & Cloud Sync