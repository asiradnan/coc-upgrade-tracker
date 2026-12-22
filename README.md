# <img src="app/src/main/ic_launcher-playstore.png" alt="COC Upgrade Tracker Icon" height="36" align="center"> COC Upgrade Tracker

Offline Android app for tracking Clash of Clans upgrade timers across multiple accounts using the official in-game Data Export JSON. Runs completely locally without internet permission or a backend.

Available on [Google Play](https://play.google.com/store/apps/details?id=com.asiradnan.cocupgradetracker) 

Website: [cocupgradetracker.asiradnan.com](https://cocupgradetracker.asiradnan.com)

## Screenshots

<p align="center">
  <img src="screenshots/phone/coc_upgrade_tracker_home.png" alt="Home Screen (Light)" width="195" />
  <img src="screenshots/phone/coc_upgrade_tracker_detail.png" alt="Village Detail (Light)" width="195" />
  <img src="screenshots/phone/coc_upgrade_tracker_home_dark.png" alt="Home Screen (Dark)" width="195" />
  <img src="screenshots/phone/coc_upgrade_tracker_detail_dark.png" alt="Village Detail (Dark)" width="195" />
</p>

## Key Features

- **Tag-matched clipboard sync:** Paste a village export JSON (or switch back to the app to auto-detect it). Villages match by `#TAG`, so pasting never overwrites another account.
- **Boost-adjusted finish times:** Computes real completion times for overlapping boosts: Builder Potion (10x) + Builder Bite (2x) = 11x, Research Potion (24x) + Study Soup (4x) = 27x, and Clock Tower (10x).
- **Full village tracking:** Covers Home Village builders (including B.O.B and Goblin Builder), Crafted Defenses, TH18 Guardians, Laboratory (with maxed-lab detection and Goblin Researcher), Pet House, Helper Hut cooldowns, Builder Base, and Star Lab.
- **Multi-account UI:** Shows exact 12h/24h finish times with compact `Tomorrow` / `Dec 15` labels, drag-to-reorder village list, looping village pager, undo on delete, and Daylight / Dark themes.
- **Alerts, section toggles & widget:** Schedules exact `AlarmManager` notifications when upgrades finish (restored after reboot/update), lets you toggle individual departments on/off for idle tracking and alerts in Settings, and includes a home screen widget with exact finish times, live idle `Chronometer`, free-slot counts, and active boost status.

## Engineering Highlights

- Uses a custom depth-guarded recursive-descent JSON parser (`MinimalJsonParser`) and TH1–TH19 entity/lab max-level tables (`CocDataCatalog`), with no Gson, Moshi, or networking dependencies.
- Requests no `INTERNET` permission. Village data is stored locally behind a `VillageStore` interface (`SharedPreferences`) with `StateFlow` state and lifecycle-aware ticking via `repeatOnLifecycle`.
- Built custom Compose controls (beveled buttons, outlined text, `Canvas` progress bars) with `CompositionLocal` light/dark tokens and a centered layout on tablets.
- Ships a 4.1 MB R8-minified release APK backed by JUnit 4 unit tests (parser, boost math, ViewModel) and GitHub Actions CI.

## Tech Stack

- **Language:** Kotlin (`2.2.10`)
- **UI:** Jetpack Compose (`BOM 2026.09.00`), Material 3, Custom `Canvas`
- **Architecture:** MVVM, Coroutines & `StateFlow`, `SharedPreferences` (`VillageStore`)
- **Platform:** `AlarmManager` exact alarms, `AppWidgetProvider` (`Chronometer`)
- **SDK:** `minSdk 29` · `targetSdk 37`
- **Build & QA:** Gradle (Kotlin DSL, AGP `9.5.3`), R8, JUnit 4, GitHub Actions

## Disclaimer

This material is unofficial and is not endorsed by Supercell. See [Supercell's Fan Content Policy](https://www.supercell.com/fan-content-policy).
