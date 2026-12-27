package uz.matharena.app

import android.app.Application
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import uz.matharena.app.di.IO_DISPATCHER
import uz.matharena.app.di.appModule
import uz.matharena.core.database.createAndroidDriver
import uz.matharena.core.audio.SoundPlayer
import uz.matharena.core.speech.Speaker

class MathArenaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val platformModule = module {
            single { createAndroidDriver(androidContext()) }
            single<CoroutineDispatcher>(named(IO_DISPATCHER)) { Dispatchers.IO }
            single<Speaker> { AndroidSpeaker(androidContext()) }
            single<SoundPlayer> { AndroidSoundPlayer(androidContext()) }
        }
        startKoin {
            androidContext(this@MathArenaApplication)
            modules(platformModule, appModule)
        }
    }
}
