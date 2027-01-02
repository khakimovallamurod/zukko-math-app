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
        assertEquals(8L, MathArenaDatabase.Schema.version)
        assertEquals(true, profile.soundEnabled)
        assertEquals(true, profile.musicEnabled)
        assertEquals(true, profile.hapticsEnabled)
        assertEquals(false, profile.reduceMotion)
        assertEquals(PersonalInfo(), profile.personal)
        val stages = LocalStageRepository(database, Dispatchers.Unconfined)
        stages.saveStars("adv.g1.add20.EASY", 2)
        assertEquals(mapOf("adv.g1.add20.EASY" to 2), stages.observeStars().first())
        val skills = LocalSkillRepository(database, Dispatchers.Unconfined)
        skills.saveScore("anzan", 20_000, 3)
        assertEquals(mapOf("anzan" to 3), skills.observeBest().first())
    }

    @Test
    fun version7MigratesToVersion8PreservingAllUserData() = runTest {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        version1Schema.forEach { driver.execute(null, it.trimIndent(), 0) }
        MathArenaDatabase.Schema.migrate(driver, 1L, 7L)

        // Populate rich existing user data at v7 before upgrading to v8.
        driver.execute(
            null,
            """
            UPDATE LocalProfile
            SET nickname = 'ZukkoAli',
                avatar_id = 4,
                grade = 5,
                language = 'uz',
                theme_mode = 'LIGHT',
                total_xp = 1480,
                coins = 215,
                voice_enabled = 0,
                first_name = 'Ali',
                last_name = 'Karimov',
                age = 11,
                reduce_motion = 1,
                sound_enabled = 0,
                music_enabled = 1
            WHERE id = 1
            """.trimIndent(),
            0,
        )
        driver.execute(
            null,
            "INSERT INTO StageProgress (stage_id, stars) VALUES ('adv.g1.add20.EASY', 3)",
            0,
        )
        driver.execute(
            null,
            "INSERT INTO SkillScore (skill, day, score) VALUES ('anzan', 20100, 5)",
            0,
        )
        driver.execute(
            null,
            "INSERT INTO TopicState (topic_code, difficulty, xp_day, xp_today) VALUES ('g1.add20', 'HARD', 20100, 120)",
            0,
        )

        // Upgrade strictly from v7 -> v8.
        MathArenaDatabase.Schema.migrate(driver, 7L, 8L)

        val database = MathArenaDatabase(driver)
        val profile = LocalProfileRepository(database, Dispatchers.Unconfined).observeProfile().first()!!
        assertEquals("ZukkoAli", profile.nickname)
        assertEquals(4, profile.avatarId)
        assertEquals(5, profile.grade.value)
        assertEquals("uz", profile.language.code)
        assertEquals("LIGHT", profile.themeMode.name)
        assertEquals(1480L, profile.totalXp)
        assertEquals(215L, profile.coins)
        assertEquals(false, profile.voiceEnabled)
        assertEquals(PersonalInfo("Ali", "Karimov", 11), profile.personal)
        assertEquals(true, profile.reduceMotion)
        assertEquals(false, profile.soundEnabled)
        assertEquals(true, profile.musicEnabled)
        assertEquals(true, profile.hapticsEnabled)

        // Verify toggling haptics persists without altering anything else.
        val profileRepo = LocalProfileRepository(database, Dispatchers.Unconfined)
        profileRepo.updateHapticsEnabled(false)
        assertEquals(false, profileRepo.observeProfile().first()!!.hapticsEnabled)
        assertEquals(1480L, profileRepo.observeProfile().first()!!.totalXp)

        // Verify stages, skills, and topic state are untouched.
        assertEquals(mapOf("adv.g1.add20.EASY" to 3), LocalStageRepository(database, Dispatchers.Unconfined).observeStars().first())
        assertEquals(mapOf("anzan" to 5), LocalSkillRepository(database, Dispatchers.Unconfined).observeBest().first())
        assertEquals(120, LocalPracticeRepository(database, Dispatchers.Unconfined).topicProgress("g1.add20", 20100).xpToday)
    }
}
