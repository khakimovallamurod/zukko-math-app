package uz.matharena.app.badges

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.rewards.Badge

private val grayscale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

@Composable
fun BadgesScreen(progress: Flow<PlayerProgress>, onBack: () -> Unit) {
    val strings = MathArena.strings
    val current by progress.collectAsState(PlayerProgress())
    Column(Modifier.fillMaxSize()) {
        BackTopBar("${strings.badgesTitle}: ${current.badges.size} / ${Badge.entries.size}", onBack)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            contentPadding = PaddingValues(MathArena.dimensions.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(Badge.entries, key = { it.code }) { badge ->
                val earned = badge.code in current.badges
                val name = strings.badgeName(badge.code)
                val condition = strings.badgeCondition(badge.code)
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics {
                        contentDescription = "$name. $condition. " + if (earned) "" else strings.badgeLocked
                    },
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(
                            Images.badge(badge.code),
                            contentDescription = null,
                            colorFilter = if (earned) null else grayscale,
                            modifier = Modifier.size(80.dp).alpha(if (earned) 1f else 0.45f),
                        )
                        Text(name, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        Text(condition, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = MathArena.extraColors.muted)
                        if (!earned) Text(strings.badgeLocked, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
