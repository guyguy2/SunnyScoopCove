package com.happypuppy.sunnyscoopcove.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.VibratorManager
import com.happypuppy.sunnyscoopcove.R
import java.util.concurrent.ConcurrentHashMap

enum class CoveSfx(val isVoice: Boolean = false) {
    TAP,
    SCOOP,
    DRIZZLE,
    SPRINKLE,
    TOPPING,
    UNDO,
    SERVE_BELL,
    STAR_POP,
    UNLOCK,
    VOICE_DELICIOUS(isVoice = true),
    VOICE_YUMMY_TREAT(isVoice = true),
    VOICE_THANKS_FRIEND(isVoice = true)
}

internal object CoveOutcomeAudio {
    const val STAR_POP_DELAY_MS = 180L
    const val VOICE_AFTER_STAR_POP_DELAY_MS = 300L
    const val UNLOCK_BREATH_MS = 100L

    fun voiceSfxForStars(stars: Int): CoveSfx = when {
        stars >= 3 -> CoveSfx.VOICE_DELICIOUS
        stars == 2 -> CoveSfx.VOICE_YUMMY_TREAT
        else -> CoveSfx.VOICE_THANKS_FRIEND
    }

    fun starPopRateForStars(stars: Int): Float = when {
        stars >= 3 -> 1.05f
        stars == 2 -> 0.96f
        else -> 0.88f
    }

    fun voiceDurationMs(sfx: CoveSfx): Long = when (sfx) {
        CoveSfx.VOICE_DELICIOUS -> 1076L
        CoveSfx.VOICE_YUMMY_TREAT -> 560L
        CoveSfx.VOICE_THANKS_FRIEND -> 857L
        else -> 0L
    }

    fun unlockDelayAfterVoiceMs(voiceSfx: CoveSfx): Long =
        voiceDurationMs(voiceSfx) + UNLOCK_BREATH_MS
}

internal enum class MusicFocusState {
    NONE,
    GAINED,
    DUCKED,
    LOST
}

/**
 * Pure state machine governing BGM playback gating (cold-start settings load,
 * lifecycle resume/pause, and Android Audio Focus).
 */
internal class CoveMusicPlaybackState {
    var hasAppliedSettings: Boolean = false
        private set
    var musicEnabled: Boolean = false
        private set
    var isResumed: Boolean = false
        private set
    var focusState: MusicFocusState = MusicFocusState.NONE
        private set

    val wantsMusic: Boolean
        get() = hasAppliedSettings && musicEnabled && isResumed

    val shouldRequestAudioFocus: Boolean
        get() = wantsMusic && (focusState == MusicFocusState.NONE || focusState == MusicFocusState.LOST)

    val shouldPlayAudio: Boolean
        get() = wantsMusic && (focusState == MusicFocusState.GAINED || focusState == MusicFocusState.DUCKED)

    val targetVolume: Float
        get() = if (focusState == MusicFocusState.DUCKED) DUCKED_BGM_VOLUME else FULL_BGM_VOLUME

    fun applySettings(music: Boolean) {
        hasAppliedSettings = true
        musicEnabled = music
    }

    fun setResumed(resumed: Boolean) {
        isResumed = resumed
        if (!resumed) {
            focusState = MusicFocusState.NONE
        }
    }

    fun onFocusRequestResult(granted: Boolean) {
        focusState = if (granted) MusicFocusState.GAINED else MusicFocusState.LOST
    }

    fun onAudioFocusChange(focusChange: Int) {
        focusState = when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> MusicFocusState.GAINED
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> MusicFocusState.DUCKED
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> MusicFocusState.LOST
            else -> focusState
        }
    }

    fun onFocusAbandoned() {
        focusState = MusicFocusState.NONE
    }

    companion object {
        const val FULL_BGM_VOLUME = 0.45f
        const val DUCKED_BGM_VOLUME = 0.15f
    }
}

