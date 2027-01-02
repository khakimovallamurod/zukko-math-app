package uz.matharena.app

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import uz.matharena.app.home.HomeViewModel
import uz.matharena.app.navigation.AnzanRoute
import uz.matharena.app.navigation.BrainRoute
import uz.matharena.app.navigation.DigitSpanRoute
import uz.matharena.app.navigation.RoadmapRoute
import uz.matharena.app.navigation.GridMemoryRoute
import uz.matharena.app.navigation.GrowthRoute
import uz.matharena.app.navigation.IqRoute
import uz.matharena.app.navigation.SchulteRoute
import uz.matharena.app.navigation.StroopRoute
import uz.matharena.app.navigation.WorkoutRoute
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
import uz.matharena.app.navigation.QuickMathRoute
import uz.matharena.app.navigation.QuickMathTopicRoute
import uz.matharena.app.navigation.SettingsRoute
import uz.matharena.app.navigation.SplashRoute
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
import uz.matharena.core.audio.SoundPlayer
import uz.matharena.core.speech.Speaker
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.GridPaperBackground
import uz.matharena.designsystem.components.HapticsSettings
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.LocalHaptics
import uz.matharena.designsystem.components.LocalSound
import uz.matharena.designsystem.components.LocalSpeech
import uz.matharena.designsystem.components.SoundSettings
import uz.matharena.designsystem.components.SpeechSettings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.designsystem.theme.MathArenaTheme
import uz.matharena.games.brain.AnzanScreen
import uz.matharena.games.brain.BrainHomeSection
import uz.matharena.games.brain.BrainScreen
import uz.matharena.games.brain.DigitSpanScreen
import uz.matharena.games.brain.GridMemoryScreen
import uz.matharena.games.brain.GrowthScreen
import uz.matharena.games.brain.IqScreen
import uz.matharena.games.brain.SchulteScreen
import uz.matharena.games.brain.StroopScreen
import uz.matharena.games.brain.WorkoutDoneScreen
import uz.matharena.games.brain.WorkoutStep
import uz.matharena.games.brain.TricksScreen
import uz.matharena.games.quickmath.QuickMathScreen
import uz.matharena.games.roadmap.LessonScreen
import uz.matharena.games.roadmap.LogicGame
import uz.matharena.games.roadmap.Roadmap
import uz.matharena.games.roadmap.RoadmapIntent
import uz.matharena.games.roadmap.RoadmapHomeSection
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

private const val TRANSITION_MILLIS = 300

/** Kunlik miya mashqi: Anzan → Sonlar zanjiri → Schulte → Mantiq. */
private const val WORKOUT_STEPS = 4
private const val WORKOUT_ANZAN_ROUNDS = 4
private const val WORKOUT_IQ_COUNT = 4
private const val ROADMAP_IQ_COUNT = 6

