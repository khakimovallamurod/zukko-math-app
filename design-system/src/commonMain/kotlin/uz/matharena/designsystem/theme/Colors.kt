package uz.matharena.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Zukko Matematika "Smart Notebook" brend ranglari. */
object BrandColors {
    val Background = Color(0xFFF3F7FF)
    val Ink = Color(0xFF17203A)
    val Blue = Color(0xFF2F5BEA)
    val Yellow = Color(0xFFFFC53D)
    val Mint = Color(0xFF17B890)
    val Coral = Color(0xFFFF5A5F)

    // Backward-compatible semantic aliases
    val Primary = Blue
    val Success = Mint
    val Accent = Yellow
    val Error = Coral
}

/** Material ColorScheme'da bo'lmagan daftar va stiker ranglari. */
@Immutable
data class ExtraColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val errorSoft: Color,
    val muted: Color,
    val ink: Color = BrandColors.Ink,
    val paper: Color = Color.White,
    val gridLine: Color = Color(0xFF2F5BEA).copy(alpha = 0.06f),
    val marginRule: Color = Color(0xFFFF5A5F).copy(alpha = 0.14f),
    val yellowSoft: Color = Color(0xFFFFF3C7),
    val blueSoft: Color = Color(0xFFE7EEFF),
    val coralSoft: Color = Color(0xFFFFE7E8),
    val teal: Color = Color(0xFF0D9488),
    val sky: Color = Color(0xFF2FA4E7),
    val isDark: Boolean = false,
)

/** Har bir o'yin uchun alohida daftar bobi ranglari. */
@Immutable
data class GameWorldColors(
    val accent: Color,
    val onAccent: Color,
    val secondary: Color,
    val background: Color,
    val softSurface: Color,
)

internal val LightColors: ColorScheme = lightColorScheme(
    primary = BrandColors.Blue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6EDFF),
    onPrimaryContainer = Color(0xFF142D85),
    secondary = BrandColors.Yellow,
    onSecondary = BrandColors.Ink,
    secondaryContainer = Color(0xFFFFF2C2),
    onSecondaryContainer = Color(0xFF473100),
    tertiary = BrandColors.Mint,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD7F7EE),
    onTertiaryContainer = Color(0xFF004736),
    error = BrandColors.Coral,
    onError = Color.White,
    errorContainer = Color(0xFFFFE6E7),
    onErrorContainer = Color(0xFF6B1014),
    background = BrandColors.Background,
    onBackground = BrandColors.Ink,
    surface = Color.White,
    onSurface = BrandColors.Ink,
    surfaceVariant = Color(0xFFE6EEFC),
    onSurfaceVariant = Color(0xFF475575),
    outline = Color(0xFFC8D5EE),
    outlineVariant = Color(0xFFE2EAFA),
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF6B8EFF),
    onPrimary = Color(0xFF0A1433),
    primaryContainer = Color(0xFF1D337A),
    onPrimaryContainer = Color(0xFFE6EDFF),
    secondary = Color(0xFFFFD15C),
    onSecondary = Color(0xFF2A1D00),
    secondaryContainer = Color(0xFF4A3700),
    onSecondaryContainer = Color(0xFFFFF0B8),
    tertiary = Color(0xFF32D4AB),
    onTertiary = Color(0xFF002E22),
    tertiaryContainer = Color(0xFF0B4E3D),
    onTertiaryContainer = Color(0xFFD2F7EC),
    error = Color(0xFFFF7478),
    onError = Color(0xFF3B0508),
    errorContainer = Color(0xFF5A1A1E),
    onErrorContainer = Color(0xFFFFDFE0),
    background = Color(0xFF0F1629),
    onBackground = Color(0xFFF3F6FF),
    surface = Color(0xFF18223C),
    onSurface = Color(0xFFF3F6FF),
    surfaceVariant = Color(0xFF222F52),
    onSurfaceVariant = Color(0xFFA9B7D6),
    outline = Color(0xFF425480),
    outlineVariant = Color(0xFF28375B),
)

