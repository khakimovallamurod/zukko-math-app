package uz.matharena.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.MathArena

/** Bo'lim sarlavhasi; o'ngda ixtiyoriy havola ("Hammasi →"). */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) { Text(action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Plitka: rasm, sarlavha, ixtiyoriy izoh. Ikki ustunli to'rda ishlatiladi; matn 2 qatorgacha, sig'masa "…".
 */
@Composable
fun ActionTile(
    icon: Painter,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accent: Color? = null,
) {
    val colors = MaterialTheme.colorScheme
    PressableSurface(
        onClick = onClick,
        background = SolidColor(colors.surface),
        shadowColor = colors.primary.copy(alpha = 0.35f),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(14.dp),
        contentAlignment = Alignment.TopStart,
        modifier = modifier.heightIn(min = 132.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Image(icon, contentDescription = null, modifier = Modifier.size(48.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent ?: MathArena.extraColors.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Ikki ustunli plitkalar to'ri (LazyGrid emas: bosh sahifa bitta aylantiriladigan ustun ichida). */
@Composable
fun <T> TwoColumnGrid(items: List<T>, modifier: Modifier = Modifier, cell: @Composable (T, Modifier) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item -> cell(item, Modifier.weight(1f)) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Katta rangli karta (bosh sahifadagi asosiy harakat uchun). */
@Composable
fun HeroCard(
    icon: Painter,
    title: String,
    body: String,
    status: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    PressableSurface(
        onClick = onClick,
        background = Brush.linearGradient(listOf(colors.primary, colors.primary.blend(Color(0xFFFF8FB1), 0.45f))),
        shadowColor = colors.primary,
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(18.dp),
        contentAlignment = Alignment.CenterStart,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(icon, contentDescription = null, modifier = Modifier.size(64.dp))
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = colors.onPrimary)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.onPrimary)
                if (status != null) {
                    Text(status, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onPrimary, textAlign = TextAlign.Start)
                }
            }
        }
    }
}
