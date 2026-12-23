package com.at1consult.emojibattery.common.extension

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.net.toUri
import com.at1consult.emojibattery.R

private const val STORE_APP_URL = "market://details?id="
private const val STORE_WEB_URL = "https://play.google.com/store/apps/details?id="

// Every launcher returns false when no app can handle it, so the caller can tell the user.

/** Shares the Play Store link of this app. */
fun Context.shareApp(): Boolean {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, getString(R.string.txt_share_text, storeWebUrl()))
    }
    return launch(Intent.createChooser(send, getString(R.string.txt_share_chooser_title)))
}

/** Opens this app on the Play Store, falling back to the web listing when the store app is missing. */
fun Context.openStoreListing(): Boolean =
    launch(Intent(Intent.ACTION_VIEW, "$STORE_APP_URL$packageName".toUri())) || openLink(storeWebUrl())

/** Opens [url] in the browser; also false when it is blank (not configured). */
fun Context.openLink(url: String): Boolean =
    url.isNotBlank() && launch(Intent(Intent.ACTION_VIEW, url.toUri()))

/** Opens the system settings page of this app, e.g. to grant a permission denied for good. */
fun Context.openAppDetailsSettings(): Boolean =
    launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))

private fun Context.storeWebUrl(): String = "$STORE_WEB_URL$packageName"

private fun Context.launch(intent: Intent): Boolean {
    // A Context that is not an Activity can only start one in a new task.
    if (findActivity() == null) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
