package uz.matharena.designsystem.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import uz.matharena.core.model.AppLanguage

/**
 * Ilova matnlari. Har bir til shu interfeysni to'liq amalga oshiradi,
 * shuning uchun tarjima tushib qolsa kod kompilyatsiya bo'lmaydi.
 */
interface Strings {
    val appName: String
    val continueAction: String
    val back: String
    val retry: String
    val loading: String
    val errorTitle: String
    val errorBody: String

    // Onboarding
    val chooseLanguageTitle: String
    val chooseGradeTitle: String
    val chooseGradeSubtitle: String
    fun gradeLabel(grade: Int): String
    val gradeComingSoon: String
    val nicknameTitle: String
    val nicknameSubtitle: String
    val nicknameInvalid: String
    val nicknameRegenerate: String
    val startPlaying: String

    // Bosh ekran
    fun level(level: Int): String
    fun xpProgress(current: Long, total: Long): String
    val gamesTitle: String
    val quickMathTitle: String
    val quickMathSubtitle: String
    val settings: String
    val unsyncedNote: String

    // Mavzu tanlash
    val chooseTopicTitle: String
    val mixedTopic: String
    fun topicName(code: String): String

    // O'yin
    val getReady: String
    fun streak(count: Int): String
    val correct: String
    fun correctAnswerWas(answer: Int): String
    val exitGameTitle: String
    val exitGameBody: String
    val exitGameConfirm: String
    val exitGameCancel: String
    val timeLeftDescription: String
    val scoreDescription: String
    val questionUnknown: String
    fun squarePerimeter(side: Int): String
    fun rectanglePerimeter(length: Int, width: Int): String
    fun rectangleSideFromPerimeter(perimeter: Int, side: Int): String
    fun squareArea(side: Int): String
    fun rectangleArea(length: Int, width: Int): String
    fun rectangleSideFromArea(area: Int, side: Int): String
    val unitMeter: String
    val unitDecimeter: String
    val unitCentimeter: String
    val encouragements: List<String>

    // Natija
    val timeUp: String
    fun correctOutOf(correct: Int, total: Int): String
    fun xpGained(xp: Int): String
    fun coinsGained(coins: Int): String
    fun bestStreak(count: Int): String
    val reviewMistakes: String
    val playAgain: String
    val toHome: String
    val savedOnDevice: String
    val saveFailed: String
    val noAnswers: String

    // Xatolar tahlili
    val reviewTitle: String
    fun yourAnswer(answer: Int): String
    fun rightAnswer(answer: Int): String
    val solutionSteps: String
    val noMistakes: String

    // Sozlamalar
    val language: String
    val theme: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val grade: String

    // Ekran o'quvchi uchun tavsiflar
    val correctMark: String
    val wrongMark: String
    val owlDescription: String
    val coinsDescription: String
    val avatarDescription: String
    val languageName: (AppLanguage) -> String

    // 2a: o'yinlar
    fun gameTitle(gameId: String): String
    fun gameSubtitle(gameId: String): String
    fun questionProgress(current: Int, total: Int): String
    fun livesLeft(lives: Int): String
    val bossHealth: String
    val finished: String
    val bossWon: String
    val bossLost: String
    val testLengthTitle: String
    fun testQuestions(count: Int): String
    val startTest: String
    fun balanceQuestion(leftCount: Int, leftItem: String, rightCount: Int, rightItem: String, weight: Int): String
    fun spokenArithmetic(left: Int, operatorSymbol: String, right: Int): String
    fun spokenSequence(terms: List<Int>): String
    val spokenUnknown: String
    val readAloud: String

    // 2a: mukofotlar
    val newBadge: String
    val dailyTaskCompleted: String
    fun streakBonus(days: Int): String
    val dailyTaskTitle: String
    fun dailyPlayGames(count: Int): String
    fun dailyCorrectAnswers(count: Int): String
    fun dailyPlayGame(gameTitle: String): String
    val dailyTaskDoneLabel: String
    fun streakDescription(days: Int): String
    val badgesTitle: String
    fun badgeName(code: String): String
    fun badgeCondition(code: String): String
    val badgeLocked: String
    val chooseAvatar: String
    val voiceSetting: String
    val voiceUnavailable: String
    val enabled: String
    val disabled: String

    // Profil: ism, familiya, yosh (faqat telefonda)
    val firstNameLabel: String
    val lastNameLabel: String
    val optionalHint: String
    val nameInvalid: String
    val ageTitle: String
    fun ageLabel(age: Int): String
    val ageRequired: String
    val personalPrivacyNote: String
    val profileTitle: String
    val editProfile: String
    val save: String
    val cancel: String
    val statsTitle: String
    val totalCorrectLabel: String
    val gamesPlayedLabel: String
    val notSet: String
    val nicknameLabel: String
    val coinsLabel: String
    val streakLabel: String

