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
import uz.matharena.games.adventure.AdventureViewModel
import uz.matharena.games.sudoku.SudokuViewModel
import uz.matharena.games.tangram.TangramViewModel
import uz.matharena.app.home.HomeViewModel
import uz.matharena.app.profile.ProfileViewModel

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
        assertNotNull(koin.get<QuickMathViewModel> { parametersOf("g1.add20", 1) })
        assertNotNull(koin.get<HomeViewModel>())
        assertNotNull(koin.get<ProfileViewModel>())
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("adventure", 1, "g1.add20", 8, "adv.g1.add20.HARD", "HARD") })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("pizza", 3, null, 10, null, null) })
        assertNotNull(koin.get<SudokuViewModel> { parametersOf(2) })
        assertNotNull(koin.get<TangramViewModel> { parametersOf(2) })
        assertNotNull(koin.get<AdventureViewModel>())
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("bridge", 2, null, 10, null, null) })
        assertNotNull(koin.get<SeriesViewModel> { parametersOf("test", 3, "g3.divide", 20, null, null) })
        koin.close()
    }
}
