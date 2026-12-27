package uz.matharena.games.brain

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.AutoRead
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.games.common.ExitGameDialog
import uz.matharena.games.common.GameBackHandler
import uz.matharena.games.common.SaveStatus

/** Mashq boshlanishidagi blok: boyqush, qoida, rekord. */
@Composable
internal fun BrainIntro(gameId: String, text: String, record: String?, content: @Composable () -> Unit) {
    val strings = MathArena.strings
    AutoRead(text)
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Image(Images.game(gameId), contentDescription = null, modifier = Modifier.size(96.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            if (record == null) strings.brainNoRecord else strings.brainRecord(record),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}

/** Raqamli klaviatura: 1–9, o'chirish, 0, [action] (Tekshirish yoki bo'sh). */
@Composable
internal fun DigitKeypad(onDigit: (Int) -> Unit, onErase: () -> Unit, action: Pair<String, () -> Unit>?) {
    val height = MathArena.dimensions.buttonHeight
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { digit ->
                    Button(onClick = { onDigit(digit) }, modifier = Modifier.weight(1f).heightIn(min = height)) {
                        Text(digit.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onErase, modifier = Modifier.weight(1f).heightIn(min = height)) {
                Text("⌫", style = MaterialTheme.typography.headlineSmall)
            }
            Button(onClick = { onDigit(0) }, modifier = Modifier.weight(1f).heightIn(min = height)) {
                Text("0", style = MaterialTheme.typography.headlineSmall)
            }
            if (action != null) {
                Button(onClick = action.second, modifier = Modifier.weight(1f).heightIn(min = height)) {
                    Text(action.first, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                }
            } else {
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Raund natijasi: to'g'ri yoki dalda, keyin "Keyingisi". [details] — xatoda to'g'ri javob yoki yechim. */
@Composable
internal fun BrainFeedback(correct: Boolean, onNext: () -> Unit, details: @Composable () -> Unit = {}) {
    val strings = MathArena.strings
    val message = if (correct) strings.correct else strings.brainWrong
    AutoRead(message)
    PlaySoundOnce(Unit, if (correct) SoundEffect.CORRECT else SoundEffect.WRONG)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (correct) MathArena.extraColors.successContainer else MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    Images.owl(if (correct) OwlMood.HAPPY else OwlMood.ENCOURAGING),
                    contentDescription = strings.owlDescription,
                    modifier = Modifier.size(64.dp),
                )
                Text(message, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 12.dp))
            }
            details()
        }
    }
    PrimaryButton(strings.brainNext, onNext)
}

/** Kunlik miya mashqidagi qadam: sarlavhada "Mashq 2 / 4", yakunda "Keyingi mashq". */
data class WorkoutStep(val step: Int, val total: Int, val onNext: () -> Unit)

/** Mashq yakuni: natija, rekord, XP va tangalar. */
@Composable
internal fun BrainFinished(
    resultText: String,
    outcome: BrainOutcome?,
    saveStatus: SaveStatus,
    onAgain: () -> Unit,
    onHome: () -> Unit,
    workout: WorkoutStep? = null,
) {
    val strings = MathArena.strings
    // Rekord — fanfara va konfetti; daraja o'tilgan bo'lsa — quvnoq ohang.
    val record = outcome?.isNewRecord == true
    PlaySoundOnce(
        outcome?.takeIf { it.best > 0 },
        if (record) SoundEffect.CELEBRATE else SoundEffect.SUCCESS,
    )
    Box {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(Images.owl(if ((outcome?.best ?: 0) > 0) OwlMood.HAPPY else OwlMood.ENCOURAGING), contentDescription = strings.owlDescription, modifier = Modifier.size(110.dp))
        Text(strings.finished, style = MaterialTheme.typography.headlineMedium)
        Text(resultText, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        if (outcome != null) {
            if (outcome.isNewRecord) {
                Text(strings.brainNewRecord, style = MaterialTheme.typography.headlineSmall, color = MathArena.extraColors.success)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(strings.xpGained(outcome.rewards.xp), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(strings.coinsGained(outcome.rewards.coins), style = MaterialTheme.typography.titleLarge)
            }
        }
        when (saveStatus) {
            SaveStatus.SAVED -> Text(strings.savedOnDevice, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
            SaveStatus.FAILED -> Text(strings.saveFailed, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            SaveStatus.NONE -> Unit
        }
        if (workout != null) {
            PrimaryButton(strings.workoutNextExercise, workout.onNext)
        } else {
            PrimaryButton(strings.playAgain, onAgain)
        }
        SecondaryButton(strings.toHome, onHome)
    }
    Confetti(if (record) outcome else null, Modifier.matchParentSize())
    }
}

@Composable
internal fun brainTitle(gameId: String, workout: WorkoutStep?): String {
    val strings = MathArena.strings
    return if (workout == null) strings.gameTitle(gameId) else strings.gameTitle("workout") + " · " + strings.workoutStep(workout.step, workout.total)
}

/**
 * Mashq davomida chiqish: yuqoridagi tugma yoki telefonning "orqaga" tugmasi so'raydi.
 * Kirish va yakun ekranlarida darhol chiqadi.
 */
@Composable
internal fun rememberExitGuard(playing: Boolean, onExit: () -> Unit): () -> Unit {
    var confirm by remember { mutableStateOf(false) }
    GameBackHandler(enabled = playing && !confirm) { confirm = true }
    if (confirm) ExitGameDialog(onConfirm = { confirm = false; onExit() }, onDismiss = { confirm = false })
    return { if (playing) confirm = true else onExit() }
}
