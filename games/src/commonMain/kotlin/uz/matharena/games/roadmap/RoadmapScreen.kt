package uz.matharena.games.roadmap

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.XpBar
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.theme.MathArena

/**
 * Yo'l xaritasi (alohida ekran): olam foni, olamlar, bekatlar. Sandiq shu yerda ochiladi.
 * Matnlar har doim oq/qora yuzada turadi, shuning uchun har qanday fonda o'qiladi.
 */
@Composable
fun RoadmapScreen(
    grade: GradeLevel,
    viewModel: RoadmapViewModel,
    onStation: (Station) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val world = Roadmap.worlds[state.worldIndex]
    val worldOpen = Roadmap.isWorldOpen(world, grade, state.stars)
    val current = world.stations.indices.firstOrNull { i ->
        Roadmap.isUnlocked(world, i, grade, state.stars) && !Roadmap.isDone(world.stations[i], state.stars)
    }
    val open: (Station) -> Unit = { station ->
        if (station is Station.Chest) viewModel.onIntent(RoadmapIntent.OpenChest(station.id)) else onStation(station)
    }

    Box(Modifier.fillMaxSize()) {
        Image(Images.map(world.index), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize()) {
            BackTopBar(strings.roadmapTitle, onBack, containerColor = MaterialTheme.colorScheme.surface)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                        .horizontalScroll(rememberScrollState())
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Roadmap.worlds.forEach { w ->
                        val isOpen = Roadmap.isWorldOpen(w, grade, state.stars)
                        FilterChip(
                            selected = w.index == state.worldIndex,
                            onClick = { viewModel.onIntent(RoadmapIntent.SelectWorld(w.index)) },
                            label = { Text((if (isOpen) "" else "🔒 ") + strings.worldName(w.index), style = MaterialTheme.typography.titleSmall) },
                        )
                    }
                }
                if (!worldOpen) {
                    Banner(strings.worldLocked)
                }
                world.stations.forEachIndexed { index, station ->
                    val unlocked = Roadmap.isUnlocked(world, index, grade, state.stars)
                    val alignment = when (index % 4) {
                        0 -> Alignment.Start
                        1, 3 -> Alignment.CenterHorizontally
                        else -> Alignment.End
                    }
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
                        StationNode(
                            station = station,
                            stars = Roadmap.stars(station, state.stars),
                            unlocked = unlocked,
                            isCurrent = index == current,
                            onClick = { open(station) },
                        )
                    }
                }
            }
        }
    }

    PlaySoundOnce(state.chestReward, SoundEffect.SUCCESS)
    state.chestReward?.let { coins ->
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(RoadmapIntent.DismissChest) },
            icon = { Image(Images.gift, contentDescription = null, modifier = Modifier.size(72.dp)) },
            title = { Text(strings.chest) },
            text = { Text(strings.chestReward(coins), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
            confirmButton = { TextButton(onClick = { viewModel.onIntent(RoadmapIntent.DismissChest) }) { Text(strings.continueAction) } },
        )
    }
}

/**
 * Bosh sahifadagi yo'l xaritasi bloki: olam nomi va bajarilgan bekatlar, "Bugungi yo'l" (1 yangi + 2 takrorlash),
 * "Xaritani ochish" tugmasi.
 */
@Composable
fun RoadmapHomeSection(grade: GradeLevel, viewModel: RoadmapViewModel, onStation: (Station) -> Unit, onOpenMap: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val world = Roadmap.homeWorld(grade)
    val done = world.stations.count { Roadmap.isDone(it, state.stars) }
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(Images.owl(OwlMood.HAPPY), contentDescription = null, modifier = Modifier.size(48.dp))
                Column(Modifier.padding(start = 10.dp).weight(1f)) {
                    Text(strings.worldName(world.index), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(strings.stationsDone(done, world.stations.size), style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
                }
            }
            XpBar(done.toFloat() / world.stations.size)
            Text(strings.todayPath, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (state.today.isEmpty()) Text(strings.allDoneToday, style = MaterialTheme.typography.bodyLarge)
            state.today.forEachIndexed { i, station -> TodayRow(i == 0, station, onClick = { onStation(station) }) }
            PrimaryButton(strings.openMap, onOpenMap)
        }
    }
}

@Composable
private fun TodayRow(isNew: Boolean, station: Station, onClick: () -> Unit) {
    val strings = MathArena.strings
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (isNew) strings.todayNew else strings.todayReview,
            style = MaterialTheme.typography.labelMedium,
            color = if (isNew) MathArena.extraColors.onAccent else MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isNew) MathArena.extraColors.accent else MaterialTheme.colorScheme.primary)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )
        Text(
            strings.stationTitle(station),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 10.dp),
        )
    }
}

@Composable
private fun Banner(text: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        modifier = Modifier.fillMaxWidth(),
    ) { Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
}

@Composable
private fun StationNode(station: Station, stars: Int, unlocked: Boolean, isCurrent: Boolean, onClick: () -> Unit) {
    val strings = MathArena.strings
    val title = strings.stationTitle(station)
    val description = "$title, " + if (unlocked) "$stars / 3" else strings.locked
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isCurrent) Image(Images.owl(OwlMood.HAPPY), contentDescription = null, modifier = Modifier.size(56.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .clickable(enabled = unlocked, onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Button
                }
                .padding(10.dp),
        ) {
            val big = station is Station.Boss
            Box(
                Modifier
                    .size(if (big) 84.dp else 64.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) MaterialTheme.colorScheme.primary else Color.Gray)
                    .border(if (isCurrent) 5.dp else 3.dp, if (isCurrent) MathArena.extraColors.accent else MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                val icon = when (station) {
                    is Station.Topic -> null
                    is Station.Logic -> Images.game(logicGameId(station.game))
                    is Station.Chest -> Images.gift
                    is Station.Boss -> Images.game("boss")
                }
                when {
                    !unlocked && station !is Station.Boss -> Text("🔒", style = MaterialTheme.typography.headlineSmall)
                    icon != null -> Image(icon, contentDescription = null, modifier = Modifier.size(if (big) 60.dp else 42.dp).alpha(if (unlocked) 1f else 0.5f))
                    else -> Text("📘", style = MaterialTheme.typography.headlineMedium)
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            if (station !is Station.Chest) {
                Row {
                    repeat(3) { i -> Image(Images.star, contentDescription = null, modifier = Modifier.size(16.dp).alpha(if (i < stars) 1f else 0.2f)) }
                }
            }
        }
    }
}

fun logicGameId(game: LogicGame): String = when (game) {
    LogicGame.Sequence -> "sequence"
    LogicGame.Balance -> "balance"
    LogicGame.Pizza -> "pizza"
    is LogicGame.Sudoku -> "sudoku"
    is LogicGame.Tangram -> "tangram"
    LogicGame.Memory -> "grid_memory"
    LogicGame.Iq -> "iq"
}

fun Strings.stationTitle(station: Station): String = when (station) {
    is Station.Topic -> topicName(station.topicCode)
    is Station.Logic -> when (val game = station.game) {
        is LogicGame.Tangram -> gameTitle("tangram") + ": " + tangramLevelName(uz.matharena.engine.puzzle.Tangram.levels[game.levelIndex].id)
        is LogicGame.Sudoku -> gameTitle("sudoku") + " ${game.size.n}×${game.size.n}"
        else -> gameTitle(logicGameId(game))
    }
    is Station.Chest -> chest
    is Station.Boss -> boss
}

