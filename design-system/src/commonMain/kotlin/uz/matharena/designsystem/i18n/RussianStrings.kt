package uz.matharena.designsystem.i18n

import uz.matharena.core.model.AppLanguage

internal object RussianStrings : Strings {
    override val appName = "MathArena"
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
}
