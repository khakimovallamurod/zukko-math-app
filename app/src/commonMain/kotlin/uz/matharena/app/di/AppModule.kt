package uz.matharena.app.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import uz.matharena.app.onboarding.NicknameViewModel
import uz.matharena.app.root.AppViewModel
import uz.matharena.app.settings.SettingsViewModel
import uz.matharena.core.database.LocalPracticeRepository
import uz.matharena.core.database.LocalProfileRepository
import uz.matharena.core.database.MathArenaDatabase
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.core.time.SystemAppClock
import uz.matharena.core.time.SystemMonotonicClock
import uz.matharena.games.common.GameRecorder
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
    factory { GameRecorder(get(), get()) }

    viewModel { AppViewModel(get()) }
    viewModel { params -> NicknameViewModel(grade = GradeLevel(params.get<Int>()), profileRepository = get()) }
    viewModel { SettingsViewModel(get()) }
    viewModel { params ->
        QuickMathViewModel(
            topicCode = params.get<String>(),
            grade = GradeLevel(params.get<Int>()),
            practiceRepository = get(),
            recorder = get(),
            appClock = get(),
            monotonicClock = get(),
        )
    }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
    viewModel { params ->
        val gameId = params.get<String>(0)
        SeriesViewModel(
            kind = requireNotNull(SeriesKind.fromGameId(gameId)) { "Noma'lum o'yin: $gameId" },
            grade = GradeLevel(params.get<Int>(1)),
            testTopic = params.values[2] as String?,
            questionCount = params.get<Int>(3),
            practiceRepository = get(),
            recorder = get(),
            appClock = get(),
            monotonicClock = get(),
        )
    }
}
