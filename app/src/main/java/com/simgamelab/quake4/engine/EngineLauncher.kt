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

/** Opens the engine app's main screen. Returns false if it could not be opened. */
fun Context.openEngine(app: EngineApp): Boolean {
    val intent = try {
        packageManager.getLaunchIntentForPackage(app.packageName)
    } catch (e: Exception) {
        Log.w(TAG, "Could not query ${app.packageName}", e)
        null
    } ?: return false

    return try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        Log.w(TAG, "Engine app has no launchable activity", e)
        false
    } catch (e: SecurityException) {
        Log.w(TAG, "Not allowed to launch ${app.packageName}", e)
        false
    }
}

/** Opens a web page in the user's browser. Returns false if nothing can handle it. */
fun Context.openWebPage(url: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (e: ActivityNotFoundException) {
    Log.w(TAG, "No browser available", e)
    false
}