@Composable
fun App() {
    val appViewModel = koinViewModel<AppViewModel>()
    val appState by appViewModel.state.collectAsStateWithLifecycle()
    val profile = (appState as? AppState.Ready)?.profile
    val language = profile?.language ?: (appState as? AppState.NeedsOnboarding)?.language ?: AppLanguage.UZBEK

    MathArenaTheme(
        themeMode = profile?.themeMode ?: ThemeMode.LIGHT,
        language = language,
        largeMode = profile?.grade?.isPrimary ?: true,
        reduceMotion = profile?.reduceMotion ?: false,
    ) {
        val speech = SpeechSettings(
            speaker = getKoin().getOrNull<Speaker>(),
            language = language,
            autoRead = profile != null && profile.voiceEnabled && profile.grade.isPrimary,
        )
        val sound = SoundSettings(
            player = getKoin().getOrNull<SoundPlayer>(),
            effects = profile?.soundEnabled ?: true,
            music = profile?.musicEnabled ?: true,
        )
        val haptics = HapticsSettings(enabled = profile?.hapticsEnabled ?: true)
        CompositionLocalProvider(LocalSpeech provides speech, LocalSound provides sound, LocalHaptics provides haptics) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                GridPaperBackground(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding()) {
                        AppNavHost(appState, language, onIntent = appViewModel::onIntent)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(appState: AppState, language: AppLanguage, onIntent: (AppIntent) -> Unit) {
    val navController = rememberNavController()
    val retry = { onIntent(AppIntent.Retry) }
    val reduceMotion = (appState as? AppState.Ready)?.profile?.reduceMotion == true
    NavHost(
        navController,
        startDestination = SplashRoute,
        enterTransition = { if (reduceMotion) EnterTransition.None else fadeIn(tween(TRANSITION_MILLIS)) },
        exitTransition = { if (reduceMotion) ExitTransition.None else fadeOut(tween(TRANSITION_MILLIS)) },
        popEnterTransition = { if (reduceMotion) EnterTransition.None else fadeIn(tween(TRANSITION_MILLIS)) },
        popExitTransition = { if (reduceMotion) ExitTransition.None else fadeOut(tween(TRANSITION_MILLIS)) },
    ) {
        composable<SplashRoute> {
            SplashContent(appState, navController, onRetry = retry)
        }
        composable<LanguageRoute> {
            LanguageScreen(onLanguageSelected = {
                onIntent(AppIntent.OnboardingLanguageChosen(it))
                navController.navigate(NicknameRoute)
            })
        }
        composable<NicknameRoute> {
            NicknameScreen(
                viewModel = koinViewModel(),
                language = language,
                onProfileCreated = {
                    navController.navigate(HomeRoute) { popUpTo<LanguageRoute> { inclusive = true } }
                },
                onBack = { navController.back() },
            )
        }
        composable<HomeRoute> {
            WithProfile(appState, retry) { profile ->
                HomeScreen(
                    profile = profile,
                    viewModel = koinViewModel(),
                    onProfile = { navController.navigate(ProfileRoute) },
                    onSettings = { navController.navigate(SettingsRoute) },
                    onGame = { gameId -> navController.navigate(routeForGame(gameId)) },
                    brain = {
                        BrainHomeSection(
                            viewModel = koinViewModel(),
                            onOpen = { gameId -> navController.navigate(routeForGame(gameId)) },
                        )
                    },
                    roadmap = {
                        RoadmapHomeSection(
                            grade = profile.grade,
                            viewModel = koinViewModel { parametersOf(profile.grade.value) },
                            onStation = { station -> navController.navigate(routeForStation(station)) },
                            onOpenMap = { navController.navigate(RoadmapRoute) },
                        )
                    },
                )
            }
        }
        composable<RoadmapRoute> {
            WithProfile(appState, retry) { profile ->
                RoadmapScreen(
                    grade = profile.grade,
                    viewModel = koinViewModel { parametersOf(profile.grade.value) },
                    onStation = { station -> navController.navigate(routeForStation(station)) },
                    onBack = { navController.back() },
                )
            }
        }
        composable<BrainRoute> {
            BrainScreen(
                viewModel = koinViewModel(),
                onOpen = { gameId -> navController.navigate(routeForGame(gameId)) },
                onBack = { navController.back() },
            )
        }
        composable<AnzanRoute> {
            WithProfile(appState, retry) { profile ->
                AnzanScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.back() })
            }
        }
        composable<DigitSpanRoute> {
            WithProfile(appState, retry) { profile ->
                DigitSpanScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.back() })
            }
        }
        composable<GridMemoryRoute> { entry ->
            val route = entry.toRoute<GridMemoryRoute>()
            WithProfile(appState, retry) { profile ->
                GridMemoryScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.stageId) },
                    onExit = { navController.back() },
                )
            }
        }
        composable<SchulteRoute> {
            WithProfile(appState, retry) { profile ->
                SchulteScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.back() })
            }
        }
        composable<StroopRoute> {
            WithProfile(appState, retry) { profile ->
                StroopScreen(viewModel = koinViewModel { parametersOf(profile.grade.value) }, onExit = { navController.back() })
            }
        }
        composable<IqRoute> { entry ->
            val route = entry.toRoute<IqRoute>()
            WithProfile(appState, retry) { profile ->
                IqScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.count, route.stageId) },
                    onExit = { navController.back() },
                )
            }
        }
        composable<GrowthRoute> {
            GrowthScreen(viewModel = koinViewModel(), onBack = { navController.back() })
        }
        composable<WorkoutRoute> { entry ->
            val route = entry.toRoute<WorkoutRoute>()
            // Mashq bosh ekrandan ham, "Aql mashqlari"dan ham ochiladi: qayerdan kelgan bo'lsa, o'sha yerga qaytadi.
            val toHub: () -> Unit = { navController.popBackStack<WorkoutRoute>(inclusive = true) }
            val next: () -> Unit = {
                navController.navigate(WorkoutRoute(route.step + 1)) { popUpTo<WorkoutRoute> { inclusive = true } }
            }
            val step = WorkoutStep(route.step, WORKOUT_STEPS, next)
            WithProfile(appState, retry) { profile ->
                val grade = profile.grade.value
                when (route.step) {
                    1 -> AnzanScreen(koinViewModel { parametersOf(grade, WORKOUT_ANZAN_ROUNDS) }, onExit = toHub, workout = step)
                    2 -> DigitSpanScreen(koinViewModel { parametersOf(grade) }, onExit = toHub, workout = step)
                    3 -> SchulteScreen(koinViewModel { parametersOf(grade) }, onExit = toHub, workout = step)
                    4 -> IqScreen(koinViewModel { parametersOf(grade, WORKOUT_IQ_COUNT, null) }, onExit = toHub, workout = step)
                    else -> WorkoutDoneScreen(
                        viewModel = koinViewModel(),
                        onGrowth = { navController.navigate(GrowthRoute) { popUpTo<WorkoutRoute> { inclusive = true } } },
                        onHome = toHub,
                    )
                }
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
                    onBack = { navController.back() },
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
                onBack = { navController.back() },
            )
        }
        composable<StationRoute> { entry ->
            val route = entry.toRoute<StationRoute>()
            val station = Roadmap.station(route.stationId) as? Station.Topic
            WithProfile(appState, retry) { profile ->
                if (station == null) {
                    ErrorView(onRetry = { navController.back() })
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
                        onBack = { navController.back() },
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
                        navController.back()
                    },
                    onBack = { navController.back() },
                )
            }
        }
        composable<ProfileRoute> {
            WithProfile(appState, retry) { profile ->
                ProfileScreen(
                    profile = profile,
                    viewModel = koinViewModel(),
                    onBadges = { navController.navigate(BadgesRoute) },
                    onBack = { navController.back() },
                )
            }
        }
        composable<BadgesRoute> {
            val repository = koinInject<PracticeRepository>()
            val progress = remember(repository) { repository.observeProgress() }
            BadgesScreen(progress, onBack = { navController.back() })
        }
        composable<TestSetupRoute> {
            WithProfile(appState, retry) { profile ->
                TestSetupScreen(
                    grade = profile.grade,
                    onStart = { topic, count -> navController.navigate(SeriesRoute(GameIds.TEST, topic, count)) },
                    onBack = { navController.back() },
                )
            }
        }
        composable<SudokuRoute> { entry ->
            val route = entry.toRoute<SudokuRoute>()
            WithProfile(appState, retry) { profile ->
                SudokuScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.size, route.stageId) },
                    onExit = { navController.back() },
                )
            }
        }
        composable<TangramRoute> { entry ->
            val route = entry.toRoute<TangramRoute>()
            WithProfile(appState, retry) { profile ->
                TangramScreen(
                    viewModel = koinViewModel { parametersOf(profile.grade.value, route.level, route.stageId) },
                    onExit = { navController.back() },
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
                    onExit = { navController.back() },
                )
            }
        }
        composable<QuickMathTopicRoute> {
            WithProfile(appState, retry) { profile ->
                QuickMathTopicScreen(
                    grade = profile.grade,
                    onTopicSelected = { navController.navigate(QuickMathRoute(it)) },
                    onBack = { navController.back() },
                )
            }
        }
        composable<QuickMathRoute> { entry ->
            val route = entry.toRoute<QuickMathRoute>()
            WithProfile(appState, retry) { profile ->
                QuickMathScreen(
                    viewModel = koinViewModel { parametersOf(route.topicCode, profile.grade.value, route.stageId) },
                    onExit = { navController.back() },
                )
            }
        }
        composable<SettingsRoute> {
            WithProfile(appState, retry) { profile ->
                SettingsScreen(profile, viewModel = koinViewModel(), onBack = { navController.back() })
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
        LogicGame.Memory -> GridMemoryRoute(station.id)
        LogicGame.Iq -> IqRoute(count = ROADMAP_IQ_COUNT, stageId = station.id)
    }
}

private fun routeForGame(gameId: String): Any = when (gameId) {
    GameIds.QUICK_MATH -> QuickMathTopicRoute
    GameIds.TEST -> TestSetupRoute
    GameIds.SUDOKU -> SudokuRoute()
    GameIds.TANGRAM -> TangramRoute()
    GameIds.ANZAN -> AnzanRoute
    GameIds.DIGIT_SPAN -> DigitSpanRoute
    GameIds.GRID_MEMORY -> GridMemoryRoute()
    GameIds.SCHULTE -> SchulteRoute
    GameIds.STROOP -> StroopRoute
    GameIds.IQ -> IqRoute()
    GameIds.GROWTH -> GrowthRoute
    GameIds.WORKOUT -> WorkoutRoute()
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

/**
 * Orqaga qaytish. Ekranlar o'tishi paytida tugma ikki marta bosilsa bosh sahifa ham yopilib, oq ekran qolmasligi uchun
 * oldingi sahifa bo'lmasa hech narsa qilinmaydi.
 */
private fun NavHostController.back() {
    if (previousBackStackEntry != null) popBackStack()
}
