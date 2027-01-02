package uz.matharena.games.brain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.ActionTile
import uz.matharena.designsystem.components.HeroCard
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.SectionHeader
import uz.matharena.designsystem.components.TwoColumnGrid
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.rewards.GameIds

/** Bosh sahifadagi aql mashqlari tartibi: avval mantiq va xotira. */
private val homeExercises = listOf(
    GameIds.IQ,
    GameIds.DIGIT_SPAN,
    GameIds.GRID_MEMORY,
    GameIds.ANZAN,
    GameIds.SCHULTE,
    GameIds.STROOP,
)

/**
 * Bosh sahifadagi aql bloki: "Bugungi miya mashqi" katta kartasi, keyin 6 ta rang-barang mashq
 * rekordlari bilan va "Hammasi →".
 */
@Composable
fun BrainHomeSection(viewModel: BrainHubViewModel, onOpen: (gameId: String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HeroCard(
            icon = Images.game(GameIds.WORKOUT),
            title = strings.gameTitle(GameIds.WORKOUT),
            body = strings.workoutIntro,
            status = if (state.workoutDoneToday) strings.workoutDoneToday else strings.gameSubtitle(GameIds.WORKOUT),
            onClick = { onOpen(GameIds.WORKOUT) },
        )
        SectionHeader(strings.brainTitle, action = strings.seeAll, onAction = { onOpen(GameIds.BRAIN) })
        TwoColumnGrid(homeExercises) { gameId, modifier ->
            val record = recordText(strings, gameId, state.records)
            val world = MathArena.gameWorld(gameId)
            ActionTile(
                icon = Images.game(gameId),
                title = strings.gameTitle(gameId),
                subtitle = record,
                accent = world.accent,
                onClick = { onOpen(gameId) },
                modifier = modifier,
            )
        }
    }
}
