package uz.matharena.designsystem.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.designsystem.theme.tabularNumbers

/** Rangli, qora ramkasiz silliq XP/progress chizig'i ([fraction] 0..1). */
@Composable
fun XpBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = MathArena.extraColors.accent,
) {
    val reduceMotion = LocalReduceMotion.current
    val extra = MathArena.extraColors
    val clamped = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(stiffness = if (reduceMotion) Spring.StiffnessHigh else Spring.StiffnessLow),
        label = "xp_bar_fill",
    )
    val fill = if (reduceMotion) clamped else animated
    val shape = RoundedCornerShape(7.dp)
    val track = if (extra.isDark) Color(0xFF243459) else Color(0xFFE5ECFA)
    Box(
        modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(shape)
            .background(track),
    ) {
        if (fill > 0.01f) {
            Box(
                Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(color),
            )
        }
    }
}

/** Yumshoq oq/ko'k stiker nishon (olov, tanga). Keskin qora chiziqsiz, engil soya bilan. */
@Composable
fun StatChip(icon: Painter, value: String, description: String, modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val extra = MathArena.extraColors
    var pulse by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(value) {
        if (!reduceMotion) pulse = 1.14f
    }
    val scale by animateFloatAsState(
        targetValue = if (pulse > 1f) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 450f),
        finishedListener = { pulse = 1f },
        label = "stat_chip_pop",
    )
    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = if (reduceMotion) 1f else scale
                scaleY = if (reduceMotion) 1f else scale
            }
            .shadow(elevation = if (extra.isDark) 0.dp else 3.dp, shape = CircleShape, spotColor = Color(0xFF17203A).copy(alpha = 0.16f))
            .clip(CircleShape)
            .background(if (extra.isDark) Color(0xFF1D2C4D) else Color.White)
            .border(1.dp, if (extra.isDark) Color(0xFF334978) else Color(0xFFE0E8FA), CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .clearAndSetSemantics { contentDescription = "$description: $value" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
