package uz.matharena.app.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.AppLanguage
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena

@Composable
fun LanguageScreen(onLanguageSelected: (AppLanguage) -> Unit) {
    val strings = MathArena.strings
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(Images.owl(OwlMood.HAPPY), contentDescription = strings.owlDescription, modifier = Modifier.size(160.dp))
        Text(strings.appName, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
        Text(
            AppLanguage.entries.joinToString(" · ") { titleIn(it) },
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        AppLanguage.entries.forEach { language ->
            SecondaryButton(strings.languageName(language), onClick = { onLanguageSelected(language) })
        }
    }
}

/** "Tilni tanlang" har bir tilda, chunki bola hali til tanlamagan. */
private fun titleIn(language: AppLanguage): String =
    uz.matharena.designsystem.i18n.stringsFor(language).chooseLanguageTitle
