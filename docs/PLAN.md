# GymLog - Complete Android Architecture & Implementation Plan

## 1. Project Overview & Tech Stack
- **App Name**: GymLog
- **Target Platform**: Android (minSdk 26, compileSdk 35, targetSdk 35)
- **Language**: Kotlin 2.1.x
- **UI Toolkit**: Jetpack Compose (Material 3) with Single Activity (`MainActivity`) and Navigation Compose
- **Architecture**: MVVM (Model-View-ViewModel) + StateFlow + Kotlin Coroutines
- **Persistence**: Room Database (SQLite) with `exportSchema = true` and Room schema migrations
- **Dependency Injection**: Clean Manual DI / Application Container (`GymLogApp.container`) for maximum build reliability and zero annotation-processor fragility
- **Rest Timer**: Absolute timestamp-based (`SystemClock.elapsedRealtime()`) Foreground Service + Notification Channel with vibration and sound; runtime `POST_NOTIFICATIONS` permission (Android 13+) with graceful fallback
- **Data Export/Import**: Storage Access Framework (SAF) using JSON serializer with robust schema validation (no storage permissions needed)
- **Charts**: Custom Jetpack Compose `Canvas` rendering for 1RM, volume, and max weight tracking
- **Offline First**: Zero internet permissions (`android.permission.INTERNET` omitted from Manifest)

---

## 2. Directory & Module Structure
Single-module clean architecture:
```
app/
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/gymlog/app/
│   │   │   ├── GymLogApp.kt                 # Application class & DI Container
│   │   │   ├── MainActivity.kt              # Single activity entry point
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── AppDatabase.kt       # Room Database
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── ExerciseDao.kt
│   │   │   │   │   │   ├── RoutineDao.kt
│   │   │   │   │   │   ├── WorkoutDao.kt
│   │   │   │   │   │   ├── ScheduleDao.kt
│   │   │   │   │   │   └── SettingsDao.kt
│   │   │   │   │   ├── entities/
│   │   │   │   │   │   ├── ExerciseEntity.kt
│   │   │   │   │   │   ├── RoutineEntity.kt
│   │   │   │   │   │   ├── RoutineExerciseEntity.kt
│   │   │   │   │   │   ├── WorkoutSessionEntity.kt
│   │   │   │   │   │   ├── SessionExerciseEntity.kt
│   │   │   │   │   │   ├── SetLogEntity.kt
│   │   │   │   │   │   ├── ScheduleEntryEntity.kt
│   │   │   │   │   │   └── SettingsEntity.kt
│   │   │   │   │   └── seed/
│   │   │   │   │       └── SeedData.kt      # 60+ exercises & sample routine
│   │   │   │   ├── repository/
│   │   │   │   │   ├── ExerciseRepository.kt
│   │   │   │   │   ├── RoutineRepository.kt
│   │   │   │   │   ├── WorkoutRepository.kt
│   │   │   │   │   ├── ScheduleRepository.kt
│   │   │   │   │   └── SettingsRepository.kt
│   │   │   │   └── backup/
│   │   │   │       └── JsonBackupManager.kt # JSON export/import & validation
│   │   │   ├── domain/
│   │   │   │   ├── model/                   # Domain models & Enums
│   │   │   │   │   ├── MuscleGroup.kt
│   │   │   │   │   ├── Equipment.kt
│   │   │   │   │   ├── WeightUnit.kt
│   │   │   │   │   └── WorkoutStatus.kt
│   │   │   │   └── calculations/            # 1RM (Epley), Volume, PR detection, Unit math
│   │   │   │       ├── EpleyFormula.kt
│   │   │   │       ├── UnitConverter.kt
│   │   │   │       └── PRDetector.kt
│   │   │   ├── service/
│   │   │   │   └── RestTimerService.kt      # Foreground service for rest timer
│   │   │   └── ui/
│   │   │       ├── navigation/
│   │   │       │   ├── GymLogNavHost.kt
│   │   │       │   └── Screen.kt
│   │   │       ├── theme/
│   │   │       │   ├── Color.kt
│   │   │       │   ├── Theme.kt
│   │   │       │   └── Type.kt
│   │   │       ├── components/              # Shared UI components
│   │   │       │   ├── TopBars.kt
│   │   │       │   ├── BottomNav.kt
│   │   │       │   ├── NumberInput.kt       # Locale-safe comma/dot decimal input
│   │   │       │   ├── EmptyState.kt
│   │   │       │   ├── RestTimerOverlay.kt
│   │   │       │   └── LineChart.kt         # Compose Canvas line chart
│   │   │       └── screens/
│   │   │           ├── home/
│   │   │           ├── exercises/
│   │   │           ├── routines/
│   │   │           ├── activeworkout/
│   │   │           ├── history/
│   │   │           ├── progress/
│   │   │           └── settings/
│   │   └── res/
│   │       ├── drawable/                    # Dumbbell vector icons
│   │       ├── mipmap-*/                    # App launcher icons
│   │       └── values/                      # strings.xml, colors.xml
│   └── test/
│       └── java/com/gymlog/app/             # Pure JVM unit tests
└── build.gradle.kts
```

