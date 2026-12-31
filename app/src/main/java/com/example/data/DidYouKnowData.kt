package com.example.data

enum class FactCategory {
    FRUITS_VEGGIES,
    HUMAN_BODY,
    NATURE,
    SCIENCE
}

data class DidYouKnowFact(
    val id: Int,
    val category: FactCategory,
    val title: String,
    val body: String,
    val emoji: String
)

private data class LocalizedFact(
    val id: Int,
    val category: FactCategory,
    val emoji: String,
    val arTitle: String, val arBody: String,
    val frTitle: String, val frBody: String,
    val enTitle: String, val enBody: String,
    val esTitle: String, val esBody: String
) {
    fun forLang(lang: String): DidYouKnowFact = when (lang.lowercase()) {
        "fr" -> DidYouKnowFact(id, category, frTitle, frBody, emoji)
        "en" -> DidYouKnowFact(id, category, enTitle, enBody, emoji)
        "es" -> DidYouKnowFact(id, category, esTitle, esBody, emoji)
        else -> DidYouKnowFact(id, category, arTitle, arBody, emoji)
    }
}

object DidYouKnowData {
    private val items = listOf(
        LocalizedFact(
            1, FactCategory.FRUITS_VEGGIES, "🥕",
            "الجزر وصحة البصر", "يحتوي الجزر على البيتا كاروتين الذي يحوّله الجسم إلى فيتامين أ، مما يدعم صحة العين والمناعة.",
            "La carotte et la vision", "La carotte est riche en bêta-carotène transformé en vitamine A, utile pour les yeux et l'immunité.",
            "Carrots support eye health", "Carrots are rich in beta-carotene, which your body turns into vitamin A to support vision.",
            "La zanahoria cuida la vista", "Las zanahorias tienen betacaroteno que el cuerpo convierte en vitamina A para tus ojos."
        ),
        LocalizedFact(
            2, FactCategory.HUMAN_BODY, "❤️",
            "قوة قلبك المذهلة", "ينبض قلب الإنسان البالغ قرابة 100 ألف مرة يومياً ليضخ الدم والأكسجين إلى كل خلية في الجسم.",
            "La force du cœur", "Un cœur adulte bat près de 100 000 fois par jour pour oxygéner chaque cellule.",
            "Your heart's daily workload", "An adult heart beats around 100,000 times a day, pumping oxygen to every cell.",
            "La fuerza de tu corazón", "El corazón adulto late unas 100.000 veces al día para llevar oxígeno a todo tu cuerpo."
        ),
        LocalizedFact(
            3, FactCategory.NATURE, "🌳",
            "الأشجار تتواصل تحت الأرض", "تتبادل الأشجار المغذيات وإشارات التحذير عبر شبكات دقيقة من الفطريات تمتد حول جذورها.",
            "Les arbres communiquent", "Les arbres échangent nutriments et signaux grâce à un vaste réseau de champignons sous terre.",
            "Trees communicate underground", "Trees share nutrients and warning signals through microscopic fungal networks around their roots.",
            "Los árboles se comunican", "Los árboles intercambian nutrientes y alertas mediante redes subterráneas de hongos."
        ),
        LocalizedFact(
            4, FactCategory.SCIENCE, "☀️",
            "ضوء الشمس ورحلته", "يستغرق ضوء الشمس نحو 8 دقائق و20 ثانية ليقطع المسافة الهائلة ويصل إلى كوكب الأرض.",
            "Le voyage de la lumière", "La lumière du Soleil met environ 8 minutes et 20 secondes pour atteindre la Terre.",
            "Sunlight's 8-minute journey", "Light leaving the Sun takes about 8 minutes and 20 seconds to reach Earth.",
            "El viaje de la luz solar", "La luz del Sol tarda unos 8 minutos y 20 segundos en llegar hasta la Tierra."
        ),
        LocalizedFact(
            5, FactCategory.FRUITS_VEGGIES, "🍌",
            "الموز طاقة طبيعية سريعة", "الموز غني بالبوتاسيوم والسكريات الطبيعية التي تساعد العضلات على التعافي وتمنح نشاطاً فورياً.",
            "La banane, énergie naturelle", "Riche en potassium, la banane aide les muscles à récupérer et redonne vite de l'énergie.",
            "Bananas fuel your muscles", "Packed with potassium and natural carbs, bananas support muscle function and steady energy.",
            "El plátano da energía natural", "Rico en potasio y carbohidratos naturales, el plátano ayuda a recuperar los músculos."
        ),
        LocalizedFact(
            6, FactCategory.HUMAN_BODY, "🧠",
            "الدماغ يستهلك طاقة كبيرة", "رغم أن الدماغ يشكّل حوالي 2% من وزن الجسم، فإنه يستهلك نحو 20% من طاقة الجسم وأكسجينه.",
            "Le cerveau et son énergie", "Même s'il ne pèse que 2 % du corps, le cerveau consomme près de 20 % de son énergie.",
            "Your brain's energy share", "Although your brain is only about 2% of body weight, it uses nearly 20% of your energy.",
            "La energía de tu cerebro", "Aunque pesa solo el 2% del cuerpo, el cerebro consume cerca del 20% de toda tu energía."
        ),
        LocalizedFact(
            7, FactCategory.FRUITS_VEGGIES, "🥦",
            "البروكلي صديق المناعة", "يحتوي البروكلي على نسبة عالية من فيتامين ج والألياف ومضادات الأكسدة المفيدة لصحة الجسم.",
            "Le brocoli, allié immunité", "Le brocoli regorge de vitamine C, de fibres et d'antioxydants protecteurs.",
            "Broccoli boosts immunity", "Broccoli is packed with vitamin C, fiber, and antioxidants that support overall health.",
            "El brócoli fortalece defensas", "El brócoli aporta vitamina C, fibra y antioxidantes esenciales para el bienestar."
        ),
        LocalizedFact(
            8, FactCategory.NATURE, "🍯",
            "العسل الطبيعي لا يفسد", "بسبب قلة الرطوبة وطبيعته الحمضية، يمكن حفظ العسل الطبيعي النقي لسنوات طويلة دون أن يفسد.",
            "Le miel ne se périme pas", "Grâce à sa faible humidité, le miel pur se conserve pendant des années sans s'altérer.",
            "Pure honey lasts for years", "Because of its low moisture and natural acidity, pure honey can stay edible for decades.",
            "La miel pura no caduca", "Por su baja humedad y acidez natural, la miel pura se conserva intacta durante años."
        ),
        LocalizedFact(
            9, FactCategory.SCIENCE, "🌊",
            "المحيطات تنتج نصف الأكسجين", "تنتج الطحالب والنباتات البحرية الدقيقة أكثر من نصف الأكسجين الذي نتنفسه على سطح الأرض.",
            "Les océans produisent l'oxygène", "Le phytoplancton marin génère plus de la moitié de l'oxygène que nous respirons.",
            "Oceans make half our oxygen", "Tiny marine plants called phytoplankton produce more than half of Earth's oxygen.",
            "Los océanos crean oxígeno", "Las plantas marinas microscópicas producen más de la mitad del oxígeno que respiramos."
        ),
        LocalizedFact(
            10, FactCategory.FRUITS_VEGGIES, "🍅",
            "الطماطم فاكهة غنية بالليكوبين", "تصنَّف الطماطم علمياً كفاكهة، وتحتوي على الليكوبين المفيد لصحة القلب والجلد.",
            "La tomate et le lycopène", "Botaniquement un fruit, la tomate contient du lycopène bon pour le cœur et la peau.",
            "Tomatoes are rich in lycopene", "Botanically a fruit, tomatoes contain lycopene, an antioxidant linked to heart health.",
            "El tomate contiene licopeno", "Científicamente es una fruta y aporta licopeno, un antioxidante beneficioso para el corazón."
        ),
        LocalizedFact(
            11, FactCategory.HUMAN_BODY, "💧",
            "الماء يشكّل أغلب جسمك", "يشكّل الماء نحو 60% من جسم الإنسان البالغ، ويساعد في تنظيم الحرارة ونقل العناصر الغذائية.",
            "L'eau compose notre corps", "L'eau représente environ 60 % du corps adulte et régule la température interne.",
            "Water makes up ~60% of you", "About 60% of an adult body is water, vital for temperature balance and nutrient transport.",
            "El agua es el 60% de tu cuerpo", "El agua regula tu temperatura y transporta nutrientes esenciales a cada órgano."
        ),
        LocalizedFact(
            12, FactCategory.SCIENCE, "🐝",
            "النحل يميّز الوجوه والأنماط", "رغم صغر دماغ النحلة، فإنها قادرة على تذكّر الأزهار الجيدة والتعرف على الأنماط الهندسية بدقة.",
            "La mémoire des abeilles", "Malgré un minuscule cerveau, l'abeille mémorise formes, couleurs et meilleures fleurs.",
            "Bees remember patterns", "Despite their tiny brains, bees recognize complex patterns and remember the best flowers.",
            "Las abejas recuerdan patrones", "Aunque su cerebro es diminuto, las abejas reconocen formas y las mejores flores."
        )
    )

    fun allFacts(languageCode: String): List<DidYouKnowFact> =
        items.map { it.forLang(languageCode) }

    fun factsByCategory(languageCode: String, category: FactCategory?): List<DidYouKnowFact> =
        if (category == null) allFacts(languageCode)
        else items.filter { it.category == category }.map { it.forLang(languageCode) }

    fun factOfTheDay(dateKey: String, languageCode: String): DidYouKnowFact {
        val hash = dateKey.fold(17) { acc, c -> acc * 37 + c.code }
        val index = (hash and Int.MAX_VALUE) % items.size
        return items[index].forLang(languageCode)
    }
}
