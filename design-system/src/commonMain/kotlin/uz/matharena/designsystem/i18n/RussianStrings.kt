package uz.matharena.designsystem.i18n

import uz.matharena.core.model.AppLanguage

internal object RussianStrings : Strings {
    override val appName = "Zukko Математика"
    override val continueAction = "Продолжить"
    override val back = "Назад"
    override val retry = "Повторить"
    override val loading = "Загрузка…"
    override val errorTitle = "Что-то пошло не так"
    override val errorBody = "Не переживай, попробуем ещё раз."

    override val chooseLanguageTitle = "Выберите язык"
    override val chooseGradeTitle = "В каком ты классе?"
    override val chooseGradeSubtitle = "Задания подстроятся под твой класс"
    override fun gradeLabel(grade: Int) = "$grade класс"
    override val gradeComingSoon = "Скоро"
    override val nicknameTitle = "Твой ник"
    override val nicknameSubtitle = "Не пиши настоящее имя. Ник виден в рейтинге."
    override val nicknameInvalid = "3–20 латинских букв, цифр или _"
    override val nicknameRegenerate = "Предложить другой"
    override val startPlaying = "Начинаем!"

    override fun level(level: Int) = "Уровень $level"
    override fun xpProgress(current: Long, total: Long) = "$current / $total XP"
    override val gamesTitle = "Игры"
    override val quickMathTitle = "Быстрый счёт"
    override val quickMathSubtitle = "Реши как можно больше примеров за 60 секунд"
    override val settings = "Настройки"
    override val unsyncedNote = "Пока результаты хранятся только на этом устройстве"

    override val chooseTopicTitle = "Выбери тему"
    override val mixedTopic = "Вперемешку"
    override fun topicName(code: String) = when (code) {
        "g1.add20" -> "Сложение в пределах 20"
        "g1.sub20" -> "Вычитание в пределах 20"
        "g2.add100" -> "Сложение в пределах 100"
        "g2.sub100" -> "Вычитание в пределах 100"
        "g2.length" -> "Единицы длины"
        "g3.multiply" -> "Умножение"
        "g3.divide" -> "Деление"
        "g4.perimeter" -> "Периметр"
        "g4.area" -> "Площадь"
        "trick.make10" -> "Дополнение до 10"
        "trick.round" -> "Округление"
        "trick.x5" -> "Умножение на 5"
        "trick.x9" -> "Умножение на 9"
        "trick.x11" -> "Умножение на 11"
        "trick.sq5" -> "Квадрат числа на 5"
        else -> mixedTopic
    }

    override val getReady = "Готов?"
    override fun streak(count: Int) = "Подряд: $count"
    override val correct = "Верно!"
    override fun correctAnswerWas(answer: Int) = "Правильный ответ: $answer"
    override val exitGameTitle = "Выйти из игры?"
    override val exitGameBody = "Результат этой игры не сохранится."
    override val exitGameConfirm = "Выйти"
    override val exitGameCancel = "Продолжить"
    override val timeLeftDescription = "Осталось времени"
    override val scoreDescription = "Набрано XP"
    override val questionUnknown = "?"
    override fun squarePerimeter(side: Int) = "Сторона квадрата $side см. Чему равен его периметр в см?"
    override fun rectanglePerimeter(length: Int, width: Int) =
        "Стороны прямоугольника $length см и $width см. Чему равен его периметр в см?"
    override fun rectangleSideFromPerimeter(perimeter: Int, side: Int) =
        "Периметр прямоугольника $perimeter см, одна сторона $side см. Чему равна другая сторона в см?"
    override fun squareArea(side: Int) = "Сторона квадрата $side см. Чему равна его площадь в см²?"
    override fun rectangleArea(length: Int, width: Int) =
        "Стороны прямоугольника $length см и $width см. Чему равна его площадь в см²?"
    override fun rectangleSideFromArea(area: Int, side: Int) =
        "Площадь прямоугольника $area см², одна сторона $side см. Чему равна другая сторона в см?"
    override val unitMeter = "м"
    override val unitDecimeter = "дм"
    override val unitCentimeter = "см"
    override val encouragements = listOf("Ничего страшного, продолжай!", "Следующий точно решишь!", "Ошибки помогают учиться!")

