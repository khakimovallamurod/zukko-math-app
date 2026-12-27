package uz.matharena.core.profile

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
    val fullName: String get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ")

    companion object {
        const val MIN_AGE = 5
        const val MAX_AGE = 18
        const val MAX_NAME_LENGTH = 30
        val ages: IntRange = MIN_AGE..MAX_AGE

        /** Lotin, kirill harflari, o'zbekcha tutuq belgilari, defis va bo'shliq. */
        private val namePattern = Regex("^[\\p{L}‘’ʻʼ'\\- ]*$")

        fun isValidName(name: String): Boolean =
            name.length <= MAX_NAME_LENGTH && namePattern.matches(name) && name.trim().length == name.length

        fun isValidAge(age: Int?): Boolean = age != null && age in ages
    }

    val isValid: Boolean
        get() = firstName.isNotBlank() && isValidName(firstName) && isValidName(lastName) && (age == null || isValidAge(age))
}
