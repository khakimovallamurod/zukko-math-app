package uz.matharena.designsystem.i18n

import uz.matharena.core.model.AppLanguage

internal object EnglishStrings : Strings {
    override val appName = "MathArena"
    override val continueAction = "Continue"
    override val back = "Back"
    override val retry = "Try again"
    override val loading = "Loading…"
    override val errorTitle = "Something went wrong"
    override val errorBody = "Don't worry, let's try once more."

    override val chooseLanguageTitle = "Choose a language"
    override val chooseGradeTitle = "Which grade are you in?"
    override val chooseGradeSubtitle = "Questions will match your grade"
    override fun gradeLabel(grade: Int) = "Grade $grade"
    override val gradeComingSoon = "Coming soon"
    override val nicknameTitle = "Your nickname"
    override val nicknameSubtitle = "Don't use your real name. Your nickname is shown in rankings."
    override val nicknameInvalid = "Use 3–20 Latin letters, digits or _"
    override val nicknameRegenerate = "Suggest another"
    override val startPlaying = "Let's go!"

    override fun level(level: Int) = "Level $level"
    override fun xpProgress(current: Long, total: Long) = "$current / $total XP"
    override val gamesTitle = "Games"
    override val quickMathTitle = "Quick Math"
    override val quickMathSubtitle = "Solve as many as you can in 60 seconds"
    override val settings = "Settings"
    override val unsyncedNote = "For now, results are stored only on this device"

    override val chooseTopicTitle = "Choose a topic"
    override val mixedTopic = "Mixed"
    override fun topicName(code: String) = when (code) {
        "g1.add20" -> "Adding within 20"
        "g1.sub20" -> "Subtracting within 20"
        "g2.add100" -> "Adding within 100"
        "g2.sub100" -> "Subtracting within 100"
        "g2.length" -> "Units of length"
        "g3.multiply" -> "Multiplication"
        "g3.divide" -> "Division"
        "g4.perimeter" -> "Perimeter"
        "g4.area" -> "Area"
        else -> mixedTopic
    }

    override val getReady = "Ready?"
    override fun streak(count: Int) = "Streak: $count"
    override val correct = "Correct!"
    override fun correctAnswerWas(answer: Int) = "Correct answer: $answer"
    override val exitGameTitle = "Leave the game?"
    override val exitGameBody = "This game's result won't be saved."
    override val exitGameConfirm = "Leave"
    override val exitGameCancel = "Keep playing"
    override val timeLeftDescription = "Time left"
    override val scoreDescription = "XP earned"
    override val questionUnknown = "?"
    override fun squarePerimeter(side: Int) = "A square has sides of $side cm. What is its perimeter in cm?"
    override fun rectanglePerimeter(length: Int, width: Int) =
        "A rectangle has sides of $length cm and $width cm. What is its perimeter in cm?"
    override fun rectangleSideFromPerimeter(perimeter: Int, side: Int) =
        "A rectangle's perimeter is $perimeter cm and one side is $side cm. How long is the other side in cm?"
    override fun squareArea(side: Int) = "A square has sides of $side cm. What is its area in cm²?"
    override fun rectangleArea(length: Int, width: Int) =
        "A rectangle has sides of $length cm and $width cm. What is its area in cm²?"
    override fun rectangleSideFromArea(area: Int, side: Int) =
        "A rectangle's area is $area cm² and one side is $side cm. How long is the other side in cm?"
    override val unitMeter = "m"
    override val unitDecimeter = "dm"
    override val unitCentimeter = "cm"
    override val encouragements = listOf("No worries, keep going!", "You'll get the next one!", "Mistakes help you learn!")

    override val timeUp = "Time's up!"
    override fun correctOutOf(correct: Int, total: Int) = "$correct / $total correct"
    override fun xpGained(xp: Int) = "+$xp XP"
    override fun coinsGained(coins: Int) = "+$coins coins"
    override fun bestStreak(count: Int) = "Best streak: $count"
    override val reviewMistakes = "Review mistakes"
    override val playAgain = "Play again"
    override val toHome = "Home"
    override val savedOnDevice = "Result saved on this device"
    override val saveFailed = "Couldn't save the result"
    override val noAnswers = "No answers this time. Good luck next time!"

    override val reviewTitle = "Mistake review"
    override fun yourAnswer(answer: Int) = "Your answer: $answer"
    override fun rightAnswer(answer: Int) = "Correct answer: $answer"
    override val solutionSteps = "Solution"
    override val noMistakes = "No mistakes at all! Great job!"

    override val language = "Language"
    override val theme = "Appearance"
    override val themeSystem = "System default"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val grade = "Grade"

    override val correctMark = "Correct"
    override val wrongMark = "Wrong"
    override val owlDescription = "Owl"
    override val coinsDescription = "Coins"
    override val avatarDescription = "Avatar"
    override val languageName: (AppLanguage) -> String = nativeLanguageName
}