class CoveAudioManager(private val context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<CoveSfx, Int>()
    private val loadedSoundIds = ConcurrentHashMap.newKeySet<Int>()
    private var bgmPlayer: MediaPlayer? = null
    private var isBgmPrepared = false
    private var isBgmPreparing = false
    private var isReleased = false
    @Volatile
    private var activeVoiceStreamId: Int? = null

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val vibrator = (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
        ?.defaultVibrator

    private val bgmAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val musicState = CoveMusicPlaybackState()
    private var sfxEnabled = true
    private var hapticsEnabled = true

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        musicState.onAudioFocusChange(focusChange)
        applyBgmPlaybackState()
    }

    private val audioFocusRequest: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(bgmAttributes)
        .setAcceptsDelayedFocusGain(true)
        .setWillPauseWhenDucked(false)
        .setOnAudioFocusChangeListener(audioFocusChangeListener)
        .build()

    private var hasRequestedFocus = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSoundIds.add(sampleId)
            }
        }

        soundIds[CoveSfx.TAP] = soundPool.load(context, R.raw.sfx_tap, 1)
        soundIds[CoveSfx.SCOOP] = soundPool.load(context, R.raw.sfx_scoop, 1)
        soundIds[CoveSfx.DRIZZLE] = soundPool.load(context, R.raw.sfx_drizzle, 1)
        soundIds[CoveSfx.SPRINKLE] = soundPool.load(context, R.raw.sfx_sprinkle, 1)
        soundIds[CoveSfx.TOPPING] = soundPool.load(context, R.raw.sfx_topping, 1)
        soundIds[CoveSfx.UNDO] = soundPool.load(context, R.raw.sfx_undo, 1)
        soundIds[CoveSfx.SERVE_BELL] = soundPool.load(context, R.raw.sfx_serve_bell, 1)
        soundIds[CoveSfx.STAR_POP] = soundPool.load(context, R.raw.sfx_star_pop, 1)
        soundIds[CoveSfx.UNLOCK] = soundPool.load(context, R.raw.sfx_unlock, 1)
        soundIds[CoveSfx.VOICE_DELICIOUS] = soundPool.load(context, R.raw.sfx_voice_delicious, 1)
        soundIds[CoveSfx.VOICE_YUMMY_TREAT] = soundPool.load(context, R.raw.sfx_voice_yummy_treat, 1)
        soundIds[CoveSfx.VOICE_THANKS_FRIEND] = soundPool.load(context, R.raw.sfx_voice_thanks_friend, 1)
    }

    fun applySettings(music: Boolean, sfx: Boolean, haptics: Boolean) {
        musicState.applySettings(music)
        if (!sfx && sfxEnabled) {
            stopVoice()
        }
        sfxEnabled = sfx
        hapticsEnabled = haptics
        updateMusicPlayback()
    }

    fun onResume() {
        musicState.setResumed(true)
        updateMusicPlayback()
    }

    fun onPause() {
        musicState.setResumed(false)
        stopVoice()
        abandonAudioFocus()
        runCatching {
            if (isBgmPrepared && bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        }
    }

    fun stopVoice() {
        val streamId = activeVoiceStreamId ?: return
        activeVoiceStreamId = null
        if (!isReleased) {
            runCatching { soundPool.stop(streamId) }
        }
    }

    fun play(sfx: CoveSfx, rate: Float = 1f, haptic: Boolean = false) {
        if (isReleased) return
        if (sfxEnabled) {
            soundIds[sfx]?.let { id ->
                if (id in loadedSoundIds) {
                    if (sfx.isVoice) {
                        stopVoice()
                    }
                    val priority = if (sfx.isVoice) 2 else 1
                    val streamId = soundPool.play(id, 1f, 1f, priority, 0, rate.coerceIn(0.5f, 2f))
                    if (sfx.isVoice && streamId != 0) {
                        activeVoiceStreamId = streamId
                    }
                }
            }
        }
        if (haptic && hapticsEnabled) {
            runCatching {
                vibrator?.vibrate(
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                )
            }
        }
    }

    private fun updateMusicPlayback() {
        if (isReleased) return
        if (musicState.wantsMusic) {
            if (musicState.shouldRequestAudioFocus) {
                val manager = audioManager
                val granted = if (manager == null) {
                    true
                } else {
                    hasRequestedFocus = true
                    manager.requestAudioFocus(audioFocusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
                }
                musicState.onFocusRequestResult(granted)
            }
            if (musicState.shouldPlayAudio) {
                ensureBgmPlayerPreparing()
            }
            applyBgmPlaybackState()
        } else {
            abandonAudioFocus()
            applyBgmPlaybackState()
        }
    }

    private fun ensureBgmPlayerPreparing() {
        if (bgmPlayer != null || isBgmPreparing || isReleased) return
        val player = MediaPlayer()
        val configured = runCatching {
            player.setAudioAttributes(bgmAttributes)
            context.resources.openRawResourceFd(R.raw.bgm_sunny_cove).use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            player.isLooping = true
            val vol = musicState.targetVolume
            player.setVolume(vol, vol)
            player.setOnPreparedListener { mp ->
                isBgmPrepared = true
                isBgmPreparing = false
                if (isReleased || bgmPlayer !== mp) {
                    runCatching { mp.release() }
                    return@setOnPreparedListener
                }
                applyBgmPlaybackState()
            }
            player.setOnErrorListener { mp, _, _ ->
                isBgmPrepared = false
                isBgmPreparing = false
                if (bgmPlayer === mp) {
                    bgmPlayer = null
                }
                runCatching { mp.release() }
                true
            }
            isBgmPrepared = false
            isBgmPreparing = true
            bgmPlayer = player
            player.prepareAsync()
        }.isSuccess
        if (!configured) {
            isBgmPrepared = false
            isBgmPreparing = false
            bgmPlayer = null
            runCatching { player.release() }
        }
    }

    private fun applyBgmPlaybackState() {
        val player = bgmPlayer ?: return
        if (!isBgmPrepared || isReleased) return
        if (musicState.shouldPlayAudio) {
            val vol = musicState.targetVolume
            runCatching {
                player.setVolume(vol, vol)
                if (!player.isPlaying) {
                    player.start()
                }
            }
        } else {
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                }
            }
        }
    }

    private fun abandonAudioFocus() {
        if (hasRequestedFocus) {
            hasRequestedFocus = false
            runCatching { audioManager?.abandonAudioFocusRequest(audioFocusRequest) }
        }
        musicState.onFocusAbandoned()
    }

    fun release() {
        stopVoice()
        isReleased = true
        abandonAudioFocus()
        val player = bgmPlayer
        bgmPlayer = null
        isBgmPrepared = false
        isBgmPreparing = false
        runCatching { player?.release() }
        loadedSoundIds.clear()
        runCatching { soundPool.release() }
    }
}
