package uz.matharena.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import uz.matharena.app.badges.BadgesScreen
import uz.matharena.app.home.HomeScreen
import uz.matharena.app.navigation.AdventureRoute
import uz.matharena.app.navigation.BadgesRoute
import uz.matharena.app.navigation.SudokuRoute
import uz.matharena.app.navigation.TangramRoute
import uz.matharena.app.navigation.ProfileRoute
import uz.matharena.app.profile.ProfileScreen
import uz.matharena.app.navigation.SeriesRoute
import uz.matharena.app.navigation.TestSetupRoute
import uz.matharena.app.navigation.HomeRoute
import uz.matharena.app.navigation.LanguageRoute
import uz.matharena.app.navigation.NicknameRoute
import uz.matharena.app.navigation.OnboardingGradeRoute
import uz.matharena.app.navigation.QuickMathRoute
import uz.matharena.app.navigation.QuickMathTopicRoute
import uz.matharena.app.navigation.SettingsRoute
import uz.matharena.app.navigation.SplashRoute
import uz.matharena.app.onboarding.GradeScreen
import uz.matharena.app.onboarding.LanguageScreen
import uz.matharena.app.onboarding.NicknameScreen
import uz.matharena.app.root.AppIntent
import uz.matharena.app.root.AppState
import uz.matharena.app.root.AppViewModel
import uz.matharena.app.settings.SettingsScreen
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.profile.Profile
import uz.matharena.core.speech.Speaker
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.LocalSpeech
import uz.matharena.designsystem.components.SpeechSettings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.designsystem.theme.MathArenaTheme
import uz.matharena.games.quickmath.QuickMathScreen
import uz.matharena.games.adventure.AdventureNode
import uz.matharena.games.adventure.AdventureScreen
import uz.matharena.games.quickmath.QuickMathTopicScreen
import uz.matharena.games.sudoku.SudokuScreen
import uz.matharena.games.tangram.TangramScreen
import uz.matharena.games.series.SeriesKind
import uz.matharena.games.series.SeriesScreen
import uz.matharena.games.series.TestSetupScreen
import uz.matharena.rewards.GameIds

