package uz.matharena.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import uz.matharena.designsystem.resources.*

enum class OwlMood { HAPPY, THINKING, ENCOURAGING }

/** Loyiha rasmlari (design/svg dan tools/svg2vector.py bilan yaratilgan). */
object Images {
    /** Avatarlar: id ro'yxatdagi tartib raqami (0 — tulki, 1-bosqichdagi standart). */
    private val avatars: List<DrawableResource> = listOf(
        Res.drawable.avatar_fox,
        Res.drawable.avatar_bear,
        Res.drawable.avatar_cat,
        Res.drawable.avatar_rabbit,
        Res.drawable.avatar_panda,
        Res.drawable.avatar_lion,
        Res.drawable.avatar_penguin,
        Res.drawable.avatar_frog,
        Res.drawable.avatar_dog,
        Res.drawable.avatar_koala,
        Res.drawable.avatar_tiger,
        Res.drawable.avatar_monkey,
    )

    val avatarCount: Int get() = avatars.size

    private val badges: Map<String, DrawableResource> = mapOf(
        "first_step" to Res.drawable.badge_first_step,
        "lightning" to Res.drawable.badge_lightning,
        "patient" to Res.drawable.badge_patient,
        "logic_master" to Res.drawable.badge_logic_master,
        "week_fire" to Res.drawable.badge_week_fire,
        "bridge_builder" to Res.drawable.badge_bridge_builder,
        "boss_slayer" to Res.drawable.badge_boss_slayer,
        "perfect_test" to Res.drawable.badge_perfect_test,
        "hundred" to Res.drawable.badge_hundred,
        "thousand" to Res.drawable.badge_thousand,
        "combo_master" to Res.drawable.badge_combo_master,
        "daily_ten" to Res.drawable.badge_daily_ten,
        "explorer" to Res.drawable.badge_explorer,
        "hard_worker" to Res.drawable.badge_hard_worker,
        "scale_master" to Res.drawable.badge_scale_master,
        "sequence_detective" to Res.drawable.badge_sequence_detective,
    )

    private val games: Map<String, DrawableResource> = mapOf(
        "quick_math" to Res.drawable.game_quick_math,
        "bridge" to Res.drawable.game_bridge,
        "sequence" to Res.drawable.game_sequence,
        "balance" to Res.drawable.game_balance,
        "boss" to Res.drawable.game_boss,
        "test" to Res.drawable.game_test,
        "pizza" to Res.drawable.game_pizza,
        "sudoku" to Res.drawable.game_sudoku,
        "tangram" to Res.drawable.game_tangram,
        "practice" to Res.drawable.game_adventure,
        "anzan" to Res.drawable.game_anzan,
        "digit_span" to Res.drawable.game_digit_span,
        "grid_memory" to Res.drawable.game_grid_memory,
        "tricks" to Res.drawable.game_tricks,
        "brain" to Res.drawable.game_brain,
        "schulte" to Res.drawable.game_schulte,
        "stroop" to Res.drawable.game_stroop,
        "iq" to Res.drawable.game_iq,
        "workout" to Res.drawable.game_workout,
        "growth" to Res.drawable.game_growth,
    )

    /** Sarguzasht olamlari foni: 0 — o'rmon, 1 — tog', 2 — dengiz, 3 — kosmos. */
    private val maps: List<DrawableResource> = listOf(
        Res.drawable.map_forest,
        Res.drawable.map_mountain,
        Res.drawable.map_sea,
        Res.drawable.map_space,
    )

    @Composable
    fun map(worldIndex: Int): Painter = painterResource(maps[worldIndex.mod(maps.size)])

    @Composable
    fun owl(mood: OwlMood): Painter = painterResource(
        when (mood) {
            OwlMood.HAPPY -> Res.drawable.owl_happy
            OwlMood.THINKING -> Res.drawable.owl_thinking
            OwlMood.ENCOURAGING -> Res.drawable.owl_encouraging
        },
    )

    @Composable
    fun avatar(avatarId: Int): Painter = painterResource(avatars[avatarId.mod(avatars.size)])

    @Composable
    fun badge(code: String): Painter = painterResource(badges[code] ?: Res.drawable.icon_star)

    @Composable
    fun game(gameId: String): Painter = painterResource(games[gameId] ?: Res.drawable.icon_star)

    val appIcon @Composable get() = painterResource(Res.drawable.app_icon)
    val coin @Composable get() = painterResource(Res.drawable.icon_coin)
    val star @Composable get() = painterResource(Res.drawable.icon_star)
    val fire @Composable get() = painterResource(Res.drawable.icon_fire)
    val trophy @Composable get() = painterResource(Res.drawable.icon_trophy)
    val gift @Composable get() = painterResource(Res.drawable.icon_gift)
    val boss @Composable get() = painterResource(Res.drawable.boss_monster)
    val quickMath @Composable get() = painterResource(Res.drawable.game_quick_math)
    val close @Composable get() = painterResource(Res.drawable.ic_close)
    val back @Composable get() = painterResource(Res.drawable.ic_back)
    val settings @Composable get() = painterResource(Res.drawable.ic_settings)
    val check @Composable get() = painterResource(Res.drawable.ic_check)
    val speaker @Composable get() = painterResource(Res.drawable.ic_speaker)
    val heart @Composable get() = painterResource(Res.drawable.ic_heart)
}
