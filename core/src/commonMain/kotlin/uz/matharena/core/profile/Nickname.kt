package uz.matharena.core.profile

import kotlin.random.Random

object Nickname {
    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 20

    private val allowed = Regex("^[A-Za-z0-9_]+$")

    private val baseNames = listOf(
        "Lochin", "Burgut", "Yulduz", "Semurg", "Boyqush", "Tulpor", "Qaldirg'och",
        "Bulbul", "Arslon", "Shunqor", "Kamalak", "Chaqmoq", "Sher", "Bo'ri", "Quyosh",
    )

    fun isValid(nickname: String): Boolean =
        nickname.length in MIN_LENGTH..MAX_LENGTH && allowed.matches(nickname)

    /** Shaxsiy ma'lumotsiz tasodifiy taxallus, masalan `Lochin7`. */
    fun generate(random: Random = Random.Default): String {
        val base = baseNames[random.nextInt(baseNames.size)].replace("'", "")
        return base + random.nextInt(1, 100)
    }
}
