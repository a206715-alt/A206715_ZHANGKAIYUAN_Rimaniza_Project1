# HydraCare — SDG 3 Water Intake Tracker

Project 1: Complete SDG Mobile Application (Jetpack Compose).

| | |
|---|---|
| Student | Zhang Kaiyuan |
| Matric | A206715 |
| Instructor | Rimaniza |
| SDG | SDG 3 — Good Health and Well-being |
| Project folder | `A206715_ZHANGKAIYUAN_Rimaniza_Project1` |

HydraCare turns the everyday habit of drinking water into a measurable personal goal.
The user logs a drink in two taps and the application immediately calculates the effective
water volume, the percentage of the personal goal reached, the remaining volume, the
seven-day trend and the current goal streak.

## Screens and navigation routes

| # | Route | Screen | Purpose |
|---|-------|--------|---------|
| 1 | `home` | HomeScreen | Dashboard: animated progress ring, quick add (+250/+500 ml), streak, today's drinks, shortcuts |
| 2 | `add_entry` | AddEntryScreen | Form input: amount, drink type chips, note, live effective-hydration preview, validation |
| 3 | `insights` | InsightsScreen | Calculation: hydration score, remaining, daily average, goal days, 7-day chart, formula |
| 4 | `history` | HistoryScreen | Summary list grouped by day, delete with confirmation, tap to open detail |
| 5 | `entry_detail/{entryId}` | EntryDetailScreen | Item detail reached with a navigation argument |
| 6 | `profile` | ProfileScreen | Name, weight and activity sliders that recalculate the goal, save, clear today's log |

Navigation uses Navigation Compose with a sealed class of routes, one `NavHost`, slide + fade
transitions and a typed `Long` argument for the detail route.

## Architecture

```
app/src/main/java/com/example/a206715_zhangkaiyuan_rimaniza_project1/
├── MainActivity.kt                 single activity, AppTheme + HydraCareApp
├── data/Models.kt                  DrinkType, WaterEntry, UserProfile, DayIntake, HydrationUiState
├── data/SampleData.kt              demo entries for the first launch and the VSR
├── viewmodel/HydrationViewModel.kt the single shared ViewModel (StateFlow)
├── navigation/HydraCareNavigation.kt routes, NavHost, destinations
└── ui/
    ├── theme/                      Color.kt, Theme.kt, Type.kt (Material 3)
    ├── components/HydraComponents.kt progress ring, bar chart, rows, top bar
    └── screens/                    six screens
```

* One `HydrationViewModel` owns two `MutableStateFlow`s (entries and profile) and exposes a
  single `StateFlow<HydrationUiState>` built with `combine(...).stateIn(...)`.
* Every screen collects the same state, so a drink added on the form appears immediately on
  Home, Insights, History and Detail.
* Form fields use `remember` / `rememberSaveable`; the shared data never does.
* No Room, SQLite, Firebase or network: **ViewModel state only**, as required by the brief.

## Calculations

* Daily goal = `weightKg * 35 ml + (activityMinutes / 30) * 350 ml`, rounded to 50 ml, clamped 1,500–4,000 ml.
* Effective water = `amountMl * hydrationFactor` (water 1.00, tea 0.90, milk 0.90, juice 0.85, coffee 0.80).
* Hydration score = today's effective water ÷ daily goal × 100.
* Status: < 40 % dehydrated · 40–74 % behind schedule · 75–99 % almost there · 100–129 % goal reached · ≥ 130 % above target.
* Goal streak = consecutive days, ending today or yesterday, that reached the goal.

The same logic is covered by `app/src/test/.../HydrationLogicTest.kt` (5 JVM unit tests).

## How to run

1. Open this folder in Android Studio (Gradle 9.6, AGP 9.4.1, Kotlin 2.2.10, compileSdk 37).
2. Let Gradle sync and download the dependencies.
3. Select an emulator or a device running Android 8.0 (API 26) or newer.
4. Press **Run**.

Command line:

```bat
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Demo data

`SampleData` seeds 20 drinks across five days (today starts at 1,075 ml of a 2,500 ml goal,
43 %) so the chart, the history and the streak are meaningful during the VSR. New drinks are
created through the Add form and everything is kept in the ViewModel only.

## Known limitations

* The log is lost when the process is destroyed (ViewModel only, no persistence by design).
* Drinks are timestamped with the current time; editing a forgotten drink is not supported.
* No reminder notifications yet (WorkManager is listed as future work).
* Hydration factors are simplified approximations, not medical advice.
