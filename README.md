# Quake 4 for Android

A dedicated Android port project for **Quake 4** by Sim Gamelab. This is not a multi-game launcher.

> **Status: early development — native engine is not integrated yet.** The app can pick a game folder, check it for Quake 4 data, and show a landscape controls preview with an on-screen gamepad. The game does not run in this app yet. See [the openQ4 native integration plan](docs/OPENQ4_INTEGRATION.md) for the chosen engine route, Android build requirements, packaging boundary and licensing gate.

- Package: `com.simgamelab.quake4`
- Primary target: ARM64 Android (initially Samsung Galaxy A16 5G, 4 GB RAM, Mali GPU)
- Language: Kotlin (Jetpack Compose UI). Native engine integration is planned around [openQ4](https://github.com/DarkMatter-Productions/openQ4), whose Android port currently targets ARM64 and OpenGL ES 3.0.

## Legal

You must supply your own, legally obtained Quake 4 game data (kept in a folder on your device). This repository and its APKs contain **no** proprietary game assets, game archives or game executables, and `.gitignore` blocks common game-data file types. Quake 4 is owned by its rights holders; this project is unofficial and unaffiliated. Before distributing an APK that combines openQ4 and SDK-derived Quake 4 game code, review upstream license terms and resolve the compatibility/distribution question described in [docs/OPENQ4_INTEGRATION.md](docs/OPENQ4_INTEGRATION.md).

## What the app does today

- Landscape-only (sensor landscape). Dark navy/black UI with cyan accents.
- **Select Folder** uses Android's Storage Access Framework (`ACTION_OPEN_DOCUMENT_TREE`). No storage permissions are requested (the manifest declares none). Cancel, a missing picker and unusable results are handled without crashing.
- **File check** is read-only and name-based: looks for a `q4base` folder containing `.pk4` archives (or `.pk4` files directly, if you picked `q4base` itself), and lists common setup/installer/executable files next to it. It does not run or extract files.
- **Play with an engine app:** currently offers supported external engine-app handoff options. This app does not bundle, control or configure those engine apps.
- **Start (controls preview)** plays a short intro and opens a gamepad preview: left stick, right stick and buttons update input state, but no native engine reads those values.

## What does not work yet

- No native openQ4 engine is packaged in this app.
- The controls preview does not start Quake 4.
- A selected SAF folder has not yet been bridged into an engine content filesystem.
- No gameplay, Mali renderer, memory use or frame rate has been validated on a physical device.

## Build

The existing GitHub Actions workflow runs unit tests and builds a **debug UI APK**. That artifact is not a playable Quake 4 port. Check the workflow result for the commit you want to use: [Android CI](https://github.com/Sim-Gamelab/Quake4/actions/workflows/android.yml).

## Roadmap

1. **Folder selection and UI** — implemented as a prototype.
2. **Native engine build** — build the upstream openQ4 ARM64 engine and matching SDL/OpenAL dependencies with a pinned toolchain.
3. **Engine packaging and content bridge** — package native libraries, initialize SDL, pass the user-selected game data folder safely, and connect touch/gamepad input.
4. **Physical-device validation** — install and test on Mali and Adreno devices, then measure crashes, rendering, RAM and frame rate.

The native build and device-validation steps are not complete. See [docs/OPENQ4_INTEGRATION.md](docs/OPENQ4_INTEGRATION.md).
