package com.example.data

enum class TipCategory {
    HEALTH,
    STUDY,
    SLEEP,
    SPORTS,
    TIME_MANAGEMENT
}

data class DailyTip(
    val id: Int,
    val category: TipCategory,
    val title: String,
    val body: String
)

private data class LocalizedTip(
    val id: Int,
    val category: TipCategory,
    val arTitle: String, val arBody: String,
    val frTitle: String, val frBody: String,
    val enTitle: String, val enBody: String,
    val esTitle: String, val esBody: String
) {
    fun forLang(lang: String): DailyTip = when (lang.lowercase()) {
        "fr" -> DailyTip(id, category, frTitle, frBody)
        "en" -> DailyTip(id, category, enTitle, enBody)
        "es" -> DailyTip(id, category, esTitle, esBody)
        else -> DailyTip(id, category, arTitle, arBody)
    }
}

object DailyTipsData {
    private val items = listOf(
        LocalizedTip(
            1, TipCategory.HEALTH,
            "ابدأ صباحك بكوب ماء دافئ", "شرب كوب أو كوبين من الماء فور الاستيقاظ ينشّط الجسم ويعوّض السوائل التي فقدتها أثناء النوم.",
            "Commencez avec un verre d'eau", "Boire un à deux verres d'eau au réveil réhydrate votre corps et relance votre énergie.",
            "Start with a glass of water", "Drinking one or two glasses of water after waking rehydrates your body and boosts energy.",
            "Empieza con un vaso de agua", "Beber uno o dos vasos de agua al despertar rehidrata tu cuerpo y activa tu energía."
        ),
        LocalizedTip(
            2, TipCategory.STUDY,
            "قاعدة 25 دقيقة تركيز", "ادرس لمدة 25 دقيقة بتركيز كامل دون هاتف، ثم خذ استراحة قصيرة لمدة 5 دقائق لتثبيت المعلومات.",
            "Règle des 25 minutes", "Étudiez 25 minutes sans téléphone, puis faites une pause de 5 minutes pour mieux mémoriser.",
            "The 25-minute focus rule", "Study for 25 minutes without distractions, then take a 5-minute break to lock in what you learned.",
            "La regla de los 25 minutos", "Estudia 25 minutos sin móvil y descansa 5 minutos para retener mejor la información."
        ),
        LocalizedTip(
            3, TipCategory.SLEEP,
            "أطفئ الشاشات قبل النوم بساعة", "الضوء الأزرق يؤخر إفراز هرمون النوم. استبدل الهاتف بكتاب هادئ أو تمارين تنفس عميقة.",
            "Coupez les écrans avant de dormir", "La lumière bleue retarde le sommeil. Remplacez le téléphone par un livre ou de la respiration calme.",
            "Power down screens before bed", "Blue light delays sleep hormones. Swap your phone for a calm book or deep breathing.",
            "Apaga las pantallas antes de dormir", "La luz azul retrasa el sueño. Cambia el móvil por un libro o respiraciones profundas."
        ),
        LocalizedTip(
            4, TipCategory.SPORTS,
            "لا تهمل الإحماء قبل التمرين", "خمس دقائق من الإحماء الخفيف ترفع حرارة العضلات وتحميك من الإصابات وتزيد أداءك الرياضي.",
            "Ne sautez jamais l'échauffement", "Cinq minutes d'échauffement préparent vos muscles, préviennent les blessures et améliorent vos séances.",
            "Never skip your warm-up", "Five minutes of light warm-up loosens muscles, prevents injury, and improves your workout.",
            "No te saltes el calentamiento", "Cinco minutos de calentamiento activan tus músculos, evitan lesiones y mejoran tu rendimiento."
        ),
        LocalizedTip(
            5, TipCategory.TIME_MANAGEMENT,
            "اختر 3 أولويات فقط لليوم", "إنجاز ثلاث مهام أساسية بنجاح أفضل بكثير من قائمة طويلة تسبب التشتت والتوتر.",
            "Choisissez 3 priorités du jour", "Accomplir trois tâches clés vaut mieux qu'une longue liste qui épuise votre concentration.",
            "Pick just 3 top priorities", "Finishing three key tasks beats feeling overwhelmed by a long unfocused checklist.",
            "Elige solo 3 prioridades al día", "Completar tres tareas clave es mucho mejor que una lista interminable que te satura."
        ),
        LocalizedTip(
            6, TipCategory.HEALTH,
            "تنفّس بعمق عند التوتر", "خذ شهيقاً لمدة 4 ثوانٍ، احبسه 4 ثوانٍ، ثم ازفر ببطء لمدة 6 ثوانٍ لتهدئة نبضات القلب.",
            "Respirez profondément contre le stress", "Inspirez 4 secondes, retenez 4 secondes, expirez 6 secondes pour apaiser votre rythme.",
            "Use slow breathing for calm", "Inhale for 4 seconds, hold for 4, and exhale slowly for 6 seconds to calm your mind.",
            "Respira hondo para relajarte", "Inhala 4 segundos, mantén 4 y exhala lentamente durante 6 segundos para calmar tu mente."
        ),
        LocalizedTip(
            7, TipCategory.STUDY,
            "اشرح المعلومة بكلماتك", "أفضل طريقة لاختبار فهمك لدرس ما هي محاولة شرحه ببساطة وكأنك تعلّمه لصديق.",
            "Expliquez avec vos propres mots", "Pour vérifier que vous maîtrisez une leçon, résumez-la simplement comme si vous l'enseigniez.",
            "Teach it in your own words", "The fastest way to test understanding is to explain a concept simply as if to a friend.",
            "Explícalo con tus propias palabras", "La mejor forma de comprobar que entiendes un tema es explicarlo de manera sencilla."
        ),
        LocalizedTip(
            8, TipCategory.SLEEP,
            "ثبّت موعد الاستيقاظ يومياً", "الاستيقاظ في نفس الوقت يومياً — حتى في عطلة الأسبوع — يضبط ساعتك البيولوجية ويجعل نومك أعمق.",
            "Gardez une heure de réveil stable", "Se lever à la même heure chaque jour régule votre horloge biologique et améliore le sommeil.",
            "Keep a steady wake-up time", "Waking up at the same time daily stabilizes your body clock and leads to deeper sleep.",
            "Mantén una hora fija al despertar", "Despertar siempre a la misma hora regula tu reloj biológico y mejora la calidad del sueño."
        ),
        LocalizedTip(
            9, TipCategory.SPORTS,
            "تحرّك 5 دقائق كل ساعة جلوس", "الوقوف والمشي القصير أو تمديد الكتفين بين الفترات يحسّن الدورة الدموية ويمنع آلام الظهر.",
            "Bougez 5 minutes chaque heure", "Se lever, marcher un peu ou s'étirer relance la circulation et soulage le dos.",
            "Move 5 minutes every hour", "Standing up, walking briefly, or stretching boosts circulation and reduces back stiffness.",
            "Muévete 5 minutos cada hora", "Levantarte, caminar un poco o estirarte activa la circulación y protege tu espalda."
        ),
        LocalizedTip(
            10, TipCategory.TIME_MANAGEMENT,
            "اجمع المهام المتشابهة معاً", "الرد على الرسائل أو ترتيب المكتب دفعة واحدة يوفر وقت الانتقال الذهني ويضاعف إنتاجيتك.",
            "Regroupez les tâches similaires", "Traitez messages ou appels en un seul bloc pour réduire la fatigue mentale.",
            "Batch similar tasks together", "Answer messages or handle quick chores in one block to avoid constant context switching.",
            "Agrupa tareas similares", "Responde mensajes o haz recados en un solo bloque para evitar distracciones constantes."
        ),
        LocalizedTip(
            11, TipCategory.HEALTH,
            "أضف ألواناً طبيعية لطبقك", "تنوّع ألوان الخضروات والفواكه في وجباتك يضمن حصولك على فيتامينات ومعادن مختلفة يومياً.",
            "Mettez de la couleur dans l'assiette", "Varier les couleurs des fruits et légumes apporte chaque jour des vitamines complémentaires.",
            "Add natural colors to your plate", "Eating varied colors of fruits and vegetables delivers a wider mix of daily vitamins.",
            "Añade colores naturales a tu plato", "Variar los colores de frutas y verduras te aporta distintas vitaminas y minerales."
        ),
        LocalizedTip(
            12, TipCategory.STUDY,
            "راجع قبل النوم بعشر دقائق", "مراجعة سريعة لأهم النقاط قبل النوم تساعد الدماغ على ترتيبها وتثبيتها خلال الليل.",
            "Révisez 10 minutes le soir", "Un rapide rappel des points clés avant de dormir aide le cerveau à les consolider.",
            "Review notes 10 minutes at night", "A brief recap of key points before sleep helps your brain organize and retain memories.",
            "Repasa 10 minutos antes de dormir", "Un resumen rápido nocturno ayuda al cerebro a fijar mejor los conocimientos."
        ),
        LocalizedTip(
            13, TipCategory.SLEEP,
            "تجنب المنبهات بعد العصر", "القهوة والشاي الأسود قد يبقيان في الجسم لعدة ساعات؛ اختر مشروباً دافئاً خالياً من الكافيين مساءً.",
            "Évitez la caféine l'après-midi", "Le café reste actif plusieurs heures. Préférez une tisane douce en fin de journée.",
            "Skip caffeine late in the day", "Coffee and strong tea stay in your system for hours; switch to herbal tea in the evening.",
            "Evita la cafeína por la tarde", "El café permanece activo varias horas; elige una infusión sin cafeína al anochecer."
        ),
        LocalizedTip(
            14, TipCategory.SPORTS,
            "الاستمرارية أهم من الشدة", "تمرين بسيط لمدة 15 دقيقة يومياً يصنع فرقاً أكبر بكثير من تمرين شاق مرة واحدة أسبوعياً.",
            "La régularité bat l'intensité", "Quinze minutes par jour comptent davantage qu'une séance épuisante une fois par semaine.",
            "Consistency beats intensity", "Fifteen active minutes every day builds stronger habits than one exhausting workout a week.",
            "La constancia supera a la intensidad", "Quince minutos diarios construyen mejores resultados que un entreno extremo semanal."
        ),
        LocalizedTip(
            15, TipCategory.TIME_MANAGEMENT,
            "حضّر يومك من المساء", "كتابة مهام الغد قبل النوم تمنحك صباحاً هادئاً وبداية سريعة دون حيرة.",
            "Préparez votre journée la veille", "Noter vos tâches du lendemain le soir allège l'esprit et rend le matin plus fluide.",
            "Plan tomorrow the night before", "Jotting down tomorrow's tasks in the evening gives you a calm, focused morning launch.",
            "Planifica mañana la noche anterior", "Anotar tus tareas antes de dormir te ofrece un comienzo de día tranquilo y claro."
        )
    )

    fun allTips(languageCode: String): List<DailyTip> =
        items.map { it.forLang(languageCode) }

    fun tipsByCategory(languageCode: String, category: TipCategory?): List<DailyTip> =
        if (category == null) allTips(languageCode)
        else items.filter { it.category == category }.map { it.forLang(languageCode) }

    fun tipOfTheDay(dateKey: String, languageCode: String): DailyTip {
        val hash = dateKey.fold(7) { acc, c -> acc * 31 + c.code }
        val index = (hash and Int.MAX_VALUE) % items.size
        return items[index].forLang(languageCode)
    }
}
