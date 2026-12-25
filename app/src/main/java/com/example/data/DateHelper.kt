package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DailyQuote(
    val text: String,
    val author: String
)

object DateHelper {
    private val keyFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val arabicDays = arrayOf(
        "الأحد",
        "الاثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة",
        "السبت"
    )

    private val arabicDaysShort = arrayOf(
        "ح",
        "ن",
        "ث",
        "ر",
        "خ",
        "ج",
        "س"
    )

    private val arabicMonths = arrayOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    fun todayKey(): String = keyFormatter.format(Date())

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val cal = calendarFromKey(dateKey)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return keyFormatter.format(cal.time)
    }

    fun calendarFromKey(dateKey: String): Calendar {
        val cal = Calendar.getInstance()
        val parsed = runCatching { keyFormatter.parse(dateKey) }.getOrNull()
        if (parsed != null) {
            cal.time = parsed
        }
        return cal
    }

    fun formatArabicFullDate(dateKey: String): String {
        val cal = calendarFromKey(dateKey)
        val dayName = arabicDays[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = arabicMonths[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$dayName، $dayNum $monthName $year"
    }

    fun formatArabicDayMonth(dateKey: String): String {
        val cal = calendarFromKey(dateKey)
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = arabicMonths[cal.get(Calendar.MONTH)]
        return "$dayNum $monthName"
    }

    fun formatArabicWeekday(dateKey: String): String {
        val cal = calendarFromKey(dateKey)
        return arabicDays[cal.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun shortWeekdayLetter(dateKey: String): String {
        val cal = calendarFromKey(dateKey)
        return arabicDaysShort[cal.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun dayNumber(dateKey: String): String {
        val cal = calendarFromKey(dateKey)
        return cal.get(Calendar.DAY_OF_MONTH).toString()
    }

    fun lastSevenDaysEnding(endDateKey: String): List<String> =
        (6 downTo 0).map { offset -> shiftDateKey(endDateKey, -offset) }

    fun calculateStreak(completedDates: Set<String>, upToDateKey: String): Int {
        var streak = 0
        var cursor = upToDateKey
        if (cursor !in completedDates) {
            // Allow ongoing streak if today hasn't been checked off yet
            cursor = shiftDateKey(cursor, -1)
        }
        while (cursor in completedDates) {
            streak++
            cursor = shiftDateKey(cursor, -1)
        }
        return streak
    }

    fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun isEveningOrNight(hour: Int = currentHourOfDay()): Boolean = hour >= 18 || hour < 5

    private val curatedQuotes = listOf(
        DailyQuote(
            text = "لا تُقِس يومك بمدى سرعتك، بل بلحظات الحضور والسكينة التي صنعتها فيه.",
            author = "حكمة اليوم"
        ),
        DailyQuote(
            text = "الخطوات الصغيرة المتواصلة تبني أشياءً عظيمة لم تكن تراها في البداية.",
            author = "إلهام يومي"
        ),
        DailyQuote(
            text = "الامتنان يحوّل ما نملكه اليوم إلى كفاية وسعادة حقيقية.",
            author = "تأمل"
        ),
        DailyQuote(
            text = "كل صباح هو صفحة بيضاء تُمنح لك، فاكتب فيها ما تحب أن تتذكره.",
            author = "صباحيات"
        ),
        DailyQuote(
            text = "التركيز على مهمة واحدة مهمة، أفضل من التشتت بين عشر مهام عابرة.",
            author = "فن التنظيم"
        ),
        DailyQuote(
            text = "امنح نفسك في كل يوم دقائق قليلة من الصمت لتسمع صوت أفكارك بوضوح.",
            author = "سكينة"
        ),
        DailyQuote(
            text = "ما تداوم عليه اليوم بهدوء، يصبح قوتك وراحتك غداً.",
            author = "بناء العادات"
        ),
        DailyQuote(
            text = "ابدأ بما هو ممكن الآن، وسيتضح لك الطريق خطوةً بعد خطوة.",
            author = "إشراقة"
        )
    )

    fun quoteForDate(dateKey: String): DailyQuote {
        val cal = calendarFromKey(dateKey)
        val index = (cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR)) % curatedQuotes.size
        return curatedQuotes[index.coerceAtLeast(0)]
    }
}
