package com.example.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Locale

data class IslamicDateInfo(
    val dayOfMonth: Int,
    val monthNumber: Int,
    val year: Int,
    val monthNameEnglish: String,
    val monthNameUrdu: String,
    val formattedEnglish: String,
    val formattedUrdu: String
)

data class ImportantIslamicDate(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleEnglish: String,
    val titleUrdu: String,
    val description: String
)

object IslamicCalendarHelper {

    private val englishMonths = listOf(
        "Muharram",
        "Safar",
        "Rabi al-Awwal",
        "Rabi al-Thani",
        "Jumada al-Awwal",
        "Jumada al-Thani",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhul Qa'dah",
        "Dhul Hijjah"
    )

    private val urduMonths = listOf(
        "محرم الحرام",
        "صفر المظفر",
        "ربیع الاول",
        "ربیع الثانی",
        "جمادی الاول",
        "جمادی الثانی",
        "رجب المرجب",
        "شعبان المعظم",
        "رمضان المبارک",
        "شوال المکرم",
        "ذوالقعدہ",
        "ذوالحجہ"
    )

    val notableIslamicDates = listOf(
        ImportantIslamicDate(1, 1, "Islamic New Year", "نیا اسلامی سال", "1st Muharram — Hijri New Year"),
        ImportantIslamicDate(1, 10, "Day of Ashura", "یومِ عاشورہ", "10th Muharram — Fasting & remembrance"),
        ImportantIslamicDate(3, 12, "Eid Milad-un-Nabi ﷺ", "عید میلاد النبی ﷺ", "12th Rabi al-Awwal — Seerah gathering"),
        ImportantIslamicDate(7, 27, "Shab-e-Miraj", "شبِ معراج", "27th Rajab — Night Journey reflection"),
        ImportantIslamicDate(8, 15, "Shab-e-Bara'at", "شبِ برات", "15th Sha'ban — Night of Mercy & Prayers"),
        ImportantIslamicDate(9, 1, "Start of Ramadan", "آغازِ رمضان المبارک", "1st Ramadan — Blessed month of fasting"),
        ImportantIslamicDate(9, 27, "Laylat al-Qadr (Observed)", "شبِ قدر", "27th Ramadan — Night of Decree"),
        ImportantIslamicDate(10, 1, "Eid al-Fitr", "عید الفطر", "1st Shawwal — Eid congregation & Sadaqatul Fitr"),
        ImportantIslamicDate(12, 9, "Day of Arafah", "یومِ عرفہ", "9th Dhul Hijjah — Recommended fast"),
        ImportantIslamicDate(12, 10, "Eid al-Adha", "عید الاضحیٰ", "10th Dhul Hijjah — Eid prayers & Qurbani")
    )

    fun toIslamicDate(
        gregorianDate: LocalDate,
        adjustmentDays: Int = 0
    ): IslamicDateInfo {
        val adjusted = gregorianDate.plusDays(adjustmentDays.toLong())
        val hijrah = HijrahDate.from(adjusted)
        val day = hijrah.get(ChronoField.DAY_OF_MONTH)
        val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
        val year = hijrah.get(ChronoField.YEAR)
        val enMonth = englishMonths.getOrElse(month - 1) { "Muharram" }
        val urMonth = urduMonths.getOrElse(month - 1) { "محرم الحرام" }

        return IslamicDateInfo(
            dayOfMonth = day,
            monthNumber = month,
            year = year,
            monthNameEnglish = enMonth,
            monthNameUrdu = urMonth,
            formattedEnglish = "$day $enMonth $year AH",
            formattedUrdu = "$day $urMonth $year ھ"
        )
    }

    fun todayFormatted(timezoneId: String = "Asia/Kolkata", adjustmentDays: Int = 0): Pair<String, IslamicDateInfo> {
        val zone = runCatching { ZoneId.of(timezoneId) }.getOrElse { ZoneId.of("Asia/Kolkata") }
        val today = LocalDate.now(zone)
        val gregorianStr = today.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH))
        return gregorianStr to toIslamicDate(today, adjustmentDays)
    }
}
