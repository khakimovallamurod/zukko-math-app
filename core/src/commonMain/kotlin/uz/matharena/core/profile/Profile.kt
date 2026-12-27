package uz.matharena.core.profile

import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode

/** Qurilmadagi o'quvchi profili. Ism-familiya yo'q, faqat taxallus va avatar. */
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
)
