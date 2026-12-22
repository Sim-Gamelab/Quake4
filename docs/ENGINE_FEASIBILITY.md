# Engine feasibility audit (Phase 3)

Date of research: 2026-12-20. This is a desk audit from public web pages. **Nothing here was run on a device.** Every claim is tagged:

- **Verified** - stated on a page that was read (source linked).
- **Unverified** - not confirmed by any source read; a hypothesis or technical expectation.

Several pages were read through a fetch service that returned stored copies dated 2026-10-02 and 2026-11-03, so the projects may have changed since. Re-check before relying on version numbers or licence text.

## 1. Short answer

There is real evidence of a **native Android ARM64 Quake 4** implementation (idTech4A++), and none found for a Wine/Box64 route running Quake 4. The big open questions are **licensing** and **how well it runs on the target phone**. Both need a real test, not more reading.

Recommended next step: install idTech4A++ on the Galaxy A16 5G, point it at a real Quake 4 data folder, and record whether it starts, the renderer it uses, frame rate and memory. That one test settles Mali compatibility and the performance ceiling before any engineering is committed. See section 7.

## 2. Source availability and licensing

| Item | Status | Source |
|---|---|---|
| id Tech 4 (Doom 3) engine source | Open source (Doom 3 / Doom 3 BFG releases) | [DarkMod wiki](https://wiki.thedarkmod.com/index.php?title=IdTech4_Open_Source) (verified: "has been open sourced"; it does not say which parts or which licence), [openQ4 README](https://github.com/themuffinator/openq4) (credits the official Doom 3 and Doom 3 BFG source releases) |
| Quake 4 engine/game code under GPL | **Not found.** No source read says Quake 4 itself was released under the GPL. | - |
| Quake 4 SDK game code | Source-available under the **Quake 4 SDK Limited Use License Agreement**, not GPL. "The SDK agreement restricts commercial use and distribution and must accompany copies covered by it." | [openQ4 LICENSING.md](https://github.com/themuffinator/openq4/blob/main/LICENSING.md) (verified) |
| GPL engine + SDK-licensed game library shipped together | **Open question.** "Source availability does not make every component GPL-licensed or permit relicensing SDK-derived code." No SDK linking exception, rights-holder approval or legal opinion is asserted. | openQ4 LICENSING.md (verified) |
| Quake 4 game data (assets) | Not redistributable; users must supply their own (Steam or GOG copy). | openQ4 README (verified) |

**Consequence (verified facts, my reading):** any APK that bundles the SDK-derived Quake 4 game library is subject to the SDK EULA's restrictions on commercial use and distribution, and combining it with a GPL engine in one binary is an unsettled question. This is a legal question; I am not a lawyer and this is not legal advice. Get a proper legal read before publishing a build that contains SDK-derived code.

Note on idTech4A++'s Quake 4 SDK fork: GitHub shows [glKarin/idtech4amm_quake4_sdk](https://github.com/glKarin/idtech4amm_quake4_sdk) as GPL-3.0, but its README does not mention the original SDK EULA, so what actually governs that code is **unclear**, not settled.

## 3. Existing ports and their real Android support

### idTech4A++ (glKarin/com.n0n3m4.diii4a)

Source: [repository README](https://github.com/glKarin/com.n0n3m4.diii4a) (stored copy dated 2026-11-03).

- **Verified:** supports Quake IV on Android; platform "Android 4.4+" (F-Droid build lists a higher minimum, 7.0); arch "arm64 armv7-a"; renderer for Quake 4 is **OpenGL ES 2.0/3.0** (the Vulkan column is blank for Quake 4; Vulkan is listed only for DOOM 3 BFG); licence shown "GPLv3"; latest update shown 2026-09-25; the README says Quake 4's BSE particle system "is working now."
- **Verified:** a separate Android Quake 4 SDK repo exists ([idtech4amm_quake4_sdk](https://github.com/glKarin/idtech4amm_quake4_sdk)) that builds the Quake 4 Android APK with Gradle (`-Pabifilters=arm64-v8a` for arm64 only) and builds the game library with a `build_arm64` script.
- **Verified:** an F-Droid/IzzyOnDroid listing exists for package `com.karin.idTech4Amm`.
- **Unverified:** that Quake 4 runs *well* on a 4 GB Mali phone. I found no benchmark or compatibility report for this device or any Mali device; one search returned only unrelated results.
- **Unverified:** whether idTech4A++ can be launched by another app (intent/extras interface).

### openQ4 (themuffinator/openq4)

Source: [README](https://github.com/themuffinator/openq4) (stored copy dated 2026-10-02).

- **Verified:** a modernised idTech 4 source port for Quake 4 with OpenGL (default) and experimental Vulkan; **beta**; releases for Windows, Linux, Steam Deck and macOS; Linux ARM64 and Apple Silicon are previews; Windows ARM64 experimental.
- **Verified:** Android is **not** a listed release platform. The README only mentions experimental Android builds in a developer guide.
- **Verified:** requires the user's own retail data; engine GPLv3, game library under the SDK EULA.
- **Unverified:** how usable its experimental Android build is.

### Linux/desktop builds

- **Unverified:** I found no source showing the old official Linux Quake 4 binary is usable on Android. Linux x86 binaries are not Android-compatible by default; a Linux ARM64 build is not automatically an Android build (different libc, windowing, audio, GL stack).

## 4. Routes compared

| | A. Native ARM64 via an idTech4-based Android engine | B. Windows route (Wine/Box64/Winlator-style) | C. Write/port our own engine |
|---|---|---|---|
| Evidence it exists for Quake 4 | **Yes** (idTech4A++, per its README) | **None found** for Quake 4. General Winlator/Box64 projects exist; articles show other games (e.g. Fallout 4 at ~30 fps in one demo) | None; would be a large effort |
| Renderer | OpenGL ES 2.0/3.0 (Quake 4 column); Vulkan not listed for Quake 4 | Windows GL/D3D translated by layers; **unverified** on Mali | Our choice; unverified |
| Mali GPU | **Unverified** (no report found) | **Unverified**; Winlator has a Mali-specific fork name in search results, behaviour not read | Unverified |
| User needs | Their own Quake 4 data | Their own full Windows install including executables | Their own data |
| Licence risk | **High, unresolved** (SDK EULA + GPL) | Lower for our code, but we would ship a Windows compatibility stack and the user supplies the game | Cannot reuse SDK game code without the EULA; would need a clean reimplementation |
| APK size | **Not measured.** | **Not measured**; expected to be much larger because a compatibility layer and Windows runtime are bundled (**unverified expectation**) | Unknown |
| Performance on 4 GB Mali | **Unknown** until tested | **Unknown**; adds emulation overhead (**expectation**, unmeasured) | Unknown |
| Effort | Medium (integrate/fork, plus data handling) | Medium-high and fragile | Very high |

## 5. Technical fit with this app (reasoning, not sourced)

These are engineering observations, **unverified by any source read**:

- **Filesystem:** idTech 4 reads game data through ordinary file paths. The folder picker returns a `content://` tree URI, which native code cannot open by path. Practical options: (1) copy the data into app-private storage (the import step planned for Phase 2), (2) hand the engine an already-accessible data directory, or (3) use broad storage access, which this project currently avoids. idTech4A++ itself talks about a "game data folder", which suggests path-based access. Importing costs time and free space equal to the data size; the size of the Quake 4 data was not measured here.
- **Gamepad:** the on-screen gamepad already produces move/look axes and button state (`GamepadState`). It needs a bridge to whatever input interface the engine exposes.
- **Lifecycle, audio, threading:** not investigated beyond noting the engine route will have to handle Android pause/resume and GL context loss. No sources were read on these.
- **Memory:** target device has 4 GB RAM. **No measurement** of Quake 4 memory use on Android was found.

## 6. Target device

The project target is a Samsung Galaxy A16 5G. Search results titled the device review "Exynos 1330", and a news headline notes another A16 5G version with a different chipset, so the exact chipset/GPU of Sim's unit should be read from the phone (Settings > About phone, or a GPU info app) rather than assumed. The GPU model was **not verified** from any page content.

## 7. Recommended route and plan

1. **Measure first (decisive, ~1 hour on the phone):** install idTech4A++ from F-Droid/IzzyOnDroid, set the game data folder to a real Quake 4 data folder, and record: starts or not, renderer used, resolution, average and worst fps in one level, RAM use, crashes, thermal behaviour. This is the first real evidence for "does native Quake 4 work on this Mali phone".
2. **If it runs acceptably:** route A is the technical path. Decide the legal path before building on it: (a) a launcher that opens a separately installed idTech4A++ (no SDK-derived code in our APK; the launch interface still needs to be verified), or (b) bundling an engine, which needs a legal review because of the SDK EULA.
3. **If it does not run acceptably:** try route B on the same phone as a measurement only, expecting poor results, before considering route C.
4. **Either way:** finish Phase 2 import/validation so data is available to the engine by path, and connect `GamepadState` to the engine input.

## 8. Known blockers (current)

1. SDK EULA restrictions on distribution/commercial use, and the unresolved GPL + SDK-EULA linked-distribution question.
2. No evidence yet that Quake 4 is playable on this device's GPU/RAM.
3. Path access to game data versus the Storage Access Framework folder picker.
4. APK size and data size unmeasured.

## 9. What was not checked

- The full text of the Quake 4 SDK EULA (only a summary on openQ4's LICENSING.md was read).
- idTech4A++ release notes, issue tracker and compatibility reports for Mali GPUs.
- Winlator/Box64 compatibility for Quake 4 specifically.
- Any performance, memory or APK-size figures.

## 10. Follow-up: integration findings (2026-12-22)

Read from a shallow clone of [glKarin/com.n0n3m4.diii4a](https://github.com/glKarin/com.n0n3m4.diii4a) (master). Source was only read, never built or run.

**Embedding the engine in this app: not done, and why**
- **Size/effort (verified):** the clone is ~1.7 GB / ~48,000 files (`Q3E` 1.2 GB, `doom3` 179 MB). It has three parts: `Q3E` (frontend and native glue), `idTech4Amm` (launcher) and `doom3` (engine and game source). Embedding means vendoring or submoduling this, building the native code with the NDK, and wiring the Java/native bridge. That is a large job that cannot be tested from the build sandbox.
- **Licensing (verified facts, unresolved question):** the repository declares GPLv3 and contains Raven's Quake 4 game code in `doom3/neo/quake4` (282 files, Raven markers in the headers). I found no SDK EULA text in the files I searched. openQ4's LICENSING.md says Quake 4 SDK-derived game code falls under the Quake 4 SDK Limited Use License Agreement, which restricts commercial use and distribution. Putting that code into this project's public repository or APK is distribution. I cannot resolve that; it needs a proper legal read.
- So the project uses a launcher approach for now (below).

**How another app can start Quake 4 in idTech4A++ (verified from its source)**
- `GameLauncher` is `exported="true"`. The app's own static shortcut for Quake 4 uses `action=VIEW`, class `com.n0n3m4.DIII4A.GameLauncher`, extra `game=quake4`, and `GameLauncher` reads that extra and calls `ChangeGame`. This app sends the same intent.
- `Q3EMain` (the game activity) is also exported and reads extras `game` and `command`, but this app does not use it directly.
- The game data folder is **not** an intent extra: it comes from the app's own saved settings (default `<external storage>/diii4a`). So the user sets the folder inside idTech4A++ once.
- Not verified: that this works on the installed version (source is master; the IzzyOnDroid listing showed an older build) or on the target phone.

## Sources

- [openQ4 README](https://github.com/themuffinator/openq4)
- [openQ4 LICENSING.md](https://github.com/themuffinator/openq4/blob/main/LICENSING.md)
- [idTech4A++ (glKarin/com.n0n3m4.diii4a)](https://github.com/glKarin/com.n0n3m4.diii4a)
- [idtech4amm_quake4_sdk](https://github.com/glKarin/idtech4amm_quake4_sdk)
- [IdTech4 Open Source, DarkMod wiki](https://wiki.thedarkmod.com/index.php?title=IdTech4_Open_Source)
- [Winlator Mali fork (search result, not read in detail)](https://github.com/ar37-rs/winlator_mali)
- [Fallout 4 on Winlator demo article, Tom's Hardware (search result, not read in detail)](https://www.tomshardware.com/video-games/handheld-gaming/windows-translator-makes-pc-run-on-android-fallout-4-demoed-at-30-fps-using-winlator-ap)
