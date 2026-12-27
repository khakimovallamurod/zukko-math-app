package uz.matharena.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Brend ranglari (prompt, 10-bo'lim). */
object BrandColors {
    val Primary = Color(0xFF5B4BDB)
    val Success = Color(0xFF22B573)
    val Accent = Color(0xFFFFB020)
    val Error = Color(0xFFF0616D)
    val Background = Color(0xFFF7F6FF)
}

/** Material ColorScheme'da yo'q qo'shimcha ranglar. */
@Immutable
data class ExtraColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val errorSoft: Color,
    val muted: Color,
)

internal val LightColors: ColorScheme = lightColorScheme(
    primary = BrandColors.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDEAFF),
    onPrimaryContainer = Color(0xFF2E2580),
    secondary = BrandColors.Accent,
    onSecondary = Color(0xFF3A2600),
    error = BrandColors.Error,
    onError = Color.White,
    background = BrandColors.Background,
    onBackground = Color(0xFF1E1A3D),
    surface = Color.White,
    onSurface = Color(0xFF1E1A3D),
    surfaceVariant = Color(0xFFEDEAFF),
    onSurfaceVariant = Color(0xFF4B4775),
    outline = Color(0xFFC9C2FF),
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF9D92FF),
    onPrimary = Color(0xFF1A1259),
    primaryContainer = Color(0xFF3A2FA0),
    onPrimaryContainer = Color(0xFFEDEAFF),
    secondary = Color(0xFFFFC24D),
    onSecondary = Color(0xFF3A2600),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF4A0010),
    background = Color(0xFF15132B),
    onBackground = Color(0xFFF1EFFF),
    surface = Color(0xFF211E3D),
    onSurface = Color(0xFFF1EFFF),
    surfaceVariant = Color(0xFF2D2952),
    onSurfaceVariant = Color(0xFFC9C4EE),
    outline = Color(0xFF4B4775),
)

internal val LightExtraColors = ExtraColors(
    success = BrandColors.Success,
    onSuccess = Color.White,
    successContainer = Color(0xFFDDF6EA),
    accent = BrandColors.Accent,
    onAccent = Color(0xFF3A2600),
    errorSoft = Color(0xFFFDE4E6),
    muted = Color(0xFF6B6890),
)

internal val DarkExtraColors = ExtraColors(
    success = Color(0xFF3FD08C),
    onSuccess = Color(0xFF00391F),
    successContainer = Color(0xFF14432E),
    accent = Color(0xFFFFC24D),
    onAccent = Color(0xFF3A2600),
    errorSoft = Color(0xFF4D1F27),
    muted = Color(0xFFA29EC6),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }
