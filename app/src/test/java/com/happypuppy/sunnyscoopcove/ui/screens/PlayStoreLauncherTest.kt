package com.happypuppy.sunnyscoopcove.ui.screens

import android.content.ActivityNotFoundException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayStoreLauncherTest {
    @Test
    fun launchesMarketUriFirstWhenAvailable() {
        val launched = mutableListOf<String>()
        var unavailable = false

        openPlayStore(
            packageName = "com.happypuppy.sunnyscoopcove",
            launchUri = { launched += it },
            onUnavailable = { unavailable = true }
        )

        assertEquals(listOf("market://details?id=com.happypuppy.sunnyscoopcove"), launched)
        assertFalse(unavailable)
    }

    @Test
    fun fallsBackToHttpsPlayStoreUrlWhenMarketIsMissing() {
        val launched = mutableListOf<String>()
        var unavailable = false

        openPlayStore(
            packageName = "com.happypuppy.sunnyscoopcove",
            launchUri = { uri ->
                launched += uri
                if (uri.startsWith("market://")) throw ActivityNotFoundException()
            },
            onUnavailable = { unavailable = true }
        )

        assertEquals(
            listOf(
                "market://details?id=com.happypuppy.sunnyscoopcove",
                "https://play.google.com/store/apps/details?id=com.happypuppy.sunnyscoopcove"
            ),
            launched
        )
        assertFalse(unavailable)
    }

    @Test
    fun invokesUnavailableCallbackWhenNeitherIntentCanBeHandled() {
        var unavailable = false

        openPlayStore(
            packageName = "com.happypuppy.sunnyscoopcove",
            launchUri = { throw ActivityNotFoundException() },
            onUnavailable = { unavailable = true }
        )

        assertTrue(unavailable)
    }
}
