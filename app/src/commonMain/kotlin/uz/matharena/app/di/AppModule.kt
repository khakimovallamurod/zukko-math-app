package uz.matharena.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import uz.matharena.app.onboarding.NicknameViewModel
import uz.matharena.app.root.AppViewModel
import uz.matharena.app.settings.SettingsViewModel
import uz.matharena.core.database.LocalPracticeRepository
import uz.matharena.core.database.LocalProfileRepository
import uz.matharena.core.database.LocalSkillRepository
import uz.matharena.core.database.LocalStageRepository
import uz.matharena.core.database.MathArenaDatabase
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.core.time.SystemAppClock
import uz.matharena.core.time.SystemMonotonicClock
import uz.matharena.engine.puzzle.SudokuSize
import uz.matharena.games.brain.AnzanViewModel
import uz.matharena.games.brain.BrainHubViewModel
import uz.matharena.games.brain.GrowthViewModel
import uz.matharena.games.brain.IqViewModel
import uz.matharena.games.brain.SchulteViewModel
import uz.matharena.games.brain.StroopViewModel
import uz.matharena.games.brain.WorkoutDoneViewModel
import uz.matharena.games.brain.BrainSaver
import uz.matharena.games.brain.DigitSpanViewModel
import uz.matharena.games.brain.GridMemoryViewModel
import uz.matharena.games.roadmap.RoadmapViewModel
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.sudoku.SudokuViewModel
import uz.matharena.games.tangram.TangramViewModel
import uz.matharena.games.quickmath.QuickMathViewModel
import uz.matharena.games.series.SeriesKind
import uz.matharena.games.series.SeriesViewModel
import uz.matharena.rewards.RecordGameResult
import uz.matharena.app.home.HomeViewModel
import uz.matharena.app.profile.ProfileViewModel

/** Platforma moduli `SqlDriver` va [IO_DISPATCHER] nomli dispatcher'ni beradi. */
const val IO_DISPATCHER = "io"

val appModule = module {
    single { MathArenaDatabase(get()) }
    single<ProfileRepository> { LocalProfileRepository(get(), get(named(IO_DISPATCHER))) }
    single<PracticeRepository> { LocalPracticeRepository(get(), get(named(IO_DISPATCHER))) }
    single<AppClock> { SystemAppClock }
    single<MonotonicClock> { SystemMonotonicClock() }
    single { RecordGameResult(get()) }
    single<StageRepository> { LocalStageRepository(get(), get(named(IO_DISPATCHER))) }
    factory { GameRecorder(get(), get(), get()) }
    single<SkillRepository> { LocalSkillRepository(get(), get(named(IO_DISPATCHER))) }
    factory { BrainSaver(get(), get(), get()) }

    viewModel { AppViewModel(get()) }
    viewModel { params -> NicknameViewModel(grade = GradeLevel(params.get<Int>()), profileRepository = get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { params ->
        QuickMathViewModel(
            topicCode = params.get<String>(0),
            grade = GradeLevel(params.get<Int>(1)),
            practiceRepository = get(),
            recorder = get(),
            stageRepository = get(),
            appClock = get(),
            monotonicClock = get(),
            stageId = params.values.getOrNull(2) as String?,
        )
    }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
    viewModel { params ->
        RoadmapViewModel(
            grade = GradeLevel(params.get<Int>(0)),
            stageRepository = get(),
            profileRepository = get(),
            appClock = get(),
        )
    }
    viewModel { params ->
        SudokuViewModel(
            grade = GradeLevel(params.get<Int>(0)),
            recorder = get(),
            stageRepository = get(),
            appClock = get(),
            monotonicClock = get(),
            initialSize = (params.values.getOrNull(1) as String?)?.let { SudokuSize.valueOf(it) },
            stageId = params.values.getOrNull(2) as String?,
        )
    }
    viewModel { params ->
        TangramViewModel(
            grade = GradeLevel(params.get<Int>(0)),
            stageRepository = get(),
            recorder = get(),
            appClock = get(),
            monotonicClock = get(),
            initialLevel = params.values.getOrNull(1) as Int?,
            stageId = params.values.getOrNull(2) as String?,
        )
    }
    viewModel { params ->
        val gameId = params.get<String>(0)
        SeriesViewModel(
            kind = requireNotNull(SeriesKind.fromGameId(gameId)) { "Noma'lum o'yin: $gameId" },
            grade = GradeLevel(params.get<Int>(1)),
            testTopic = params.values[2] as String?,
            questionCount = params.get<Int>(3),
            practiceRepository = get(),
            recorder = get(),
            stageRepository = get(),
            stageId = params.values.getOrNull(4) as String?,
            appClock = get(),
            monotonicClock = get(),
        )
    }
    viewModel { params ->
        AnzanViewModel(
            GradeLevel(params.get<Int>(0)),
            saver = get(),
            skillRepository = get(),
            appClock = get(),
            monotonicClock = get(),
            rounds = params.values.getOrNull(1) as Int? ?: AnzanViewModel.ROUNDS,
        )
    }
    viewModel { params ->
        DigitSpanViewModel(GradeLevel(params.get<Int>(0)), saver = get(), skillRepository = get(), appClock = get(), monotonicClock = get())
    }
    viewModel { params ->
        GridMemoryViewModel(
            GradeLevel(params.get<Int>(0)),
            saver = get(),
            skillRepository = get(),
            appClock = get(),
            monotonicClock = get(),
            stageRepository = get(),
            stageId = params.values.getOrNull(1) as String?,
        )
    }
    viewModel { params ->
        SchulteViewModel(GradeLevel(params.get<Int>(0)), saver = get(), skillRepository = get(), appClock = get(), monotonicClock = get())
    }
    viewModel { params ->
        StroopViewModel(GradeLevel(params.get<Int>(0)), saver = get(), skillRepository = get(), appClock = get(), monotonicClock = get())
    }
    viewModel { params ->
        IqViewModel(
            GradeLevel(params.get<Int>(0)),
            saver = get(),
            skillRepository = get(),
            appClock = get(),
            monotonicClock = get(),
            count = params.values.getOrNull(1) as Int? ?: IqViewModel.DEFAULT_COUNT,
            stageRepository = get(),
            stageId = params.values.getOrNull(2) as String?,
        )
    }
    viewModel { BrainHubViewModel(get(), get()) }
    viewModel { GrowthViewModel(get(), get()) }
    viewModel { WorkoutDoneViewModel(get(), get()) }
}
