# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build the debug APK
./gradlew assembleDebug

# Build the release APK (with ProGuard)
./gradlew assembleRelease

# Run lint checks
./gradlew lint

# Clean build
./gradlew clean

# Run a single lint/check on the app module
./gradlew :app:lint
```

**Note**: Android SDK and build tools must be installed. The project targets API 35, minSdk 27.

## Project Overview

**钝器开工 / BluntForge** — a focus timer / flow-tracking app for Android (Jetpack Compose). It mirrors an iOS version of the same app. Users start a work session, the timer runs, and on completion they tag it and optionally add a reflection note. The app also has a plan/todo-list system and daily review with tag breakdown statistics.

## Architecture

### Stack
- **UI**: Jetpack Compose + Material 3 + Navigation Compose
- **Database**: Room with KSP (Kotlin Symbol Processing)
- **State Management**: Compose `collectAsState()` from Room Flows + coroutine scopes in screens (no ViewModel layer)
- **Build**: Gradle 8.9 / AGP 8.7.0 / Kotlin 2.1.0

### Package Layout

```
com.bluntforge.app/
├── BluntForgeApp.kt          # Application class — DB init, seed data
├── MainActivity.kt           # Single activity, edge-to-edge, composable setup
├── data/
│   ├── AppDatabase.kt        # Room DB singleton (5 tables, destructive migration-fallback)
│   ├── SeedData.kt           # First-launch preset tag folders/tags (mirrors iOS SeedData.swift)
│   ├── dao/                  # 5 DAO interfaces (WorkSessionDao, TagDao, TagFolderDao, PlanItemDao, PlanGroupDao)
│   └── models/               # 5 Room entities (WorkSession, Tag, TagFolder, PlanItem, PlanGroup)
├── manager/
│   └── LocalizationManager.kt # Singleton: language, serif font toggle, 6 theme color schemes
└── ui/
    ├── navigation/
    │   └── AppNavigation.kt  # Root navigation: onboarding → main (state-based, not nav graph)
    ├── screens/              # All screen composables
    │   ├── OnboardingScreen.kt      # 4-page intro pager
    │   ├── HomeScreen.kt            # Main tab host (Start | Plan | Review | Settings)
    │   ├── ActiveSessionScreen.kt   # Full-screen timer with pause/resume/complete
    │   ├── TabBar.kt                # Bottom navigation bar (glassmorphism style)
    │   ├── PlanScreen.kt            # Two-level folder → task list
    │   ├── ReviewScreen.kt          # Status (daily review) + History sub-tabs
    │   ├── HistoryScreen.kt         # Sessions grouped by day with expandable notes
    │   ├── DailyReviewCard.kt       # Per-day tag breakdown card
    │   ├── SettingsScreen.kt        # Language, font, theme pickers + tag/folder management nav
    │   ├── TagManageScreen.kt       # CRUD tags (grouped by folder)
    │   ├── TagFormDialog.kt         # Create/edit tag dialog
    │   ├── PlanFolderManageScreen.kt # CRUD plan folders + color picker
    │   ├── NewSessionDialog.kt      # Task name input before timer starts
    │   ├── CompleteSessionDialog.kt # Tag selection + note after timer finishes
    │   └── SessionRow.kt            # Shared session row with duration display
    └── theme/
        ├── Color.kt          # parseHexColor, contrastingTextForHex
        ├── Theme.kt           # BluntForgeTheme with dynamic Material3 color scheme
        └── Type.kt            # Typography definition + fontFamily helper
```

### Navigation Model

State-based routing in `AppNavigation` (not Jetpack Navigation NavHost):
1. Onboarding check → `OnboardingScreen` or main app
2. Main app: active session check → `ActiveSessionScreen`, or sub-route check → `TagManageScreen`/`PlanFolderManageScreen`, or default → `HomeScreen` (4 tabs)
3. HomeScreen tabs: Start (0), Plan (1), Review (2), Settings (3)

### Database Schema (5 tables)

- **work_sessions**: id, title, startTime, endTime (null=active), tagName, note, createdAt, wasResumed
- **tags**: id, name, nameEn, nameJa, nameKo, color, sortOrder, isPreset, folderId
- **tag_folders**: id, name, nameEn, nameJa, nameKo, sortOrder, isPreset
- **plan_items**: id, title, isCompleted, isPinned, isArchived, sortOrder, groupID, createdAt
- **plan_groups**: id, name, sortOrder, color

### Key Patterns to Follow

- **Language-localized text**: inline `when(lm.currentLanguage)` switch with zh/ja/ko/else branches. Check `localizedString()` helper in HomeScreen and `Tag.localizedName()`/`TagFolder.localizedName()` for models.
- **Dynamic font family**: `fontFamily(fontFamily(lm.useSerifFont))` — uses `Type.fontFamily()` utility.
- **Colors**: Always from `LocalizationManager` properties (`lm.backgroundColor`, `lm.primaryColor`, etc.), never hardcoded (except OnboardingScreen which uses fixed warm paper colors).
- **State**: Room Flows collected with `collectAsState(initial = emptyList())`. Coroutine scopes via `rememberCoroutineScope()`.
- **Timer logic**: In `ActiveSessionScreen` — manual elapsed calculation (not `withFrameMillis`), pause tracking via `pauseStartTime` / `totalPausedDuration`.
- **Streak**: Stored in SharedPreferences, calculated in `ActiveSessionScreen.updateStreak()`.
- **New features** should mirror the iOS counterpart file (commented at the top of each screen as `// Mirrors the iOS ...`).

### Known Technical Details

- Database uses `fallbackToDestructiveMigration()` — no migration support yet. Version 1 only.
- No ViewModel/UDF layer — state is managed locally in composables. Consider migrating to ViewModels if a screen grows complex.
- The `GroupConfigDialog` in `PlanFolderManageScreen.kt` is also used inline inside `PlanScreen.kt` — shared composable.
- `formatDuration()` in `SessionRow.kt` handles localized unit labels (分钟/分/분 / 小时/時間/시간).
- `groupSessionsByDay()` in `HistoryScreen.kt` groups sessions into `DayGroup` structures with today/yesterday/date labels.
- `SubRoute` sealed class in `AppNavigation.kt` handles settings sub-page overlays.
- `SeedData.kt` inserts 6 folder presets and 19 tag presets on first launch (matching iOS SeedData.swift exactly).
