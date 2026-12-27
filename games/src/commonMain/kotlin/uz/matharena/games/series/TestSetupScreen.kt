package uz.matharena.games.series

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.GradeLevel
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.topic.TopicCatalog
import uz.matharena.games.common.TopicResolver

/** Test sozlash: mavzu va savollar soni (10/20/30). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestSetupScreen(grade: GradeLevel, onStart: (topicCode: String, questionCount: Int) -> Unit, onBack: () -> Unit) {
    val strings = MathArena.strings
    val topics = listOf(TopicResolver.mixedCode(grade)) + TopicCatalog.forGrade(grade).map { it.code }
    var topic by rememberSaveable { mutableStateOf(topics.first()) }
    var count by rememberSaveable { mutableIntStateOf(SeriesKind.TEST_LENGTHS.first()) }
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.gameTitle("test"), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.chooseTopicTitle, style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                topics.forEach { code ->
                    FilterChip(
                        selected = topic == code,
                        onClick = { topic = code },
                        label = { Text(strings.topicName(code), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 12.dp)) },
                    )
                }
            }
            Text(strings.testLengthTitle, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SeriesKind.TEST_LENGTHS.forEach { length ->
                    FilterChip(
                        selected = count == length,
                        onClick = { count = length },
                        label = { Text(strings.testQuestions(length), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 12.dp)) },
                    )
                }
            }
            PrimaryButton(strings.startTest, onClick = { onStart(topic, count) }, modifier = Modifier.padding(top = 16.dp))
        }
    }
}
