package com.happypuppy.sunnyscoopcove.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.log10
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoveOutcomeAudioTest {

    private val repoRoot: File by lazy {
        var dir: File = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (dir.parentFile != null && !File(dir, "settings.gradle.kts").exists()) {
            dir = requireNotNull(dir.parentFile)
        }
        dir
    }

    @Test
    fun voiceSfxForStarsMapsEveryOutcomeTier() {
        assertEquals(CoveSfx.VOICE_DELICIOUS, CoveOutcomeAudio.voiceSfxForStars(3))
        assertEquals(CoveSfx.VOICE_DELICIOUS, CoveOutcomeAudio.voiceSfxForStars(4))
        assertEquals(CoveSfx.VOICE_YUMMY_TREAT, CoveOutcomeAudio.voiceSfxForStars(2))
        assertEquals(CoveSfx.VOICE_THANKS_FRIEND, CoveOutcomeAudio.voiceSfxForStars(1))
        assertEquals(CoveSfx.VOICE_THANKS_FRIEND, CoveOutcomeAudio.voiceSfxForStars(0))
        assertEquals(CoveSfx.VOICE_THANKS_FRIEND, CoveOutcomeAudio.voiceSfxForStars(-1))
    }

    @Test
    fun starPopRateForStarsMatchesPitchProgression() {
        assertEquals(1.05f, CoveOutcomeAudio.starPopRateForStars(3), 0.0001f)
        assertEquals(0.96f, CoveOutcomeAudio.starPopRateForStars(2), 0.0001f)
        assertEquals(0.88f, CoveOutcomeAudio.starPopRateForStars(1), 0.0001f)
        assertEquals(0.88f, CoveOutcomeAudio.starPopRateForStars(0), 0.0001f)
    }

    @Test
    fun onlyVoiceEntriesCarryVoiceFlag() {
        val voiceEntries = CoveSfx.entries.filter { it.isVoice }.toSet()
        assertEquals(
            setOf(
                CoveSfx.VOICE_DELICIOUS,
                CoveSfx.VOICE_YUMMY_TREAT,
                CoveSfx.VOICE_THANKS_FRIEND
            ),
            voiceEntries
        )
        assertFalse(CoveSfx.STAR_POP.isVoice)
        assertFalse(CoveSfx.UNLOCK.isVoice)
        assertFalse(CoveSfx.TAP.isVoice)
    }

    @Test
    fun unlockDelayClearsVoiceClipWithoutOverlap() {
        for (voice in listOf(
            CoveSfx.VOICE_DELICIOUS,
            CoveSfx.VOICE_YUMMY_TREAT,
            CoveSfx.VOICE_THANKS_FRIEND
        )) {
            val duration = CoveOutcomeAudio.voiceDurationMs(voice)
            val delay = CoveOutcomeAudio.unlockDelayAfterVoiceMs(voice)
            assertTrue("$voice duration must be positive", duration > 0L)
            assertTrue(
                "$voice unlock delay ($delay ms) must exceed duration ($duration ms)",
                delay > duration
            )
        }
        assertEquals(0L, CoveOutcomeAudio.voiceDurationMs(CoveSfx.TAP))
    }

    @Test
    fun voiceWavAssetsMatchFormatPeakAndDurationContract() {
        val expectedFiles = mapOf(
            CoveSfx.VOICE_DELICIOUS to "sfx_voice_delicious.wav",
            CoveSfx.VOICE_YUMMY_TREAT to "sfx_voice_yummy_treat.wav",
            CoveSfx.VOICE_THANKS_FRIEND to "sfx_voice_thanks_friend.wav"
        )
        val rawDir = File(repoRoot, "app/src/main/res/raw")

        for ((sfx, fileName) in expectedFiles) {
            val wavFile = File(rawDir, fileName)
            assertTrue("Missing voice clip: ${wavFile.path}", wavFile.exists())
            val bytes = wavFile.readBytes()
            assertTrue("$fileName is too small to be a valid PCM WAV", bytes.size > 44)
            assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(bytes, 8, 4, Charsets.US_ASCII))

            val header = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val audioFormat = header.getShort(20).toInt()
            val channels = header.getShort(22).toInt()
            val sampleRate = header.getInt(24)
            val bitsPerSample = header.getShort(34).toInt()

            assertEquals("$fileName must be uncompressed PCM (format 1)", 1, audioFormat)
            assertEquals("$fileName must be mono", 1, channels)
            assertEquals("$fileName must be 22050 Hz", 22050, sampleRate)
            assertEquals("$fileName must be 16-bit PCM", 16, bitsPerSample)

            // Parse data chunk safely in case extra chunks appear before data
            var offset = 12
            var dataOffset = -1
            var dataSize = -1
            while (offset + 8 <= bytes.size) {
                val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
                val chunkSize = header.getInt(offset + 4)
                if (chunkId == "data") {
                    dataOffset = offset + 8
                    dataSize = chunkSize
                    break
                }
                offset += 8 + chunkSize + (chunkSize and 1)
            }
            assertTrue("$fileName missing data chunk", dataOffset >= 44 && dataSize > 0)

            val sampleCount = dataSize / 2
            var peak = 0
            var clipped = 0
            for (i in 0 until sampleCount) {
                val sample = header.getShort(dataOffset + i * 2).toInt()
                val mag = abs(sample)
                if (mag > peak) peak = mag
                if (mag >= 32767) clipped++
            }
            val peakDb = 20.0 * log10(peak / 32767.0)
            val actualDurationMs = (sampleCount * 1000L) / sampleRate
            val expectedDurationMs = CoveOutcomeAudio.voiceDurationMs(sfx)

            assertEquals("$fileName must have zero clipped samples", 0, clipped)
            assertTrue(
                "$fileName peak $peakDb dB should be near -0.7 dB (within -1.5..-0.3 dB)",
                peakDb in -1.5..-0.3
            )
            assertTrue(
                "$fileName duration ${actualDurationMs}ms should match constant ${expectedDurationMs}ms within 15ms",
                abs(actualDurationMs - expectedDurationMs) <= 15L
            )
        }
    }
}
