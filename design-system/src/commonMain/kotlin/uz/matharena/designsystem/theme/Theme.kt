package uz.matharena.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.ThemeMode
import uz.matharena.designsystem.i18n.LocalStrings
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.i18n.stringsFor

/** O'lchamlar. Barcha tugmalar kamida 48 dp; 1–4-sinf rejimida yanada qulay. */
data class Dimensions(
    val buttonHeight: Dp,
    val answerButtonHeight: Dp,
    val screenPadding: Dp = 18.dp,
    val gap: Dp = 14.dp,
)

private val StandardDimensions = Dimensions(buttonHeight = 56.dp, answerButtonHeight = 72.dp)
private val PrimaryGradeDimensions = Dimensions(buttonHeight = 68.dp, answerButtonHeight = 84.dp)

/** `true` — bezak animatsiyalari (portlash, silkinish, sakrash, o'tishlar) o'chiriladi. */
val LocalReduceMotion = staticCompositionLocalOf { false }

val LocalDimensions = staticCompositionLocalOf { StandardDimensions }

private val MathArenaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
)

@Composable
fun MathArenaTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    language: AppLanguage = AppLanguage.UZBEK,
    largeMode: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(
        LocalExtraColors provides if (dark) DarkExtraColors else LightExtraColors,
        LocalStrings provides stringsFor(language),
        LocalDimensions provides if (largeMode) PrimaryGradeDimensions else StandardDimensions,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = mathArenaTypography(scale = if (largeMode) 1.15f else 1f),
            shapes = MathArenaShapes,
            content = content,
        )
    }
}

object MathArena {
    val extraColors: ExtraColors
        @Composable @ReadOnlyComposable get() = LocalExtraColors.current

    val strings: Strings
        @Composable @ReadOnlyComposable get() = LocalStrings.current

    val dimensions: Dimensions
        @Composable @ReadOnlyComposable get() = LocalDimensions.current

    @Composable
    @ReadOnlyComposable
    fun gameWorld(gameId: String): GameWorldColors = gameWorldColors(gameId, LocalExtraColors.current.isDark)
}
