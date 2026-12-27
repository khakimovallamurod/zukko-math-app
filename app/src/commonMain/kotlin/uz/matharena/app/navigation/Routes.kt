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
