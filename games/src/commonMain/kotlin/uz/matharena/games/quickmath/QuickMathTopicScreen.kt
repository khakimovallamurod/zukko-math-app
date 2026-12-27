package uz.matharena.games.quickmath

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.EmptyView
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.topic.TopicCatalog

@Composable
fun QuickMathTopicScreen(grade: GradeLevel, onTopicSelected: (String) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    val topics = TopicCatalog.forGrade(grade)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.chooseTopicTitle, onBack)
        if (topics.isEmpty()) {
            EmptyView(strings.gradeComingSoon)
            return@Column
        }
        val codes = listOf(QuickMathGame.mixedTopicCode(grade)) + topics.map { it.code }
        LazyColumn(
            contentPadding = PaddingValues(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(codes, key = { it }) { code ->
                Card(
                    onClick = { onTopicSelected(code) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
                ) {
                    Text(
                        strings.topicName(code),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                    )
                }
            }
        }
    }
}
