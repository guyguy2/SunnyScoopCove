package com.happypuppy.sunnyscoopcove.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.happypuppy.sunnyscoopcove.BuildConfig

internal object AppVersionInfo {
    fun getFullVersionInfo(context: Context): String {
        val packageInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
        }.getOrNull()

        val versionName = packageInfo?.versionName ?: BuildConfig.VERSION_NAME
        val versionCode = packageInfo?.longVersionCode ?: BuildConfig.VERSION_CODE.toLong()
        return "$versionName ($versionCode)"
    }
}
