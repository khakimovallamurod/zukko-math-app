package uz.matharena.core.profile

import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode

/**
 * Qurilmadagi o'quvchi profili. Boshqalarga faqat [nickname] va avatar ko'rinadi;
 * [personal] (ism, familiya, yosh) faqat shu telefonda.
 */
data class Profile(
    val nickname: String,
    val avatarId: Int,
    val grade: GradeLevel,
    val language: AppLanguage,
    val themeMode: ThemeMode,
    val totalXp: Long,
    val coins: Long,
    /** 1–4-sinf uchun savollarni ovoz chiqarib o'qish. */
    val voiceEnabled: Boolean = true,
    val personal: PersonalInfo = PersonalInfo(),
    /** Animatsiyalarni o'chirish. */
    val reduceMotion: Boolean = false,
) {
    /** Ekranda ko'rsatiladigan ism: bola yozgan ism, bo'lmasa taxallus (1-bosqich profillari). */
    val displayName: String get() = personal.fullName.ifEmpty { nickname }
}
