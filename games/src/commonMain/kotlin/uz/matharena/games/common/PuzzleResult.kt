package uz.matharena.games.common

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena

/** Sudoku va Tangram yechilgandan keyingi blok. */
@Composable
internal fun PuzzleSolved(
    outcome: PuzzleOutcome?,
    saveStatus: SaveStatus,
    primaryLabel: String,
    onPrimary: () -> Unit,
    onHome: () -> Unit,
) {
    val strings = MathArena.strings
    PlaySoundOnce(Unit, SoundEffect.CELEBRATE)
    Box {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(Images.owl(OwlMood.HAPPY), contentDescription = strings.owlDescription, modifier = Modifier.size(110.dp))
        Text(strings.solved, style = MaterialTheme.typography.headlineMedium)
        if (outcome != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(strings.xpGained(outcome.xp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(strings.coinsGained(outcome.coins), style = MaterialTheme.typography.titleLarge)
            }
            RewardsCard(outcome.rewards)
        }
        when (saveStatus) {
            SaveStatus.SAVED -> Text(strings.savedOnDevice, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
            SaveStatus.FAILED -> Text(strings.saveFailed, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            SaveStatus.NONE -> Unit
        }
        PrimaryButton(primaryLabel, onPrimary)
        SecondaryButton(strings.toHome, onHome)
    }
    Confetti(Unit, Modifier.matchParentSize())
    }
}
