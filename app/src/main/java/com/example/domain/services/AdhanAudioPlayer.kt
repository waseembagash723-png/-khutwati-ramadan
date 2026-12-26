package com.example.domain.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MuezzinVoice(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    @RawRes val rawResId: Int,
    @DrawableRes val imageResId: Int
)

data class AdhanPlaybackState(
    val isPlaying: Boolean = false,
    val playingMuezzinId: String? = null
)

object MuezzinCatalog {
    val voices: List<MuezzinVoice> = listOf(
        MuezzinVoice(
            id = "madinah_calm",
            nameAr = "أذان الحرم المدني — هادئ",
            nameEn = "Al-Haram al-Madani (Calm)",
            subtitleAr = "صوت هادئ وواضح من المسجد النبوي",
            subtitleEn = "Calm & clear Masjid an-Nabawi call",
            rawResId = R.raw.adhan_madinah_calm,
            imageResId = R.drawable.img_masjid_nabawi
        ),
        MuezzinVoice(
            id = "mishary_calm",
            nameAr = "الشيخ مشاري العفاسي",
            nameEn = "Sheikh Mishary Alafasy",
            subtitleAr = "صوت عذب وواضح وهادئ جداً",
            subtitleEn = "Gentle, clear & serene recitation",
            rawResId = R.raw.adhan_mishary_calm,
            imageResId = R.drawable.img_bait_al_maqdis
        ),
        MuezzinVoice(
            id = "makkah_mulla",
            nameAr = "الشيخ علي بن أحمد ملا",
            nameEn = "Sheikh Ali Ahmed Mulla",
            subtitleAr = "أذان الحرم المكي الشريف",
            subtitleEn = "Al-Haram al-Makki (Makkah)",
            rawResId = R.raw.adhan_makkah_mulla,
            imageResId = R.drawable.img_haram_makki
        ),
        MuezzinVoice(
            id = "makkah_hadrawi",
            nameAr = "الشيخ فاروق حضراوي",
            nameEn = "Sheikh Farouq Hadrawi",
            subtitleAr = "أذان الحرم المكي — مقام حجازي",
            subtitleEn = "Al-Haram al-Makki — Hijazi Maqam",
            rawResId = R.raw.adhan_makkah_hadrawi,
            imageResId = R.drawable.img_haram_makki
        ),
        MuezzinVoice(
            id = "makkah_faydah",
            nameAr = "الشيخ نايف فيدة",
            nameEn = "Sheikh Nayef Faydah",
            subtitleAr = "أذان الحرم المكي بصوت خاشع",
            subtitleEn = "Al-Haram al-Makki — Reverent Tone",
            rawResId = R.raw.adhan_makkah_faydah,
            imageResId = R.drawable.img_bait_al_maqdis
        ),
        MuezzinVoice(
            id = "makkah_fajr",
            nameAr = "أذان الفجر — الحرم المكي",
            nameEn = "Fajr Adhan — Makkah",
            subtitleAr = "الصلاة خير من النوم — الحرم المكي",
            subtitleEn = "Al-Haram al-Makki Fajr Call",
            rawResId = R.raw.adhan_makkah_fajr,
            imageResId = R.drawable.img_masjid_nabawi
        )
    )

    fun byId(id: String): MuezzinVoice =
        voices.firstOrNull { it.id == id } ?: voices.first()
}

/**
 * Reliable offline-first Adhan MediaPlayer for calm, clear Haramain & Sheikh voices.
 */
object AdhanAudioPlayer {

    private val _state = MutableStateFlow(AdhanPlaybackState())
    val state: StateFlow<AdhanPlaybackState> = _state.asStateFlow()

    private var player: MediaPlayer? = null

    fun play(context: Context, muezzinId: String = "madinah_calm") {
        // Never overlap Adhan with Quran recitation
        QuranAudioPlayer.stop()
        stop()
        val voice = MuezzinCatalog.byId(muezzinId)
        val appCtx = context.applicationContext
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                val afd = appCtx.resources.openRawResourceFd(voice.rawResId)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    stop()
                    InAppNotificationCenter.dismissIfType(InAppAlertType.ADHAN)
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepare()
                start()
            }
            player = mp
            _state.value = AdhanPlaybackState(isPlaying = true, playingMuezzinId = voice.id)
        }.onFailure {
            stop()
        }
    }

    fun toggle(context: Context, muezzinId: String) {
        val current = _state.value
        if (current.isPlaying && current.playingMuezzinId == muezzinId) {
            stop()
            InAppNotificationCenter.dismissIfType(InAppAlertType.ADHAN)
        } else {
            play(context, muezzinId)
        }
    }

    fun stop() {
        runCatching {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        }
        player = null
        _state.value = AdhanPlaybackState(isPlaying = false, playingMuezzinId = null)
    }
}
