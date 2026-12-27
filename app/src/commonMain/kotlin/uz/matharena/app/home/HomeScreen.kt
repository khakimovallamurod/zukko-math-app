package uz.matharena.app.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import uz.matharena.core.profile.Profile
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.StatChip
import uz.matharena.designsystem.components.XpBar
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.score.LevelProgress

@Composable
fun HomeScreen(profile: Profile, onQuickMath: () -> Unit, onSettings: () -> Unit) {
    val strings = MathArena.strings
    val level = LevelProgress.fromTotalXp(profile.totalXp)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(
                Images.avatar(profile.avatarId),
                contentDescription = strings.avatarDescription,
                modifier = Modifier.size(64.dp).clip(CircleShape),
            )
            Column(Modifier.weight(1f)) {
                Text(profile.nickname, style = MaterialTheme.typography.titleLarge)
                Text(strings.gradeLabel(profile.grade.value), style = MaterialTheme.typography.bodyMedium, color = MathArena.extraColors.muted)
            }
            StatChip(Images.coin, profile.coins.toString(), strings.coinsDescription)
            IconButton(onClick = onSettings, modifier = Modifier.size(56.dp)) {
                Icon(Images.settings, contentDescription = strings.settings, modifier = Modifier.size(28.dp))
            }
        }

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.level(level.level), style = MaterialTheme.typography.titleMedium)
                    Text(strings.xpProgress(level.xpIntoLevel, level.xpForNextLevel), style = MaterialTheme.typography.bodyMedium)
                }
                XpBar(level.fraction)
            }
        }

        Text(strings.gamesTitle, style = MaterialTheme.typography.headlineSmall)
        Card(
            onClick = onQuickMath,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(Images.quickMath, contentDescription = null, modifier = Modifier.size(72.dp))
                Column(Modifier.padding(start = 16.dp)) {
                    Text(strings.quickMathTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(strings.quickMathSubtitle, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Text(strings.unsyncedNote, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
    }
}