    // 2b: Sudoku, Tangram, Kasr pitsasi, sarguzasht xaritasi
    val chooseSize: String
    val solved: String
    val erase: String
    val generating: String
    fun elapsed(seconds: Long): String
    val rotate: String
    val pieceDoesNotFit: String
    val tangramHint: String
    fun tangramLevelName(id: String): String
    val nextLevel: String
    val levelsTitle: String
    fun pizzaOrder(numerator: Int, denominator: Int): String
    fun pizzaSelected(selected: Int, total: Int): String
    val ready: String
    val adventureTitle: String
    fun worldName(index: Int): String
    val locked: String
    val boss: String
    fun difficultyName(index: Int): String

    // Yo'l xaritasi
    val roadmapTitle: String
    val todayPath: String
    val todayNew: String
    val todayReview: String
    val stepLearn: String
    val stepPractice: String
    val stepGame: String
    val stepLockedHint: String
    val lessonNext: String
    val lessonDone: String
    val chest: String
    val chestOpen: String
    fun chestReward(coins: Int): String
    val worldLocked: String
    val freePlay: String
    val nameRequired: String
    val allDoneToday: String
    val brainTitle: String
    val brainSubtitle: String
    val brainStart: String
    fun brainLevel(level: Int): String
    fun brainRecord(value: String): String
    val brainNoRecord: String
    val brainWatch: String
    val brainYourAnswer: String
    val brainCheck: String
    val brainNext: String
    val brainWrong: String
    val brainSolution: String
    val brainNewRecord: String
    fun brainResultLevel(level: Int): String
    fun brainResultDigits(count: Int): String
    val brainNoResult: String
    val anzanIntro: String
    val spanIntro: String
    val spanForward: String
    val spanBackward: String
    val spanBackwardHint: String
    fun spanDigits(count: Int): String
    fun spanTypeDigits(count: Int): String
    val gridIntro: String
    fun gridTapCells(count: Int): String
    fun gridCell(row: Int, column: Int, lit: Boolean): String
    val tricksIntro: String
    val reduceMotionSetting: String
    fun brainSeconds(tenths: Int): String
    fun brainResultScore(score: Int): String
    fun brainResultTime(time: String): String
    val schulteIntro: String
    fun schulteFind(number: Int): String
    fun schulteCell(number: Int): String
    val stroopIntro: String
    fun stroopScore(score: Int): String
    /** Rang nomi: 0 — qizil, 1 — ko'k, 2 — yashil, 3 — sariq. */
    fun inkName(index: Int): String
    val iqIntro: String
    /** 0 — naqsh, 1 — ortiqchasi, 2 — aylantirish, 3 — o'xshatish. */
    fun iqPrompt(kind: Int): String
    /** Shakl: 0 — doira, 1 — kvadrat, 2 — uchburchak, 3 — romb, 4 — yulduz; rang: 0–4. */
    fun figureDescription(shape: Int, color: Int, count: Int): String
    fun iqOption(number: Int): String
    val workoutIntro: String
    fun workoutStep(step: Int, total: Int): String
    val workoutNextExercise: String
    val workoutDone: String
    val workoutDoneToday: String
    fun workoutDays(days: Int): String
    val growthEmpty: String
    val growthLast30: String
    val growthLowerBetter: String
    fun growthLatest(value: String): String
    fun stationsDone(done: Int, total: Int): String
    val openMap: String
    val seeAll: String
    val soundSetting: String
    val musicSetting: String
    val aboutTitle: String
    val aboutAuthorLabel: String
    val aboutText: String
    val copyrightNotice: String
}

/** Ilova muallifi (mualliflik huquqi egasi). Ism har tilda bir xil yoziladi. */
const val AUTHOR_NAME = "Khakimov Allamurod"

fun stringsFor(language: AppLanguage): Strings = when (language) {
    AppLanguage.UZBEK -> UzbekStrings
    AppLanguage.RUSSIAN -> RussianStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

/** Til nomi har doim o'z tilida ko'rsatiladi. */
internal val nativeLanguageName: (AppLanguage) -> String = { language ->
    when (language) {
        AppLanguage.UZBEK -> "O‘zbekcha"
        AppLanguage.RUSSIAN -> "Русский"
        AppLanguage.ENGLISH -> "English"
    }
}

val LocalStrings = staticCompositionLocalOf<Strings> { UzbekStrings }
