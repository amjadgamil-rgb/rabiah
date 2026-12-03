package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppLanguage { AR, EN }

enum class ThemePreference { DARK, LIGHT, SYSTEM }

enum class FontSizePreference(val scale: Float) {
    SMALL(0.90f),
    NORMAL(1.00f),
    LARGE(1.14f)
}

enum class UserRole { DIRECTOR, TEACHER }

enum class RecitationType { HIFZ, REVIEW }

enum class AttendanceStatus { PRESENT, ABSENT, LATE, EXCUSED }

enum class ExamKind { ADMIN, TEACHER }

enum class ExamStatus { PENDING, COMPLETED }

enum class MistakeType(
    val isHifzCategory: Boolean,
    val defaultDeduction: Int
) {
    FORGOT(true, 10),
    HESITATION(true, 5),
    SUBSTITUTION(true, 8),
    TAJWEED(false, 5),
    ATASH(false, 3)
}

data class WordMistake(
    val surahNumber: Int,
    val ayahNumber: Int,
    val wordIndex: Int,
    val wordText: String,
    val type: MistakeType
)

data class MushafAyah(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val ayahNumber: Int,
    val text: String,
    val words: List<String> = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
)

data class MushafPage(
    val pageNumber: Int,
    val ayahs: List<MushafAyah>,
    val isFromCacheOrOffline: Boolean = false
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val shortNameAr: String,
    val nameEn: String,
    val startPage: Int,
    val ayahCount: Int
)

data class CurrentSession(
    val schoolId: String,
    val role: UserRole,
    val userId: String,
    val displayName: String,
    val username: String
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.AR,
    val theme: ThemePreference = ThemePreference.DARK,
    val fontSize: FontSizePreference = FontSizePreference.NORMAL,
    val mushafFontSp: Int = 25
)

data class MistakeDeductionConfig(
    val forgot: Int = 10,
    val hesitation: Int = 5,
    val substitution: Int = 8,
    val tajweed: Int = 5,
    val atash: Int = 3
) {
    fun deductionFor(type: MistakeType): Int = when (type) {
        MistakeType.FORGOT -> forgot
        MistakeType.HESITATION -> hesitation
        MistakeType.SUBSTITUTION -> substitution
        MistakeType.TAJWEED -> tajweed
        MistakeType.ATASH -> atash
    }
}

object ModelJsonCodec {
    fun encodeMistakes(list: List<WordMistake>): String {
        val arr = JSONArray()
        list.forEach { m ->
            val obj = JSONObject()
            obj.put("s", m.surahNumber)
            obj.put("a", m.ayahNumber)
            obj.put("w", m.wordIndex)
            obj.put("t", m.wordText)
            obj.put("k", m.type.name)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeMistakes(json: String): List<WordMistake> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                WordMistake(
                    surahNumber = obj.optInt("s", 1),
                    ayahNumber = obj.optInt("a", 1),
                    wordIndex = obj.optInt("w", 0),
                    wordText = obj.optString("t", ""),
                    type = runCatching { MistakeType.valueOf(obj.optString("k", "FORGOT")) }
                        .getOrDefault(MistakeType.FORGOT)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeMushafPage(page: MushafPage): String {
        val root = JSONObject()
        root.put("page", page.pageNumber)
        val arr = JSONArray()
        page.ayahs.forEach { a ->
            val obj = JSONObject()
            obj.put("sn", a.surahNumber)
            obj.put("sa", a.surahNameAr)
            obj.put("se", a.surahNameEn)
            obj.put("an", a.ayahNumber)
            obj.put("tx", a.text)
            arr.put(obj)
        }
        root.put("ayahs", arr)
        return root.toString()
    }

    fun decodeMushafPage(json: String): MushafPage? {
        if (json.isBlank()) return null
        return runCatching {
            val root = JSONObject(json)
            val pageNum = root.getInt("page")
            val arr = root.getJSONArray("ayahs")
            val ayahs = List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                MushafAyah(
                    surahNumber = o.getInt("sn"),
                    surahNameAr = o.getString("sa"),
                    surahNameEn = o.getString("se"),
                    ayahNumber = o.getInt("an"),
                    text = o.getString("tx")
                )
            }
            MushafPage(pageNumber = pageNum, ayahs = ayahs, isFromCacheOrOffline = true)
        }.getOrNull()
    }
}

object DateUtils {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateTimeFormat = SimpleDateFormat("d/M/yyyy HH:mm", Locale.US)
    private val displayDateFormat = SimpleDateFormat("d/M/yyyy", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun daysAgoIso(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return isoFormat.format(cal.time)
    }

    fun shiftIsoDate(dateIso: String, deltaDays: Int): String {
        val parsed = runCatching { isoFormat.parse(dateIso) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance()
        cal.time = parsed
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return isoFormat.format(cal.time)
    }

    /**
     * Returns ISO day of week: 1 = Monday, ..., 3 = Wednesday, 5 = Friday, 6 = Saturday, 7 = Sunday
     */
    fun isoDayOfWeek(dateIso: String): Int {
        val parsed = runCatching { isoFormat.parse(dateIso) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance()
        cal.time = parsed
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun parseHolidayDays(csv: String): Set<Int> =
        csv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun isHoliday(dateIso: String, holidayDaysCsv: String): Boolean {
        val day = isoDayOfWeek(dateIso)
        return day in parseHolidayDays(holidayDaysCsv)
    }

    fun formatDateTime(millis: Long): String = displayDateTimeFormat.format(Date(millis))

    fun formatDisplayDate(dateIso: String, isArabic: Boolean): String {
        val today = todayIso()
        val yesterday = daysAgoIso(1)
        if (dateIso == today) return if (isArabic) "اليوم" else "Today"
        if (dateIso == yesterday) return if (isArabic) "أمس" else "Yesterday"
        val parsed = runCatching { isoFormat.parse(dateIso) }.getOrNull() ?: return dateIso
        return displayDateFormat.format(parsed)
    }

    fun formatDayName(isoDay: Int, isArabic: Boolean): String = if (isArabic) {
        when (isoDay) {
            6 -> "السبت"
            7 -> "الأحد"
            1 -> "الإثنين"
            2 -> "الثلاثاء"
            3 -> "الأربعاء"
            4 -> "الخميس"
            else -> "الجمعة"
        }
    } else {
        when (isoDay) {
            6 -> "Sat"
            7 -> "Sun"
            1 -> "Mon"
            2 -> "Tue"
            3 -> "Wed"
            4 -> "Thu"
            else -> "Fri"
        }
    }
}
