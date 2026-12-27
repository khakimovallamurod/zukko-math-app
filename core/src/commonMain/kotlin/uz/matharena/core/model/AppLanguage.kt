package uz.matharena.core.model

enum class AppLanguage(val code: String) {
    UZBEK("uz"),
    RUSSIAN("ru"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: UZBEK
    }
}
