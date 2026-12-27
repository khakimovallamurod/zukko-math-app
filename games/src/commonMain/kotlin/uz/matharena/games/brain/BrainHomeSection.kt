package uz.matharena.games.brain

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.skill.Skills
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.rewards.GameIds

/**
 * Bosh ekrandagi aql bloki: kunlik miya mashqi, mantiq (IQ) va ikkita xotira mashqi rekordlari bilan,
 * pastda barcha aql mashqlariga havola.
 */
@Composable
fun BrainHomeSection(viewModel: BrainHubViewModel, onOpen: (gameId: String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        WorkoutCard(state, onClick = { onOpen(GameIds.WORKOUT) })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickTile(GameIds.IQ, state.records[Skills.LOGIC]?.let(strings::brainLevel), onOpen, Modifier.weight(1f))
            QuickTile(GameIds.DIGIT_SPAN, state.records[Skills.SPAN_FORWARD]?.let(strings::spanDigits), onOpen, Modifier.weight(1f))
            QuickTile(GameIds.GRID_MEMORY, state.records[Skills.GRID]?.let(strings::brainLevel), onOpen, Modifier.weight(1f))
        }
        TextButton(onClick = { onOpen(GameIds.BRAIN) }, modifier = Modifier.align(Alignment.End)) {
            Text(strings.brainTitle + " →", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun QuickTile(gameId: String, record: String?, onOpen: (String) -> Unit, modifier: Modifier) {
    val strings = MathArena.strings
    Card(
        onClick = { onOpen(gameId) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.heightIn(min = 150.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(Images.game(gameId), contentDescription = null, modifier = Modifier.size(52.dp))
            Text(strings.gameTitle(gameId), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
            if (record != null) {
                Text(strings.brainRecord(record), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            }
        }
    }
}
