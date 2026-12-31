package com.example.data

enum class ExerciseCategory {
    WARMUP,
    STRENGTH,
    FLEXIBILITY,
    CARDIO,
    RELAXATION
}

data class HomeExercise(
    val id: Int,
    val category: ExerciseCategory,
    val workoutCategory: WorkoutCategory,
    val name: String,
    val summary: String,
    val steps: List<String>,
    val baseDurationMinutes: Int,
    val baseCalories: Int,
    val baseSets: Int,
    val baseRepsLabel: String,
    val emoji: String
)

data class PersonalizedExercisePlan(
    val exercise: HomeExercise,
    val recommendedMinutes: Int,
    val recommendedCalories: Int,
    val recommendedSetsLabel: String,
    val intensityTag: String,
    val ageSafetyNote: String
)

private data class LocalizedExercise(
    val id: Int,
    val category: ExerciseCategory,
    val workoutCategory: WorkoutCategory,
    val emoji: String,
    val baseMinutes: Int,
    val baseCalories: Int,
    val baseSets: Int,
    val baseReps: String,
    val arName: String, val arSummary: String, val arSteps: List<String>,
    val frName: String, val frSummary: String, val frSteps: List<String>,
    val enName: String, val enSummary: String, val enSteps: List<String>,
    val esName: String, val esSummary: String, val esSteps: List<String>
) {
    fun forLang(lang: String): HomeExercise = when (lang.lowercase()) {
        "fr" -> HomeExercise(id, category, workoutCategory, frName, frSummary, frSteps, baseMinutes, baseCalories, baseSets, baseReps, emoji)
        "en" -> HomeExercise(id, category, workoutCategory, enName, enSummary, enSteps, baseMinutes, baseCalories, baseSets, baseReps, emoji)
        "es" -> HomeExercise(id, category, workoutCategory, esName, esSummary, esSteps, baseMinutes, baseCalories, baseSets, baseReps, emoji)
        else -> HomeExercise(id, category, workoutCategory, arName, arSummary, arSteps, baseMinutes, baseCalories, baseSets, baseReps, emoji)
    }
}

