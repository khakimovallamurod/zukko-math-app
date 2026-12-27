package uz.matharena.engine.score

import uz.matharena.core.model.Difficulty

/** Ketma-ket 5 ta to'g'ri javobda daraja oshadi, ketma-ket 3 ta xatoda pasayadi. */
class AdaptiveDifficulty(start: Difficulty) {
    var current: Difficulty = start
        private set

    private var correctRun = 0
    private var wrongRun = 0

    fun record(isCorrect: Boolean): Difficulty {
        if (isCorrect) {
            wrongRun = 0
            correctRun++
            if (correctRun == STEP_UP_AFTER) {
                current = current.harder()
                correctRun = 0
            }
        } else {
            correctRun = 0
            wrongRun++
            if (wrongRun == STEP_DOWN_AFTER) {
                current = current.easier()
                wrongRun = 0
            }
        }
        return current
    }

    companion object {
        const val STEP_UP_AFTER = 5
        const val STEP_DOWN_AFTER = 3
    }
}
