package uz.matharena.games.brain

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.AutoRead
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena

/** Kunlik miya mashqi tugadi: bugun belgilanadi, mashq qilingan kunlar soni ko'rsatiladi. */
@Composable
fun WorkoutDoneScreen(viewModel: WorkoutDoneViewModel, onGrowth: () -> Unit, onHome: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    AutoRead(strings.workoutDone)
    PlaySoundOnce(Unit, SoundEffect.CELEBRATE)
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().padding(MathArena.dimensions.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Image(Images.owl(OwlMood.HAPPY), contentDescription = strings.owlDescription, modifier = Modifier.size(160.dp))
        Text(strings.workoutDone, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        if (state.workoutDays > 0) Text(strings.workoutDays(state.workoutDays), style = MaterialTheme.typography.titleLarge)
        PrimaryButton(strings.gameTitle("growth"), onGrowth)
        SecondaryButton(strings.toHome, onHome)
    }
    Confetti(Unit, Modifier.matchParentSize())
    }
}