object ExerciseLibraryData {
    private val items = listOf(
        LocalizedExercise(
            1, ExerciseCategory.WARMUP, WorkoutCategory.STRETCH, "🔄", 5, 25, 1, "60s",
            "تدوير الكتفين والعنق", "إحماء لطيف لفك تيبّس الجزء العلوي وتحسين تدفق الدم.",
            listOf("قف باستقامة وأرخِ ذراعيك.", "أدر الكتفين للخلف ببطء 10 مرات ثم للأمام 10 مرات.", "أمل رأسك برفق يميناً ويساراً دون ألم."),
            "Rotation des épaules et du cou", "Échauffement doux pour libérer le haut du corps.",
            listOf("Tenez-vous droit, bras relâchés.", "Faites 10 cercles d'épaules vers l'arrière puis vers l'avant.", "Inclinez doucement la tête à droite et à gauche."),
            "Shoulder & Neck Rolls", "Gentle warm-up to release upper-body stiffness.",
            listOf("Stand tall with relaxed shoulders.", "Roll shoulders slowly backward 10 times, then forward 10 times.", "Tilt your head gently side to side without forcing."),
            "Giros de hombros y cuello", "Calentamiento suave para relajar la parte superior.",
            listOf("Mantente erguido con los brazos relajados.", "Haz 10 círculos de hombros hacia atrás y 10 hacia adelante.", "Inclina la cabeza suavemente a cada lado sin forzar.")
        ),
        LocalizedExercise(
            2, ExerciseCategory.WARMUP, WorkoutCategory.WALK, "🚶", 5, 30, 1, "2 min",
            "المشي في المكان مع رفع الركب", "ينشط القلب والمفاصل قبل بدء أي تمرين منزلي.",
            listOf("امشِ في مكانك بإيقاع مريح لمدة دقيقة.", "ارفع ركبتيك تدريجياً إلى مستوى الخصر.", "حرّك ذراعيك بالتناسق مع الخطوات وتنفّس بانتظام."),
            "Marche sur place active", "Active le cœur et prépare les articulations.",
            listOf("Marchez sur place à un rythme confortable.", "Levez progressivement les genoux vers les hanches.", "Balancez naturellement les bras en respirant calmement."),
            "Marching in Place", "Warms up your heart and joints before exercising.",
            listOf("March steadily in place at a comfortable pace.", "Gradually lift your knees higher toward hip level.", "Swing your arms smoothly and breathe evenly."),
            "Marcha en el sitio", "Activa el corazón y las articulaciones antes de entrenar.",
            listOf("Marcha en el sitio a un ritmo cómodo.", "Eleva poco a poco las rodillas hacia la cadera.", "Mueve los brazos con soltura y respira constante.")
        ),
        LocalizedExercise(
            3, ExerciseCategory.STRENGTH, WorkoutCategory.STRENGTH, "🦵", 8, 65, 3, "10-12",
            "تمرين القرفصاء (Squats)", "يقوّي عضلات الفخذين وأسفل الظهر ويحسّن التوازن.",
            listOf("قف والقدمان بعرض الكتفين مع شد البطن.", "اثنِ ركبتيك كأنك تجلس على كرسي مع إبقاء الظهر مستقيماً.", "اصعد ببطء عبر الضغط على الكعبين."),
            "Squats au poids du corps", "Renforce les jambes, les fessiers et l'équilibre.",
            listOf("Pieds écartés largeur d'épaules, dos droit.", "Descendez comme pour vous asseoir sur une chaise.", "Remontez lentement en poussant sur les talons."),
            "Bodyweight Squats", "Builds leg strength, core stability, and balance.",
            listOf("Stand with feet shoulder-width apart and core engaged.", "Lower hips as if sitting into a chair while keeping chest up.", "Push steadily through your heels to stand back up."),
            "Sentadillas sin peso", "Fortalece piernas, glúteos y equilibrio corporal.",
            listOf("Pies al ancho de los hombros y espalda recta.", "Baja como si te sentaras en una silla manteniendo el pecho arriba.", "Sube despacio empujando con los talones.")
        ),
        LocalizedExercise(
            4, ExerciseCategory.STRENGTH, WorkoutCategory.STRENGTH, "💪", 8, 60, 3, "8-12",
            "تمرين الضغط المعدّل", "يقوّي الصدر والذراعين والكتفين، ويمكن أداؤه على الحائط أو الركبتين.",
            listOf("ضع يديك أوسع قليلاً من عرض الكتفين.", "اخفض صدرك ببطء مع الحفاظ على استقامة الجسم.", "ادفع جسمك للأعلى مع زفير هادئ."),
            "Pompes adaptées", "Renforce le buste, les épaules et les bras.",
            listOf("Mains légèrement plus larges que les épaules.", "Descendez le buste en gardant le corps aligné (genoux ou mur si besoin).", "Repoussez doucement en expirant."),
            "Modified Push-Ups", "Strengthens chest, shoulders, and arms at your level.",
            listOf("Place hands slightly wider than shoulders (wall, knees, or floor).", "Lower your chest smoothly while keeping your back straight.", "Press back up with a controlled exhale."),
            "Flexiones adaptadas", "Fortalece pecho, hombros y brazos según tu nivel.",
            listOf("Coloca las manos un poco más anchas que los hombros.", "Baja el pecho despacio manteniendo la espalda recta (en pared o rodillas).", "Empuja hacia arriba exhalando suavemente.")
        ),
        LocalizedExercise(
            5, ExerciseCategory.FLEXIBILITY, WorkoutCategory.STRETCH, "🧘", 6, 25, 2, "30s",
            "إطالة القطة والبقرة للظهر", "تخفف شد الظهر والرقبة وتحسّن مرونة العمود الفقري.",
            listOf("ابدأ بوضعية الارتكاز على اليدين والركبتين.", "خذ شهيقاً وأرخِ البطن للأسفل مع رفع النظر برفق.", "ازفر وقوّس ظهرك للأعلى مع إرخاء الرقبة."),
            "Étirement chat-vache", "Assouplit le dos et relâche les tensions cervicales.",
            listOf("Placez-vous à quatre pattes, dos neutre.", "Inspirez en creusant doucement le dos et en regardant devant.", "Expirez en arrondissant le dos et en relâchant la nuque."),
            "Cat-Cow Spine Stretch", "Relieves back stiffness and improves spinal mobility.",
            listOf("Start gently on hands and knees with a flat back.", "Inhale as you gently dip your belly and lift your gaze.", "Exhale as you round your spine upward and relax your neck."),
            "Estiramiento gato-vaca", "Alivia la rigidez lumbar y mejora la flexibilidad.",
            listOf("Colócate a cuatro patas con la espalda recta.", "Inhala bajando suavemente el abdomen y mirando al frente.", "Exhala arqueando la espalda hacia arriba y relaja el cuello.")
        ),
        LocalizedExercise(
            6, ExerciseCategory.FLEXIBILITY, WorkoutCategory.STRETCH, "🤸", 6, 20, 2, "30s",
            "إطالة عضلات الساق والورك", "تحسّن مرونة المفاصل وتقلل الشعور بالتشنج بعد المشي.",
            listOf("اتخذ خطوة قصيرة للأمام بثبات.", "ادفع الحوض برفق للأمام حتى تشعر بإطالة مريحة.", "حافظ على الوضعية 30 ثانية لكل جانب."),
            "Étirement des hanches et jambes", "Détend les muscles après la marche ou l'assise.",
            listOf("Faites un pas en avant en gardant l'équilibre.", "Avancez légèrement le bassin jusqu'à sentir un étirement doux.", "Maintenez 30 secondes de chaque côté."),
            "Hip & Leg Mobility Stretch", "Eases tight legs after sitting or long walks.",
            listOf("Take a gentle step forward with steady footing.", "Shift hips slightly forward until you feel a mild stretch.", "Hold for 30 seconds, then switch sides."),
            "Estiramiento de cadera y piernas", "Libera la tensión muscular tras caminar o estar sentado.",
            listOf("Da un paso suave hacia adelante manteniendo el equilibrio.", "Lleva ligeramente la cadera hacia adelante hasta sentir estiramiento.", "Mantén 30 segundos y cambia de pierna.")
        ),
        LocalizedExercise(
            7, ExerciseCategory.CARDIO, WorkoutCategory.RUN, "⚡", 10, 95, 3, "40s",
            "قفزات النجمة الخفيفة", "ترفع اللياقة القلبية وتحرق السعرات بسرعة في المنزل.",
            listOf("قف مستقيماً والذراعان بجانبك.", "افتح قدميك مع رفع الذراعين للأعلى (أو خطوة جانبية بدون قفز).", "ارجع لوضع البداية بإيقاع منتظم."),
            "Jumping jacks modulables", "Stimule le cardio à la maison avec ou sans impact.",
            listOf("Tenez-vous droit, bras le long du corps.", "Ouvrez les jambes en levant les bras (ou en pas chassé doux).", "Revenez au centre avec un rythme fluide."),
            "Low/Full Jumping Jacks", "Boosts cardio fitness with jump or step-out options.",
            listOf("Start standing tall with arms at your sides.", "Step or hop feet wide while raising arms overhead.", "Return smoothly and keep a steady breathing rhythm."),
            "Jumping jacks adaptables", "Mejora tu cardio con opción con o sin saltos.",
            listOf("Comienza de pie con los brazos a los lados.", "Abre las piernas subiendo los brazos (o da un paso lateral sin saltar).", "Vuelve al centro con ritmo constante.")
        ),
        LocalizedExercise(
            8, ExerciseCategory.RELAXATION, WorkoutCategory.STRETCH, "🌬️", 5, 15, 2, "4-4-6s",
            "تمرين التنفس العميق للاسترخاء", "يهدّئ الأعصاب بعد التمرين أو قبل النوم ويخفف التوتر.",
            listOf("اجلس براحة وأغمض عينيك.", "خذ شهيقاً عميقاً من الأنف لمدة 4 ثوانٍ.", "احبس النفس 4 ثوانٍ ثم ازفر ببطء لمدة 6 ثوانٍ."),
            "Respiration profonde apaisante", "Calme le système nerveux après l'effort ou avant la nuit.",
            listOf("Asseyez-vous confortablement et fermez les yeux.", "Inspirez par le nez pendant 4 secondes.", "Retenez 4 secondes puis expirez lentement sur 6 secondes."),
            "Box-Slow Deep Breathing", "Calms your body after exercise or before sleep.",
            listOf("Sit comfortably and soften your shoulders.", "Inhale slowly through your nose for 4 seconds.", "Hold gently for 4 seconds, then exhale for 6 seconds."),
            "Respiración profunda relajante", "Calma el cuerpo tras entrenar o antes de dormir.",
            listOf("Siéntate cómodo y relaja los hombros.", "Inhala lento por la nariz durante 4 segundos.", "Mantén 4 segundos y exhala suavemente durante 6 segundos.")
        ),
        LocalizedExercise(
            9, ExerciseCategory.RELAXATION, WorkoutCategory.STRETCH, "🕊️", 5, 15, 2, "45s",
            "وضعية الطفل لإراحة الظهر", "تمدد عضلات الظهر والكتفين برفق وتعيد الهدوء للجسم.",
            listOf("اجلس على كعبيك ثم مدّ ذراعيك للأمام على السجادة.", "أرح جبهتك برفق على الأرض أو وسادة.", "تنفّس ببطء واترك ظهرك يسترخي تماماً."),
            "Posture de l'enfant", "Détend le bas du dos et les épaules en douceur.",
            listOf("Asseyez-vous sur vos talons et allongez les bras devant.", "Posez doucement le front au sol ou sur un coussin.", "Respirez profondément en relâchant le dos."),
            "Child's Pose Recovery", "Gently decompresses the lower back and shoulders.",
            listOf("Kneel comfortably and extend your arms forward on a mat.", "Rest your forehead softly on the floor or a cushion.", "Breathe slowly and let your lower back melt downward."),
            "Postura del niño", "Relaja suavemente la zona lumbar y los hombros.",
            listOf("Arrodíllate cómodo y extiende los brazos hacia adelante.", "Apoya la frente en el suelo o en un cojín.", "Respira lento y libera la tensión de la espalda.")
        )
    )

