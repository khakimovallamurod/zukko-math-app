package uz.matharena.app.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.profile.Profile
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.StatChip
import uz.matharena.designsystem.components.XpBar
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.score.LevelProgress
import uz.matharena.rewards.DailyTask
import uz.matharena.rewards.GameIds

private val freePlayGames = listOf(
    GameIds.QUICK_MATH, GameIds.BRIDGE,
    GameIds.SEQUENCE, GameIds.BALANCE,
    GameIds.PIZZA, GameIds.SUDOKU,
    GameIds.TANGRAM, GameIds.BOSS,
    GameIds.TEST, GameIds.ANZAN,
    GameIds.DIGIT_SPAN, GameIds.GRID_MEMORY,
    GameIds.SCHULTE, GameIds.STROOP,
    GameIds.IQ,
)

/** Yo'l xaritasi tepasi: avatar va ism (profilga), streak, tangalar, sozlamalar, daraja, kunlik topshiriq. */
@Composable
fun HomeHeader(profile: Profile, viewModel: HomeViewModel, onProfile: () -> Unit, onSettings: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val level = LevelProgress.fromTotalXp(profile.totalXp)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                Images.avatar(profile.avatarId),
                contentDescription = strings.profileTitle,
                modifier = Modifier.size(56.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onProfile),
            )
            Column(Modifier.weight(1f).clickable(onClick = onProfile)) {
                Text(profile.displayName, style = MaterialTheme.typography.titleLarge)
                Text(strings.level(level.level), style = MaterialTheme.typography.bodyMedium)
            }
            StatChip(Images.fire, state.streakDays.toString(), strings.streakDescription(state.streakDays))
            StatChip(Images.coin, profile.coins.toString(), strings.coinsDescription)
            IconButton(onClick = onSettings, modifier = Modifier.size(48.dp)) {
                Icon(Images.settings, contentDescription = strings.settings, modifier = Modifier.size(26.dp))
            }
        }
        DailyTaskCard(state, level)
    }
}

/** Yo'l xaritasidan tashqari, istalgan o'yinni o'ynash. */
@Composable
fun FreePlayScreen(onGame: (gameId: String) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.freePlay, onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            freePlayGames.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { gameId -> GameCard(gameId, onClick = { onGame(gameId) }, modifier = Modifier.weight(1f)) }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SurfaceCard(content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun DailyTaskCard(state: HomeState, level: LevelProgress) {
    val strings = MathArena.strings
    SurfaceCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.level(level.level), style = MaterialTheme.typography.titleSmall)
            Text(strings.xpProgress(level.xpIntoLevel, level.xpForNextLevel), style = MaterialTheme.typography.bodySmall)
        }
        XpBar(level.fraction)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(Images.gift, contentDescription = null, modifier = Modifier.size(32.dp))
            Text(strings.dailyTaskTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp).weight(1f))
            Text(
                if (state.dailyDone) strings.dailyTaskDoneLabel else "${state.dailyProgress} / ${state.dailyTask.target}",
                style = MaterialTheme.typography.titleMedium,
                color = if (state.dailyDone) MathArena.extraColors.success else MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(strings.dailyTaskText(state.dailyTask), style = MaterialTheme.typography.bodyLarge)
        XpBar(state.dailyProgress.toFloat() / state.dailyTask.target)
    }
}

private fun Strings.dailyTaskText(task: DailyTask): String = when (task) {
    is DailyTask.PlayGames -> dailyPlayGames(task.target)
    is DailyTask.CorrectAnswers -> dailyCorrectAnswers(task.target)
    is DailyTask.PlayGame -> dailyPlayGame(gameTitle(task.gameId))
}

@Composable
private fun GameCard(gameId: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = MathArena.strings
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier.heightIn(min = 150.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(Images.game(gameId), contentDescription = null, modifier = Modifier.size(56.dp))
            Text(strings.gameTitle(gameId), style = MaterialTheme.typography.titleLarge)
            Text(strings.gameSubtitle(gameId), style = MaterialTheme.typography.bodySmall)
        }
    }
}
