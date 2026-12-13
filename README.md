# COC Upgrade Tracker

Android app for tracking **Clash of Clans** upgrade timers across multiple accounts using the official in-game Data Export JSON. Runs completely locally with no backend or API keys.

## What it does

- **Clipboard sync by player tag:** Copy a village export in Clash of Clans and paste (or switch back to the app). Updates match on `#TAG`, so pasting never overwrites a different account.
- **Boost-adjusted timers:** Calculates real completion times for overlapping boosts:
  - Home Village: Builder Potion (10x) + Builder Bite (2x) = 11x while both run.
  - Laboratory: Research Potion (24x) + Study Soup (4x) = 27x while both run.
  - Builder Base & Star Lab: Clock Tower (10x).
- **Full village tracking:** Home Village builders (including B.O.B and Goblin Builder), Laboratory (with maxed-lab detection and Goblin Researcher), Pet House, Helper Hut (Builder's Apprentice & Lab Assistant cooldowns), Builder Base, and Star Laboratory.
- **Exact finish times:** Active upgrade and boost bars display exact completion times in 12h or 24h format (with compact `Tomorrow` / `Dec 11` date labels).
- **Multi-account UI:** Drag-to-reorder village list, looping village pager, Daylight / Night theme switcher, and Undo snackbar on delete.
- **Notifications & home screen widget:** Schedules exact `AlarmManager` alerts when upgrades finish (re-synced after reboot/update) and provides a home screen widget with live `Chronometer` timers, free-slot counts, and active boost indicators.

## Screenshots

| Home (Light) | Village Detail (Light) | Home (Dark) | Village Detail (Dark) |
| :---: | :---: | :---: | :---: |
| ![Home Screen Light](screenshots/phone/coc_upgrade_tracker_home.png) | ![Village Detail Light](screenshots/phone/coc_upgrade_tracker_detail.png) | ![Home Screen Dark](screenshots/phone/coc_upgrade_tracker_home_dark.png) | ![Village Detail Dark](screenshots/phone/coc_upgrade_tracker_detail_dark.png) |

## Project structure

```
app/src/main/java/com/asiradnan/cocupgradetracker/
├── data/
│   ├── MinimalJsonParser.kt          # Depth-guarded recursive-descent JSON parser
│   ├── CocDataCatalog.kt             # Entity ID maps & lab max-level tables (TH1–TH19)
│   ├── CocVillageParser.kt           # Parses CoC export JSON into VillageData
│   ├── VillageModels.kt              # Upgrade models & ActiveBoosts duration math
│   ├── TimeFormatters.kt             # 12h/24h & relative time formatting
│   └── repository/
│       └── VillageRepository.kt      # VillageStore interface & SharedPreferences store
├── notifications/
│   ├── UpgradeNotificationScheduler.kt
│   └── UpgradeNotificationReceiver.kt
├── widget/
│   └── TrackerWidgetProvider.kt      # Home screen widget with live Chronometer timers
└── ui/
    ├── TrackerViewModel.kt           # StateFlow state, async persistence, undo delete
    ├── TrackerScreen.kt              # Home/Detail transitions, lifecycle ticker, snackbars
    ├── home/HomeScreen.kt            # Empty state & drag-to-reorder village list
    ├── detail/VillageDetailScreen.kt # Boosts, Town Hall, Pet House, Helpers, Builder Base
    ├── components/                   # Custom beveled buttons, cards, progress bars, dialogs
    └── theme/                        # Daylight & Night color tokens via CompositionLocal
```

## Tech stack

- Kotlin `2.2.10`, AGP `9.5.3`, `compileSdk` / `targetSdk 37`, `minSdk 29`
- Jetpack Compose (`BOM 2026.09.00`), Material 3, custom `Canvas` / `drawWithContent`
- Coroutines & `StateFlow`, `repeatOnLifecycle`
- R8 minification + resource shrinking, JUnit 4 tests, GitHub Actions CI

## Build & test

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleRelease
```

## Disclaimer

This material is unofficial and is not endorsed by Supercell. See [Supercell's Fan Content Policy](https://www.supercell.com/fan-content-policy).