    override val timeUp = "Время вышло!"
    override fun correctOutOf(correct: Int, total: Int) = "$correct из $total верно"
    override fun xpGained(xp: Int) = "+$xp XP"
    override fun coinsGained(coins: Int) = "+$coins монет"
    override fun bestStreak(count: Int) = "Лучшая серия: $count"
    override val reviewMistakes = "Разобрать ошибки"
    override val playAgain = "Играть ещё"
    override val toHome = "На главную"
    override val savedOnDevice = "Результат сохранён на устройстве"
    override val saveFailed = "Не удалось сохранить результат"
    override val noAnswers = "В этот раз ответов не было. Удачи в следующий раз!"

    override val reviewTitle = "Разбор ошибок"
    override fun yourAnswer(answer: Int) = "Твой ответ: $answer"
    override fun rightAnswer(answer: Int) = "Правильный ответ: $answer"
    override val solutionSteps = "Решение"
    override val noMistakes = "Ни одной ошибки! Отлично!"

    override val language = "Язык"
    override val theme = "Оформление"
    override val themeSystem = "Как в системе"
    override val themeLight = "Светлое"
    override val themeDark = "Тёмное"
    override val grade = "Класс"

    override val correctMark = "Верно"
    override val wrongMark = "Неверно"
    override val owlDescription = "Сова"
    override val coinsDescription = "Монеты"
    override val avatarDescription = "Аватар"
    override val languageName: (AppLanguage) -> String = nativeLanguageName

