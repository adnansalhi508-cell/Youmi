package com.example.data

/**
 * Generates localized progress-based encouragement and workout coaching messages.
 * Respects user preference toggle; Pro subscribers unlock extra smart coaching lines.
 */
object MotivationalMessages {

    fun progressEncouragement(
        overallProgress: Float,
        stepsProgress: Float,
        languageCode: String,
        isPro: Boolean
    ): String {
        val pct = (overallProgress * 100).toInt().coerceIn(0, 100)
        val stepsPct = (stepsProgress * 100).toInt().coerceIn(0, 100)
        return when (languageCode.lowercase()) {
            "fr" -> when {
                pct >= 100 -> if (isPro) "Bravo ! Vous avez atteint 100 % de vos objectifs du jour. Accordez-vous un moment de calme et célébrez cette constance."
                else "Excellent travail ! Journée complète réussie."
                pct >= 60 -> if (isPro) "Belle dynamique ($pct %) ! Plus que quelques petites actions pour conclure une journée mémorable."
                else "Vous avancez très bien ($pct %) — continuez !"
                stepsPct >= 75 -> "Vos pas sont déjà à $stepsPct % de l'objectif ! Votre énergie du jour est superbe."
                else -> "Un petit pas maintenant lance toute votre journée. Commencez par votre priorité la plus simple."
            }
            "en" -> when {
                pct >= 100 -> if (isPro) "Amazing work — 100% of today's plan is complete! Take a calm breath and enjoy the momentum you built."
                else "Awesome job! You completed your daily goals."
                pct >= 60 -> if (isPro) "Strong momentum at $pct%! Just a couple of focused wins left to finish today with pride."
                else "Great progress ($pct%) — keep going!"
                stepsPct >= 75 -> "Your steps are already at $stepsPct% of today's goal! Awesome consistency."
                else -> "One small win unlocks the rest of your day. Start with the easiest priority right now."
            }
            "es" -> when {
                pct >= 100 -> if (isPro) "¡Increíble! Completaste el 100% de tus metas de hoy. Disfruta de tu constancia y descansa bien."
                else "¡Excelente! Completaste tu plan del día."
                pct >= 60 -> if (isPro) "¡Gran ritmo ($pct%)! Solo faltan unos pocos pasos para cerrar el día con éxito."
                else "¡Muy buen avance ($pct%)! Sigue así."
                stepsPct >= 75 -> "Tus pasos ya alcanzaron el $stepsPct% de tu meta. ¡Qué gran energía!"
                else -> "Un pequeño paso ahora impulsa todo tu día. Empieza por tu prioridad más sencilla."
            }
            else -> when {
                pct >= 100 -> if (isPro) "إنجاز رائع 100%! أنهيت كل أهداف اليوم بنجاح. خذ نفساً هادئاً وافخر باستمراريتك الجميلة."
                else "ممتاز! أكملت كل أهدافك اليومية اليوم."
                pct >= 60 -> if (isPro) "وتيرة مميزة ($pct%)! تبقّت خطوات بسيطة فقط لتختم يومك بإنجاز كبير."
                else "تقدّم رائع ($pct%) — واصل بهذا النشاط!"
                stepsPct >= 75 -> "وصلت خطواتك إلى $stepsPct% من هدفك اليوم! استمرارية ممتازة."
                else -> "خطوة صغيرة الآن تصنع فرقاً طوال يومك. ابدأ بأسهل مهمة أمامك."
            }
        }
    }

    fun workoutCoachingMessage(
        elapsedSeconds: Int,
        totalSeconds: Int,
        languageCode: String,
        isPro: Boolean
    ): String {
        val ratio = if (totalSeconds <= 0) 0f else (elapsedSeconds.toFloat() / totalSeconds.toFloat())
        return when (languageCode.lowercase()) {
            "fr" -> when {
                ratio >= 1f -> "Séance terminée ! Hydratez-vous et respirez calmement."
                ratio >= 0.7f -> if (isPro) "Dernière ligne droite ! Gardez la posture, vous y êtes presque." else "Presque terminé — tenez bon !"
                ratio >= 0.35f -> if (isPro) "Super rythme ! Respirez profondément et restez concentré sur vos mouvements." else "Très bon rythme, continuez !"
                else -> "Démarrez en douceur et écoutez votre corps."
            }
            "en" -> when {
                ratio >= 1f -> "Workout complete! Rehydrate and take a calm breath."
                ratio >= 0.7f -> if (isPro) "Final stretch! Hold strong form — you're almost across the finish line." else "Almost done — finish strong!"
                ratio >= 0.35f -> if (isPro) "Great rhythm! Keep breathing steadily and control every repetition." else "Nice steady pace — keep moving!"
                else -> "Start smoothly and let your body warm into the motion."
            }
            "es" -> when {
                ratio >= 1f -> "¡Entreno completado! Hidrátate y respira con calma."
                ratio >= 0.7f -> if (isPro) "¡Último tramo! Mantén la buena postura, ya casi terminas." else "¡Casi listo, sigue firme!"
                ratio >= 0.35f -> if (isPro) "¡Excelente ritmo! Respira profundo y controla cada movimiento." else "¡Buen ritmo, continúa así!"
                else -> "Empieza suave y escucha a tu cuerpo."
            }
            else -> when {
                ratio >= 1f -> "أحسنت! أنهيت التمرين — اشرب كوب ماء وتنفّس بهدوء."
                ratio >= 0.7f -> if (isPro) "الأمتار الأخيرة! حافظ على وضعيتك الصحيحة، أنت قريب جداً من النهاية." else "اقتربت من النهاية — واصل بقوة!"
                ratio >= 0.35f -> if (isPro) "إيقاع رائع! تنفّس بانتظام وركّز على جودة كل حركة." else "أداء ممتاز — استمر!"
                else -> "ابدأ بلطف وامنح جسمك ثواني للتأقلم."
            }
        }
    }
}
