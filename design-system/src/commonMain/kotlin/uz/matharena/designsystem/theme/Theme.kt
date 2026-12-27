package uz.matharena.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.ThemeMode
import uz.matharena.designsystem.i18n.LocalStrings
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.i18n.stringsFor

/** O'lchamlar. Tugma balandligi kamida 56 dp, 1–4-sinf rejimida 72 dp. */
data class Dimensions(
    val buttonHeight: Dp,
    val answerButtonHeight: Dp,
    val screenPadding: Dp = 20.dp,
    val gap: Dp = 16.dp,
)

private val StandardDimensions = Dimensions(buttonHeight = 56.dp, answerButtonHeight = 72.dp)
private val PrimaryGradeDimensions = Dimensions(buttonHeight = 72.dp, answerButtonHeight = 88.dp)

/** `true` — bezak animatsiyalari (yulduz portlashi, ekran o'tishlari) o'chiriladi. */
val LocalReduceMotion = androidx.compose.runtime.staticCompositionLocalOf { false }

val LocalDimensions = androidx.compose.runtime.staticCompositionLocalOf { StandardDimensions }

private val MathArenaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun MathArenaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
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
            typography = mathArenaTypography(scale = if (largeMode) 1.25f else 1f),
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
}
