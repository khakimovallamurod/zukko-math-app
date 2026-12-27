package uz.matharena.designsystem.i18n

import uz.matharena.core.model.AppLanguage

internal object UzbekStrings : Strings {
    override val appName = "MathArena"
    override val continueAction = "Davom etish"
    override val back = "Orqaga"
    override val retry = "Qayta urinish"
    override val loading = "Yuklanmoqda…"
    override val errorTitle = "Nimadir xato ketdi"
    override val errorBody = "Xavotir olmang, yana bir bor urinib ko‘ramiz."

    override val chooseLanguageTitle = "Tilni tanlang"
    override val chooseGradeTitle = "Nechanchi sinfdasan?"
    override val chooseGradeSubtitle = "Savollar sinfingga moslanadi"
    override fun gradeLabel(grade: Int) = "$grade-sinf"
    override val gradeComingSoon = "Tez kunda"
    override val nicknameTitle = "Taxallusing"
    override val nicknameSubtitle = "Haqiqiy ismingni yozma. Taxallus reytingda ko‘rinadi."
    override val nicknameInvalid = "3–20 ta lotin harfi, raqam yoki _ bo‘lsin"
    override val nicknameRegenerate = "Boshqasini taklif qil"
    override val startPlaying = "Boshladik!"

    override fun level(level: Int) = "Daraja $level"
    override fun xpProgress(current: Long, total: Long) = "$current / $total XP"
    override val gamesTitle = "O‘yinlar"
    override val quickMathTitle = "Tezkor hisob"
    override val quickMathSubtitle = "60 soniyada iloji boricha ko‘p misol"
    override val settings = "Sozlamalar"
    override val unsyncedNote = "Natijalar hozircha faqat shu qurilmada saqlanadi"

    override val chooseTopicTitle = "Mavzuni tanla"
    override val mixedTopic = "Aralash"
    override fun topicName(code: String) = when (code) {
        "g1.add20" -> "20 ichida qo‘shish"
        "g1.sub20" -> "20 ichida ayirish"
        "g2.add100" -> "100 ichida qo‘shish"
        "g2.sub100" -> "100 ichida ayirish"
        "g2.length" -> "Uzunlik o‘lchovlari"
        "g3.multiply" -> "Ko‘paytirish"
        "g3.divide" -> "Bo‘lish"
        "g4.perimeter" -> "Perimetr"
        "g4.area" -> "Yuza"
        else -> mixedTopic
    }

    override val getReady = "Tayyormisan?"
    override fun streak(count: Int) = "Ketma-ket: $count"
    override val correct = "To‘g‘ri!"
    override fun correctAnswerWas(answer: Int) = "To‘g‘ri javob: $answer"
    override val exitGameTitle = "O‘yindan chiqasanmi?"
    override val exitGameBody = "Bu o‘yin natijasi saqlanmaydi."
    override val exitGameConfirm = "Chiqish"
    override val exitGameCancel = "Davom etish"
    override val timeLeftDescription = "Qolgan vaqt"
    override val scoreDescription = "To‘plangan XP"
    override val questionUnknown = "?"
    override fun squarePerimeter(side: Int) = "Tomoni $side sm bo‘lgan kvadratning perimetri necha sm?"
    override fun rectanglePerimeter(length: Int, width: Int) =
        "Tomonlari $length sm va $width sm bo‘lgan to‘g‘ri to‘rtburchakning perimetri necha sm?"
    override fun rectangleSideFromPerimeter(perimeter: Int, side: Int) =
        "To‘g‘ri to‘rtburchakning perimetri $perimeter sm, bir tomoni $side sm. Ikkinchi tomoni necha sm?"
    override fun squareArea(side: Int) = "Tomoni $side sm bo‘lgan kvadratning yuzi necha sm²?"
    override fun rectangleArea(length: Int, width: Int) =
        "Tomonlari $length sm va $width sm bo‘lgan to‘g‘ri to‘rtburchakning yuzi necha sm²?"
    override fun rectangleSideFromArea(area: Int, side: Int) =
        "To‘g‘ri to‘rtburchakning yuzi $area sm², bir tomoni $side sm. Ikkinchi tomoni necha sm?"
    override val unitMeter = "m"
    override val unitDecimeter = "dm"
    override val unitCentimeter = "sm"
    override val encouragements = listOf("Hechqisi yo‘q, davom et!", "Keyingisini albatta topasan!", "Xato — o‘rganishning bir qismi!")

    override val timeUp = "Vaqt tugadi!"
    override fun correctOutOf(correct: Int, total: Int) = "$correct / $total to‘g‘ri"
    override fun xpGained(xp: Int) = "+$xp XP"
    override fun coinsGained(coins: Int) = "+$coins tanga"
    override fun bestStreak(count: Int) = "Eng uzun seriya: $count"
    override val reviewMistakes = "Xatolarni ko‘rish"
    override val playAgain = "Yana o‘ynash"
    override val toHome = "Bosh sahifa"
    override val savedOnDevice = "Natija qurilmada saqlandi"
    override val saveFailed = "Natijani saqlab bo‘lmadi"
    override val noAnswers = "Bu safar birorta javob berilmadi. Keyingi safar omad!"

    override val reviewTitle = "Xatolar tahlili"
    override fun yourAnswer(answer: Int) = "Sening javobing: $answer"
    override fun rightAnswer(answer: Int) = "To‘g‘ri javob: $answer"
    override val solutionSteps = "Yechim"
    override val noMistakes = "Birorta ham xato yo‘q! Zo‘r!"

    override val language = "Til"
    override val theme = "Mavzu ko‘rinishi"
    override val themeSystem = "Tizim bo‘yicha"
    override val themeLight = "Yorug‘"
    override val themeDark = "Qorong‘i"
    override val grade = "Sinf"

    override val correctMark = "To‘g‘ri"
    override val wrongMark = "Noto‘g‘ri"
    override val owlDescription = "Boyqush"
    override val coinsDescription = "Tangalar"
    override val avatarDescription = "Avatar"
    override val languageName: (AppLanguage) -> String = nativeLanguageName
}
