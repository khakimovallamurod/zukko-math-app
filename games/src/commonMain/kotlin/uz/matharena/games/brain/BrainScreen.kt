package uz.matharena.games.brain

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import uz.matharena.core.skill.Skills
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.rewards.GameIds

/** Aql mashqlari bo'limi: har mashq kartasida shaxsiy rekord. */
@Composable
fun BrainScreen(records: Flow<Map<String, Int>>, onOpen: (gameId: String) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    val best by records.collectAsState(initial = emptyMap())
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.brainTitle, onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.brainSubtitle, style = MaterialTheme.typography.titleMedium)
            ExerciseCard(GameIds.ANZAN, recordText(strings, GameIds.ANZAN, best), onOpen)
            ExerciseCard(GameIds.TRICKS, null, onOpen)
            ExerciseCard(GameIds.DIGIT_SPAN, recordText(strings, GameIds.DIGIT_SPAN, best), onOpen)
            ExerciseCard(GameIds.GRID_MEMORY, recordText(strings, GameIds.GRID_MEMORY, best), onOpen)
        }
    }
}

private fun recordText(strings: Strings, gameId: String, best: Map<String, Int>): String {
    val value = when (gameId) {
        GameIds.ANZAN -> best[Skills.ANZAN]?.let(strings::brainLevel)
        GameIds.GRID_MEMORY -> best[Skills.GRID]?.let(strings::brainLevel)
        GameIds.DIGIT_SPAN -> listOfNotNull(
            best[Skills.SPAN_FORWARD]?.let { strings.spanForward + ": " + it },
            best[Skills.SPAN_BACKWARD]?.let { strings.spanBackward + ": " + it },
        ).joinToString(" · ").ifEmpty { null }
        else -> null
    }
    return if (value == null) strings.brainNoRecord else strings.brainRecord(value)
}

@Composable
private fun ExerciseCard(gameId: String, record: String?, onOpen: (String) -> Unit) {
    val strings = MathArena.strings
    Card(
        onClick = { onOpen(gameId) },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(Images.game(gameId), contentDescription = null, modifier = Modifier.size(64.dp))
            Column(Modifier.padding(start = 16.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.gameTitle(gameId), style = MaterialTheme.typography.titleLarge)
                Text(strings.gameSubtitle(gameId), style = MaterialTheme.typography.bodyMedium)
                if (record != null) {
                    Text(record, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
