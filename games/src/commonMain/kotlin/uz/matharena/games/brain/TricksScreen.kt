package uz.matharena.games.brain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.topic.TopicCatalog
import uz.matharena.rewards.GameIds

/** Tez hisoblash usullari: barchasi ochiq (sinf so'ralmaydi), har birida "Bilib ol" va "Mashq". */
@Composable
fun TricksScreen(grade: GradeLevel, onLearn: (topicCode: String) -> Unit, onPractice: (topicCode: String) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.gameTitle(GameIds.TRICKS), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.tricksIntro, style = MaterialTheme.typography.titleMedium)
            TopicCatalog.tricks.forEach { topic ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.topicName(topic.code), style = MaterialTheme.typography.titleLarge)
                        Text(
                            trickExample(topic.code),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton(strings.stepLearn, { onLearn(topic.code) }, Modifier.weight(1f))
                            PrimaryButton(strings.stepPractice, { onPractice(topic.code) }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/** Usulning qisqa namunasi (tilga bog'liq emas). */
internal fun trickExample(code: String): String = when (code) {
    TopicCodes.TRICK_MAKE_TEN -> "8 + 5 = 8 + 2 + 3 = 13"
    TopicCodes.TRICK_ROUNDING -> "49 + 27 = 50 + 27 − 1 = 76"
    TopicCodes.TRICK_TIMES_FIVE -> "46 × 5 = 460 ÷ 2 = 230"
    TopicCodes.TRICK_TIMES_NINE -> "34 × 9 = 340 − 34 = 306"
    TopicCodes.TRICK_TIMES_ELEVEN -> "36 × 11 = 3 | 3+6 | 6 = 396"
    TopicCodes.TRICK_SQUARE_FIVE -> "35 × 35 = 3×4 | 25 = 1225"
    else -> ""
}