---

## 3. Database Schema (Room)

### Tables
1. **exercises**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `name` (TEXT NOT NULL, UNIQUE INDEX)
   - `muscleGroup` (TEXT NOT NULL)
   - `equipment` (TEXT NOT NULL)
   - `isCustom` (INTEGER NOT NULL DEFAULT 0)
   - `isArchived` (INTEGER NOT NULL DEFAULT 0)
   - `defaultRestSeconds` (INTEGER NOT NULL DEFAULT 90)

2. **routines**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `name` (TEXT NOT NULL)
   - `description` (TEXT NOT NULL DEFAULT '')
   - `createdAt` (INTEGER NOT NULL)

3. **routine_exercises**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `routineId` (INTEGER NOT NULL, FK -> routines.id ON DELETE CASCADE, INDEX)
   - `exerciseId` (INTEGER NOT NULL, FK -> exercises.id ON DELETE RESTRICT, INDEX)
   - `orderIndex` (INTEGER NOT NULL)
   - `targetSets` (INTEGER NOT NULL DEFAULT 3)
   - `targetRepMin` (INTEGER NOT NULL DEFAULT 8)
   - `targetRepMax` (INTEGER NOT NULL DEFAULT 12)
   - `defaultRestSeconds` (INTEGER NOT NULL DEFAULT 90)

4. **workout_sessions**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `routineId` (INTEGER NULLABLE, FK -> routines.id ON DELETE SET NULL, INDEX)
   - `name` (TEXT NOT NULL)
   - `startTimeMillis` (INTEGER NOT NULL)
   - `endTimeMillis` (INTEGER NULLABLE)
   - `note` (TEXT NOT NULL DEFAULT '')
   - `status` (TEXT NOT NULL: 'IN_PROGRESS', 'COMPLETED', 'DISCARDED')

5. **session_exercises**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `sessionId` (INTEGER NOT NULL, FK -> workout_sessions.id ON DELETE CASCADE, INDEX)
   - `exerciseId` (INTEGER NOT NULL, FK -> exercises.id ON DELETE RESTRICT, INDEX)
   - `orderIndex` (INTEGER NOT NULL)
   - `note` (TEXT NOT NULL DEFAULT '')

6. **set_logs**:
   - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   - `sessionExerciseId` (INTEGER NOT NULL, FK -> session_exercises.id ON DELETE CASCADE, INDEX)
   - `setOrder` (INTEGER NOT NULL)
   - `weightKg` (REAL NOT NULL)
   - `reps` (INTEGER NOT NULL)
   - `rpe` (REAL NULLABLE)
   - `isDone` (INTEGER NOT NULL DEFAULT 0)

