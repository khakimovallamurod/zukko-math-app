package uz.matharena.games.common

import uz.matharena.engine.question.Question
import uz.matharena.engine.score.AnswerReward

data class AnswerOutcome(
    val question: Question,
    val chosenIndex: Int,
    val isCorrect: Boolean,
    val reward: AnswerReward,
)

data class Reveal(val chosenIndex: Int, val correctIndex: Int, val isCorrect: Boolean)
