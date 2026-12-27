package uz.matharena.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import uz.matharena.designsystem.resources.Res
import uz.matharena.designsystem.resources.app_icon
import uz.matharena.designsystem.resources.avatar_fox
import uz.matharena.designsystem.resources.game_quick_math
import uz.matharena.designsystem.resources.ic_back
import uz.matharena.designsystem.resources.ic_check
import uz.matharena.designsystem.resources.ic_close
import uz.matharena.designsystem.resources.ic_settings
import uz.matharena.designsystem.resources.icon_coin
import uz.matharena.designsystem.resources.icon_fire
import uz.matharena.designsystem.resources.icon_star
import uz.matharena.designsystem.resources.owl_encouraging
import uz.matharena.designsystem.resources.owl_happy
import uz.matharena.designsystem.resources.owl_thinking

enum class OwlMood { HAPPY, THINKING, ENCOURAGING }

/** Loyiha rasmlari (design/svg dan tools/svg2vector.py bilan yaratilgan). */
object Images {
    @Composable
    fun owl(mood: OwlMood): Painter = painterResource(
        when (mood) {
            OwlMood.HAPPY -> Res.drawable.owl_happy
            OwlMood.THINKING -> Res.drawable.owl_thinking
            OwlMood.ENCOURAGING -> Res.drawable.owl_encouraging
        },
    )

    /** 1-bosqichda bitta avatar bor; qolgan 11 tasi 2-bosqichda chiziladi. */
    @Composable
    fun avatar(@Suppress("UNUSED_PARAMETER") avatarId: Int): Painter = painterResource(Res.drawable.avatar_fox)

    val appIcon @Composable get() = painterResource(Res.drawable.app_icon)
    val coin @Composable get() = painterResource(Res.drawable.icon_coin)
    val star @Composable get() = painterResource(Res.drawable.icon_star)
    val fire @Composable get() = painterResource(Res.drawable.icon_fire)
    val quickMath @Composable get() = painterResource(Res.drawable.game_quick_math)
    val close @Composable get() = painterResource(Res.drawable.ic_close)
    val back @Composable get() = painterResource(Res.drawable.ic_back)
    val settings @Composable get() = painterResource(Res.drawable.ic_settings)
    val check @Composable get() = painterResource(Res.drawable.ic_check)
}
