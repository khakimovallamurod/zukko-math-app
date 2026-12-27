package uz.matharena.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object LanguageRoute

@Serializable
data object OnboardingGradeRoute

@Serializable
data class NicknameRoute(val grade: Int)

@Serializable
data object HomeRoute

@Serializable
data object QuickMathTopicRoute

@Serializable
data class QuickMathRoute(val topicCode: String, val stageId: String? = null)

@Serializable
data object SettingsRoute

@Serializable
data object BadgesRoute

@Serializable
data object TestSetupRoute

/** Savollar soni belgilangan o'yinlar (Ko'prik, Ketma-ketlik, Tarozi, Boss, Test). */
@Serializable
data class SeriesRoute(
    val gameId: String,
    val topicCode: String? = null,
    val questionCount: Int,
    /** Yo'l xaritasi bosqichi: yulduzlar shu id bilan saqlanadi. */
    val stageId: String? = null,
)

@Serializable
data object ProfileRoute

/** [size] — SudokuSize nomi; `null` bo'lsa o'lcham tanlanadi. */
@Serializable
data class SudokuRoute(val size: String? = null, val stageId: String? = null)

@Serializable
data class TangramRoute(val level: Int? = null, val stageId: String? = null)

@Serializable
data object FreePlayRoute

@Serializable
data class StationRoute(val stationId: String)

@Serializable
data class LessonRoute(val stationId: String)

@Serializable
data object BrainRoute

@Serializable
data object AnzanRoute

@Serializable
data object DigitSpanRoute

@Serializable
data class GridMemoryRoute(val stageId: String? = null)

@Serializable
data object SchulteRoute

@Serializable
data object StroopRoute

/** [count] — masalalar soni; yo'l xaritasidan ochilsa [stageId] bilan. */
@Serializable
data class IqRoute(val count: Int = 8, val stageId: String? = null)

@Serializable
data object GrowthRoute

/** Kunlik miya mashqi: 1–4 — mashqlar, 5 — yakun. */
@Serializable
data class WorkoutRoute(val step: Int = 1)

@Serializable
data object TricksRoute

/** Tez hisoblash usuli darsi (yo'l xaritasidan tashqari). */
@Serializable
data class TrickLessonRoute(val topicCode: String)
