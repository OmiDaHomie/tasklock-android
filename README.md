# TaskLock (Android)

A native, offline-first Android productivity app that blocks distracting applications via an Android `AccessibilityService` until all of your scheduled daily tasks are marked complete.

> Looking for the Windows companion app? See **[TaskLock Desktop](https://github.com/OmiDaHomie/tasklock-desktop)**.

---

## Key Features

- **Real-Time App Blocking:** Intercepts foreground launches of user-selected distracting apps and displays a full-screen lock overlay (`BlockedOverlayActivity`) until today's tasks are done.
- **Offline-First Persistence:** Local `Room` database for tasks and blocked app packages, paired with Jetpack `DataStore` for user preferences.
- **Guided Permission Setup:** Dedicated permission helper & setup flow for Accessibility Service and overlay permissions (`PermissionHelper`, `PermissionSetupSection`).
- **Modern Material 3 UI:** Built 100% in Jetpack Compose with MVVM (`MainViewModel`, `AppSelectorViewModel`, `BlockedOverlayViewModel`).

---

## Architecture & Tradeoffs

- **`AccessibilityService` vs. `UsageStatsManager` Polling:** Chose `AccessibilityService` (`AppBlockerAccessibilityService`) to receive real-time foreground window change events rather than polling `UsageStatsManager` on a timer.
  - *Tradeoff:* Near-instant interception with minimal battery drain, at the cost of a slightly more involved one-time Android permission flow.
- **Strict Local-First Storage (`Room` + `DataStore`):** Zero backend, zero accounts, and zero network permissions. All task lists and blocked app selections remain private on-device.
- **Clean Unidirectional MVVM:** UI screens observe immutable state flows from ViewModels backed by `TaskLockRepository`, keeping Android system-service logic decoupled from Compose UI.

---

## Project Structure

```text
app/src/main/java/com/tasklock/app/
├── data/
│   ├── local/           # Room AppDatabase, DAOs (TaskDao, BlockedAppDao), Entities
│   ├── preferences/     # UserPreferencesRepository (DataStore)
│   └── repository/      # TaskLockRepository
├── system/              # AppBlockerAccessibilityService, PermissionHelper
└── ui/
    ├── main/            # MainScreen & MainViewModel
    ├── selector/        # AppSelectorScreen & AppSelectorViewModel
    ├── overlay/         # BlockedOverlayActivity & BlockedOverlayViewModel
    ├── components/      # PermissionSetupSection
    └── theme/           # Material 3 Theme
```

---

## Tech Stack

- **Language:** Kotlin (JVM 17)
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Storage:** Room (KSP), Jetpack DataStore
- **Android APIs:** `AccessibilityService`, `SYSTEM_ALERT_WINDOW` overlay (`minSdk 26`, `targetSdk 35`)

---

## Build & Run

1. Open the project in **Android Studio** (JDK 17+).
2. Sync Gradle and run the `app` configuration on an Android 8.0+ (API 26+) device or emulator.
3. Follow the in-app permission setup to enable TaskLock's Accessibility Service and overlay permission.
