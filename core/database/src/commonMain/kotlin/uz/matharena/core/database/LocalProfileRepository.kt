package uz.matharena.core.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.profile.Profile
import uz.matharena.core.profile.ProfileRepository

class LocalProfileRepository(
    private val database: MathArenaDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) : ProfileRepository {
    private val queries get() = database.profileQueries

    override fun observeProfile(): Flow<Profile?> =
        queries.selectProfile().asFlow().mapToOneOrNull(ioDispatcher).map { row -> row?.toProfile() }

    override suspend fun createProfile(
        nickname: String,
        avatarId: Int,
        grade: GradeLevel,
        language: AppLanguage,
        personal: PersonalInfo,
    ) {
        withContext(ioDispatcher) {
            queries.insertProfile(
                nickname,
                avatarId.toLong(),
                grade.value.toLong(),
                language.code,
                personal.firstName,
                personal.lastName,
                personal.age?.toLong(),
            )
        }
    }

    override suspend fun addRewards(xp: Int, coins: Int) {
        require(xp >= 0 && coins >= 0)
        withContext(ioDispatcher) { queries.addRewards(xp = xp.toLong(), coins = coins.toLong()) }
    }

    override suspend fun updatePersonalInfo(personal: PersonalInfo) {
        withContext(ioDispatcher) {
            queries.updatePersonalInfo(personal.firstName, personal.lastName, personal.age?.toLong())
        }
    }

    override suspend fun updateGrade(grade: GradeLevel) {
        withContext(ioDispatcher) { queries.updateGrade(grade.value.toLong()) }
    }

    override suspend fun updateLanguage(language: AppLanguage) {
        withContext(ioDispatcher) { queries.updateLanguage(language.code) }
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        withContext(ioDispatcher) { queries.updateThemeMode(mode.name) }
    }

    override suspend fun updateAvatar(avatarId: Int) {
        withContext(ioDispatcher) { queries.updateAvatar(avatarId.toLong()) }
    }

    override suspend fun updateVoiceEnabled(enabled: Boolean) {
        withContext(ioDispatcher) { queries.updateVoiceEnabled(if (enabled) 1L else 0L) }
    }

    override suspend fun updateReduceMotion(enabled: Boolean) {
        withContext(ioDispatcher) { queries.updateReduceMotion(if (enabled) 1L else 0L) }
    }

    override suspend fun updateSoundEnabled(enabled: Boolean) {
        withContext(ioDispatcher) { queries.updateSoundEnabled(if (enabled) 1L else 0L) }
    }

    override suspend fun updateMusicEnabled(enabled: Boolean) {
        withContext(ioDispatcher) { queries.updateMusicEnabled(if (enabled) 1L else 0L) }
    }

    override suspend fun updateHapticsEnabled(enabled: Boolean) {
        withContext(ioDispatcher) { queries.updateHapticsEnabled(if (enabled) 1L else 0L) }
    }

    private fun LocalProfile.toProfile() = Profile(
        nickname = nickname,
        avatarId = avatar_id.toInt(),
        grade = GradeLevel(grade.toInt()),
        language = AppLanguage.fromCode(language),
        themeMode = ThemeMode.entries.firstOrNull { it.name == theme_mode } ?: ThemeMode.LIGHT,
        totalXp = total_xp,
        coins = coins,
        voiceEnabled = voice_enabled != 0L,
        personal = PersonalInfo(first_name, last_name, age?.toInt()),
        reduceMotion = reduce_motion != 0L,
        soundEnabled = sound_enabled != 0L,
        musicEnabled = music_enabled != 0L,
        hapticsEnabled = haptics_enabled != 0L,
    )
}
