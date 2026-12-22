package com.simgamelab.quake4.engine

/** An external app that can run Quake 4. This app does not bundle or control any engine; it opens one. */
data class EngineApp(
    val label: String,
    val packageName: String,
    /** Page to get the app from, or null if none is offered. */
    val installPageUrl: String?,
    val note: String,
    /** If true, the app is only listed when it is already installed. */
    val showOnlyWhenInstalled: Boolean = false,
    /** Label of the Open button. */
    val openLabel: String = "Open",
    /**
     * Optional deep link: an exported activity plus string extras that select Quake 4. If starting it
     * fails, the app's normal launcher screen is opened instead.
     */
    val deepLink: DeepLink? = null,
)

data class DeepLink(
    val activityClass: String,
    val action: String,
    val extras: Map<String, String>,
)

data class EngineStatus(val app: EngineApp, val installed: Boolean)

object KnownEngines {

    /**
     * Package id verified from the IzzyOnDroid listing (version 1.1.0harmattan72, arm64-v8a, Android 7.0+).
     * Quake 4 on this specific phone is untested.
     */
    val IdTech4APlusPlus = EngineApp(
        label = "idTech4A++",
        packageName = "com.karin.idTech4Amm",
        installPageUrl = "https://apt.izzysoft.de/fdroid/index/apk/com.karin.idTech4Amm",
        note = "Android port of the Quake 4 engine (OpenGL ES). Opens with Quake 4 selected; set the game data folder in its settings and press its start button.",
        openLabel = "Open Quake 4",
        // Same intent as the app's own "Quake 4" shortcut (res/xml/shortcuts.xml in its source, master branch):
        // GameLauncher is exported, and its extra game=quake4 switches the launcher to Quake 4.
        // Read from source, not run: the installed version may differ.
        deepLink = DeepLink(
            activityClass = "com.n0n3m4.DIII4A.GameLauncher",
            action = "android.intent.action.VIEW",
            extras = mapOf("game" to "quake4"),
        ),
    )

    /**
     * Winlator runs the Windows Quake4.exe through Wine/Box64. The package id below is NOT verified and
     * forks use other ids, so it is only listed when found installed. Quake 4 compatibility is unverified.
     */
    val Winlator = EngineApp(
        label = "Winlator",
        packageName = "com.winlator",
        installPageUrl = null,
        note = "Runs the Windows Quake4.exe. Quake 4 compatibility not verified.",
        showOnlyWhenInstalled = true,
    )

    val all: List<EngineApp> = listOf(IdTech4APlusPlus, Winlator)

    /** Package names that must be declared in the manifest <queries> block. Keep in sync. */
    val packageNames: List<String> get() = all.map { it.packageName }
}
