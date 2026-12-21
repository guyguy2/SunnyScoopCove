package com.happypuppy.sunnyscoopcove.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

internal fun openPlayStore(
    packageName: String,
    launchUri: (String) -> Unit,
    onUnavailable: () -> Unit
) {
    try {
        launchUri("market://details?id=$packageName")
    } catch (_: ActivityNotFoundException) {
        try {
            launchUri("https://play.google.com/store/apps/details?id=$packageName")
        } catch (_: ActivityNotFoundException) {
            onUnavailable()
        }
    }
}

internal fun launchExternalUri(context: Context, uri: String) {
    val intent = Intent(Intent.ACTION_VIEW, uri.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}
