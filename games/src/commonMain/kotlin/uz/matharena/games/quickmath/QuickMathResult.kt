package uz.matharena.games.quickmath

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.EmptyView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.game.GameResult
import uz.matharena.games.common.localizeSolutionLine
import uz.matharena.games.common.questionText

@Composable
internal fun ResultContent(
    result: GameResult,
    saveStatus: SaveStatus,
    onReview: () -> Unit,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit,
) {
    val strings = MathArena.strings
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(strings.timeUp, style = MaterialTheme.typography.headlineMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = "${result.stars} / 3" },
        ) {
            repeat(3) { index ->
                Image(
                    Images.star,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).alpha(if (index < result.stars) 1f else 0.2f),
                )
            }
        }
        Image(
            Images.owl(if (result.stars >= 2) OwlMood.HAPPY else OwlMood.ENCOURAGING),
            contentDescription = strings.owlDescription,
            modifier = Modifier.size(140.dp),
        )
        if (result.answers.isEmpty()) {
            Text(strings.noAnswers, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        } else {
            Text(strings.correctOutOf(result.correctCount, result.answers.size), style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(strings.xpGained(result.xp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(strings.coinsGained(result.coins), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }
            Text(strings.bestStreak(result.bestStreak), style = MaterialTheme.typography.bodyLarge)
        }
        when (saveStatus) {
            SaveStatus.SAVED -> Text(strings.savedOnDevice, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
            SaveStatus.FAILED -> Text(strings.saveFailed, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            SaveStatus.NONE -> Unit
        }
        if (result.answers.isNotEmpty()) {
            SecondaryButton(strings.reviewMistakes, onReview)
        }
        PrimaryButton(strings.playAgain, onPlayAgain)
        SecondaryButton(strings.toHome, onHome)
    }
}

@Composable
internal fun MistakeReview(result: GameResult, onBack: () -> Unit) {
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.reviewTitle, onBack)
        val mistakes = result.mistakes
        if (mistakes.isEmpty()) {
            EmptyView(strings.noMistakes)
            return@Column
        }
        LazyColumn(
            contentPadding = PaddingValues(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(mistakes) { _, mistake ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(strings.questionText(mistake.question.prompt), style = MaterialTheme.typography.titleLarge)
                        Text(
                            "✕ " + strings.yourAnswer(mistake.chosen),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            "✓ " + strings.rightAnswer(mistake.question.answer),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MathArena.extraColors.success,
                        )
                        Text(strings.solutionSteps, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp))
                        mistake.question.solution.forEach { line ->
                            Text(
                                strings.localizeSolutionLine(line),
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                            )
                        }
                    }
                }
            }
        }
    }
}
