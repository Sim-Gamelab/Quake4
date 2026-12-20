# Quake 4 for Android

A dedicated Android port project for **Quake 4** by Sim Gamelab. This is not a multi-game launcher.

> **Status: early development (Phase 1).** The app is a home screen with a folder picker. **The game does not run yet.** No engine is integrated, and no gameplay or device compatibility has been verified.

- Package: `com.simgamelab.quake4`
- Primary target: ARM64 Android (initially Samsung Galaxy A16 5G, 4 GB RAM, Mali GPU)
- Language: Kotlin (Jetpack Compose UI). Native code (C/C++/Rust) will be added only if the chosen engine route needs it.

## Legal

You must supply your own, legally obtained Quake 4 game data (kept in a folder on your device). This repository and its APKs contain **no** proprietary game assets, game archives or game executables, and `.gitignore` blocks common game-data file types. Quake 4 is owned by its rights holders; this project is unofficial and unaffiliated.

## What works in Phase 1 (by design)

- Dark navy/black home screen with cyan accents and the title "Quake 4".
- One button, **Select Folder**, using the Storage Access Framework (`ACTION_OPEN_DOCUMENT_TREE`). No storage permissions are requested (the manifest declares none).
- After picking, the folder name and a "Folder selected" status are shown; the button becomes **Select a different folder**.
- Cancelling the picker, a missing picker app, and an unusable result show a message instead of crashing. A previously chosen folder is kept when a later attempt is cancelled or rejected.
- **The folder's contents are not read, validated or imported yet.**

Not in Phase 1: reading or validating Quake 4 files, copying/importing, a Play button, settings, or any engine.

## Build

Requirements: Android Studio (Ladybug or newer) or the command line with JDK 17+, and the Android SDK with platform 35.

```bash
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # debug APK
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow in `.github/workflows/android.yml` runs the same two commands and uploads the debug APK as a build artifact.

## Project layout

```
app/src/main/java/com/simgamelab/quake4/
  MainActivity.kt            picker launch + result handling
  selection/FolderLabel.kt   safe folder-name handling (pure Kotlin, unit-tested)
  selection/FolderPicking.kt folder URI check + display-name lookup
  ui/Quake4Home.kt           home screen
  ui/Theme.kt                colours and theme
app/src/test/                JVM unit tests
```

## Roadmap

1. **Phase 1** - home screen and folder picker (this).
2. **Phase 2** - secure folder inspection and validation of the Quake 4 data (persisted folder access, expected-file checks, safe handling of odd paths/links, progress, errors), with tests.
3. **Phase 3** - engine feasibility audit (idTech 4 source/licensing, existing ports, native ARM64 vs. compatibility layers, Vulkan/OpenGL ES on Mali).
4. **Phase 4** - runtime integration, touch and controller input, lifecycle handling, optimisation for low-RAM devices.

## Current limitations

- Phase 1 has not yet been built or run on a device by the author of this change; see the repository's CI results for the first real build status.
- Selection is remembered only while the app's task is alive (rotation and process recreation), not across app restarts. Persisting it is Phase 2 work.
- Launcher icon is a placeholder.
