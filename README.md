# Quake 4 for Android

A dedicated Android port project for **Quake 4** by Sim Gamelab. This is not a multi-game launcher.

> **Status: early development.** The app can pick a game folder, check it for Quake 4 data, and show a landscape controls preview with an on-screen gamepad. **The game does not run yet.** No engine is integrated, and no gameplay or device compatibility has been verified.

- Package: `com.simgamelab.quake4`
- Primary target: ARM64 Android (initially Samsung Galaxy A16 5G, 4 GB RAM, Mali GPU)
- Language: Kotlin (Jetpack Compose UI). Native code (C/C++/Rust) will be added only if the chosen engine route needs it.

## Legal

You must supply your own, legally obtained Quake 4 game data (kept in a folder on your device). This repository and its APKs contain **no** proprietary game assets, game archives or game executables, and `.gitignore` blocks common game-data file types. Quake 4 is owned by its rights holders; this project is unofficial and unaffiliated.

## What the app does today

- Landscape-only (sensor landscape). Dark navy/black UI with cyan accents.
- **Select Folder** uses the Storage Access Framework (`ACTION_OPEN_DOCUMENT_TREE`). No storage permissions are requested (the manifest declares none). Cancel, a missing picker and unusable results are handled without crashing.
- **File check** (read-only, names only; no file is opened, copied or run): looks for a `q4base` folder containing `.pk4` archives (or `.pk4` files directly, if you picked `q4base` itself), and lists setup/installer/executable files next to it (`Setup.exe`, `install.exe`, `Quake4.exe`, `.msi`, `quake4*.run`). Only the folder name `q4base` has been verified; the exact `.pk4` list of a retail install has not, so one or more `.pk4` files is accepted.
- **Play with an engine app:** once a folder is chosen, a card lists engine apps this app can open. It shows **Open** if the app is installed and **Get** (a download page) if not. Currently: **idTech4A++** (package `com.karin.idTech4Amm`, id verified from its IzzyOnDroid listing) and **Winlator** (shown only if installed; its package id `com.winlator` is unverified and forks differ). The card also shows a **best-guess file path** for the chosen folder (e.g. `/storage/emulated/0/Games/Quake 4`) with a **Copy path** button, to type into the engine app. Paths are guessed only for internal storage, SD-card volumes and `raw:` ids; otherwise the app says it can't work one out. For idTech4A++ the button is **Open Quake 4**: it starts the app's launcher with Quake 4 selected, using the same intent as that app's own Quake 4 shortcut (read from its source, not yet run on a device; on failure it opens the app normally). You still set the game data folder in idTech4A++'s settings (its default is `/storage/emulated/0/diii4a`, per its source) and press its start button. This app does not bundle, control or configure either engine, and it cannot pass the folder to them: idTech4A++ reads the data path from its own settings.
- **Start (controls preview)** plays a short "Sim Labs" intro (tap to skip), then opens the game screen with an on-screen gamepad: left stick (move), right stick (look), Fire, Jump, Crouch, Reload, Use, Prev/Next weapon. Multi-touch works. The live input values are shown on screen.

## What does not work yet

- **This app does not run the game.** The game screen is a controls preview: the pad produces input values (`GamepadState`), but no engine reads them. Playing means opening an engine app (above), which is untested with Quake 4 on the target phone. The on-screen gamepad here is not connected to those apps.
- **Setup files are only detected, not run.** `Setup.exe` / `Quake4.exe` are Windows programs and Android cannot run them directly. Running Quake 4 needs an Android engine or compatibility layer, which is the engine feasibility work (see the roadmap).
- Folder contents are not validated beyond the check above, and nothing is imported or copied.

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
  MainActivity.kt              navigation (home / intro / game), picker, background file check
  selection/FolderLabel.kt     safe folder-name handling (pure Kotlin, unit-tested)
  selection/FolderPicking.kt   folder URI check + display-name lookup
  selection/Quake4Scan.kt      file-check rules (pure Kotlin, unit-tested)
  selection/FolderScanner.kt   read-only directory listing via the Storage Access Framework
  engine/EngineApp.kt          known engine apps (package ids, notes)
  engine/EngineLauncher.kt     detect / open engine apps, open web pages
  gamepad/JoystickMath.kt      touch-to-axis maths (pure Kotlin, unit-tested)
  gamepad/GamepadState.kt      current pad input (what an engine layer would read)
  gamepad/GamepadControls.kt   Joystick and button composables
  ui/Quake4Home.kt             home screen
  ui/SimLabsIntro.kt           intro title card
  ui/GameScreen.kt             landscape controls-preview screen
  ui/Theme.kt                  colours and theme
app/src/test/                JVM unit tests
```

## Roadmap

1. **Phase 1** - home screen and folder picker (done).
2. **Phase 2** - deeper validation of the Quake 4 data (persisted folder access, exact expected-file checks, safe handling of odd paths/links, import if needed, progress, errors). A first read-only file check exists; the rest is open.
3. **Phase 3** - engine feasibility audit (idTech 4 source/licensing, existing ports, native ARM64 vs. compatibility layers, Vulkan/OpenGL ES on Mali). A desk audit is written up in [docs/ENGINE_FEASIBILITY.md](docs/ENGINE_FEASIBILITY.md); its decisive on-device test has not been run yet.
4. **Phase 4** - runtime integration, connecting the gamepad to the engine, external-controller support, lifecycle handling, optimisation for low-RAM devices.

## Current limitations

- Check the repository's CI results for the real build status of each commit. The UI has not been tried on a physical device by the author of these changes unless stated in a release note.
- Selection is remembered only while the app's task is alive, not across app restarts.
- Launcher icon is a placeholder. The "Sim Labs" intro is plain text, not final artwork.
