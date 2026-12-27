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

    override fun gameTitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathTitle
        "bridge" -> "Number Bridge"
        "sequence" -> "Sequences"
        "balance" -> "Balance Scale"
        "boss" -> "Boss Battle"
        "test" -> "Test"
        "pizza" -> "Fraction Pizza"
        "sudoku" -> "Mini Sudoku"
        "tangram" -> "Shape Master"
        "practice" -> stepPractice
        else -> gameId
    }
    override fun gameSubtitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathSubtitle
        "bridge" -> "Each correct answer adds a plank to the bridge"
        "sequence" -> "Find the pattern and the next number"
        "balance" -> "Keep the scale balanced"
        "boss" -> "15 questions, 3 lives. Beat the boss!"
        "test" -> "10, 20 or 30 questions, review at the end"
        "pizza" -> "Pick the slices for the order"
        "sudoku" -> "4×4, 6×6 or 9×9"
        "tangram" -> "Build a shape from 7 pieces"
        "practice" -> "Step by step across the map"
        else -> ""
    }
    override fun questionProgress(current: Int, total: Int) = "$current / $total"
    override fun livesLeft(lives: Int) = "Lives: $lives"
    override val bossHealth = "Boss strength"
    override val finished = "Finished!"
    override val bossWon = "Boss defeated!"
    override val bossLost = "The boss won this time. Try again!"
    override val testLengthTitle = "Number of questions"
    override fun testQuestions(count: Int) = "$count questions"
    override val startTest = "Start"
    override fun balanceQuestion(leftCount: Int, leftItem: String, rightCount: Int, rightItem: String, weight: Int) =
        "$leftCount ${enItem(leftItem, leftCount)} ${if (leftCount == 1) "weighs" else "weigh"} the same as $rightCount ${enItem(rightItem, rightCount)}. " +
            "One ${enItem(rightItem, 1)} weighs $weight g. How many grams does one ${enItem(leftItem, 1)} weigh?"
    private fun enItem(key: String, count: Int): String {
        val singular = when (key) {
            "apple" -> "apple"
            "pear" -> "pear"
            "orange" -> "orange"
            "peach" -> "peach"
            "lemon" -> "lemon"
            else -> key
        }
        return if (count == 1) singular else if (singular.endsWith("ch")) singular + "es" else singular + "s"
    }
    override fun spokenArithmetic(left: Int, operatorSymbol: String, right: Int): String {
        val op = when (operatorSymbol) {
            "+" -> "plus"
            "−" -> "minus"
            "×" -> "times"
            else -> "divided by"
        }
        return "What is $left $op $right?"
    }
    override fun spokenSequence(terms: List<Int>) = terms.joinToString(", ") + ". What comes next?"
    override val spokenUnknown = "how many"
    override val readAloud = "Read aloud"

    override val newBadge = "New badge!"
    override val dailyTaskCompleted = "Daily task done! +50 XP, +20 coins"
    override fun streakBonus(days: Int) = "$days-day streak! +150 XP, +50 coins"
    override val dailyTaskTitle = "Daily task"
    override fun dailyPlayGames(count: Int) = "Play $count games today"
    override fun dailyCorrectAnswers(count: Int) = "Give $count correct answers today"
    override fun dailyPlayGame(gameTitle: String) = "Play “$gameTitle” today"
    override val dailyTaskDoneLabel = "Done!"
    override fun streakDescription(days: Int) = "Streak: $days days"
    override val badgesTitle = "Badges"
    override fun badgeName(code: String) = when (code) {
        "first_step" -> "First Step"
        "lightning" -> "Lightning"
        "patient" -> "Patient"
        "logic_master" -> "Logic Master"
        "week_fire" -> "Week on Fire"
        "bridge_builder" -> "Bridge Builder"
        "boss_slayer" -> "Boss Slayer"
        "perfect_test" -> "Flawless"
        "hundred" -> "Hundred"
        "thousand" -> "Thousand"
        "combo_master" -> "Combo Master"
        "daily_ten" -> "Disciplined"
        "explorer" -> "Explorer"
        "hard_worker" -> "Challenge Lover"
        "scale_master" -> "Scale Master"
        "sequence_detective" -> "Detective"
        else -> code
    }
    override fun badgeCondition(code: String) = when (code) {
        "first_step" -> "Finish your first game"
        "lightning" -> "20 correct answers in 60 seconds in Quick Math"
        "patient" -> "30-day streak"
        "logic_master" -> "Solve 100 logic puzzles"
        "week_fire" -> "7-day streak"
        "bridge_builder" -> "Build the bridge with 10/10"
        "boss_slayer" -> "Win a boss battle"
        "perfect_test" -> "Finish a 20 or 30 question test with no mistakes"
        "hundred" -> "100 correct answers in total"
        "thousand" -> "1000 correct answers in total"
        "combo_master" -> "15 correct answers in a row in one game"
        "daily_ten" -> "Complete 10 daily tasks"
        "explorer" -> "Play every topic of your grade"
        "hard_worker" -> "50 correct answers to hard questions"
        "scale_master" -> "8/8 in Balance Scale"
        "sequence_detective" -> "8/8 in Sequences"
        else -> ""
    }
    override val badgeLocked = "Not unlocked yet"
    override val chooseAvatar = "Choose an avatar"
    override val voiceSetting = "Read questions aloud"
    override val voiceUnavailable = "This device has no voice for this language"
    override val enabled = "On"
    override val disabled = "Off"

    override val firstNameLabel = "First name"
    override val lastNameLabel = "Last name"
    override val optionalHint = "Optional. Stored only on this phone."
    override val nameInvalid = "Letters only, up to 30"
    override val ageTitle = "How old are you?"
    override fun ageLabel(age: Int) = "$age years"
    override val ageRequired = "Choose your age"
    override val personalPrivacyNote = "Your name and age are stored only on this phone and are never sent anywhere."
    override val profileTitle = "Profile"
    override val editProfile = "Edit"
    override val save = "Save"
    override val cancel = "Cancel"
    override val statsTitle = "My results"
    override val totalCorrectLabel = "Correct answers"
    override val gamesPlayedLabel = "Games played"
    override val notSet = "Not set"
    override val nicknameLabel = "Nickname"
    override val coinsLabel = "Coins"
    override val streakLabel = "Streak"

    override val chooseSize = "Choose a size"
    override val solved = "Solved!"
    override val erase = "Erase"
    override val generating = "Preparing the puzzle…"
    override fun elapsed(seconds: Long) = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    override val rotate = "Rotate"
    override val pieceDoesNotFit = "It doesn't fit here. Rotate it or pick another spot."
    override val tangramHint = "Pick a piece below, rotate it if needed, then tap the shape. Tap a placed piece to take it back."
    override fun tangramLevelName(id: String) = when (id) {
        "square" -> "Square"
        "mountain" -> "Mountain"
        "boat" -> "Boat"
        "fish" -> "Fish"
        "heart" -> "Heart"
        else -> id
    }
    override val nextLevel = "Next level"
    override val levelsTitle = "Levels"
    override fun pizzaOrder(numerator: Int, denominator: Int) = "Order: $numerator/$denominator of a pizza"
    override fun pizzaSelected(selected: Int, total: Int) = "Selected: $selected of $total slices"
    override val ready = "Done"
    override val adventureTitle = "Adventure"
    override fun worldName(index: Int) = listOf("Magic Forest", "High Mountains", "Blue Sea", "Outer Space").getOrElse(index) { "" }
    override val locked = "Locked"
    override val boss = "Boss"
    override fun difficultyName(index: Int) = listOf("Easy", "Medium", "Hard").getOrElse(index) { "" }

    override val roadmapTitle = "Path map"
    override val todayPath = "Today's path"
    override val todayNew = "New"
    override val todayReview = "Review"
    override val stepLearn = "Learn"
    override val stepPractice = "Practice"
    override val stepGame = "Play"
    override val stepLockedHint = "Finish the previous step first"
    override val lessonNext = "Next"
    override val lessonDone = "I'm ready to practise!"
    override val chest = "Treasure chest"
    override val chestOpen = "Open"
    override fun chestReward(coins: Int) = "The chest had $coins coins!"
    override val worldLocked = "This world opens after you beat the previous world's boss"
    override val freePlay = "Free play"
    override val nameRequired = "Write your name"
    override val allDoneToday = "All stations done. Great!"
}
