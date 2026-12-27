package uz.matharena.core.database

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.core.profile.PersonalInfo

/** 1-bosqichda o'rnatilgan baza (1-versiya) oxirgi versiyaga ma'lumot yo'qotmasdan o'tishini tekshiradi. */
class MigrationTest {
    private val version1Schema = listOf(
        """
        CREATE TABLE LocalProfile (
            id INTEGER NOT NULL PRIMARY KEY CHECK (id = 1),
            nickname TEXT NOT NULL,
            avatar_id INTEGER NOT NULL,
            grade INTEGER NOT NULL,
            language TEXT NOT NULL,
            theme_mode TEXT NOT NULL DEFAULT 'SYSTEM',
            total_xp INTEGER NOT NULL DEFAULT 0,
            coins INTEGER NOT NULL DEFAULT 0
        )
        """,
        """
        CREATE TABLE PendingSession (
            client_session_id TEXT NOT NULL PRIMARY KEY, game_id TEXT NOT NULL, grade INTEGER NOT NULL,
            topic_code TEXT NOT NULL, started_at INTEGER NOT NULL, duration_ms INTEGER NOT NULL,
            correct_count INTEGER NOT NULL, total_count INTEGER NOT NULL, estimated_xp INTEGER NOT NULL,
            estimated_coins INTEGER NOT NULL, final_difficulty TEXT NOT NULL, day_tashkent INTEGER NOT NULL
        )
        """,
        """
        CREATE TABLE TopicState (
            topic_code TEXT NOT NULL PRIMARY KEY, difficulty TEXT NOT NULL, xp_day INTEGER NOT NULL, xp_today INTEGER NOT NULL
        )
        """,
        "INSERT INTO LocalProfile VALUES (1, 'Lochin7', 0, 3, 'ru', 'DARK', 250, 31)",
    )

    @Test
    fun version1MigratesToCurrent() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        version1Schema.forEach { driver.execute(null, it.trimIndent(), 0) }
        MathArenaDatabase.Schema.migrate(driver, 1L, MathArenaDatabase.Schema.version)

        val database = MathArenaDatabase(driver)
        val profile = LocalProfileRepository(database, Dispatchers.Unconfined).observeProfile().first()!!
        assertEquals("Lochin7", profile.nickname)
        assertEquals(250, profile.totalXp)
        assertEquals(31, profile.coins)
        assertEquals(true, profile.voiceEnabled)
        assertEquals(PlayerProgress(), LocalPracticeRepository(database, Dispatchers.Unconfined).loadProgress())
        assertEquals(7L, MathArenaDatabase.Schema.version)
        assertEquals(true, profile.soundEnabled)
        assertEquals(true, profile.musicEnabled)
        assertEquals(false, profile.reduceMotion)
        assertEquals(PersonalInfo(), profile.personal)
        val stages = LocalStageRepository(database, Dispatchers.Unconfined)
        stages.saveStars("adv.g1.add20.EASY", 2)
        assertEquals(mapOf("adv.g1.add20.EASY" to 2), stages.observeStars().first())
        val skills = LocalSkillRepository(database, Dispatchers.Unconfined)
        skills.saveScore("anzan", 20_000, 3)
        assertEquals(mapOf("anzan" to 3), skills.observeBest().first())
    }
}
