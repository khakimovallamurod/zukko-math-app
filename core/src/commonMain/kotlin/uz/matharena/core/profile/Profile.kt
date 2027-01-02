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
    /** Qisqa ovozlar (to'g'ri javob, natija). */
    val soundEnabled: Boolean = true,
    /** O'yin paytidagi sokin fon musiqasi. */
    val musicEnabled: Boolean = true,
    /** Tugmalar va javoblarda yengil tebranish. */
    val hapticsEnabled: Boolean = true,
) {
    /** Ekranda ko'rsatiladigan ism: bola yozgan ism, bo'lmasa taxallus (1-bosqich profillari). */
    val displayName: String get() = personal.fullName.ifEmpty { nickname }
}
