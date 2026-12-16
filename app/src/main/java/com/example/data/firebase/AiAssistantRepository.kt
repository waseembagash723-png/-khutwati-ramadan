package com.example.data.firebase

import android.util.Log
import com.example.domain.model.AiScheduleProposal
import com.example.domain.model.AppLanguage
import com.example.domain.model.DailyScheduleItem
import com.example.domain.model.PrayerTimesResult
import com.example.domain.model.QuranProgress
import com.example.domain.model.ScheduleStatus
import com.example.domain.model.UserPreferences
import com.example.domain.services.PrayerTimeCalculator
import com.example.domain.services.RamadanSchedulingEngine
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.ceil

private const val TAG = "KhutwatiAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiAssistantRepository {

    private val systemPromptText = """
        You are the personal Ramadan planning assistant inside KHUTWATI RAMADAN (خُطَّتي الرمضانية).
        Rules:
        - Respond fluently in the user's language (Arabic or English).
        - Base answers strictly on the user's provided schedule, prayer times, Quran progress, and preferences.
        - Never invent Quran verses, hadiths, fatwas, or fabricate prayer times. Encourage consistency with kindness.
        - When asked to adjust a schedule, suggest realistic non-overlapping time blocks around the user's actual prayers and work/sleep hours.
    """.trimIndent()

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val proposalSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Friendly summary of the suggested schedule adjustment in the user's language"),
            "activities" to Schema.array(
                description = "Suggested replacement or added schedule activities for the target day",
                items = Schema.obj(
                    properties = mapOf(
                        "titleEn" to Schema.string(),
                        "titleAr" to Schema.string(),
                        "category" to Schema.enumeration(listOf("worship", "quran", "adhkar", "work", "meal", "sleep", "family", "charity")),
                        "startMinutes" to Schema.integer(description = "Minutes from midnight 0..1439"),
                        "endMinutes" to Schema.integer(description = "Minutes from midnight 1..1440"),
                        "quranPages" to Schema.integer()
                    )
                )
            )
        )
    )

    private fun createProposalModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemPromptText) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = proposalSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryProposalModel by lazy {
        createProposalModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackProposalModel by lazy {
        createProposalModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun buildContextPrompt(
        userMessage: String,
        language: AppLanguage,
        ramadanDay: Int,
        preferences: UserPreferences,
        prayers: PrayerTimesResult,
        todaySchedule: List<DailyScheduleItem>,
        quran: QuranProgress
    ): String {
        val scheduleLines = todaySchedule.joinToString("\n") { item ->
            val start = PrayerTimeCalculator.formatMinutes(item.startMinutes.toInt(), false)
            val end = PrayerTimeCalculator.formatMinutes(item.endMinutes.toInt(), false)
            "- [$start - $end] ${item.titleEn} / ${item.titleAr} (status=${item.status}, category=${item.category})"
        }
        return """
            User Language: ${language.code}
            Ramadan Day: $ramadanDay / 30
            Prayers Today: Fajr=${PrayerTimeCalculator.formatMinutes(prayers.fajrMinutes, false)}, Dhuhr=${PrayerTimeCalculator.formatMinutes(prayers.dhuhrMinutes, false)}, Asr=${PrayerTimeCalculator.formatMinutes(prayers.asrMinutes, false)}, Maghrib=${PrayerTimeCalculator.formatMinutes(prayers.maghribMinutes, false)}, Isha=${PrayerTimeCalculator.formatMinutes(prayers.ishaMinutes, false)}
            User Routine: Wake=${preferences.wakeTimeMinutes}m, Sleep=${preferences.sleepTimeMinutes}m, Work=${preferences.workStartMinutes}m..${preferences.workEndMinutes}m, KhatmaTarget=${preferences.khatmaTarget}
            Quran Progress: CurrentPage=${quran.currentPage}/604, ReadToday=${quran.pagesReadToday}, TotalRead=${quran.totalPagesRead}
            Today's Schedule:
            $scheduleLines

            User Request: $userMessage
        """.trimIndent()
    }

    suspend fun streamChatReply(
        history: List<Content>,
        contextualPrompt: String,
        onPartialText: (String) -> Unit
    ): String {
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun proposeScheduleAdjustment(
        userId: String,
        ramadanDay: Int,
        contextualPrompt: String
    ): AiScheduleProposal {
        val jsonString = runWithFallback(primaryProposalModel, fallbackProposalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(
                "$contextualPrompt\n\nGenerate a practical non-overlapping updated schedule for Ramadan Day $ramadanDay respecting all five prayers."
            ).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val obj = JSONObject(jsonString)
        val summary = obj.optString("summary", "Schedule adjustment ready")
        val arr = obj.optJSONArray("activities")
        val items = mutableListOf<DailyScheduleItem>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val a = arr.getJSONObject(i)
                val start = a.optInt("startMinutes", 480).coerceIn(0, 1420)
                val end = a.optInt("endMinutes", start + 30).coerceIn(start + 10, 1440)
                items += DailyScheduleItem(
                    id = "day_${ramadanDay}_ai_$i",
                    userId = userId,
                    ramadanDay = ramadanDay.toLong(),
                    titleEn = a.optString("titleEn", "Activity"),
                    titleAr = a.optString("titleAr", "نشاط"),
                    category = a.optString("category", "worship"),
                    startMinutes = start.toLong(),
                    endMinutes = end.toLong(),
                    status = ScheduleStatus.PENDING.raw,
                    quranPages = a.optInt("quranPages", 0).toLong()
                )
            }
        }
        return AiScheduleProposal(summary = summary, updatedItems = items.sortedBy { it.startMinutes })
    }

    fun generateOfflineReply(
        userMessage: String,
        language: AppLanguage,
        ramadanDay: Int,
        preferences: UserPreferences,
        prayers: PrayerTimesResult,
        todaySchedule: List<DailyScheduleItem>,
        quran: QuranProgress
    ): String {
        val isArabic = language == AppLanguage.AR
        val lower = userMessage.lowercase()
        val dailyTarget = ceil((604.0 * preferences.khatmaTarget) / 30.0).toInt().coerceAtLeast(4)
        val remainingToday = (dailyTarget - quran.pagesReadToday.toInt()).coerceAtLeast(0)
        val completedCount = todaySchedule.count { it.status == ScheduleStatus.COMPLETED.raw }
        val pendingItems = todaySchedule.filter { it.status == ScheduleStatus.PENDING.raw }
        val fajrStr = PrayerTimeCalculator.formatMinutes(prayers.fajrMinutes, isArabic)
        val asrStr = PrayerTimeCalculator.formatMinutes(prayers.asrMinutes, isArabic)
        val maghribStr = PrayerTimeCalculator.formatMinutes(prayers.maghribMinutes, isArabic)
        val ishaStr = PrayerTimeCalculator.formatMinutes(prayers.ishaMinutes, isArabic)

        return if (isArabic) {
            when {
                "قرآن" in lower || "ختم" in lower || "قراءة" in lower ->
                    "وضع المخطط المحلي (بدون نت):\n" +
                        "هدفك اليومي للختمة هو $dailyTarget صفحة، وقد قرأت اليوم ${quran.pagesReadToday} صفحة والمتبقي $remainingToday صفحة (الصفحة الحالية ${quran.currentPage}/604).\n" +
                        "أفضل أوقات التلاوة حول جدولك اليومي: 5 صفحات بعد الفجر ($fajrStr)، و5 صفحات بعد العصر ($asrStr)، والباقي قبل المغرب ($maghribStr) أو بعد التراويح."
                "عمل" in lower || "دوام" in lower || "دراسة" in lower ->
                    "وضع المخطط المحلي (بدون نت):\n" +
                        "لموازنة العمل مع رمضان لليوم $ramadanDay: خصص ورد الفجر قبل الدوام، واستثمر 15 دقيقة بعد الظهر للأذكار وتلاوة سريعة، ثم اجعل النشاط الإيماني الرئيسي بين العصر ($asrStr) والمغرب ($maghribStr) وبعد العشاء ($ishaStr)."
                "العشر" in lower || "قيام" in lower || "تهجد" in lower ->
                    "وضع المخطط المحلي (بدون نت):\n" +
                        "لإحياء العشر الأواخر دون إرهاق: خذ قيلولة 30–45 دقيقة بعد العصر، وصلِّ التراويح بعد العشاء ($ishaStr)، ثم خصص آخر 45 دقيقة قبل السحور والفجر ($fajrStr) للتهجد والدعاء والاستغفار."
                else ->
                    "وضع المخطط المحلي (بدون نت) — اليوم $ramadanDay من رمضان:\n" +
                        "• المنجز اليوم: $completedCount من ${todaySchedule.size} نشاطاً.\n" +
                        "• صلاة المغرب (الإفطار): $maghribStr • الفجر: $fajrStr.\n" +
                        "• المتبقي من ورد القرآن اليوم: $remainingToday صفحة.\n" +
                        if (pendingItems.isNotEmpty()) "النشاط القادم المقترح: ${pendingItems.first().titleAr} في ${PrayerTimeCalculator.formatMinutes(pendingItems.first().startMinutes.toInt(), true)}."
                        else "أحسنت! أتممت أنشطة اليوم. يمكنك الضغط على أحد اختصارات إعادة تنظيم الجدول لتوليد خطة مخصصة."
            }
        } else {
            when {
                "quran" in lower || "khatma" in lower || "page" in lower ->
                    "Offline Smart Planner (No Internet Required):\n" +
                        "Your daily Khatma goal is $dailyTarget pages. Today you have read ${quran.pagesReadToday} pages with $remainingToday remaining (currently at page ${quran.currentPage}/604).\n" +
                        "Suggested split around today's prayers: read after Fajr ($fajrStr), after Asr ($asrStr), and complete the rest before Maghrib ($maghribStr) or after Taraweeh."
                "work" in lower || "study" in lower || "balance" in lower ->
                    "Offline Smart Planner (No Internet Required):\n" +
                        "For Day $ramadanDay work balance: complete your morning Quran block right after Fajr ($fajrStr), keep midday light around Dhuhr, and shift main worship blocks between Asr ($asrStr)–Maghrib ($maghribStr) and after Isha ($ishaStr)."
                "ten" in lower || "tahajjud" in lower || "night" in lower ->
                    "Offline Smart Planner (No Internet Required):\n" +
                        "For the Last 10 Nights: schedule a short afternoon rest, pray Taraweeh after Isha ($ishaStr), and reserve the quiet window before Suhoor & Fajr ($fajrStr) for Qiyam and Dua."
                else ->
                    "Offline Smart Planner (No Internet Required) — Ramadan Day $ramadanDay:\n" +
                        "• Completed today: $completedCount of ${todaySchedule.size} activities.\n" +
                        "• Maghrib (Iftar): $maghribStr • Fajr: $fajrStr.\n" +
                        "• Quran pages remaining today: $remainingToday.\n" +
                        if (pendingItems.isNotEmpty()) "Next pending activity: ${pendingItems.first().titleEn} at ${PrayerTimeCalculator.formatMinutes(pendingItems.first().startMinutes.toInt(), false)}."
                        else "Great consistency! Tap a schedule preset chip anytime to generate a reorganized day offline."
            }
        }
    }

    fun generateOfflineScheduleProposal(
        userId: String,
        ramadanDay: Int,
        language: AppLanguage,
        preferences: UserPreferences,
        prayers: PrayerTimesResult,
        userMessage: String
    ): AiScheduleProposal {
        val lower = userMessage.lowercase()
        val isArabic = language == AppLanguage.AR
        val adaptedGoals = preferences.goals.toMutableSet()
        var adaptedIntensity = preferences.intensity
        var effectiveDay = ramadanDay

        if ("العشر" in lower || "ten" in lower || "tahajjud" in lower || "تهجد" in lower) {
            adaptedGoals += "tahajjud"
            adaptedIntensity = "intensive"
            if (effectiveDay < 21) effectiveDay = 21
        }
        if ("مريح" in lower || "عمل" in lower || "evening" in lower || "balance" in lower) {
            adaptedIntensity = "light"
        }

        val adaptedPrefs = preferences.copy(
            goals = adaptedGoals.toList(),
            intensity = adaptedIntensity
        )
        val generated = RamadanSchedulingEngine.generateSingleDay(
            userId = userId,
            ramadanDay = effectiveDay,
            preferences = adaptedPrefs,
            prayers = prayers
        ).mapIndexed { index, item ->
            item.copy(id = "day_${ramadanDay}_offline_ai_$index", ramadanDay = ramadanDay.toLong())
        }

        val summary = if (isArabic) {
            "تم إعداد جدول مقترح محلياً (بدون نت) لليوم $ramadanDay مع مراعاة جميع أوقات الصلاة الخمس. يمكنك اعتماده مباشرة في خطتك:"
        } else {
            "Generated a prayer-safe offline schedule proposal for Day $ramadanDay. Review the time blocks below and apply them to your plan:"
        }
        return AiScheduleProposal(summary = summary, updatedItems = generated)
    }
}
