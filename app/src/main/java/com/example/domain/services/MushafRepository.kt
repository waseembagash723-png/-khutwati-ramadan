package com.example.domain.services

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class MushafVerse(
    val surahNumber: Int,
    val ayahNumber: Int,
    val juz: Int,
    val textAr: String
)

object MushafRepository {

    private val mutex = Mutex()
    @Volatile
    private var cachedPages: Map<Int, List<MushafVerse>>? = null

    suspend fun loadPage(context: Context, page: Int): List<MushafVerse> {
        val clamped = page.coerceIn(1, 604)
        val map = ensureLoaded(context)
        return map[clamped].orEmpty()
    }

    suspend fun ensureLoaded(context: Context): Map<Int, List<MushafVerse>> {
        cachedPages?.let { return it }
        return mutex.withLock {
            cachedPages?.let { return@withLock it }
            val parsed = withContext(Dispatchers.IO) {
                val jsonText = context.assets.open("quran_pages.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val root = JSONObject(jsonText)
                val result = HashMap<Int, List<MushafVerse>>(604)
                for (p in 1..604) {
                    val arr = root.optJSONArray(p.toString()) ?: continue
                    val list = ArrayList<MushafVerse>(arr.length())
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            MushafVerse(
                                surahNumber = obj.getInt("s"),
                                ayahNumber = obj.getInt("a"),
                                juz = obj.getInt("j"),
                                textAr = obj.getString("t")
                            )
                        )
                    }
                    result[p] = list
                }
                result
            }
            cachedPages = parsed
            parsed
        }
    }

    fun toArabicIndic(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }
}
