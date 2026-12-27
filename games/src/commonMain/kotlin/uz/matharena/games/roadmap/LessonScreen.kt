package uz.matharena.games.roadmap

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.AutoRead
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.EmptyView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LocalSpeech
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.components.SpeakButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.games.common.localizeSolutionLine

/** "Bilib ol": boyqush mavzuni bir necha kartochkada tushuntiradi. Oxirgisida [onDone]. */
@Composable
fun LessonScreen(topicCode: String, onDone: () -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    val cards = Lessons.forTopic(topicCode, LocalSpeech.current.language)
    var index by rememberSaveable(topicCode) { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        BackTopBar("${strings.stepLearn}: ${strings.topicName(topicCode)}", onBack)
        val card = cards.getOrNull(index)
        if (card == null) {
            EmptyView(strings.gradeComingSoon)
            return@Column
        }
        val spoken = card.title + ". " + card.body
        AutoRead(spoken)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${index + 1} / ${cards.size}", style = MaterialTheme.typography.titleMedium, color = MathArena.extraColors.muted)
            Image(Images.owl(OwlMood.HAPPY), contentDescription = strings.owlDescription, modifier = Modifier.size(120.dp))
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(card.title, style = MaterialTheme.typography.headlineSmall)
                        Text(card.body, style = MaterialTheme.typography.bodyLarge)
                        card.example.forEach { line ->
                            Text(
                                strings.localizeSolutionLine(line),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Start,
                            )
                        }
                    }
                    SpeakButton(spoken, Modifier.align(Alignment.TopEnd))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (index > 0) SecondaryButton(strings.back, onClick = { index-- }, modifier = Modifier.weight(1f))
                val last = index == cards.lastIndex
                PrimaryButton(
                    if (last) strings.lessonDone else strings.lessonNext,
                    onClick = { if (last) onDone() else index++ },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
