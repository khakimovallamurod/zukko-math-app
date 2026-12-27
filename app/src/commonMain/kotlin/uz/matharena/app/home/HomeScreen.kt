package uz.matharena.app.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.profile.Profile
import uz.matharena.designsystem.components.ActionTile
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.SectionHeader
import uz.matharena.designsystem.components.StatChip
import uz.matharena.designsystem.components.TwoColumnGrid
import uz.matharena.designsystem.components.XpBar
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.score.LevelProgress
import uz.matharena.rewards.DailyTask
import uz.matharena.rewards.GameIds

/** Bosh sahifadagi o'yinlar (aql mashqlari alohida blokda). */
private val homeGames = listOf(
    GameIds.QUICK_MATH, GameIds.BRIDGE,
    GameIds.SEQUENCE, GameIds.BALANCE,
    GameIds.SUDOKU, GameIds.TANGRAM,
    GameIds.PIZZA, GameIds.BOSS,
    GameIds.TEST,
)

/**
 * Bosh sahifa: profil kartasi, kunlik topshiriq, aql mashqlari ([brain]), yo'l xaritasi ([roadmap]) va barcha o'yinlar.
 * Fon oddiy (rasm emas), shuning uchun barcha matn o'qiladi; hamma narsa bitta aylantiriladigan ustunda.
 */
@Composable
fun HomeScreen(
    profile: Profile,
    viewModel: HomeViewModel,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onGame: (gameId: String) -> Unit,
    brain: @Composable () -> Unit,
    roadmap: @Composable () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val level = LevelProgress.fromTotalXp(profile.totalXp)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ProfileCard(profile, state, level, onProfile, onSettings)
        DailyTaskCard(state)
        brain()
        SectionHeader(strings.roadmapTitle)
        roadmap()
        SectionHeader(strings.gamesTitle)
        TwoColumnGrid(homeGames) { gameId, modifier ->
            ActionTile(
                icon = Images.game(gameId),
                title = strings.gameTitle(gameId),
                subtitle = strings.gameSubtitle(gameId),
                onClick = { onGame(gameId) },
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun ProfileCard(profile: Profile, state: HomeState, level: LevelProgress, onProfile: () -> Unit, onSettings: () -> Unit) {
    val strings = MathArena.strings
    val colors = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).clip(MaterialTheme.shapes.medium).clickable(role = Role.Button, onClick = onProfile),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        Images.avatar(profile.avatarId),
                        contentDescription = strings.profileTitle,
                        modifier = Modifier.size(60.dp).clip(CircleShape),
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            strings.level(level.level) + " · " + strings.xpProgress(level.xpIntoLevel, level.xpForNextLevel),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MathArena.extraColors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onSettings, modifier = Modifier.size(48.dp).background(colors.primaryContainer, CircleShape)) {
                    Icon(Images.settings, contentDescription = strings.settings, tint = colors.onPrimaryContainer, modifier = Modifier.size(24.dp))
                }
            }
            XpBar(level.fraction)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(Images.fire, state.streakDays.toString(), strings.streakDescription(state.streakDays))
                StatChip(Images.coin, profile.coins.toString(), strings.coinsDescription)
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DailyTaskCard(state: HomeState) {
    val strings = MathArena.strings
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(Images.gift, contentDescription = null, modifier = Modifier.size(36.dp))
                Column(Modifier.padding(start = 10.dp).weight(1f)) {
                    Text(strings.dailyTaskTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(strings.dailyTaskText(state.dailyTask), style = MaterialTheme.typography.bodyMedium, color = MathArena.extraColors.muted)
                }
                Text(
                    if (state.dailyDone) strings.dailyTaskDoneLabel else "${state.dailyProgress} / ${state.dailyTask.target}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state.dailyDone) MathArena.extraColors.success else MaterialTheme.colorScheme.onSurface,
                )
            }
            XpBar(state.dailyProgress.toFloat() / state.dailyTask.target)
        }
    }
}

private fun Strings.dailyTaskText(task: DailyTask): String = when (task) {
    is DailyTask.PlayGames -> dailyPlayGames(task.target)
    is DailyTask.CorrectAnswers -> dailyCorrectAnswers(task.target)
    is DailyTask.PlayGame -> dailyPlayGame(gameTitle(task.gameId))
}
