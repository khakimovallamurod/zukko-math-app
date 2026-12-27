package uz.matharena.games.brain

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.skill.Skills
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.i18n.Strings
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.rewards.GameIds

/** "Mening o'sishim": har mashq uchun rekord va oxirgi 30 kun grafigi. Bola faqat o'zi bilan solishtiriladi. */
@Composable
fun GrowthScreen(viewModel: GrowthViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.gameTitle(GameIds.GROWTH), onBack)
        when {
            state.loading -> LoadingView()
            state.series.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(MathArena.dimensions.screenPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                Image(Images.owl(OwlMood.THINKING), contentDescription = strings.owlDescription, modifier = Modifier.size(140.dp))
                Text(strings.growthEmpty, style = MaterialTheme.typography.titleMedium)
            }
            else -> Column(
                Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(strings.growthLast30, style = MaterialTheme.typography.titleMedium)
                state.series.forEach { series -> SeriesCard(series, state.today) }
            }
        }
    }
}

@Composable
private fun SeriesCard(series: GrowthSeries, today: Long) {
    val strings = MathArena.strings
    val latest = series.points.lastOrNull()
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(skillTitle(strings, series.skill), style = MaterialTheme.typography.titleLarge)
            Text(strings.brainRecord(formatScore(strings, series.skill, series.record)), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            if (latest != null) Text(strings.growthLatest(formatScore(strings, series.skill, latest.score)), style = MaterialTheme.typography.bodyMedium)
            if (series.lowerIsBetter) Text(strings.growthLowerBetter, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
            if (series.points.isNotEmpty()) {
                val summary = series.points.joinToString(", ") { formatScore(strings, series.skill, it.score) }
                GrowthChart(series, today, Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = summary })
            }
        }
    }
}

/**
 * Oddiy chiziqli grafik: x — kun (oxirgi 30 kun), y — natija. Vaqt o'lchanadigan mashqda o'q teskari,
 * shuning uchun har doim "yuqoriga — yaxshiroq".
 */
@Composable
private fun GrowthChart(series: GrowthSeries, today: Long, modifier: Modifier) {
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val days = GrowthViewModel.DAYS
        val values = series.points.map { it.score }
        val min = values.min()
        val max = values.max()
        val span = (max - min).coerceAtLeast(1)
        val pad = 10f
        fun x(day: Long) = pad + (size.width - 2 * pad) * (day - (today - days + 1)).toFloat() / (days - 1)
        fun y(score: Int): Float {
            val t = (score - min).toFloat() / span
            val up = if (series.lowerIsBetter) 1f - t else t
            return size.height - pad - (size.height - 2 * pad) * up
        }
        drawLine(grid, Offset(pad, size.height - pad), Offset(size.width - pad, size.height - pad), strokeWidth = 2f)
        val path = Path()
        series.points.forEachIndexed { i, point ->
            val p = Offset(x(point.day), y(point.score))
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        drawPath(path, line, style = Stroke(width = 5f))
        series.points.forEach { point -> drawCircle(line, 8f, Offset(x(point.day), y(point.score))) }
    }
}

private fun skillTitle(strings: Strings, skill: String): String = when {
    skill == Skills.ANZAN -> strings.gameTitle(GameIds.ANZAN)
    skill == Skills.SPAN_FORWARD -> strings.gameTitle(GameIds.DIGIT_SPAN) + " · " + strings.spanForward
    skill == Skills.SPAN_BACKWARD -> strings.gameTitle(GameIds.DIGIT_SPAN) + " · " + strings.spanBackward
    skill == Skills.GRID -> strings.gameTitle(GameIds.GRID_MEMORY)
    skill == Skills.STROOP -> strings.gameTitle(GameIds.STROOP)
    skill == Skills.LOGIC -> strings.gameTitle(GameIds.IQ)
    skill.startsWith("schulte.") -> strings.gameTitle(GameIds.SCHULTE) + " " + skill.substringAfter('.').let { "$it × $it" }
    else -> skill
}

private fun formatScore(strings: Strings, skill: String, score: Int): String = when {
    skill == Skills.SPAN_FORWARD || skill == Skills.SPAN_BACKWARD -> strings.spanDigits(score)
    skill == Skills.STROOP -> strings.stroopScore(score)
    Skills.lowerIsBetter(skill) -> strings.brainSeconds(score)
    else -> strings.brainLevel(score)
}
