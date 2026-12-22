package com.simgamelab.quake4.engine

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

private const val TAG = "Quake4.EngineLauncher"

/** Which known engine apps are installed. Needs the matching <queries> entries in the manifest. */
fun Context.engineStatuses(): List<EngineStatus> =
    KnownEngines.all
        .map { app ->
            val installed = try {
                packageManager.getLaunchIntentForPackage(app.packageName) != null
            } catch (e: Exception) {
                Log.w(TAG, "Could not query ${app.packageName}", e)
                false
            }
            EngineStatus(app, installed)
        }
        .filter { it.installed || !it.app.showOnlyWhenInstalled }

/**
 * Opens the engine app. If the app declares a deep link, that is tried first (it selects Quake 4);
 * on any failure the app's normal launcher screen is opened instead. Returns false if neither works.
 */
fun Context.openEngine(app: EngineApp): Boolean {
    val link = app.deepLink
    if (link != null) {
        val deep = Intent(link.action)
            .setClassName(app.packageName, link.activityClass)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        link.extras.forEach { (key, value) -> deep.putExtra(key, value) }
        if (tryStart(deep, "deep link for ${app.packageName}")) return true
    }

    val launch = try {
        packageManager.getLaunchIntentForPackage(app.packageName)
    } catch (e: Exception) {
        Log.w(TAG, "Could not query ${app.packageName}", e)
        null
    } ?: return false

    return tryStart(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), "launcher for ${app.packageName}")
}

private fun Context.tryStart(intent: Intent, what: String): Boolean = try {
    startActivity(intent)
    true
} catch (e: ActivityNotFoundException) {
    Log.w(TAG, "Could not start $what: no matching activity", e)
    false
} catch (e: SecurityException) {
    Log.w(TAG, "Could not start $what: not allowed", e)
    false
}

/** Opens a web page in the user's browser. Returns false if nothing can handle it. */
fun Context.openWebPage(url: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (e: ActivityNotFoundException) {
    Log.w(TAG, "No browser available", e)
    false
}
