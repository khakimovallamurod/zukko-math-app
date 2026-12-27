package uz.matharena.games.adventure

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.EmptyView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.theme.MathArena

@Composable
fun AdventureScreen(
    grade: GradeLevel,
    viewModel: AdventureViewModel,
    onPlay: (AdventureNode) -> Unit,
    onBack: () -> Unit,
) {
    val stars by viewModel.stars.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val world = Adventure.worldFor(grade)
    val nodes = Adventure.nodes(grade)
    Box(Modifier.fillMaxSize()) {
        if (world != null) {
            Image(
                Images.map(world.ordinal),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(Modifier.fillMaxSize()) {
            BackTopBar(world?.let { strings.worldName(it.ordinal) } ?: strings.adventureTitle, onBack)
            if (nodes.isEmpty()) {
                EmptyView(strings.gradeComingSoon)
                return@Column
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                nodes.forEachIndexed { index, node ->
                    val unlocked = Adventure.isUnlocked(nodes, index, stars)
                    val alignment = when (index % 4) {
                        0 -> Alignment.Start
                        1, 3 -> Alignment.CenterHorizontally
                        else -> Alignment.End
                    }
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
                        NodeButton(node, unlocked, stars[node.id] ?: 0, onClick = { onPlay(node) })
                    }
                }
            }
        }
    }
}

@Composable
private fun NodeButton(node: AdventureNode, unlocked: Boolean, stars: Int, onClick: () -> Unit) {
    val strings = MathArena.strings
    val title = if (node.isBoss) strings.boss else strings.topicName(node.topicCode.orEmpty())
    val subtitle = if (node.isBoss) "" else strings.difficultyName(node.difficulty.ordinal)
    val description = buildString {
        append(title)
        if (subtitle.isNotEmpty()) append(", ").append(subtitle)
        append(", ").append(if (unlocked) "$stars / 3" else strings.locked)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
            .clickable(enabled = unlocked, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
            }
            .padding(12.dp),
    ) {
        Box(
            Modifier
                .size(if (node.isBoss) 88.dp else 68.dp)
                .clip(CircleShape)
                .background(if (unlocked) MaterialTheme.colorScheme.primary else Color.Gray)
                .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when {
                node.isBoss -> Image(Images.game("boss"), contentDescription = null, modifier = Modifier.size(56.dp).alpha(if (unlocked) 1f else 0.5f))
                unlocked -> Text(strings.difficultyName(node.difficulty.ordinal).take(1), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                else -> Text("🔒", style = MaterialTheme.typography.headlineSmall)
            }
        }
        Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        if (subtitle.isNotEmpty()) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        Row {
            repeat(3) { i ->
                Image(Images.star, contentDescription = null, modifier = Modifier.size(18.dp).alpha(if (i < stars) 1f else 0.2f))
            }
        }
    }
}
