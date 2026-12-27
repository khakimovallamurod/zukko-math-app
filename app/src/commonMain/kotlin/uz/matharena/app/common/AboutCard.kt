package uz.matharena.app.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.i18n.AUTHOR_NAME
import uz.matharena.designsystem.theme.MathArena

/** "Ilova muallifi": ilova nomi, qisqa tavsif, muallif va mualliflik huquqi belgisi. */
@Composable
fun AboutCard(modifier: Modifier = Modifier) {
    val strings = MathArena.strings
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.aboutTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(Images.appIcon, contentDescription = null, modifier = Modifier.size(56.dp))
                Column(Modifier.padding(start = 12.dp)) {
                    Text(strings.appName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${strings.aboutAuthorLabel}: $AUTHOR_NAME", style = MaterialTheme.typography.bodyLarge)
                }
            }
            Text(strings.aboutText, style = MaterialTheme.typography.bodyMedium)
            Text(strings.copyrightNotice, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
        }
    }
}
