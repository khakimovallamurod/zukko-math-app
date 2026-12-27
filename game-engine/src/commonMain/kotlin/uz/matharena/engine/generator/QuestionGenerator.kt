package uz.matharena.engine.generator

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Question

fun interface QuestionGenerator {
    fun generate(difficulty: Difficulty, random: Random): Question
}
