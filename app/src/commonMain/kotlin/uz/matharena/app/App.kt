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
import uz.matharena.app.home.FreePlayScreen
import uz.matharena.app.home.HomeHeader
import uz.matharena.app.home.HomeViewModel
import uz.matharena.app.navigation.AnzanRoute
import uz.matharena.app.navigation.BrainRoute
import uz.matharena.app.navigation.DigitSpanRoute
import uz.matharena.app.navigation.FreePlayRoute
import uz.matharena.app.navigation.GridMemoryRoute
import uz.matharena.app.navigation.TrickLessonRoute
import uz.matharena.app.navigation.TricksRoute
import uz.matharena.app.navigation.LessonRoute
import uz.matharena.app.navigation.StationRoute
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
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.speech.Speaker
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.LocalSpeech
import uz.matharena.designsystem.components.SpeechSettings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.designsystem.theme.MathArenaTheme
import uz.matharena.games.brain.AnzanScreen
import uz.matharena.games.brain.BrainScreen
import uz.matharena.games.brain.DigitSpanScreen
import uz.matharena.games.brain.GridMemoryScreen
import uz.matharena.games.brain.TricksScreen
import uz.matharena.games.quickmath.QuickMathScreen
import uz.matharena.games.roadmap.LessonScreen
import uz.matharena.games.roadmap.LogicGame
import uz.matharena.games.roadmap.Roadmap
import uz.matharena.games.roadmap.RoadmapIntent
import uz.matharena.games.roadmap.RoadmapScreen
import uz.matharena.games.roadmap.RoadmapViewModel
import uz.matharena.games.roadmap.Station
import uz.matharena.games.roadmap.StationScreen
import uz.matharena.games.roadmap.TopicGame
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
                val homeViewModel = koinViewModel<HomeViewModel>()
                RoadmapScreen(
                    grade = profile.grade,
                    viewModel = koinViewModel { parametersOf(profile.grade.value) },
                    header = {
                        HomeHeader(
                            profile = profile,
                            viewModel = homeViewModel,
                            onProfile = { navController.navigate(ProfileRoute) },
                            onSettings = { navController.navigate(SettingsRoute) },
                        )
                    },
                    onStation = { station -> navController.navigate(routeForStation(station)) },
                    onFreePlay = { navController.navigate(FreePlayRoute) },
                    onBrain = { navController.navigate(BrainRoute) },
                )
            }
        }
        composable<FreePlayRoute> {
            FreePlayScreen(
                onGame = { gameId -> navController.navigate(routeForGame(gameId)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<BrainRoute> {
            val repository = koinInject<SkillRepository>()
            val records = remember(repository) { repository.observeBest() }
            BrainScreen(
                records = records,
                onOpen = { gameId -> navController.navigate(routeForGame(gameId)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<AnzanRoute> {
            WithProfile(appState, retry) { profile ->
                AnzanScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.popBackStack() })
            }
        }
        composable<DigitSpanRoute> {
            WithProfile(appState, retry) { profile ->
                DigitSpanScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.popBackStack() })
            }
        }
        composable<GridMemoryRoute> {
            WithProfile(appState, retry) { profile ->
                GridMemoryScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.popBackStack() })
            }
        }
        composable<TricksRoute> {
            WithProfile(appState, retry) { profile ->
                TricksScreen(
                    grade = profile.grade,
                    onLearn = { code -> navController.navigate(TrickLessonRoute(code)) },
                    onPractice = { code ->
                        navController.navigate(SeriesRoute(GameIds.PRACTICE, code, SeriesKind.PRACTICE.defaultQuestionCount))
                    },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable<TrickLessonRoute> { entry ->
            val route = entry.toRoute<TrickLessonRoute>()
            LessonScreen(
                topicCode = route.topicCode,
                onDone = {
                    navController.navigate(SeriesRoute(GameIds.PRACTICE, route.topicCode, SeriesKind.PRACTICE.defaultQuestionCount)) {
                        popUpTo<TrickLessonRoute> { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<StationRoute> { entry ->
            val route = entry.toRoute<StationRoute>()
            val station = Roadmap.station(route.stationId) as? Station.Topic
            WithProfile(appState, retry) { profile ->
                if (station == null) {
                    ErrorView(onRetry = { navController.popBackStack() })
                } else {
                    StationScreen(
                        station = station,
                        viewModel = koinViewModel { parametersOf(profile.grade.value) },
                        onLearn = { navController.navigate(LessonRoute(station.id)) },
                        onPractice = {
                            navController.navigate(
                                SeriesRoute(GameIds.PRACTICE, station.topicCode, SeriesKind.PRACTICE.defaultQuestionCount, station.practiceKey),
                            )
                        },
                        onGame = {
                            navController.navigate(
                                when (station.game) {
                                    TopicGame.BRIDGE ->
                                        SeriesRoute(GameIds.BRIDGE, station.topicCode, SeriesKind.BRIDGE.defaultQuestionCount, station.gameKey)
                                    TopicGame.QUICK_MATH -> QuickMathRoute(station.topicCode, station.gameKey)
                                },
                            )
                        },
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
        composable<LessonRoute> { entry ->
            val route = entry.toRoute<LessonRoute>()
            val station = Roadmap.station(route.stationId) as? Station.Topic
            WithProfile(appState, retry) { profile ->
                val roadmapViewModel = koinViewModel<RoadmapViewModel> { parametersOf(profile.grade.value) }
                LessonScreen(
                    topicCode = station?.topicCode.orEmpty(),
                    onDone = {
                        roadmapViewModel.onIntent(RoadmapIntent.CompleteLesson(route.stationId))
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() },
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
        composable<SudokuRoute> { entry ->
            val route = entry.toRoute<SudokuRoute>()
            WithProfile(appState, retry) { profile ->
                SudokuScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.size, route.stageId) },
                    onExit = { navController.popBackStack() },
                )
            }
        }
        composable<TangramRoute> { entry ->
            val route = entry.toRoute<TangramRoute>()
            WithProfile(appState, retry) { profile ->
                TangramScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.level, route.stageId) },
                    onExit = { navController.popBackStack() },
                )
            }
        }
        composable<SeriesRoute> { entry ->
            val route = entry.toRoute<SeriesRoute>()
            WithProfile(appState, retry) { profile ->
                SeriesScreen(
                    viewModel = koinViewModel {
                        parametersOf(route.gameId, profile.grade.value, route.topicCode, route.questionCount, route.stageId)
                    },
                    onExit = { navController.popBackStack() },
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
                    viewModel = koinViewModel { parametersOf(route.topicCode, profile.grade.value, route.stageId) },
                    onExit = { navController.popBackStack() },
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

/** Yo'l xaritasi bekatini ochish (sandiq RoadmapScreen ichida ochiladi). */
private fun routeForStation(station: Station): Any = when (station) {
    is Station.Topic -> StationRoute(station.id)
    is Station.Boss -> SeriesRoute(GameIds.BOSS, questionCount = SeriesKind.BOSS.defaultQuestionCount, stageId = station.id)
    is Station.Chest -> HomeRoute
    is Station.Logic -> when (val game = station.game) {
        LogicGame.Sequence -> SeriesRoute(GameIds.SEQUENCE, questionCount = SeriesKind.SEQUENCE.defaultQuestionCount, stageId = station.id)
        LogicGame.Balance -> SeriesRoute(GameIds.BALANCE, questionCount = SeriesKind.BALANCE.defaultQuestionCount, stageId = station.id)
        LogicGame.Pizza -> SeriesRoute(GameIds.PIZZA, questionCount = SeriesKind.PIZZA.defaultQuestionCount, stageId = station.id)
        is LogicGame.Sudoku -> SudokuRoute(game.size.name, station.id)
        is LogicGame.Tangram -> TangramRoute(game.levelIndex, station.id)
    }
}

private fun routeForGame(gameId: String): Any = when (gameId) {
    GameIds.QUICK_MATH -> QuickMathTopicRoute
    GameIds.TEST -> TestSetupRoute
    GameIds.SUDOKU -> SudokuRoute()
    GameIds.TANGRAM -> TangramRoute()
    GameIds.ANZAN -> AnzanRoute
    GameIds.DIGIT_SPAN -> DigitSpanRoute
    GameIds.GRID_MEMORY -> GridMemoryRoute
    GameIds.TRICKS -> TricksRoute
    GameIds.BRAIN -> BrainRoute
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
