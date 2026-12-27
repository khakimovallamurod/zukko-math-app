package uz.matharena.core.profile

import uz.matharena.core.model.GradeLevel

/**
 * Bolaning ismi, familiyasi va yoshi. **Faqat shu telefonda saqlanadi**, serverga yuborilmaydi,
 * reyting va boshqa o'quvchilarga ko'rsatilmaydi (2026-12-27 qarori, docs/00-reja.md 9-bo'lim).
 * Ism majburiy; familiya va yosh ixtiyoriy (2026-12-27 qarori: profil — bolaning o'z ismi).
 */
data class PersonalInfo(
    val firstName: String = "",
    val lastName: String = "",
    val age: Int? = null,
) {
    /**
     * Sinf so'ralmaydi (2026-12-27 qarori). Savollar qiyinligi va yo'l xaritasining boshlang'ich olami yoshdan
     * taxminan olinadi: yosh berilmagan yoki 7 yoshgacha — 1, 8 — 2, 9 — 3, 10 va undan katta — 4 (savollari bor eng yuqori sinf).
     */
    fun levelGrade(): GradeLevel {
        val years = age ?: return GradeLevel(1)
        return GradeLevel(
            when {
                years <= 7 -> 1
                years == 8 -> 2
                years == 9 -> 3
                else -> 4
            },
        )
    }

    /** Saqlashga tayyor ko'rinish: ism va familiya chetdagi bo'shliqlarsiz. */
    fun normalized(): PersonalInfo = copy(firstName = cleanName(firstName), lastName = cleanName(lastName))

    val fullName: String get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")

    companion object {
        const val MIN_AGE = 5
        const val MAX_AGE = 18
        const val MAX_NAME_LENGTH = 30
        val ages: IntRange = MIN_AGE..MAX_AGE

        /** Lotin, kirill harflari, o'zbekcha tutuq belgilari, defis va bo'shliq. */
        private val namePattern = Regex("^[\\p{L}‘’ʻʼ'\\- ]*$")

        /**
         * Telefon klaviaturasi so'zdan keyin o'zi bo'shliq qo'yadi, shuning uchun chetdagi bo'shliqlar xato hisoblanmaydi
         * (saqlashda [normalized] ularni olib tashlaydi).
         */
        fun isValidName(name: String): Boolean {
            val clean = cleanName(name)
            return clean.length <= MAX_NAME_LENGTH && namePattern.matches(clean)
        }

        /** Chetdagi bo'shliqlarni olib tashlaydi, ichidagi bir nechta bo'shliqni bittaga qisqartiradi. */
        fun cleanName(name: String): String = name.trim().replace(Regex("\\s+"), " ")

        fun isValidAge(age: Int?): Boolean = age != null && age in ages
    }

    val isValid: Boolean
        get() = firstName.isNotBlank() && isValidName(firstName) && isValidName(lastName) && (age == null || isValidAge(age))
}
