# HydroMate 💧

A modern Android water intake tracker built with Kotlin, Jetpack Compose, and Clean Architecture. HydroMate helps you stay hydrated by tracking your daily water consumption, showing progress, and sending smart reminders.

## Features

- **Daily Water Tracking** — Log water intake with a single tap using the FAB or quick-add chips
- **Progress Ring** — Animated circular indicator showing progress toward your daily goal
- **Smart Reminders** — WorkManager-based notifications that respect quiet hours, skip if you've recently logged, and stop when your goal is met
- **Weekly Bar Chart** — Canvas-drawn chart with color-coded bars (green = goal met, orange = partial, red = missed)
- **Calendar Heat Map** — Monthly view with color-coded days for at-a-glance habit tracking
- **Streak Counter** — Consecutive days of meeting your goal
- **Undo Support** — Snackbar with undo after every entry
- **Swipe to Delete** — Swipe left on any entry to remove it
- **Haptic Feedback** — Tactile confirmation on interactions
- **Dark Mode & Dynamic Colors** — Material You support on Android 12+
- **Unit Toggle** — Switch between ml and fl oz

## Architecture

The app follows **Clean Architecture** with three layers:

```
┌──────────────────────────────┐
│       Presentation           │  Jetpack Compose + ViewModels
│  (Screens, ViewModels, UI)   │  StateFlow, collectAsStateWithLifecycle
├──────────────────────────────┤
│         Domain               │  Pure Kotlin, no Android deps
│  (Models, UseCases, Repos)   │  Repository interfaces, business logic
├──────────────────────────────┤
│          Data                │  Room, DataStore, WorkManager
│  (DB, Preferences, Impl)    │  Repository implementations
└──────────────────────────────┘
```

### Package Structure

```
com.jaostr.hydromate
├── data/
│   ├── local/db/          # Room database, DAO, entities
│   ├── local/preferences/ # DataStore preferences
│   └── repository/        # Repository implementations
├── di/                    # Hilt dependency injection modules
├── domain/
│   ├── model/             # WaterIntake, UserPreferences, DailyStats
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Business logic use cases
├── navigation/            # Compose Navigation + bottom bar
├── presentation/
│   ├── components/        # Reusable UI components
│   ├── home/              # Home screen (dashboard)
│   ├── history/           # History screen (stats + calendar)
│   ├── settings/          # Settings screen
│   └── theme/             # Material 3 theme, colors, typography
├── worker/                # WorkManager reminder worker
├── HydroMateApp.kt        # Application class (@HiltAndroidApp)
└── MainActivity.kt        # Single activity entry point
```

## Tech Stack

| Component | Library |
|-----------|---------|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose (BOM 2024.12.01) |
| Design | Material 3 / Material You |
| DI | Hilt (Dagger) 2.53.1 |
| Database | Room 2.6.1 |
| Preferences | DataStore 1.1.1 |
| Navigation | Navigation Compose 2.8.5 |
| Background | WorkManager 2.10.0 |
| Build | Gradle Kotlin DSL + Version Catalog |

## Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/JaOstr/HydroMate.git
   ```
2. Open in Android Studio (Ladybug or newer recommended)
3. Sync Gradle and run on a device/emulator (min SDK 26)

## Commit History

The git history is structured as an educational walkthrough:

1. **Project setup** — Gradle, dependencies, manifest
2. **Domain layer** — Models, repository interfaces, use cases
3. **Data layer** — Room, DataStore, repository implementations, DI
4. **Theme & components** — Material 3 theme, progress ring, chips, chart
5. **Home screen** — Dashboard with tracking, FAB, undo
6. **History screen** — Weekly chart, calendar heat map, stats
7. **Settings screen** — Preferences UI with live updates
8. **Navigation** — Bottom bar with Compose Navigation
9. **Reminders** — WorkManager with smart notification logic
10. **Polish** — Animations, haptic feedback, swipe-to-delete
11. **README** — Documentation

## License

This project is provided as-is for educational purposes.
