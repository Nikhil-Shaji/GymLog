# GymLog Manual Test Checklist & Verification Guide

This checklist provides comprehensive verification steps to run on your Android device after installing `GymLog-debug.apk` or `GymLog-release.apk`.

> **Environment Note**: No active emulator or connected hardware device was detected via `adb devices`. All logic and persistence models were verified with automated unit tests and Android Lint. Follow the steps below on your phone.

---

## Checklist Verification Steps

### 1. Fresh Install & First Launch Verification
- [ ] Install `GymLog-debug.apk` on your device.
- [ ] Open GymLog.
- [ ] Confirm the app launches without crashes into the Dark/Material 3 theme.
- [ ] Navigate to **Exercises** tab:
  - Confirm approximately 60 standard exercises are present.
  - Test searching for "Bench" and filtering by "Chest" or "Back".
- [ ] Navigate to **Routines** tab:
  - Confirm "Full Body Starter" sample routine is present with 6 exercises.
- [ ] Close the app and re-open:
  - Confirm the seed exercises and routines are NOT duplicated.

---

### 2. Routine Creation, Active Workout & Rest Timer Flow
- [ ] Go to **Routines** tab and tap the **+** (Floating Action Button).
- [ ] Enter Routine Name: "Legs & Core", add exercises (e.g. *Barbell Back Squat*, *Plank*).
- [ ] Reorder exercises using the **Up / Down** arrows and save.
- [ ] Tap **Start Workout** on the routine card.
- [ ] Verify:
  - Workout duration timer at the top starts ticking.
  - Exercises appear in the exact configured order.
  - Previous performance hints display (`-` for fresh exercise).
- [ ] Enter weight (e.g. `80`) and reps (e.g. `10`) for Set 1.
- [ ] Check the **Done** checkbox:
  - Verify that the Rest Timer starts automatically at the bottom and in the Android Notification Shade.
  - Verify +15s / -15s / Skip buttons work both in-app and in the notification.
  - Lock phone / turn screen off during rest timer:
    - Verify rest countdown continues accurately without drifting.
    - When the timer reaches 00:00, verify device vibrates and plays notification chime.

---

### 3. Workout Resilience (Rotation, Backgrounding, Force-Stop)
- [ ] With workout in progress, rotate device to landscape and back to portrait:
  - Verify all entered weights, reps, and checked sets are completely preserved.
- [ ] Force-stop the app via Android Settings -> Apps -> GymLog -> Force Stop (or kill from recent apps).
- [ ] Re-open GymLog:
  - Verify prominent **"WORKOUT IN PROGRESS"** banner appears on the Home screen.
  - Tap **"Resume Workout"**: verify all logged sets and notes are intact.

---

### 4. Finish Workout & PR Detection
- [ ] Complete 3 sets of an exercise with progressive overload.
- [ ] Tap **Finish Workout** in the top bar:
  - Verify summary dialog opens displaying:
    - Elapsed duration
    - Total calculated volume
    - Completed sets count
    - Personal Records (PRs) detected (e.g., 🏆 New Records).
- [ ] Tap "Great Job!" to return to the dashboard.

---

### 5. History & Workout Detail Management
- [ ] Navigate to **History** tab:
  - Confirm the completed workout appears at the top with timestamp, duration, and volume.
- [ ] Tap on the completed workout:
  - View detailed set breakdown.
  - Tap **Edit Note**: update note and save.
  - Tap **Edit Set**: adjust reps/weight and save.
- [ ] Test deleting a past workout from the top bar menu. Confirm confirmation dialog appears.

---

### 6. Progress Screen & Compose Canvas Line Chart
- [ ] Navigate to **Exercises** tab and tap an exercise you completed sets for (e.g. *Barbell Back Squat*).
- [ ] Verify:
  - Personal Records card shows Max Weight, Estimated 1RM (Epley formula), and Max Set Volume.
  - Tap metric chips: "Est. 1RM", "Max Weight", "Weekly Volume".
  - The custom Compose Canvas line chart renders with smooth grid lines, values, and gradient fill.
  - Historical set log displays below the chart.

---

### 7. Unit Conversion (kg <-> lb) & Drift Prevention
- [ ] Go to **Settings** tab.
- [ ] Toggle from **kg** to **lb**:
  - Return to Active Workout or Exercises/Progress: confirm weights display in pounds (`lb`).
- [ ] Toggle back to **kg** and repeat 5 times:
  - Verify canonical weights do not experience floating point drift (e.g., 100 kg remains 100 kg).
- [ ] Test decimal input in Active Workout with both dot (`.` e.g., `82.5`) and comma (`,` e.g., `82,5`). Both parse safely without errors.

---

### 8. Backup & Restore (JSON via Storage Access Framework)
- [ ] Go to **Settings** -> **Backup & Restore**.
- [ ] Tap **Export JSON**:
  - Choose a destination folder and save `GymLog_Backup.json`.
  - Confirm "Workout data successfully exported!" notification.
- [ ] Clear app storage or delete a routine.
- [ ] Tap **Import JSON**:
  - Select the exported `GymLog_Backup.json`.
  - Confirm the prompt: "Proceed & Restore".
  - Verify all routines, history, exercises, and settings are restored.
- [ ] Try importing a non-JSON or corrupt text file:
  - Verify app displays a friendly error snackbar and does NOT crash.

---

### 9. Accessibility, Font Scaling & Themes
- [ ] Go to Android Settings -> Display -> Font size -> set to 1.3x (Largest).
- [ ] Confirm no buttons, text fields, or bottom nav labels are clipped.
- [ ] Toggle Theme between System Default, Dark, and Light in GymLog Settings:
  - Confirm high contrast and visual polish in both light and dark themes.
