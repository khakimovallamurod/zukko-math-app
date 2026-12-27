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
data class QuickMathRoute(val topicCode: String)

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
    /** Sarguzasht tuguni id va belgilangan qiyinlik (Difficulty nomi). */
    val stageId: String? = null,
    val difficulty: String? = null,
)

@Serializable
data object ProfileRoute

@Serializable
data object SudokuRoute

@Serializable
data object TangramRoute

@Serializable
data object AdventureRoute
