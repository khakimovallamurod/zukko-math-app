package uz.matharena.games.roadmap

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.theme.MathArena

/** Mavzu bekati: uch qadam ketma-ket ochiladi. */
@Composable
fun StationScreen(
    station: Station.Topic,
    viewModel: RoadmapViewModel,
    onLearn: () -> Unit,
    onPractice: () -> Unit,
    onGame: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val learned = (state.stars[station.learnKey] ?: 0) > 0
    val practice = state.stars[station.practiceKey] ?: 0
    val game = state.stars[station.gameKey] ?: 0
    val gameTitle = strings.gameTitle(if (station.game == TopicGame.BRIDGE) "bridge" else "quick_math")
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.topicName(station.topicCode), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(Images.owl(if (practice > 0 && game > 0) OwlMood.HAPPY else OwlMood.THINKING), contentDescription = strings.owlDescription, modifier = Modifier.size(110.dp))
            StepCard(1, strings.stepLearn, done = learned, stars = null, unlocked = true, onClick = onLearn)
            StepCard(2, strings.stepPractice, done = practice > 0, stars = practice, unlocked = learned, onClick = onPractice)
            StepCard(3, "${strings.stepGame}: $gameTitle", done = game > 0, stars = game, unlocked = practice > 0, onClick = onGame)
        }
    }
}

@Composable
private fun StepCard(number: Int, title: String, done: Boolean, stars: Int?, unlocked: Boolean, onClick: () -> Unit) {
    val strings = MathArena.strings
    val status = when {
        !unlocked -> strings.stepLockedHint
        done -> "✓"
        else -> ""
    }
    Card(
        onClick = onClick,
        enabled = unlocked,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (done) MathArena.extraColors.successContainer else MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = "$number. $title. $status" + (stars?.let { ", $it / 3" } ?: "")
        },
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (unlocked) "$number" else "🔒", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(end = 16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (!unlocked) Text(strings.stepLockedHint, style = MaterialTheme.typography.bodySmall)
            }
            if (done && stars == null) Text("✓", style = MaterialTheme.typography.headlineMedium, color = MathArena.extraColors.success)
            if (stars != null) {
                Row {
                    repeat(3) { i -> Image(Images.star, contentDescription = null, modifier = Modifier.size(22.dp).alpha(if (i < stars) 1f else 0.2f)) }
                }
            }
        }
    }
}
