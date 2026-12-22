# openQ4 native Android integration

## Status

The native workflow now builds the upstream ARM64 engine and packages its SDL Android host as a Quake 4 APK using this project's application ID. The host includes folder-based retail-data import and its own touch-control setup. The CI build and device gameplay are still unverified until the workflow succeeds and the APK is tested on a physical device. The existing Kotlin/Compose screen remains a preview and is not the launcher used by this native APK.

## Selected engine

Use the upstream [DarkMatter-Productions/openQ4](https://github.com/DarkMatter-Productions/openQ4) Android port, not a desktop/Wine wrapper. The upstream Android build guide currently documents:

- ABI: `arm64-v8a`, Android API 24+
- SDL3 Android host and OpenGL ES 3.0
- `libquake4.so`, `librenderer-gles_arm64.so`, and `libgame_arm64.so`
- runtime data under `baseoq4/`
- NDK r30 (30.0.16248370), Python 3, Meson 1.6+, Ninja and CMake
- SDL3 3.4.18 and OpenAL Soft 1.25.2, built for the same ABI/toolchain

Source instructions: [Android build guide](https://github.com/DarkMatter-Productions/openQ4/blob/main/docs/dev/android-build.md). Upstream describes Android gameplay as experimental; a successful compile is not proof of gameplay on the Galaxy A16 5G.

## Native build workflow

Use **Actions → Quake 4 Integrated Native Android APK**. It builds the engine, renderer, game module, SDL3 and OpenAL for `arm64-v8a`, then packages the upstream Android host as `com.simgamelab.quake4`. The artifact is named `quake4-native-arm64-debug`. This native APK uses the upstream host's folder import and touch settings; it does not yet use the Compose preview screen. The workflow checks out upstream `main`, so reproducible releases still need an explicitly reviewed and pinned upstream commit.

## Integration sequence

1. Build the upstream native engine and dependencies from the same pinned source revision and NDK.
2. Package the engine libraries under `app/src/main/jniLibs/arm64-v8a/` and include the SDL Android Java/activity pieces required by that exact upstream revision. Do not mix libraries built with different NDK versions.
3. Keep engine runtime data and the user's retail `q4base/*.pk4` data outside the APK. The app must use Android's Storage Access Framework to let the user select their own data folder; on modern Android, do not rely on guessed raw filesystem paths.
4. Add a real engine activity/launcher that initializes SDL, passes the selected content location through a supported SAF/engine bridge, and forwards touch/gamepad input to the engine. The current Compose gamepad preview is not an engine input bridge.
5. Build an ARM64 APK in CI, inspect its native libraries and manifest, then install and test on physical Mali and Adreno devices. Report crashes, rendering, memory and frame rate rather than claiming compatibility from ABI alone.

## Licensing and distribution gate

The upstream engine is GPL-licensed and the Quake 4 SDK game module is covered by the Quake 4 SDK Limited Use License Agreement according to upstream's licensing notes. The compatibility and distribution implications of shipping both together have not been legally resolved here. Before publishing a combined APK, review the exact upstream `LICENSING.md`, preserve all third-party notices and obtain qualified legal guidance if needed. Never include retail game archives or other proprietary Quake 4 assets in this repository or CI artifact.

## Remaining validation and limitations

- Wait for the native CI job to finish and verify the APK contains all required ARM64 libraries.
- Install the APK and test import, single-player boot, rendering, touch controls, memory and frame rate on a physical device.
- The current Compose preview UI is not reused by the native APK; the native APK uses the upstream Android setup screen and game activity.
- Do not claim Mali/Adreno compatibility or playable status based only on a successful compile.
- Review the upstream licensing terms before distributing the combined APK.