    override fun gameTitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathTitle
        "bridge" -> "Мост из чисел"
        "sequence" -> "Последовательность"
        "balance" -> "Весы"
        "boss" -> "Битва с боссом"
        "test" -> "Тест"
        "pizza" -> "Пицца из дробей"
        "sudoku" -> "Мини-судоку"
        "tangram" -> "Мастер фигур"
        "practice" -> stepPractice
        "anzan" -> "Устный счёт"
        "digit_span" -> "Цепочка цифр"
        "grid_memory" -> "Вспыхнувшие клетки"
        "tricks" -> "Приёмы быстрого счёта"
        "brain" -> "Тренировка ума"
        "schulte" -> "Таблица Шульте"
        "stroop" -> "Цвет и слово"
        "iq" -> "Логические задачи"
        "workout" -> "Тренировка ума на сегодня"
        "growth" -> "Мой рост"
        else -> gameId
    }
    override fun gameSubtitle(gameId: String) = when (gameId) {
        "quick_math" -> quickMathSubtitle
        "bridge" -> "Каждый верный ответ добавляет доску в мост"
        "sequence" -> "Найди закономерность и следующее число"
        "balance" -> "Удержи весы в равновесии"
        "boss" -> "15 вопросов, 3 жизни. Победи босса!"
        "test" -> "10, 20 или 30 вопросов, разбор в конце"
        "pizza" -> "Выбери куски по заказу"
        "sudoku" -> "4×4, 6×6 или 9×9"
        "tangram" -> "Собери фигуру из 7 частей"
        "practice" -> "Шаг за шагом по карте"
        "anzan" -> "Складывай числа в уме"
        "digit_span" -> "Запомни цифры и набери"
        "grid_memory" -> "Запомни вспыхнувшие клетки"
        "tricks" -> "Лёгкие способы считать"
        "brain" -> "Счёт, память и внимание"
        "schulte" -> "Быстро находи числа по порядку"
        "stroop" -> "Выбери цвет слова"
        "iq" -> "Найди закономерность"
        "workout" -> "4 части, 5–7 минут"
        "growth" -> "Рекорды и график за 30 дней"
        else -> ""
    }
    override fun questionProgress(current: Int, total: Int) = "$current / $total"
    override fun livesLeft(lives: Int) = "Жизни: $lives"
    override val bossHealth = "Сила босса"
    override val finished = "Готово!"
    override val bossWon = "Босс побеждён!"
    override val bossLost = "В этот раз победил босс. Попробуй ещё!"
    override val testLengthTitle = "Количество вопросов"
    override fun testQuestions(count: Int) = "$count вопросов"
    override val startTest = "Начать"
    override fun balanceQuestion(leftCount: Int, leftItem: String, rightCount: Int, rightItem: String, weight: Int) =
        "${ruCount(leftCount, leftItem)} ${if (leftCount % 10 == 1 && leftCount % 100 != 11) "весит" else "весят"} столько же, сколько ${ruCount(rightCount, rightItem)}. " +
            "${ruOne(rightItem)} весит $weight г. Сколько граммов весит ${ruOne(leftItem).replaceFirstChar { it.lowercase() }}?"
    private fun ruForms(key: String): Triple<String, String, String> = when (key) {
        "apple" -> Triple("яблоко", "яблока", "яблок")
        "pear" -> Triple("груша", "груши", "груш")
        "orange" -> Triple("апельсин", "апельсина", "апельсинов")
        "peach" -> Triple("персик", "персика", "персиков")
        "lemon" -> Triple("лимон", "лимона", "лимонов")
        else -> Triple(key, key, key)
    }
    private fun ruCount(n: Int, key: String): String {
        val (one, few, many) = ruForms(key)
        val form = when {
            n % 100 in 11..14 -> many
            n % 10 == 1 -> one
            n % 10 in 2..4 -> few
            else -> many
        }
        return "$n $form"
    }
    private fun ruOne(key: String) = when (key) {
        "apple" -> "Одно "
        "pear" -> "Одна "
        else -> "Один "
    } + ruForms(key).first
    override fun spokenArithmetic(left: Int, operatorSymbol: String, right: Int): String {
        val op = when (operatorSymbol) {
            "+" -> "плюс"
            "−" -> "минус"
            "×" -> "умножить на"
            else -> "разделить на"
        }
        return "$left $op $right, сколько будет?"
    }
    override fun spokenSequence(terms: List<Int>) = terms.joinToString(", ") + ". Какое число следующее?"
    override val spokenUnknown = "сколько"
    override val readAloud = "Прочитать вслух"

    override val newBadge = "Новый значок!"
    override val dailyTaskCompleted = "Задание дня выполнено! +50 XP, +20 монет"
    override fun streakBonus(days: Int) = "Серия $days дней! +150 XP, +50 монет"
    override val dailyTaskTitle = "Задание дня"
    override fun dailyPlayGames(count: Int) = "Сыграй сегодня $count игры"
    override fun dailyCorrectAnswers(count: Int) = "Дай сегодня $count верных ответов"
    override fun dailyPlayGame(gameTitle: String) = "Сыграй сегодня в «$gameTitle»"
    override val dailyTaskDoneLabel = "Выполнено!"
    override fun streakDescription(days: Int) = "Серия: $days дн."
    override val badgesTitle = "Значки"
    override fun badgeName(code: String) = when (code) {
        "first_step" -> "Первый шаг"
        "lightning" -> "Молния"
        "patient" -> "Терпеливый"
        "logic_master" -> "Мастер логики"
        "week_fire" -> "Огненная неделя"
        "bridge_builder" -> "Строитель мостов"
        "boss_slayer" -> "Победитель босса"
        "perfect_test" -> "Без ошибок"
        "hundred" -> "Сотня"
        "thousand" -> "Тысяча"
        "combo_master" -> "Мастер серий"
        "daily_ten" -> "Дисциплина"
        "explorer" -> "Исследователь"
        "hard_worker" -> "Любитель трудностей"
        "scale_master" -> "Мастер весов"
        "sequence_detective" -> "Сыщик"
        else -> code
    }
    override fun badgeCondition(code: String) = when (code) {
        "first_step" -> "Заверши первую игру"
        "lightning" -> "20 верных ответов за 60 секунд в «Быстром счёте»"
        "patient" -> "Серия 30 дней"
        "logic_master" -> "Реши 100 логических задач"
        "week_fire" -> "Серия 7 дней"
        "bridge_builder" -> "Построй мост на 10/10"
        "boss_slayer" -> "Победи в битве с боссом"
        "perfect_test" -> "Реши тест на 20 или 30 вопросов без ошибок"
        "hundred" -> "Всего 100 верных ответов"
        "thousand" -> "Всего 1000 верных ответов"
        "combo_master" -> "15 верных ответов подряд в одной игре"
        "daily_ten" -> "Выполни 10 заданий дня"
        "explorer" -> "Сыграй в каждой теме своего класса"
        "hard_worker" -> "50 верных ответов на трудные вопросы"
        "scale_master" -> "8/8 в «Весах»"
        "sequence_detective" -> "8/8 в «Последовательности»"
        else -> ""
    }
    override val badgeLocked = "Ещё не открыт"
    override val chooseAvatar = "Выбери аватар"
    override val voiceSetting = "Читать вопросы вслух"
    override val voiceUnavailable = "На этом устройстве нет голоса для этого языка"
    override val enabled = "Включено"
    override val disabled = "Выключено"

    override val firstNameLabel = "Имя"
    override val lastNameLabel = "Фамилия"
    override val optionalHint = "Необязательно. Хранится только на этом телефоне."
    override val nameInvalid = "Только буквы, до 30 символов"
    override val ageTitle = "Сколько тебе лет?"
    override fun ageLabel(age: Int) = "$age " + when {
        age % 100 in 11..14 -> "лет"
        age % 10 == 1 -> "год"
        age % 10 in 2..4 -> "года"
        else -> "лет"
    }
    override val ageRequired = "Выбери свой возраст"
    override val personalPrivacyNote = "Имя, фамилия и возраст хранятся только на этом телефоне и никуда не отправляются."
    override val profileTitle = "Профиль"
    override val editProfile = "Изменить"
    override val save = "Сохранить"
    override val cancel = "Отмена"
    override val statsTitle = "Мои результаты"
    override val totalCorrectLabel = "Верных ответов"
    override val gamesPlayedLabel = "Сыграно игр"
    override val notSet = "Не указано"
    override val nicknameLabel = "Ник"
    override val coinsLabel = "Монеты"
    override val streakLabel = "Серия"

    override val chooseSize = "Выбери размер"
    override val solved = "Решено!"
    override val erase = "Стереть"
    override val generating = "Готовим головоломку…"
    override fun elapsed(seconds: Long) = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    override val rotate = "Повернуть"
    override val pieceDoesNotFit = "Сюда не помещается. Поверни или выбери другое место."
    override val tangramHint = "Выбери часть внизу, при необходимости поверни и нажми на фигуру. Нажми на поставленную часть, чтобы убрать её."
    override fun tangramLevelName(id: String) = when (id) {
        "square" -> "Квадрат"
        "mountain" -> "Гора"
        "boat" -> "Лодка"
        "fish" -> "Рыба"
        "heart" -> "Сердце"
        else -> id
    }
    override val nextLevel = "Следующий уровень"
    override val levelsTitle = "Уровни"
    override fun pizzaOrder(numerator: Int, denominator: Int) = "Заказ: $numerator/$denominator пиццы"
    override fun pizzaSelected(selected: Int, total: Int) = "Выбрано: $selected из $total кусков"
    override val ready = "Готово"
    override val adventureTitle = "Приключение"
    override fun worldName(index: Int) = listOf("Волшебный лес", "Высокие горы", "Синее море", "Космос").getOrElse(index) { "" }
    override val locked = "Закрыто"
    override val boss = "Босс"
    override fun difficultyName(index: Int) = listOf("Легко", "Средне", "Трудно").getOrElse(index) { "" }

    override val roadmapTitle = "Карта пути"
    override val todayPath = "Путь на сегодня"
    override val todayNew = "Новое"
    override val todayReview = "Повторение"
    override val stepLearn = "Узнай"
    override val stepPractice = "Тренировка"
    override val stepGame = "Игра"
    override val stepLockedHint = "Сначала выполни предыдущий шаг"
    override val lessonNext = "Дальше"
    override val lessonDone = "Я готов к тренировке!"
    override val chest = "Сундук с сокровищами"
    override val chestOpen = "Открыть"
    override fun chestReward(coins: Int) = "В сундуке $coins монет!"
    override val worldLocked = "Этот мир откроется после победы над боссом предыдущего"
    override val freePlay = "Свободная игра"
    override val nameRequired = "Напиши своё имя"
    override val allDoneToday = "Все станции пройдены. Отлично!"
    override val brainTitle = "Тренировка ума"
    override val brainSubtitle = "Развивай счёт, память и внимание"
    override val brainStart = "Начать"
    override fun brainLevel(level: Int) = "Уровень $level"
    override fun brainRecord(value: String) = "Рекорд: $value"
    override val brainNoRecord = "Рекорда пока нет"
    override val brainWatch = "Смотри внимательно!"
    override val brainYourAnswer = "Твой ответ"
    override val brainCheck = "Проверить"
    override val brainNext = "Дальше"
    override val brainWrong = "В этот раз не вышло. В следующий раз получится!"
    override val brainSolution = "Решение"
    override val brainNewRecord = "Новый рекорд!"
    override fun brainResultLevel(level: Int) = "Твой результат: уровень $level"
    override fun brainResultDigits(count: Int) = "Твой результат: цифр — $count"
    override val brainNoResult = "В этот раз уровень не пройден. Попробуй ещё!"
    override val anzanIntro = "Числа появляются по одному. Складывай их в уме. Число с минусом вычитай. В конце напиши результат."
    override val spanIntro = "Цифры появляются по одной. Запомни их и набери. Каждый раз цепочка становится длиннее."
    override val spanForward = "В том же порядке"
    override val spanBackward = "В обратном порядке"
    override val spanBackwardHint = "Набирай начиная с последней"
    override fun spanDigits(count: Int) = "Цифр: $count"
    override fun spanTypeDigits(count: Int) = "Набери цифры ($count)"
    override val gridIntro = "Некоторые клетки на миг вспыхнут. Запомни их и нажми."
    override fun gridTapCells(count: Int) = "Нажми клетки ($count)"
    override fun gridCell(row: Int, column: Int, lit: Boolean) = "Ряд $row, столбец $column" + if (lit) ", вспыхнула" else ""
    override val tricksIntro = "Сначала изучи приём, потом потренируйся."
    override val reduceMotionSetting = "Уменьшить движение"
    override fun brainSeconds(tenths: Int) = "${tenths / 10},${tenths % 10} с"
    override fun brainResultScore(score: Int) = "Твой результат: $score очков"
    override fun brainResultTime(time: String) = "Твой результат: $time"
    override val schulteIntro = "Нажимай числа по порядку, начиная с 1. Чем быстрее, тем лучше."
    override fun schulteFind(number: Int) = "Найди: $number"
    override fun schulteCell(number: Int) = "Число $number"
    override val stroopIntro = "Выбери, каким цветом написано слово. Не слово, а цвет! 45 секунд."
    override fun stroopScore(score: Int) = "Очки: $score"
    override fun inkName(index: Int) = listOf("КРАСНЫЙ", "СИНИЙ", "ЗЕЛЁНЫЙ", "ЖЁЛТЫЙ")[index]
    override val iqIntro = "В каждой задаче найди правило и выбери верный ответ."
    override fun iqPrompt(kind: Int) = listOf(
        "Какая картинка подходит в пустую клетку?",
        "Что здесь лишнее?",
        "Какая фигура — это повёрнутая исходная? Не зеркальная!",
        "Как A изменилась в B, так же меняется C. Что вместо «?»",
    )[kind]
    override fun figureDescription(shape: Int, color: Int, count: Int) =
        "$count × " + listOf("красный", "синий", "зелёный", "оранжевый", "фиолетовый")[color] + " " +
            listOf("круг", "квадрат", "треугольник", "ромб", "звезда")[shape]
    override fun iqOption(number: Int) = "Вариант $number"
    override val workoutIntro = "Каждый день 4 коротких упражнения: счёт, память, внимание и логика."
    override fun workoutStep(step: Int, total: Int) = "Упражнение $step / $total"
    override val workoutNextExercise = "Следующее упражнение"
    override val workoutDone = "Тренировка на сегодня выполнена! Молодец!"
    override val workoutDoneToday = "Сегодня выполнено ✓"
    override fun workoutDays(days: Int) = "Дней тренировок: $days"
    override val growthEmpty = "Пока нет результатов. Потренируйся, и здесь появится график."
    override val growthLast30 = "Последние 30 дней"
    override val growthLowerBetter = "Меньше время — лучше"
    override fun growthLatest(value: String) = "Последний: $value"
    override fun stationsDone(done: Int, total: Int) = "Станции: $done / $total"
    override val openMap = "Открыть карту"
    override val seeAll = "Все →"
    override val soundSetting = "Звуки"
    override val musicSetting = "Фоновая музыка"
    override val aboutTitle = "Автор приложения"
    override val aboutAuthorLabel = "Автор"
    override val aboutText = "Приложение для детей и молодёжи, развивающее устный счёт, память, внимание и логику. Работает без интернета, все данные хранятся только на этом телефоне."
    override val copyrightNotice = "© 2026 $AUTHOR_NAME. Все права защищены."
}
