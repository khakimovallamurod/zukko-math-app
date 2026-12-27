package uz.matharena.core.model

import kotlin.jvm.JvmInline

@JvmInline
value class GradeLevel(val value: Int) {
    init {
        require(value in MIN..MAX) { "Sinf $MIN..$MAX oralig'ida bo'lishi kerak: $value" }
    }

    val isPrimary: Boolean get() = value <= LAST_PRIMARY

    companion object {
        const val MIN = 1
        const val MAX = 11
        const val LAST_PRIMARY = 4
        val all: List<GradeLevel> = (MIN..MAX).map(::GradeLevel)
    }
}
