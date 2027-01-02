package uz.matharena.app.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.designsystem.theme.tabularNumbers
import uz.matharena.engine.score.LevelProgress
import uz.matharena.rewards.DailyTask
import uz.matharena.rewards.GameIds
import kotlin.math.PI
import kotlin.math.sin

/** Bosh sahifadagi o'yinlar (aql mashqlari alohida blokda). */
private val homeGames = listOf(
    GameIds.QUICK_MATH, GameIds.BRIDGE,
    GameIds.SEQUENCE, GameIds.BALANCE,
    GameIds.SUDOKU, GameIds.TANGRAM,
    GameIds.PIZZA, GameIds.BOSS,
    GameIds.TEST,
)

/**
 * Bosh sahifa: jonli tasvirlangan osmon-sayyora sarlavhasi, bitta ixcham daraja + kunlik topshiriq kartasi,
 * aql mashqlari ([brain]), yo'l xaritasi ([roadmap]) va barcha rang-barang o'yinlar.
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
    val pad = MathArena.dimensions.screenPadding

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Yuqoridagi jonli matematika olami foni + profil + kunlik topshiriq kartasi
        Box(Modifier.fillMaxWidth()) {
            AdventureHeaderBackdrop(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = pad)
                    .padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TopHeaderBar(profile, state, onProfile, onSettings)
                SummaryProgressCard(level, state)
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = pad)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            brain()
            SectionHeader(strings.roadmapTitle)
            roadmap()
            SectionHeader(strings.gamesTitle)
            TwoColumnGrid(homeGames) { gameId, modifier ->
                val world = MathArena.gameWorld(gameId)
                ActionTile(
                    icon = Images.game(gameId),
                    title = strings.gameTitle(gameId),
                    subtitle = strings.gameSubtitle(gameId),
                    accent = world.accent,
                    onClick = { onGame(gameId) },
                    modifier = modifier,
                )
            }
        }
    }
}

/**
 * Ilhomlantiruvchi osmon-sayyora sarlavha foni: kobalt ko'k egri yo'l, halqali iliq sayyora,
 * yalpiz/moviy kichik sayyora va yiltillab turuvchi yulduzchalar (binafsha rangsiz).
 */
