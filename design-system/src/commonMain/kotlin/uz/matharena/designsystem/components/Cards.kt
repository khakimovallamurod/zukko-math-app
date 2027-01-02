package uz.matharena.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.MathArena

/** Bo'lim sarlavhasi; xohlasa qo'lda chizilgandek tagchiziq va o'ngda havola. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    underlineColor: Color? = null,
) {
    Row(modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (underlineColor != null) {
            HandUnderlineText(
                text = title,
                underlineColor = underlineColor,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
        }
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Yumshoq stiker plitka: har bir o'yinning o'z rangli foni va doirasi bor,
 * keskin qora ramkalarsiz, juft kartalar bir xil balandlikda.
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
    val extra = MathArena.extraColors
    val barColor = accent ?: colors.primary
    val iconBg = if (extra.isDark) barColor.copy(alpha = 0.22f) else barColor.copy(alpha = 0.13f)
    val borderColor = if (extra.isDark) barColor.copy(alpha = 0.34f) else barColor.copy(alpha = 0.24f)
    val shadowColor = if (extra.isDark) Color(0xFF040711).copy(alpha = 0.58f) else barColor.copy(alpha = 0.18f)

    StickerSurface(
        onClick = onClick,
        containerColor = colors.surface.copy(alpha = if (extra.isDark) 0.92f else 0.98f),
        borderColor = borderColor,
        shadowColor = shadowColor,
        borderWidth = 1.4.dp,
        shadowOffset = 3.5.dp,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(14.dp),
        contentAlignment = Alignment.TopStart,
        modifier = modifier.heightIn(min = 148.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(icon, contentDescription = null, modifier = Modifier.size(38.dp))
                }
                Box(
                    Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(barColor.copy(alpha = 0.7f)),
                )
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(Modifier.weight(1f, fill = true))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (extra.isDark) extra.muted else barColor.blend(extra.ink, 0.45f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Ikki ustunli plitkalar to'ri — bir qatordagi ikkala karta bir xil balandlikda! */
@Composable
fun <T> TwoColumnGrid(items: List<T>, modifier: Modifier = Modifier, cell: @Composable (T, Modifier) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { item -> cell(item, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Yorqin ko'k asosiy karta (gradientsiz, keskin qora ramkasiz, oq kontrastli matn). */
@Composable
fun HeroCard(
    icon: Painter,
    title: String,
    body: String,
    status: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = MathArena.extraColors
    val cardColor = if (extra.isDark) Color(0xFF315BE3) else Color(0xFF2F5BEA)
    val lipColor = if (extra.isDark) Color(0xFF172E85) else Color(0xFF1C3EB0)

    StickerSurface(
        onClick = onClick,
        containerColor = cardColor,
        borderColor = if (extra.isDark) Color(0xFF5D83FF).copy(alpha = 0.55f) else Color(0xFF264ED6),
        shadowColor = lipColor,
        borderWidth = 1.dp,
        shadowOffset = 5.dp,
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(18.dp),
        contentAlignment = Alignment.CenterStart,
        modifier = modifier.fillMaxWidth(),
    ) {
        // Yengil dekorativ doira (chuqurlik uchun, ortiqcha bezaksiz)
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 26.dp, y = (-26).dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-18).dp, y = 26.dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFC53D).copy(alpha = 0.16f)),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.18f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(icon, contentDescription = null, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                if (status != null) {
                    Box(
                        Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFC53D))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            status,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF17203A),
                            textAlign = TextAlign.Start,
                        )
                    }
                }
            }
        }
    }
}
