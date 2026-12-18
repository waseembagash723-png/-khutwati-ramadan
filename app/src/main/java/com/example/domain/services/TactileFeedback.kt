package com.example.domain.services

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RawRes
import com.example.R

/**
 * Formal, non-intrusive signature sound & tactile feedback engine.
 * Plays smoothly trimmed segments from the app's signature oud/kanun theme:
 * - [playAppIntro]: gentle formal opening tone when launching the app
 * - [playMenuOpen]: serene melodic phrase when opening the side menu
 * - [playTap]: ultra-short soft plucked note at reduced volume for buttons
 * - [playMilestoneChime]: uplifting chime for reminders & achievements
 */
object TactileFeedback {

    @Volatile
    var uiVolumeScale: Float = 0.55f

    private var soundPool: SoundPool? = null
    private var tapSoundId: Int = 0
    private var tapLoaded: Boolean = false
    private var lastTapMs: Long = 0L

    private var themePlayer: MediaPlayer? = null

    private fun ensureSoundPool(context: Context): SoundPool? {
        if (soundPool != null) return soundPool
        return runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            SoundPool.Builder()
                .setMaxStreams(2)
                .setAudioAttributes(attrs)
                .build()
                .also { sp ->
                    soundPool = sp
                    sp.setOnLoadCompleteListener { _, sampleId, status ->
                        if (status == 0 && sampleId == tapSoundId) {
                            tapLoaded = true
                        }
                    }
                    tapSoundId = sp.load(context.applicationContext, R.raw.theme_button_tap, 1)
                }
        }.getOrNull()
    }

    private fun playThemeSegment(context: Context, @RawRes resId: Int, relativeGain: Float) {
        val vol = (uiVolumeScale * relativeGain).coerceIn(0.05f, 0.85f)
        val appCtx = context.applicationContext
        runCatching {
            themePlayer?.apply {
                if (isPlaying) stop()
                release()
            }
            themePlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                val afd = appCtx.resources.openRawResourceFd(resId)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(vol, vol)
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (themePlayer === mp) themePlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (themePlayer === mp) themePlayer = null
                    true
                }
                prepareAsync()
                setOnPreparedListener { mp -> mp.start() }
            }
        }
    }

    fun stopThemeSound() {
        runCatching {
            themePlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        }
        themePlayer = null
    }

    @SuppressLint("MissingPermission")
    fun vibrate(context: Context, durationMs: Long = 16L, amplitude: Int = 85) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(
                            durationMs,
                            amplitude.coerceIn(1, 255)
                        )
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    fun playAppIntro(context: Context, soundEnabled: Boolean = true) {
        ensureSoundPool(context)
        if (!soundEnabled || uiVolumeScale <= 0.02f) return
        playThemeSegment(context, R.raw.theme_app_launch, relativeGain = 0.70f)
    }

    fun playMenuOpen(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 20L, amplitude = 95)
        if (!soundEnabled || uiVolumeScale <= 0.02f) return
        playThemeSegment(context, R.raw.theme_menu_open, relativeGain = 0.62f)
    }

    fun playTap(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 14L, amplitude = 75)
        if (!soundEnabled || uiVolumeScale <= 0.02f) return
        val now = System.currentTimeMillis()
        if (now - lastTapMs < 75L) return
        lastTapMs = now
        val sp = ensureSoundPool(context)
        if (sp != null && tapLoaded && tapSoundId != 0) {
            val gain = (uiVolumeScale * 0.42f).coerceIn(0.04f, 0.55f)
            sp.play(tapSoundId, gain, gain, 1, 0, 1.0f)
        }
    }

    fun playBeadClick(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 24L, amplitude = 130)
        if (!soundEnabled || uiVolumeScale <= 0.02f) return
        val sp = ensureSoundPool(context)
        if (sp != null && tapLoaded && tapSoundId != 0) {
            val gain = (uiVolumeScale * 0.50f).coerceIn(0.05f, 0.65f)
            sp.play(tapSoundId, gain, gain, 1, 0, 1.08f)
        }
    }

    fun playMilestoneChime(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 55L, amplitude = 180)
        if (!soundEnabled || uiVolumeScale <= 0.02f) return
        playThemeSegment(context, R.raw.theme_notif_chime, relativeGain = 0.72f)
    }
}
