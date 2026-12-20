package com.happypuppy.sunnyscoopcove.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.VibratorManager
import com.happypuppy.sunnyscoopcove.R

enum class CoveSfx {
    TAP,
    SCOOP,
    DRIZZLE,
    SPRINKLE,
    TOPPING,
    UNDO,
    SERVE_BELL,
    STAR_POP,
    UNLOCK
}

class CoveAudioManager(private val context: Context) {
    private val soundPool: SoundPool
    private val soundIds = mutableMapOf<CoveSfx, Int>()
    private var bgmPlayer: MediaPlayer? = null
    private val vibrator = (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
        ?.defaultVibrator

    private var musicEnabled = true
    private var sfxEnabled = true
    private var hapticsEnabled = true
    private var isResumed = false

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()

        soundIds[CoveSfx.TAP] = soundPool.load(context, R.raw.sfx_tap, 1)
        soundIds[CoveSfx.SCOOP] = soundPool.load(context, R.raw.sfx_scoop, 1)
        soundIds[CoveSfx.DRIZZLE] = soundPool.load(context, R.raw.sfx_drizzle, 1)
        soundIds[CoveSfx.SPRINKLE] = soundPool.load(context, R.raw.sfx_sprinkle, 1)
        soundIds[CoveSfx.TOPPING] = soundPool.load(context, R.raw.sfx_topping, 1)
        soundIds[CoveSfx.UNDO] = soundPool.load(context, R.raw.sfx_undo, 1)
        soundIds[CoveSfx.SERVE_BELL] = soundPool.load(context, R.raw.sfx_serve_bell, 1)
        soundIds[CoveSfx.STAR_POP] = soundPool.load(context, R.raw.sfx_star_pop, 1)
        soundIds[CoveSfx.UNLOCK] = soundPool.load(context, R.raw.sfx_unlock, 1)
    }

    fun applySettings(music: Boolean, sfx: Boolean, haptics: Boolean) {
        musicEnabled = music
        sfxEnabled = sfx
        hapticsEnabled = haptics
        updateMusicPlayback()
    }

    fun onResume() {
        isResumed = true
        updateMusicPlayback()
    }

    fun onPause() {
        isResumed = false
        runCatching { bgmPlayer?.pause() }
    }

    fun play(sfx: CoveSfx, rate: Float = 1f, haptic: Boolean = false) {
        if (sfxEnabled) {
            soundIds[sfx]?.let { id ->
                soundPool.play(id, 1f, 1f, 1, 0, rate.coerceIn(0.5f, 2f))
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
        if (musicEnabled && isResumed) {
            val player = bgmPlayer ?: MediaPlayer.create(context, R.raw.bgm_sunny_cove)?.apply {
                isLooping = true
                setVolume(0.45f, 0.45f)
            }.also { bgmPlayer = it }
            runCatching {
                if (player != null && !player.isPlaying) {
                    player.start()
                }
            }
        } else {
            runCatching {
                if (bgmPlayer?.isPlaying == true) {
                    bgmPlayer?.pause()
                }
            }
        }
    }

    fun release() {
        runCatching {
            bgmPlayer?.stop()
            bgmPlayer?.release()
        }
        bgmPlayer = null
        soundPool.release()
    }
}