7. **schedule_entries**:
   - `dayOfWeek` (INTEGER PRIMARY KEY: 1=Mon, ..., 7=Sun)
   - `routineId` (INTEGER NULLABLE, FK -> routines.id ON DELETE SET NULL, INDEX)

8. **user_settings**:
   - `id` (INTEGER PRIMARY KEY DEFAULT 1)
   - `weightUnit` (TEXT NOT NULL DEFAULT 'KG')
   - `defaultRestSeconds` (INTEGER NOT NULL DEFAULT 90)
   - `themeMode` (TEXT NOT NULL DEFAULT 'SYSTEM')
   - `keepScreenOn` (INTEGER NOT NULL DEFAULT 1)

---

## 4. Navigation Graph
- `Screen.Home` (Bottom Nav: Home)
  - Shows Today's routine from Schedule (or "Rest Day")
  - Quick action: "Start Workout" or prominent "Resume Workout" banner if in-progress session exists
  - Week-at-a-glance schedule editor
- `Screen.Routines` (Bottom Nav: Routines)
  - List of routines
  - Create / Edit / Duplicate / Delete routine
  - Detail / Edit screen: reorder exercises (Up/Down buttons), set target sets/reps/rest
- `Screen.ActiveWorkout` (Full-screen overlay/modal)
  - Active session with persistent state in Room
  - Exercises in order, set rows with weight, reps, done checkbox, RPE
  - Previous session hint & autofill
  - Add exercise, remove exercise, reorder, add set, remove set
  - Integrated rest timer (syncs with Foreground Service)
  - Duration timer
  - Finish -> summary dialog (volume, sets, duration, PRs)
  - Discard confirmation dialog
- `Screen.History` (Bottom Nav: History)
  - Chronological list of completed workouts with summary stats
  - Workout Detail View (edit sets, edit notes, delete workout)
- `Screen.Exercises` (Bottom Nav: Exercises)
  - Searchable, filterable by muscle group
  - Add custom exercise, edit, archive/unarchive
  - Tap exercise -> view progress & 1RM chart (`Screen.ExerciseProgress`)
- `Screen.ExerciseProgress` (Sub-screen from Exercises or History)
  - Estimated 1RM (Epley) chart over time using Compose Canvas
  - Max weight chart
  - PR records (1RM, Max Weight, Max Volume in a set)
  - Total volume per week
- `Screen.Settings` (Bottom Nav: Settings)
  - kg / lb toggle
  - Default rest timer duration
  - Theme (System, Light, Dark)
  - Keep screen on toggle
  - Export Database to JSON (SAF)
  - Import Database from JSON (SAF with validation & error handling)

---

## 5. Known Pitfalls & Mitigations
1. **Losing workout data on rotation/process death**: State is persisted directly to SQLite Room tables on every input change or set completion. The `ActiveWorkoutViewModel` loads directly from Room and exposes `StateFlow`.
2. **Rest timer drift/stopping**: Uses absolute `SystemClock.elapsedRealtime() + durationMillis`. The remaining time is calculated as `targetTimestamp - elapsedRealtime()`. Foreground service ensures notification and vibration trigger even when app is killed or screen is off.
3. **Seed data duplication**: Checked in a single atomic transaction; checks if `exercises` table is empty before seeding; database version 1 pre-populates once.
4. **Number parsing with locale issues**: Centralized parser parses strings replacing `,` with `.` and strips non-numeric characters before `toDoubleOrNull()`.
5. **Double unit conversion**: All weights in Room are stored exclusively in kilograms (`Double`). Conversion to pounds (`weightKg * 2.20462`) is strictly done at the presentation layer.
6. **Recomposition bugs & keys**: All `LazyColumn` items use stable primary key IDs (`items(items, key = { it.id })`).
7. **IME padding & touch targets**: All text fields use `Modifier.imePadding()` with scrollable containers; all buttons and touch targets are minimum 48dp.
