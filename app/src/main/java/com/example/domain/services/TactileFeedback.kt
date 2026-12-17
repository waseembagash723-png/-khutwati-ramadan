package com.example.domain.services

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Provides crisp tactile sound ticks, Tasbeeh bead clicks, Qibla alignment chimes,
 * and physical device vibration so every 3D interaction feels alive and responsive.
 */
object TactileFeedback {

    private var toneGenerator: ToneGenerator? = null

    private fun getToneGenerator(): ToneGenerator? {
        return runCatching {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_SYSTEM, 55)
            }
            toneGenerator
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    fun vibrate(context: Context, durationMs: Long = 22L, amplitude: Int = 110) {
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

    fun playTap(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 18L, amplitude = 90)
        if (!soundEnabled) return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            }
        }
    }

    fun playBeadClick(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 28L, amplitude = 150)
        if (!soundEnabled) return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 48)
            }
        }
    }

    fun playMilestoneChime(context: Context, soundEnabled: Boolean = true) {
        vibrate(context, durationMs = 70L, amplitude = 220)
        if (!soundEnabled) return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val tg = getToneGenerator() ?: return@launch
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
                delay(210L)
                tg.startTone(ToneGenerator.TONE_PROP_ACK, 220)
            }
        }
    }
}