@Composable
fun App() {
    val appViewModel = koinViewModel<AppViewModel>()
    val appState by appViewModel.state.collectAsStateWithLifecycle()
    val profile = (appState as? AppState.Ready)?.profile
    val language = profile?.language ?: (appState as? AppState.NeedsOnboarding)?.language ?: AppLanguage.UZBEK

    MathArenaTheme(
        themeMode = profile?.themeMode ?: ThemeMode.SYSTEM,
        language = language,
        largeMode = profile?.grade?.isPrimary ?: true,
    ) {
        val speech = SpeechSettings(
            speaker = getKoin().getOrNull<Speaker>(),
            language = language,
            autoRead = profile != null && profile.voiceEnabled && profile.grade.isPrimary,
        )
        CompositionLocalProvider(LocalSpeech provides speech) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(Modifier.safeDrawingPadding()) {
                    AppNavHost(appState, language, onIntent = appViewModel::onIntent)
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(appState: AppState, language: AppLanguage, onIntent: (AppIntent) -> Unit) {
    val navController = rememberNavController()
    val retry = { onIntent(AppIntent.Retry) }
    NavHost(navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashContent(appState, navController, onRetry = retry)
        }
        composable<LanguageRoute> {
            LanguageScreen(onLanguageSelected = {
                onIntent(AppIntent.OnboardingLanguageChosen(it))
                navController.navigate(OnboardingGradeRoute)
            })
        }
        composable<OnboardingGradeRoute> {
            GradeScreen(
                selected = null,
                onGradeSelected = { navController.navigate(NicknameRoute(it.value)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<NicknameRoute> { entry ->
            val route = entry.toRoute<NicknameRoute>()
            NicknameScreen(
                viewModel = koinViewModel { parametersOf(route.grade) },
                language = language,
                onProfileCreated = {
                    navController.navigate(HomeRoute) { popUpTo<LanguageRoute> { inclusive = true } }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<HomeRoute> {
            WithProfile(appState, retry) { profile ->
                HomeScreen(
                    profile = profile,
                    viewModel = koinViewModel(),
                    onGame = { gameId -> navController.navigate(routeForGame(gameId)) },
                    onBadges = { navController.navigate(BadgesRoute) },
                    onProfile = { navController.navigate(ProfileRoute) },
                    onSettings = { navController.navigate(SettingsRoute) },
                )
            }
        }
        composable<ProfileRoute> {
            WithProfile(appState, retry) { profile ->
                ProfileScreen(
                    profile = profile,
                    viewModel = koinViewModel(),
                    onBadges = { navController.navigate(BadgesRoute) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<BadgesRoute> {
            val repository = koinInject<PracticeRepository>()
            val progress = remember(repository) { repository.observeProgress() }
            BadgesScreen(progress, onBack = { navController.popBackStack() })
        }
        composable<TestSetupRoute> {
            WithProfile(appState, retry) { profile ->
                TestSetupScreen(
                    grade = profile.grade,
                    onStart = { topic, count -> navController.navigate(SeriesRoute(GameIds.TEST, topic, count)) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<SudokuRoute> {
            WithProfile(appState, retry) { profile ->
                SudokuScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value) },
                    onExit = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }
        }
        composable<TangramRoute> {
            WithProfile(appState, retry) { profile ->
                TangramScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value) },
                    onExit = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }
        }
        composable<AdventureRoute> {
            WithProfile(appState, retry) { profile ->
                AdventureScreen(
                    grade = profile.grade,
                    viewModel = koinViewModel(),
                    onPlay = { node -> navController.navigate(routeForNode(node)) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<SeriesRoute> { entry ->
            val route = entry.toRoute<SeriesRoute>()
            WithProfile(appState, retry) { profile ->
                SeriesScreen(
                    viewModel = koinViewModel {
                        parametersOf(route.gameId, profile.grade.value, route.topicCode, route.questionCount, route.stageId, route.difficulty)
                    },
                    onExit = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }
        }
        composable<QuickMathTopicRoute> {
            WithProfile(appState, retry) { profile ->
                QuickMathTopicScreen(
                    grade = profile.grade,
                    onTopicSelected = { navController.navigate(QuickMathRoute(it)) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<QuickMathRoute> { entry ->
            val route = entry.toRoute<QuickMathRoute>()
            WithProfile(appState, retry) { profile ->
                QuickMathScreen(
                    viewModel = koinViewModel { parametersOf(route.topicCode, profile.grade.value) },
                    onExit = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }
        }
        composable<SettingsRoute> {
            WithProfile(appState, retry) { profile ->
                SettingsScreen(profile, viewModel = koinViewModel(), onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun routeForNode(node: AdventureNode): SeriesRoute =
    if (node.isBoss) {
        SeriesRoute(GameIds.BOSS, questionCount = SeriesKind.BOSS.defaultQuestionCount, stageId = node.id)
    } else {
        SeriesRoute(
            GameIds.ADVENTURE,
            topicCode = node.topicCode,
            questionCount = SeriesKind.ADVENTURE.defaultQuestionCount,
            stageId = node.id,
            difficulty = node.difficulty.name,
        )
    }

private fun routeForGame(gameId: String): Any = when (gameId) {
    GameIds.QUICK_MATH -> QuickMathTopicRoute
    GameIds.TEST -> TestSetupRoute
    GameIds.SUDOKU -> SudokuRoute
    GameIds.TANGRAM -> TangramRoute
    GameIds.ADVENTURE -> AdventureRoute
    else -> {
        val kind = requireNotNull(SeriesKind.fromGameId(gameId)) { "Noma'lum o'yin: $gameId" }
        SeriesRoute(gameId, topicCode = null, questionCount = kind.defaultQuestionCount)
    }
}

@Composable
private fun SplashContent(appState: AppState, navController: NavHostController, onRetry: () -> Unit) {
    LaunchedEffect(appState is AppState.Ready, appState is AppState.NeedsOnboarding) {
        when (appState) {
            is AppState.Ready -> navController.navigate(HomeRoute) { popUpTo<SplashRoute> { inclusive = true } }
            is AppState.NeedsOnboarding -> navController.navigate(LanguageRoute) { popUpTo<SplashRoute> { inclusive = true } }
            else -> Unit
        }
    }
    if (appState is AppState.LoadFailed) {
        ErrorView(onRetry)
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(Images.appIcon, contentDescription = MathArena.strings.appName, modifier = Modifier.size(160.dp))
        }
    }
}

@Composable
private fun WithProfile(appState: AppState, onRetry: () -> Unit, content: @Composable (Profile) -> Unit) {
    when (appState) {
        is AppState.Ready -> content(appState.profile)
        AppState.LoadFailed -> ErrorView(onRetry)
        else -> LoadingView()
    }
}