    fun allExercises(languageCode: String): List<HomeExercise> =
        items.map { it.forLang(languageCode) }

    fun personalizeFor(
        exercise: HomeExercise,
        userAge: Int,
        activityLevel: ActivityLevel,
        languageCode: String
    ): PersonalizedExercisePlan {
        val safeAge = userAge.coerceIn(8, 110)
        val ageFactor = when {
            safeAge >= 60 -> 0.72
            safeAge >= 45 -> 0.85
            safeAge <= 16 -> 0.82
            else -> 1.0
        }
        val levelFactor = when (activityLevel) {
            ActivityLevel.BEGINNER -> 0.8
            ActivityLevel.INTERMEDIATE -> 1.0
            ActivityLevel.ACTIVE -> 1.25
        }
        val combined = (ageFactor * levelFactor).coerceIn(0.6, 1.35)
        val mins = (exercise.baseDurationMinutes * combined).toInt().coerceIn(3, 45)
        val cals = (exercise.baseCalories * combined).toInt().coerceIn(10, 400)
        val sets = when {
            exercise.category == ExerciseCategory.WARMUP || exercise.category == ExerciseCategory.RELAXATION ->
                exercise.baseSets
            combined < 0.82 -> (exercise.baseSets - 1).coerceAtLeast(1)
            combined > 1.15 -> exercise.baseSets + 1
            else -> exercise.baseSets
        }

        val intensityTag = when (languageCode.lowercase()) {
            "fr" -> when {
                safeAge >= 60 || activityLevel == ActivityLevel.BEGINNER -> "Rythme doux"
                activityLevel == ActivityLevel.ACTIVE -> "Intensité dynamique"
                else -> "Intensité modérée"
            }
            "en" -> when {
                safeAge >= 60 || activityLevel == ActivityLevel.BEGINNER -> "Gentle pace"
                activityLevel == ActivityLevel.ACTIVE -> "Active pace"
                else -> "Moderate pace"
            }
            "es" -> when {
                safeAge >= 60 || activityLevel == ActivityLevel.BEGINNER -> "Ritmo suave"
                activityLevel == ActivityLevel.ACTIVE -> "Ritmo activo"
                else -> "Ritmo moderado"
            }
            else -> when {
                safeAge >= 60 || activityLevel == ActivityLevel.BEGINNER -> "إيقاع لطيف"
                activityLevel == ActivityLevel.ACTIVE -> "إيقاع نشيط"
                else -> "إيقاع متوسط"
            }
        }

        val safetyNote = when (languageCode.lowercase()) {
            "fr" -> when {
                safeAge >= 60 -> "Adapté 60+ : bougez lentement, gardez un appui proche et privilégiez le confort."
                safeAge <= 16 -> "Adapté jeune : privilégiez la bonne posture sans charge excessive."
                else -> "Adaptez la vitesse à votre respiration et arrêtez en cas de gêne."
            }
            "en" -> when {
                safeAge >= 60 -> "Tailored for 60+: move gently, keep support nearby, and prioritize joint comfort."
                safeAge <= 16 -> "Tailored for youth: focus on good form and light bodyweight control."
                else -> "Match your pace to steady breathing and stop if you feel any sharp discomfort."
            }
            "es" -> when {
                safeAge >= 60 -> "Adaptado 60+: muévete con calma, usa apoyo si hace falta y cuida tus articulaciones."
                safeAge <= 16 -> "Adaptado joven: enfócate en la postura correcta con tu propio peso."
                else -> "Adapta el ritmo a tu respiración y detente ante cualquier molestia."
            }
            else -> when {
                safeAge >= 60 -> "مناسب لعمر 60+: تحرك بلطف واستند عند الحاجة وركّز على راحة المفاصل."
                safeAge <= 16 -> "مناسب لصغار السن: ركّز على الأداء الصحيح بوزن الجسم فقط."
                else -> "وازن سرعتك مع تنفّسك وتوقف فوراً عند الشعور بأي ألم."
            }
        }

        val setsLabel = "$sets × ${exercise.baseRepsLabel}"
        return PersonalizedExercisePlan(
            exercise = exercise,
            recommendedMinutes = mins,
            recommendedCalories = cals,
            recommendedSetsLabel = setsLabel,
            intensityTag = intensityTag,
            ageSafetyNote = safetyNote
        )
    }

    fun personalizedList(
        languageCode: String,
        userAge: Int,
        activityLevel: ActivityLevel,
        category: ExerciseCategory? = null
    ): List<PersonalizedExercisePlan> = allExercises(languageCode)
        .filter { category == null || it.category == category }
        .map { personalizeFor(it, userAge, activityLevel, languageCode) }
}