@Composable
private fun AdventureHeaderBackdrop(modifier: Modifier = Modifier) {
    val extra = MathArena.extraColors
    val reduceMotion = LocalReduceMotion.current
    val phase = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "home_sky")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sky_twinkle",
        )
        value
    } else {
        0f
    }

    val skyColor = if (extra.isDark) Color(0xFF0C1838) else Color(0xFF1D43B8)
    val ribbonColor = if (extra.isDark) Color(0xFF2848B8).copy(alpha = 0.65f) else Color(0xFF3E6BFF).copy(alpha = 0.72f)
    val dashColor = Color(0xFFFFD15C).copy(alpha = if (extra.isDark) 0.55f else 0.78f)
    val planetBody = Color(0xFFFF7A59)
    val planetRing = Color(0xFFFFC53D)
    val mintOrb = Color(0xFF17B890)
    val skyOrb = Color(0xFF4FC3F7)

    Canvas(modifier.clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Asosiy osmon
        drawRect(skyColor)

        // Yumshoq burchak yorug'ligi (gradientsiz, toza qatlam)
        drawCircle(
            color = Color(0xFF2F5BEA).copy(alpha = if (extra.isDark) 0.35f else 0.42f),
            radius = w * 0.48f,
            center = Offset(w * 0.14f, h * 0.12f),
        )

        // Egri sarguzasht yo'li (tasma)
        val path = Path().apply {
            moveTo(w * 0.56f, -20f)
            cubicTo(w * 0.72f, h * 0.36f, w * 0.30f, h * 0.64f, w * 0.48f, h + 20f)
        }
        drawPath(path, ribbonColor, style = Stroke(width = 36.dp.toPx(), cap = StrokeCap.Round))
        drawPath(
            path,
            dashColor,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14.dp.toPx(), 14.dp.toPx()), phase * 10f),
            ),
        )

        // Chapdagi kichik moviy sayyora
        val leftBob = sin(phase) * 4.dp.toPx()
        drawCircle(skyOrb.copy(alpha = 0.85f), radius = 28.dp.toPx(), center = Offset(w * 0.04f, h * 0.74f + leftBob))

        // O'ngdagi iliq halqali sayyora
        val planetCenter = Offset(w * 0.88f, h * 0.38f - leftBob * 0.7f)
        val pr = 34.dp.toPx()
        drawCircle(planetBody, radius = pr, center = planetCenter)
        drawCircle(Color(0xFFFF9B73).copy(alpha = 0.45f), radius = pr * 0.46f, center = Offset(planetCenter.x - pr * 0.25f, planetCenter.y - pr * 0.26f))
        rotate(degrees = -16f, pivot = planetCenter) {
            drawOval(
                color = planetRing,
                topLeft = Offset(planetCenter.x - pr * 1.52f, planetCenter.y - pr * 0.26f),
                size = androidx.compose.ui.geometry.Size(pr * 3.04f, pr * 0.52f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        // Yalpiz nuqta/sayyoracha
        drawCircle(mintOrb.copy(alpha = 0.8f), radius = 16.dp.toPx(), center = Offset(w * 0.76f, h * 0.86f))

        // Yiltillab turuvchi yulduzlar va uchqunlar
        val stars = listOf(
            Triple(0.18f, 0.16f, 3.2f),
            Triple(0.36f, 0.22f, 2.6f),
            Triple(0.50f, 0.12f, 3.4f),
            Triple(0.68f, 0.14f, 2.4f),
            Triple(0.28f, 0.42f, 3.0f),
            Triple(0.62f, 0.34f, 2.5f),
            Triple(0.14f, 0.52f, 2.4f),
            Triple(0.42f, 0.58f, 2.8f),
            Triple(0.72f, 0.58f, 3.1f),
            Triple(0.84f, 0.72f, 2.6f),
            Triple(0.24f, 0.80f, 2.2f),
            Triple(0.56f, 0.82f, 2.6f),
        )
        stars.forEachIndexed { i, (nx, ny, rDp) ->
            val twinkle = 0.5f + 0.5f * sin(phase * (if (i % 2 == 0) 2f else 1f) + i * 1.1f)
            val color = if (i % 3 == 0) Color(0xFFFFE28A) else Color.White
            drawCircle(
                color = color.copy(alpha = 0.45f + 0.5f * twinkle),
                radius = rDp.dp.toPx() * (0.8f + 0.35f * twinkle),
                center = Offset(w * nx, h * ny),
            )
        }
    }
}

@Composable
private fun TopHeaderBar(
    profile: Profile,
    state: HomeState,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
) {
    val strings = MathArena.strings
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Profil tugmasi — uzun ismlar ham bir qatorda chiroyli sig'adi, chiplar ustiga chiqib ketmaydi!
        Row(
            Modifier
                .weight(1f)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onProfile)
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.5.dp, Color(0xFFFFC53D), CircleShape)
                    .padding(2.dp),
            ) {
                Image(
                    Images.avatar(profile.avatarId),
                    contentDescription = strings.profileTitle,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    profile.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    strings.gradeLabel(profile.grade.value),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        StatChip(Images.fire, state.streakDays.toString(), strings.streakDescription(state.streakDays))
        StatChip(Images.coin, profile.coins.toString(), strings.coinsDescription)
        IconButton(onClick = onSettings) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Images.settings,
                    contentDescription = strings.settings,
                    tint = Color(0xFF17203A),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

/** Bitta ixcham daraja + kunlik topshiriq kartasi (ikki bir xil karta o'rniga toza iyerarxiya). */
@Composable
private fun SummaryProgressCard(level: LevelProgress, state: HomeState) {
    val strings = MathArena.strings
    val colors = MaterialTheme.colorScheme
    val extra = MathArena.extraColors
    val shape = RoundedCornerShape(24.dp)

    Surface(
        shape = shape,
        color = colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (extra.isDark) 0.dp else 8.dp,
                shape = shape,
                ambientColor = Color(0xFF1A3A9E).copy(alpha = 0.16f),
                spotColor = Color(0xFF1A3A9E).copy(alpha = 0.16f),
            )
            .border(1.dp, if (extra.isDark) Color(0xFF2B3F6B) else Color(0xFFE3ECFC), shape),
    ) {
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    strings.level(level.level),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    strings.xpProgress(level.xpIntoLevel, level.xpForNextLevel),
                    style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                    color = extra.muted,
                )
            }
            XpBar(level.fraction, color = Color(0xFFFFC53D))

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 2.dp),
                color = colors.outlineVariant.copy(alpha = 0.8f),
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(Images.gift, contentDescription = null, modifier = Modifier.size(34.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        strings.dailyTaskTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        strings.dailyTaskText(state.dailyTask),
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (state.dailyDone) extra.successContainer
                            else if (extra.isDark) Color(0xFF223359) else Color(0xFFEBF1FF),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        if (state.dailyDone) strings.dailyTaskDoneLabel else "${state.dailyProgress} / ${state.dailyTask.target}",
                        style = MaterialTheme.typography.labelLarge.tabularNumbers(),
                        fontWeight = FontWeight.Bold,
                        color = if (state.dailyDone) extra.success else colors.primary,
                    )
                }
            }
            XpBar(
                fraction = state.dailyProgress.toFloat() / state.dailyTask.target,
                color = extra.success,
            )
        }
    }
}

private fun Strings.dailyTaskText(task: DailyTask): String = when (task) {
    is DailyTask.PlayGames -> dailyPlayGames(task.target)
    is DailyTask.CorrectAnswers -> dailyCorrectAnswers(task.target)
    is DailyTask.PlayGame -> dailyPlayGame(gameTitle(task.gameId))
}
