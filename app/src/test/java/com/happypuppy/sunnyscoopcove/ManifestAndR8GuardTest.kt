package com.happypuppy.sunnyscoopcove

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestAndR8GuardTest {

    private fun resolveModuleFile(relativePath: String): File {
        val direct = File(relativePath)
        if (direct.exists()) return direct
        val fromRoot = File("app", relativePath)
        if (fromRoot.exists()) return fromRoot
        error("Could not locate $relativePath from ${File(".").absolutePath}")
    }

    @Test
    fun manifestDeclaresGameCategoryAndZeroInternetPermission() {
        val manifestText = resolveModuleFile("src/main/AndroidManifest.xml").readText()
        assertTrue(
            "AndroidManifest.xml must declare android:appCategory=\"game\" for portrait-locked Android 16+ apps",
            manifestText.contains("android:appCategory=\"game\"")
        )
        assertFalse(
            "Sunny Scoop Cove must stay 100% offline with zero INTERNET permission",
            manifestText.contains("android.permission.INTERNET")
        )
    }

    @Test
    fun proguardRulesKeepSerializationWithoutBlanketWildcards() {
        val rulesText = resolveModuleFile("proguard-rules.pro").readText()
        assertTrue(
            "proguard-rules.pro must preserve SaveState kotlinx.serialization serializers",
            rulesText.contains("com.happypuppy.sunnyscoopcove.domain.**\$\$serializer")
        )
        assertFalse(
            "proguard-rules.pro must not use blanket -dontwarn wildcards",
            rulesText.contains("-dontwarn **")
        )
    }
}
