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

    override fun gameTitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathTitle
        "bridge" -> "Sonlar ko‘prigi"
        "sequence" -> "Ketma-ketlik"
        "balance" -> "Tarozi"
        "boss" -> "Boss jangi"
        "test" -> "Test"
        "pizza" -> "Kasr pitsasi"
        "sudoku" -> "Mini-sudoku"
        "tangram" -> "Shakl ustasi"
        "adventure" -> adventureTitle
        else -> gameId
    }
    override fun gameSubtitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathSubtitle
        "bridge" -> "Har to‘g‘ri javob ko‘prikka taxta qo‘shadi"
        "sequence" -> "Qonuniyatni top, keyingi sonni ayt"
        "balance" -> "Tarozini muvozanatda ushla"
        "boss" -> "15 savol, 3 jon. Bossni yeng!"
        "test" -> "10, 20 yoki 30 savol, oxirida tahlil"
        "pizza" -> "Buyurtmaga mos bo‘laklarni tanla"
        "sudoku" -> "4×4, 6×6 yoki 9×9"
        "tangram" -> "7 bo‘lakdan shakl yig‘"
        "adventure" -> "Xarita bo‘ylab bosqichma-bosqich"
        else -> ""
    }
    override fun questionProgress(current: Int, total: Int) = "$current / $total"
    override fun livesLeft(lives: Int) = "Jonlar: $lives"
    override val bossHealth = "Boss kuchi"
    override val finished = "Yakunlandi!"
    override val bossWon = "Boss yengildi!"
    override val bossLost = "Bu safar boss yutdi. Yana urinib ko‘r!"
    override val testLengthTitle = "Savollar soni"
    override fun testQuestions(count: Int) = "$count ta savol"
    override val startTest = "Boshlash"
    override fun balanceQuestion(leftCount: Int, leftItem: String, rightCount: Int, rightItem: String, weight: Int) =
        "$leftCount ta ${uzItem(leftItem)} = $rightCount ta ${uzItem(rightItem)}. Bitta ${uzItem(rightItem)} $weight g. Bitta ${uzItem(leftItem)} necha gramm?"
    private fun uzItem(key: String) = when (key) {
        "apple" -> "olma"
        "pear" -> "nok"
        "orange" -> "apelsin"
        "peach" -> "shaftoli"
        "lemon" -> "limon"
        else -> key
    }
    override fun spokenArithmetic(left: Int, operatorSymbol: String, right: Int): String {
        val op = when (operatorSymbol) {
            "+" -> "qo‘shuv"
            "−" -> "ayiruv"
            "×" -> "ko‘paytiruv"
            else -> "bo‘luv"
        }
        return "$left $op $right nechaga teng?"
    }
    override fun spokenSequence(terms: List<Int>) = terms.joinToString(", ") + ". Keyingi son qaysi?"
    override val spokenUnknown = "nechchi"
    override val readAloud = "Ovoz chiqarib o‘qish"

    override val newBadge = "Yangi nishon!"
    override val dailyTaskCompleted = "Kunlik topshiriq bajarildi! +50 XP, +20 tanga"
    override fun streakBonus(days: Int) = "$days kunlik streak! +150 XP, +50 tanga"
    override val dailyTaskTitle = "Kunlik topshiriq"
    override fun dailyPlayGames(count: Int) = "Bugun $count ta o‘yin o‘yna"
    override fun dailyCorrectAnswers(count: Int) = "Bugun $count ta to‘g‘ri javob ber"
    override fun dailyPlayGame(gameTitle: String) = "Bugun «$gameTitle» o‘yinini o‘yna"
    override val dailyTaskDoneLabel = "Bajarildi!"
    override fun streakDescription(days: Int) = "Streak: $days kun"
    override val badgesTitle = "Nishonlar"
    override fun badgeName(code: String) = when (code) {
        "first_step" -> "Birinchi qadam"
        "lightning" -> "Yashin"
        "patient" -> "Sabrli"
        "logic_master" -> "Mantiq ustasi"
        "week_fire" -> "Olovli hafta"
        "bridge_builder" -> "Ko‘prik quruvchi"
        "boss_slayer" -> "Boss g‘olibi"
        "perfect_test" -> "Benuqson"
        "hundred" -> "Yuzlik"
        "thousand" -> "Minglik"
        "combo_master" -> "Kombo ustasi"
        "daily_ten" -> "Intizomli"
        "explorer" -> "Kashfiyotchi"
        "hard_worker" -> "Qiyinchilik sevar"
        "scale_master" -> "Tarozi ustasi"
        "sequence_detective" -> "Izquvar"
        else -> code
    }
    override fun badgeCondition(code: String) = when (code) {
        "first_step" -> "Birinchi o‘yinni tugat"
        "lightning" -> "Tezkor hisobda 60 soniyada 20 ta to‘g‘ri javob"
        "patient" -> "30 kunlik streak"
        "logic_master" -> "100 ta mantiq masalasini yech"
        "week_fire" -> "7 kunlik streak"
        "bridge_builder" -> "Ko‘prikni 10/10 bilan qur"
        "boss_slayer" -> "Boss jangida g‘alaba qozon"
        "perfect_test" -> "20 yoki 30 savollik testni xatosiz yech"
        "hundred" -> "Jami 100 ta to‘g‘ri javob"
        "thousand" -> "Jami 1000 ta to‘g‘ri javob"
        "combo_master" -> "Bitta o‘yinda 15 ta ketma-ket to‘g‘ri"
        "daily_ten" -> "10 ta kunlik topshiriqni bajar"
        "explorer" -> "Sinfingdagi har bir mavzuda o‘yna"
        "hard_worker" -> "50 ta qiyin savolga to‘g‘ri javob"
        "scale_master" -> "Tarozida 8/8"
        "sequence_detective" -> "Ketma-ketlikda 8/8"
        else -> ""
    }
    override val badgeLocked = "Hali ochilmagan"
    override val chooseAvatar = "Avatar tanla"
    override val voiceSetting = "Savollarni ovoz chiqarib o‘qish"
    override val voiceUnavailable = "Bu qurilmada shu til uchun ovoz yo‘q"
    override val enabled = "Yoqilgan"
    override val disabled = "O‘chirilgan"

    override val firstNameLabel = "Ism"
    override val lastNameLabel = "Familiya"
    override val optionalHint = "Ixtiyoriy. Faqat shu telefonda saqlanadi."
    override val nameInvalid = "Faqat harflar, 30 tagacha"
    override val ageTitle = "Necha yoshdasan?"
    override fun ageLabel(age: Int) = "$age yosh"
    override val ageRequired = "Yoshingni tanla"
    override val personalPrivacyNote = "Ism, familiya va yosh faqat shu telefonda saqlanadi. Reytingda va boshqalarga faqat taxallusing ko‘rinadi."
    override val profileTitle = "Profil"
    override val editProfile = "Tahrirlash"
    override val save = "Saqlash"
    override val cancel = "Bekor qilish"
    override val statsTitle = "Natijalarim"
    override val totalCorrectLabel = "To‘g‘ri javoblar"
    override val gamesPlayedLabel = "O‘ynalgan o‘yinlar"
    override val notSet = "Ko‘rsatilmagan"
    override val nicknameLabel = "Taxallus"
    override val coinsLabel = "Tangalar"
    override val streakLabel = "Streak"

    override val chooseSize = "O‘lchamni tanla"
    override val solved = "Yechildi!"
    override val erase = "O‘chirish"
    override val generating = "Boshqotirma tayyorlanmoqda…"
    override fun elapsed(seconds: Long) = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    override val rotate = "Burish"
    override val pieceDoesNotFit = "Bu yerga sig‘madi. Burib ko‘r yoki boshqa joyni tanla."
    override val tangramHint = "Pastdan bo‘lakni tanla, kerak bo‘lsa bur, so‘ng shaklga teg. Qo‘yilgan bo‘lakka tegsang, qaytib oladi."
    override fun tangramLevelName(id: String) = when (id) {
        "square" -> "Kvadrat"
        "mountain" -> "Tog‘"
        "boat" -> "Qayiq"
        "fish" -> "Baliq"
        "heart" -> "Yurak"
        else -> id
    }
    override val nextLevel = "Keyingi bosqich"
    override val levelsTitle = "Bosqichlar"
    override fun pizzaOrder(numerator: Int, denominator: Int) = "Buyurtma: pitsaning $numerator/$denominator qismi"
    override fun pizzaSelected(selected: Int, total: Int) = "Tanlandi: $selected / $total bo‘lak"
    override val ready = "Tayyor"
    override val adventureTitle = "Sarguzasht"
    override fun worldName(index: Int) = listOf("Sehrli o‘rmon", "Baland tog‘lar", "Moviy dengiz", "Koinot").getOrElse(index) { "" }
    override val locked = "Yopiq"
    override val boss = "Boss"
    override fun difficultyName(index: Int) = listOf("Oson", "O‘rta", "Qiyin").getOrElse(index) { "" }
}
