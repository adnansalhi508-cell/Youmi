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

    private val arabicDays = arrayOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
    private val arabicDaysShort = arrayOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    private val arabicMonths = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val frenchDays = arrayOf("Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi")
    private val frenchDaysShort = arrayOf("D", "L", "M", "M", "J", "V", "S")
    private val frenchMonths = arrayOf(
        "janvier", "février", "mars", "avril", "mai", "juin",
        "juillet", "août", "septembre", "octobre", "novembre", "décembre"
    )

    private val englishDays = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    private val englishDaysShort = arrayOf("S", "M", "T", "W", "T", "F", "S")
    private val englishMonths = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val spanishDays = arrayOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
    private val spanishDaysShort = arrayOf("D", "L", "M", "X", "J", "V", "S")
    private val spanishMonths = arrayOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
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

    private fun daysArray(languageCode: String) = when (languageCode.lowercase(Locale.ROOT)) {
        "fr" -> frenchDays
        "en" -> englishDays
        "es" -> spanishDays
        else -> arabicDays
    }

    private fun shortDaysArray(languageCode: String) = when (languageCode.lowercase(Locale.ROOT)) {
        "fr" -> frenchDaysShort
        "en" -> englishDaysShort
        "es" -> spanishDaysShort
        else -> arabicDaysShort
    }

    private fun monthsArray(languageCode: String) = when (languageCode.lowercase(Locale.ROOT)) {
        "fr" -> frenchMonths
        "en" -> englishMonths
        "es" -> spanishMonths
        else -> arabicMonths
    }

    fun formatArabicFullDate(dateKey: String, languageCode: String = "ar"): String {
        val cal = calendarFromKey(dateKey)
        val dayName = daysArray(languageCode)[cal.get(Calendar.DAY_OF_WEEK) - 1]
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = monthsArray(languageCode)[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return when (languageCode.lowercase(Locale.ROOT)) {
            "fr" -> "$dayName $dayNum $monthName $year"
            "en" -> "$dayName, $monthName $dayNum, $year"
            "es" -> "$dayName, $dayNum de $monthName de $year"
            else -> "$dayName، $dayNum $monthName $year"
        }
    }

    fun formatArabicDayMonth(dateKey: String, languageCode: String = "ar"): String {
        val cal = calendarFromKey(dateKey)
        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
        val monthName = monthsArray(languageCode)[cal.get(Calendar.MONTH)]
        return when (languageCode.lowercase(Locale.ROOT)) {
            "en" -> "$monthName $dayNum"
            "es" -> "$dayNum de $monthName"
            else -> "$dayNum $monthName"
        }
    }

    fun formatArabicWeekday(dateKey: String, languageCode: String = "ar"): String {
        val cal = calendarFromKey(dateKey)
        return daysArray(languageCode)[cal.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun shortWeekdayLetter(dateKey: String, languageCode: String = "ar"): String {
        val cal = calendarFromKey(dateKey)
        return shortDaysArray(languageCode)[cal.get(Calendar.DAY_OF_WEEK) - 1]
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

    private val quotesAr = listOf(
        DailyQuote("لا تُقِس يومك بمدى سرعتك، بل بلحظات الحضور والسكينة التي صنعتها فيه.", "حكمة اليوم"),
        DailyQuote("الخطوات الصغيرة المتواصلة تبني أشياءً عظيمة لم تكن تراها في البداية.", "إلهام يومي"),
        DailyQuote("الامتنان يحوّل ما نملكه اليوم إلى كفاية وسعادة حقيقية.", "تأمل"),
        DailyQuote("كل صباح هو صفحة بيضاء تُمنح لك، فاكتب فيها ما تحب أن تتذكره.", "صباحيات"),
        DailyQuote("التركيز على مهمة واحدة مهمة، أفضل من التشتت بين عشر مهام عابرة.", "فن التنظيم"),
        DailyQuote("امنح نفسك في كل يوم دقائق قليلة من الصمت لتسمع صوت أفكارك بوضوح.", "سكينة"),
        DailyQuote("ما تداوم عليه اليوم بهدوء، يصبح قوتك وراحتك غداً.", "بناء العادات"),
        DailyQuote("ابدأ بما هو ممكن الآن، وسيتضح لك الطريق خطوةً بعد خطوة.", "إشراقة")
    )

    private val quotesFr = listOf(
        DailyQuote("Ne mesurez pas votre journée à sa vitesse, mais à la sérénité que vous y créez.", "Sagesse du jour"),
        DailyQuote("De petits pas réguliers bâtissent de grandes choses au fil du temps.", "Inspiration"),
        DailyQuote("La gratitude transforme ce que nous avons aujourd'hui en une vraie joie.", "Réflexion"),
        DailyQuote("Chaque matin est une page blanche : écrivez-y ce que vous aimerez retenir.", "Matinée"),
        DailyQuote("Se concentrer sur l'essentiel vaut mieux que se disperser sur dix urgences.", "Organisation"),
        DailyQuote("Accordez-vous quelques minutes de calme chaque jour pour éclaircir vos idées.", "Sérénité"),
        DailyQuote("Ce que vous cultivez calmement aujourd'hui devient votre force de demain.", "Habitudes"),
        DailyQuote("Commencez avec ce qui est possible maintenant, le chemin s'éclairera pas à pas.", "Élan")
    )

    private val quotesEn = listOf(
        DailyQuote("Measure your day not by speed, but by the calm and presence you create.", "Daily Wisdom"),
        DailyQuote("Small consistent steps quietly build things far bigger than they first appear.", "Inspiration"),
        DailyQuote("Gratitude turns what we have today into genuine peace and enoughness.", "Reflection"),
        DailyQuote("Every morning is a blank page—write something worth remembering.", "Morning Note"),
        DailyQuote("Deep focus on one meaningful task beats rushing through ten minor ones.", "Focus"),
        DailyQuote("Give yourself a few quiet minutes each day to hear your thoughts clearly.", "Stillness"),
        DailyQuote("What you practice gently today becomes your strength tomorrow.", "Habits"),
        DailyQuote("Start with what is possible right now, and the path unfolds step by step.", "Momentum")
    )

    private val quotesEs = listOf(
        DailyQuote("No midas tu día por la prisa, sino por la calma y presencia que construyes.", "Sabiduría del día"),
        DailyQuote("Pequeños pasos constantes construyen grandes cambios con el tiempo.", "Inspiración"),
        DailyQuote("La gratitud convierte lo que tenemos hoy en verdadera satisfacción.", "Reflexión"),
        DailyQuote("Cada mañana es una página en blanco: escribe lo que quieras recordar.", "Mañana"),
        DailyQuote("Enfocarte en una tarea importante vale más que dispersarte en diez menores.", "Enfoque"),
        DailyQuote("Regálate unos minutos de silencio cada día para aclarar tu mente.", "Calma"),
        DailyQuote("Lo que practicas con constancia hoy se convierte en tu fuerza mañana.", "Hábitos"),
        DailyQuote("Empieza con lo posible ahora; el camino se irá aclarando paso a paso.", "Impulso")
    )

    fun quoteForDate(dateKey: String, languageCode: String = "ar"): DailyQuote {
        val list = when (languageCode.lowercase(Locale.ROOT)) {
            "fr" -> quotesFr
            "en" -> quotesEn
            "es" -> quotesEs
            else -> quotesAr
        }
        val cal = calendarFromKey(dateKey)
        val index = (cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR)) % list.size
        return list[index.coerceAtLeast(0)]
    }
}
