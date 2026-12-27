package uz.matharena.app.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.topic.TopicCatalog

/**
 * Sinf tanlash. Hozircha faqat savollari tayyor sinflar (1–4) tanlanadi;
 * qolganlari "Tez kunda" deb ko'rsatiladi (5–11-sinf 5-bosqichda).
 */
@Composable
fun GradeScreen(selected: GradeLevel?, onGradeSelected: (GradeLevel) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.chooseGradeTitle, onBack)
        Text(
            strings.chooseGradeSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = MathArena.dimensions.screenPadding),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(MathArena.dimensions.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(GradeLevel.all, key = { it.value }) { grade ->
                val available = TopicCatalog.hasContent(grade)
                val isSelected = grade == selected
                Card(
                    onClick = { onGradeSelected(grade) },
                    enabled = available,
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp),
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(strings.gradeLabel(grade.value), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        if (!available) {
                            Text(strings.gradeComingSoon, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
