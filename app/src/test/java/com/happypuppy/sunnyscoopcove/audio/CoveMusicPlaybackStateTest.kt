package com.happypuppy.sunnyscoopcove.audio

import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoveMusicPlaybackStateTest {

    @Test
    fun coldStartResumeBeforeSettingsLoadNeverPlaysMusic() {
        val state = CoveMusicPlaybackState()

        // onResume arrives before DataStore finishes loading saved preferences
        state.setResumed(true)
        assertFalse(state.wantsMusic)
        assertFalse(state.shouldRequestAudioFocus)
        assertFalse(state.shouldPlayAudio)

        // Persisted setting is musicEnabled = false
        state.applySettings(music = false)
        assertFalse(state.wantsMusic)
        assertFalse(state.shouldRequestAudioFocus)
        assertFalse(state.shouldPlayAudio)
    }

    @Test
    fun audioFocusGainDuckAndLossControlPlaybackAndVolume() {
        val state = CoveMusicPlaybackState()
        state.setResumed(true)
        state.applySettings(music = true)

        assertTrue(state.wantsMusic)
        assertTrue(state.shouldRequestAudioFocus)
        assertFalse(state.shouldPlayAudio)

        state.onFocusRequestResult(granted = true)
        assertTrue(state.shouldPlayAudio)
        assertEquals(CoveMusicPlaybackState.FULL_BGM_VOLUME, state.targetVolume, 0.001f)

        // Transient duck lowers volume while keeping playback active
        state.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertTrue(state.shouldPlayAudio)
        assertEquals(CoveMusicPlaybackState.DUCKED_BGM_VOLUME, state.targetVolume, 0.001f)

        // Focus loss pauses playback
        state.onAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertFalse(state.shouldPlayAudio)

        // Regaining focus restores full volume and resumes playback
        state.onAudioFocusChange(AudioManager.AUDIOFOCUS_GAIN)
        assertTrue(state.shouldPlayAudio)
        assertEquals(CoveMusicPlaybackState.FULL_BGM_VOLUME, state.targetVolume, 0.001f)

        // Pause clears focus and stops playback
        state.setResumed(false)
        assertFalse(state.shouldPlayAudio)
        assertEquals(MusicFocusState.NONE, state.focusState)
    }
}
