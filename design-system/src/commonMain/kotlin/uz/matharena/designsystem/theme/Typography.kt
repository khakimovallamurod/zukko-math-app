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
import uz.matharena.designsystem.resources.unbounded

/**
 * Unbounded — sarlavhalar, ballar va asosiy raqamlar uchun (o‘, g‘ lotin harflari tekshirilgan).
 * Nunito — matnlar, tushuntirishlar va tugma izohlari uchun.
 */
@Composable
internal fun unboundedFamily(): FontFamily = FontFamily(
    Font(Res.font.unbounded, FontWeight.Normal),
    Font(Res.font.unbounded, FontWeight.Medium),
    Font(Res.font.unbounded, FontWeight.SemiBold),
    Font(Res.font.unbounded, FontWeight.Bold),
    Font(Res.font.unbounded, FontWeight.ExtraBold),
    Font(Res.font.unbounded, FontWeight.Black),
)

@Composable
internal fun nunitoFamily(): FontFamily = FontFamily(
    Font(Res.font.nunito, FontWeight.Normal),
    Font(Res.font.nunito, FontWeight.Medium),
    Font(Res.font.nunito, FontWeight.SemiBold),
    Font(Res.font.nunito, FontWeight.Bold),
    Font(Res.font.nunito, FontWeight.ExtraBold),
    Font(Res.font.nunito, FontWeight.Black),
)

/** Misol va jadval raqamlari ustun bo'lib tekislanishi uchun. */
fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "tnum")

/** [scale] — 1–4-sinf uchun kattalashtirilgan shrift (1,18 — Unbounded kengligi hisobga olingan). */
@Composable
internal fun mathArenaTypography(scale: Float): Typography {
    val display = unboundedFamily()
    val body = nunitoFamily()
    fun heading(size: Int, weight: FontWeight, line: Int, spacing: Float = -0.3f) = TextStyle(
        fontFamily = display,
        fontWeight = weight,
        fontSize = (size * scale).sp,
        lineHeight = (line * scale).sp,
        letterSpacing = spacing.sp,
    )
    fun text(size: Int, weight: FontWeight, line: Int) = TextStyle(
        fontFamily = body,
        fontWeight = weight,
        fontSize = (size * scale).sp,
        lineHeight = (line * scale).sp,
    )
    return Typography(
        displayLarge = heading(42, FontWeight.Black, 50, -0.6f).tabularNumbers(),
        displayMedium = heading(34, FontWeight.Black, 42, -0.4f).tabularNumbers(),
        displaySmall = heading(26, FontWeight.ExtraBold, 34, -0.3f),
        headlineLarge = heading(24, FontWeight.ExtraBold, 32, -0.3f),
        headlineMedium = heading(21, FontWeight.ExtraBold, 28, -0.2f),
        headlineSmall = heading(18, FontWeight.Bold, 25, -0.1f),
        titleLarge = heading(17, FontWeight.Bold, 24, -0.1f),
        titleMedium = text(17, FontWeight.Bold, 24),
        titleSmall = text(15, FontWeight.Bold, 20),
        bodyLarge = text(17, FontWeight.Normal, 24),
        bodyMedium = text(15, FontWeight.Normal, 22),
        bodySmall = text(13, FontWeight.Normal, 18),
        labelLarge = text(16, FontWeight.ExtraBold, 21),
        labelMedium = text(14, FontWeight.Bold, 18),
        labelSmall = text(12, FontWeight.Bold, 16),
    )
}
