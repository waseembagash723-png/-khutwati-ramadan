package com.example.domain.services

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class QuranReciter(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val urlTemplate: String
) {
    fun urlForSurah(surahNumber: Int): String {
        val clamped = surahNumber.coerceIn(1, 114)
        return String.format(Locale.US, urlTemplate, clamped)
    }
}

data class QuranPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val surahNumber: Int = 1,
    val reciterId: String = "alafasy",
    val errorMessageAr: String? = null,
    val errorMessageEn: String? = null,
    val hasActiveSession: Boolean = false
)

/**
 * Real online Quran audio streamer playing Surahs strictly in authentic order (1..114)
 * with auto-advance and non-overlapping coordination with [AdhanAudioPlayer].
 */
object QuranAudioPlayer {

    val reciters: List<QuranReciter> = listOf(
        QuranReciter(
            id = "alafasy",
            nameAr = "مشاري العفاسي",
            nameEn = "Mishary Alafasy",
            urlTemplate = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/%03d.mp3"
        ),
        QuranReciter(
            id = "husary",
            nameAr = "محمود الحصري",
            nameEn = "Mahmoud Al-Husary",
            urlTemplate = "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/%03d.mp3"
        ),
        QuranReciter(
            id = "muaiqly",
            nameAr = "ماهر المعيقلي",
            nameEn = "Maher Al-Muaiqly",
            urlTemplate = "https://cdn.mp3quran.net/audio/maher-muaiqly/r1/%03d.mp3"
        )
    )

    fun reciterById(id: String): QuranReciter =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    private val _state = MutableStateFlow(QuranPlaybackState())
    val state: StateFlow<QuranPlaybackState> = _state.asStateFlow()

    private var player: MediaPlayer? = null
    private var appContext: Context? = null
    private var preparedSurah: Int = -1
    private var preparedReciter: String = ""

    fun playSurah(
        context: Context,
        surahNumber: Int,
        reciterId: String = _state.value.reciterId
    ) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val reciter = reciterById(reciterId)
        appContext = context.applicationContext

        // Never overlap Quran audio with Adhan audio
        AdhanAudioPlayer.stop()
        releasePlayerOnly()

        _state.value = QuranPlaybackState(
            isPlaying = false,
            isBuffering = true,
            surahNumber = safeSurah,
            reciterId = reciter.id,
            errorMessageAr = null,
            errorMessageEn = null,
            hasActiveSession = true
        )

        val streamUrl = reciter.urlForSurah(safeSurah)

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(streamUrl)
                setOnPreparedListener { readyMp ->
                    if (player === readyMp) {
                        preparedSurah = safeSurah
                        preparedReciter = reciter.id
                        readyMp.start()
                        _state.value = _state.value.copy(
                            isPlaying = true,
                            isBuffering = false,
                            errorMessageAr = null,
                            errorMessageEn = null,
                            hasActiveSession = true
                        )
                    } else {
                        runCatching { readyMp.release() }
                    }
                }
                setOnCompletionListener { finishedMp ->
                    if (player === finishedMp) {
                        val next = if (safeSurah < 114) safeSurah + 1 else 1
                        val ctx = appContext
                        if (ctx != null && next != 1) {
                            playSurah(ctx, next, reciter.id)
                        } else {
                            stop()
                        }
                    }
                }
                setOnErrorListener { errMp, _, _ ->
                    if (player === errMp) {
                        releasePlayerOnly()
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessageAr = "تعذّر تشغيل التلاوة. تحقق من اتصال الإنترنت ثم أعد المحاولة.",
                            errorMessageEn = "Unable to stream recitation. Please check your internet connection.",
                            hasActiveSession = false
                        )
                    }
                    true
                }
                prepareAsync()
            }
            player = mp
        }.onFailure {
            releasePlayerOnly()
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessageAr = "تعذّر بدء التلاوة حالياً.",
                errorMessageEn = "Could not start recitation stream.",
                hasActiveSession = false
            )
        }
    }

    fun togglePlayPause(
        context: Context,
        surahNumber: Int = _state.value.surahNumber,
        reciterId: String = _state.value.reciterId
    ) {
        val current = _state.value
        val safeSurah = surahNumber.coerceIn(1, 114)
        val mp = player

        if (current.isBuffering && current.surahNumber == safeSurah && current.reciterId == reciterId) {
            stop()
            return
        }

        if (mp != null && preparedSurah == safeSurah && preparedReciter == reciterId) {
            runCatching {
                if (mp.isPlaying) {
                    mp.pause()
                    _state.value = current.copy(isPlaying = false, isBuffering = false)
                } else {
                    AdhanAudioPlayer.stop()
                    mp.start()
                    _state.value = current.copy(isPlaying = true, isBuffering = false)
                }
            }.onFailure {
                playSurah(context, safeSurah, reciterId)
            }
        } else {
            playSurah(context, safeSurah, reciterId)
        }
    }

    fun selectReciter(context: Context, reciterId: String) {
        val current = _state.value
        val safeReciter = reciterById(reciterId).id
        if (current.isPlaying || current.isBuffering) {
            playSurah(context, current.surahNumber, safeReciter)
        } else {
            _state.value = current.copy(reciterId = safeReciter)
        }
    }

    fun nextSurah(context: Context): Int {
        val next = if (_state.value.surahNumber < 114) _state.value.surahNumber + 1 else 1
        playSurah(context, next, _state.value.reciterId)
        return next
    }

    fun prevSurah(context: Context): Int {
        val prev = if (_state.value.surahNumber > 1) _state.value.surahNumber - 1 else 114
        playSurah(context, prev, _state.value.reciterId)
        return prev
    }

    fun stop() {
        releasePlayerOnly()
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            hasActiveSession = false,
            errorMessageAr = null,
            errorMessageEn = null
        )
    }

    private fun releasePlayerOnly() {
        val mp = player
        player = null
        preparedSurah = -1
        preparedReciter = ""
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching {
                mp.release()
            }
        }
    }
}