internal val LightExtraColors = ExtraColors(
    success = BrandColors.Mint,
    onSuccess = Color.White,
    successContainer = Color(0xFFD7F7EE),
    accent = BrandColors.Yellow,
    onAccent = BrandColors.Ink,
    errorSoft = Color(0xFFFFE6E7),
    muted = Color(0xFF515E7D),
    ink = BrandColors.Ink,
    paper = Color.White,
    gridLine = BrandColors.Blue.copy(alpha = 0.065f),
    marginRule = BrandColors.Coral.copy(alpha = 0.14f),
    yellowSoft = Color(0xFFFFF3C7),
    blueSoft = Color(0xFFE7EEFF),
    coralSoft = Color(0xFFFFE7E8),
    teal = Color(0xFF0D9488),
    sky = Color(0xFF2FA4E7),
    isDark = false,
)

internal val DarkExtraColors = ExtraColors(
    success = Color(0xFF32D4AB),
    onSuccess = Color(0xFF002E22),
    successContainer = Color(0xFF0E4436),
    accent = Color(0xFFFFD15C),
    onAccent = Color(0xFF2A1D00),
    errorSoft = Color(0xFF4C1C20),
    muted = Color(0xFFA4B2D1),
    ink = Color(0xFFE8EEFF),
    paper = Color(0xFF18223C),
    gridLine = Color(0xFF8FB0FF).copy(alpha = 0.07f),
    marginRule = Color(0xFFFF7478).copy(alpha = 0.14f),
    yellowSoft = Color(0xFF3D3008),
    blueSoft = Color(0xFF1B2B5C),
    coralSoft = Color(0xFF441B1E),
    teal = Color(0xFF2DD4BF),
    sky = Color(0xFF56C2F5),
    isDark = true,
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

/** Har bir o'yinning o'z rang olami (yorug' va qorong'i mavzu uchun). */
fun gameWorldColors(gameId: String, dark: Boolean): GameWorldColors = if (!dark) {
    when (gameId) {
        "quick_math" -> GameWorldColors(BrandColors.Blue, Color.White, BrandColors.Yellow, Color(0xFFF3F6FF), Color(0xFFE6EDFF))
        "bridge" -> GameWorldColors(BrandColors.Mint, Color.White, Color(0xFF2FA4E7), Color(0xFFF1FBF8), Color(0xFFD9F5EC))
        "sequence" -> GameWorldColors(Color(0xFFE09B00), BrandColors.Ink, BrandColors.Blue, Color(0xFFFFFBF0), Color(0xFFFFF1C2))
        "balance" -> GameWorldColors(BrandColors.Coral, Color.White, BrandColors.Mint, Color(0xFFFFF5F5), Color(0xFFFFE5E6))
        "pizza" -> GameWorldColors(Color(0xFFE88B14), Color.White, BrandColors.Coral, Color(0xFFFFFAF0), Color(0xFFFFECC4))
        "boss" -> GameWorldColors(BrandColors.Coral, Color.White, BrandColors.Ink, Color(0xFFFFF3F3), Color(0xFFFFE1E2))
        "test" -> GameWorldColors(BrandColors.Ink, Color.White, BrandColors.Blue, Color(0xFFF6F8FC), Color(0xFFE6ECF7))
        "sudoku" -> GameWorldColors(BrandColors.Mint, Color.White, BrandColors.Blue, Color(0xFFF2FBF9), Color(0xFFDDF5EE))
        "tangram" -> GameWorldColors(Color(0xFF0D9488), Color.White, BrandColors.Yellow, Color(0xFFF1FAF9), Color(0xFFD8F3EF))
        "anzan" -> GameWorldColors(BrandColors.Blue, Color.White, BrandColors.Mint, Color(0xFFF2F6FF), Color(0xFFE2EBFF))
        "digit_span" -> GameWorldColors(Color(0xFF0D9488), Color.White, BrandColors.Yellow, Color(0xFFF1FAF9), Color(0xFFD9F3EE))
        "grid_memory" -> GameWorldColors(Color(0xFFD69000), BrandColors.Ink, BrandColors.Blue, Color(0xFFFFFBF0), Color(0xFFFFF0C0))
        "schulte" -> GameWorldColors(BrandColors.Mint, Color.White, BrandColors.Ink, Color(0xFFF2FBF8), Color(0xFFDDF5EC))
        "stroop" -> GameWorldColors(BrandColors.Ink, Color.White, BrandColors.Coral, Color(0xFFF7F8FC), Color(0xFFE9EDF7))
        "iq" -> GameWorldColors(BrandColors.Blue, Color.White, BrandColors.Coral, Color(0xFFF3F6FF), Color(0xFFE5ECFF))
        "workout" -> GameWorldColors(BrandColors.Blue, Color.White, BrandColors.Yellow, Color(0xFFF3F6FF), Color(0xFFE5ECFF))
        else -> GameWorldColors(BrandColors.Blue, Color.White, BrandColors.Yellow, BrandColors.Background, Color(0xFFE7EEFF))
    }
} else {
    when (gameId) {
        "quick_math" -> GameWorldColors(Color(0xFF6B8EFF), Color(0xFF0A1433), Color(0xFFFFD15C), Color(0xFF0F1629), Color(0xFF1A2850))
        "bridge" -> GameWorldColors(Color(0xFF32D4AB), Color(0xFF002E22), Color(0xFF56C2F5), Color(0xFF0B1C1E), Color(0xFF123632))
        "sequence" -> GameWorldColors(Color(0xFFFFD15C), Color(0xFF2B1E00), Color(0xFF6B8EFF), Color(0xFF1C180E), Color(0xFF352C12))
        "balance" -> GameWorldColors(Color(0xFFFF7478), Color(0xFF3B0508), Color(0xFF32D4AB), Color(0xFF1D1216), Color(0xFF381E24))
        "pizza" -> GameWorldColors(Color(0xFFFFB74D), Color(0xFF2F1900), Color(0xFFFF7478), Color(0xFF1F160E), Color(0xFF3B2814))
        "boss" -> GameWorldColors(Color(0xFFFF7478), Color(0xFF3B0508), Color(0xFFFFD15C), Color(0xFF1D1114), Color(0xFF3A1A20))
        "test" -> GameWorldColors(Color(0xFF8AA4EE), Color(0xFF0B142C), Color(0xFFFFD15C), Color(0xFF101729), Color(0xFF1C2744))
        "sudoku" -> GameWorldColors(Color(0xFF32D4AB), Color(0xFF002E22), Color(0xFF6B8EFF), Color(0xFF0D1B1C), Color(0xFF143533))
        "tangram" -> GameWorldColors(Color(0xFF2DD4BF), Color(0xFF002B26), Color(0xFFFFD15C), Color(0xFF0D1B1E), Color(0xFF153636))
        "anzan" -> GameWorldColors(Color(0xFF6B8EFF), Color(0xFF0A1433), Color(0xFF32D4AB), Color(0xFF0F1629), Color(0xFF1B2B54))
        "digit_span" -> GameWorldColors(Color(0xFF2DD4BF), Color(0xFF002B26), Color(0xFFFFD15C), Color(0xFF0D1C1C), Color(0xFF143634))
        "grid_memory" -> GameWorldColors(Color(0xFFFFD15C), Color(0xFF2B1E00), Color(0xFF6B8EFF), Color(0xFF1B170F), Color(0xFF352C14))
        "schulte" -> GameWorldColors(Color(0xFF32D4AB), Color(0xFF002E22), Color(0xFFF3F6FF), Color(0xFF0D1B18), Color(0xFF15362E))
        "stroop" -> GameWorldColors(Color(0xFFA8BCFF), Color(0xFF0B142C), Color(0xFFFF7478), Color(0xFF11182C), Color(0xFF202A48))
        "iq" -> GameWorldColors(Color(0xFF6B8EFF), Color(0xFF0A1433), Color(0xFFFF7478), Color(0xFF10172B), Color(0xFF1C2952))
        "workout" -> GameWorldColors(Color(0xFF6B8EFF), Color(0xFF0A1433), Color(0xFFFFD15C), Color(0xFF0F1629), Color(0xFF1A2850))
        else -> GameWorldColors(Color(0xFF6B8EFF), Color(0xFF0A1433), Color(0xFFFFD15C), Color(0xFF0F1629), Color(0xFF1D2C58))
    }
}
