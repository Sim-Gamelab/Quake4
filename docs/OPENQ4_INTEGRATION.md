# openQ4 native Android integration

## Status

This branch prepares the integration boundary; it does **not** yet contain a playable native engine or a distributable APK. Do not label a build as playable until the native engine, renderer and game module are packaged and verified on a device.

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

Use the repository's **Actions → openQ4 Native Android Engine (experimental) → Run workflow** to compile upstream openQ4 and package an ARM64 debug APK as a CI artifact. The artifact is named `openq4-upstream-arm64-debug`. This deliberately builds the upstream standalone host as a separate diagnostic artifact; it does **not** yet replace this repository's Compose app, and it is not evidence that the app's selected SAF folder or touch controls are connected to the engine. The workflow checks out upstream `main`, so reproducible releases still need an explicitly reviewed and pinned upstream commit.

## Integration sequence

1. Build the upstream native engine and dependencies from the same pinned source revision and NDK.
2. Package the engine libraries under `app/src/main/jniLibs/arm64-v8a/` and include the SDL Android Java/activity pieces required by that exact upstream revision. Do not mix libraries built with different NDK versions.
3. Keep engine runtime data and the user's retail `q4base/*.pk4` data outside the APK. The app must use Android's Storage Access Framework to let the user select their own data folder; on modern Android, do not rely on guessed raw filesystem paths.
4. Add a real engine activity/launcher that initializes SDL, passes the selected content location through a supported SAF/engine bridge, and forwards touch/gamepad input to the engine. The current Compose gamepad preview is not an engine input bridge.
5. Build an ARM64 APK in CI, inspect its native libraries and manifest, then install and test on physical Mali and Adreno devices. Report crashes, rendering, memory and frame rate rather than claiming compatibility from ABI alone.

## Licensing and distribution gate

The upstream engine is GPL-licensed and the Quake 4 SDK game module is covered by the Quake 4 SDK Limited Use License Agreement according to upstream's licensing notes. The compatibility and distribution implications of shipping both together have not been legally resolved here. Before publishing a combined APK, review the exact upstream `LICENSING.md`, preserve all third-party notices and obtain qualified legal guidance if needed. Never include retail game archives or other proprietary Quake 4 assets in this repository or CI artifact.

## Current limitation

The existing Android app is a Kotlin/Compose folder picker and controls preview. Its current CI workflow builds that app only. This document deliberately does not claim native engine integration, game boot, or device validation.
