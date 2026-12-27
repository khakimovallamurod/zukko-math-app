package uz.matharena.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import uz.matharena.designsystem.resources.Res
import uz.matharena.designsystem.resources.nunito

@Composable
internal fun nunitoFamily(): FontFamily = FontFamily(
    Font(Res.font.nunito, FontWeight.Normal),
    Font(Res.font.nunito, FontWeight.SemiBold),
    Font(Res.font.nunito, FontWeight.Bold),
    Font(Res.font.nunito, FontWeight.ExtraBold),
    Font(Res.font.nunito, FontWeight.Black),
)

/** [scale] — 1–4-sinf uchun kattalashtirilgan shrift (1,25). */
@Composable
internal fun mathArenaTypography(scale: Float): Typography {
    val family = nunitoFamily()
    fun style(size: Int, weight: FontWeight, line: Int) =
        TextStyle(fontFamily = family, fontWeight = weight, fontSize = (size * scale).sp, lineHeight = (line * scale).sp)
    return Typography(
        displayLarge = style(48, FontWeight.Black, 56),
        displayMedium = style(40, FontWeight.Black, 48),
        displaySmall = style(32, FontWeight.ExtraBold, 40),
        headlineLarge = style(28, FontWeight.ExtraBold, 36),
        headlineMedium = style(24, FontWeight.ExtraBold, 32),
        headlineSmall = style(20, FontWeight.Bold, 28),
        titleLarge = style(20, FontWeight.Bold, 26),
        titleMedium = style(17, FontWeight.Bold, 24),
        titleSmall = style(15, FontWeight.Bold, 20),
        bodyLarge = style(17, FontWeight.Normal, 24),
        bodyMedium = style(15, FontWeight.Normal, 22),
        bodySmall = style(13, FontWeight.Normal, 18),
        labelLarge = style(17, FontWeight.ExtraBold, 22),
        labelMedium = style(14, FontWeight.Bold, 18),
        labelSmall = style(12, FontWeight.Bold, 16),
    )
}
