package uz.matharena.app

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import uz.matharena.app.di.IO_DISPATCHER
import uz.matharena.app.di.appModule
import uz.matharena.app.onboarding.NicknameViewModel
import uz.matharena.app.root.AppViewModel
import uz.matharena.app.settings.SettingsViewModel
import uz.matharena.core.database.createJvmDriver
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.games.quickmath.QuickMathViewModel
import uz.matharena.games.series.SeriesViewModel
import uz.matharena.games.roadmap.RoadmapViewModel
import uz.matharena.games.sudoku.SudokuViewModel
import uz.matharena.games.tangram.TangramViewModel
import uz.matharena.app.home.HomeViewModel
import uz.matharena.app.profile.ProfileViewModel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.games.brain.AnzanViewModel
import uz.matharena.games.brain.DigitSpanViewModel
import uz.matharena.games.brain.GridMemoryViewModel

/** Koin grafidagi barcha bog'liqliklar haqiqatda yaratila olishini tekshiradi. */
@OptIn(ExperimentalCoroutinesApi::class)
class KoinModuleTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun allDefinitionsResolve() {
        val platform = module {
            single { createJvmDriver() }
            single(named(IO_DISPATCHER)) { Dispatchers.Unconfined }
        }
        val koin = koinApplication { modules(platform, appModule) }.koin
        assertNotNull(koin.get<ProfileRepository>())
        assertNotNull(koin.get<PracticeRepository>())
        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<SettingsViewModel>())
        assertNotNull(koin.get<NicknameViewModel> { parametersOf(1) })
        assertNotNull(koin.get<QuickMathViewModel> { parametersOf("g1.add20", 1, null) })
        assertNotNull(koin.get<HomeViewModel>())
        assertNotNull(koin.get<ProfileViewModel>())
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("practice", 1, "g1.add20", 8, "r.g1.t0.practice") })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("pizza", 3, null, 10, null) })
        assertNotNull(koin.get<SudokuViewModel> { parametersOf(2, null, null) })
        assertNotNull(koin.get<TangramViewModel> { parametersOf(2, null, null) })
        assertNotNull(koin.get<TangramViewModel> { parametersOf(2, 1, "r.g2.l1") })
        assertNotNull(koin.get<RoadmapViewModel> { parametersOf(2) })
        assertNotNull(koin.get<QuickMathViewModel> { parametersOf("g1.add20", 1, "r.g1.t1.game") })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("bridge", 2, "g2.add100", 10, "r.g2.t0.game") })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("test", 3, "g3.divide", 20, null) })
        assertNotNull(koin.get<SkillRepository>())
        assertNotNull(koin.get<AnzanViewModel> { parametersOf(3) })
        assertNotNull(koin.get<DigitSpanViewModel> { parametersOf(3) })
        assertNotNull(koin.get<GridMemoryViewModel> { parametersOf(3) })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("practice", 3, "trick.x11", 8, null) })
        koin.close()
    }
}
