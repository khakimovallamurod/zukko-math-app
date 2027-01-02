package uz.matharena.core.profile

import kotlinx.coroutines.flow.Flow
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode

interface ProfileRepository {
    /** Profil hali yaratilmagan bo'lsa `null`. */
    fun observeProfile(): Flow<Profile?>

    suspend fun createProfile(
        nickname: String,
        avatarId: Int,
        grade: GradeLevel,
        language: AppLanguage,
        personal: PersonalInfo,
    )

    suspend fun updateGrade(grade: GradeLevel)

    suspend fun updateLanguage(language: AppLanguage)

    suspend fun updateThemeMode(mode: ThemeMode)

    suspend fun updateAvatar(avatarId: Int)

    suspend fun updateVoiceEnabled(enabled: Boolean)

    suspend fun updateReduceMotion(enabled: Boolean)

    suspend fun updateSoundEnabled(enabled: Boolean)

    suspend fun updateMusicEnabled(enabled: Boolean)

    suspend fun updateHapticsEnabled(enabled: Boolean)

    suspend fun updatePersonalInfo(personal: PersonalInfo)

    /** O'yindan tashqari mukofot (masalan, xazina sandig'i). */
    suspend fun addRewards(xp: Int, coins: Int)
}
