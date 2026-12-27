package uz.matharena.games

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.game.GameConfig
import uz.matharena.games.quickmath.QuickMathGame

class QuickMathSessionTest {
    private fun session(topic: String = "g1.add20", start: Difficulty = Difficulty.EASY, xpToday: Int = 0) =
        QuickMathGame.newSession(GameConfig(topic, start, xpToday, seed = 1, startedAtMillis = 1_000))

    @Test
    fun correctAnswersEarnXpAndRaiseDifficulty() {
        val s = session()
        var now = 1_000L
        repeat(5) {
            now += 1_000
            val outcome = s.answer(s.current.correctIndex, now)!!
            assertTrue(outcome.isCorrect)
            s.markQuestionShown(now)
        }
        // 5 × (10 XP + tezlik bonusi 4) + kombo 20
        assertEquals(5 * (10 + 4) + 20, s.xp)
        assertEquals(5 * 1 + 5, s.coins)
        assertEquals(Difficulty.MEDIUM, s.difficulty)
        assertEquals(Difficulty.MEDIUM, s.current.difficulty)
    }

    @Test
    fun wrongAnswerGivesNothing() {
        val s = session()
        val wrong = (s.current.correctIndex + 1) % 4
        val outcome = s.answer(wrong, 2_000)!!
        assertEquals(false, outcome.isCorrect)
        assertEquals(0, s.xp)
        assertEquals(0, s.streak)
    }

    @Test
    fun sessionEndsAfterSixtySeconds() {
        val s = session()
        assertEquals(60_000, s.remainingMillis(1_000))
        assertEquals(false, s.isFinished(60_999))
        assertTrue(s.isFinished(61_000))
        assertNull(s.answer(0, 61_000))
        val result = s.result(70_000)
        assertEquals(60_000, result.durationMillis)
        assertEquals(0, result.answers.size)
    }

    @Test
    fun resultCollectsMistakes() {
        val s = session()
        s.answer(s.current.correctIndex, 2_000)
        s.answer((s.current.correctIndex + 1) % 4, 3_000)
        val result = s.result(4_000)
        assertEquals(2, result.answers.size)
        assertEquals(1, result.correctCount)
        assertEquals(1, result.mistakes.size)
        assertEquals("g1.add20", result.topicCode)
    }

    @Test
    fun mixedTopicUsesAllTopicsOfGrade() {
        val s = session(topic = QuickMathGame.mixedTopicCode(GradeLevel(2)))
        val seen = mutableSetOf<String>()
        var now = 1_000L
        repeat(60) {
            seen += s.current.topicCode
            now += 100
            s.answer((s.current.correctIndex + 1) % 4, now)
        }
        assertEquals(setOf("g2.add100", "g2.sub100", "g2.length"), seen)
    }

    @Test
    fun unknownTopicIsRejected() {
        assertFailsWith<IllegalArgumentException> { session(topic = "g9.unknown") }
        assertFailsWith<IllegalArgumentException> { session(topic = "g7.mixed") }
    }
}
