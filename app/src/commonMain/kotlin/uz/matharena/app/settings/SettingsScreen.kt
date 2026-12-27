package uz.matharena.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode
import uz.matharena.app.common.AboutCard
import uz.matharena.core.profile.Profile
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.rememberSpeechAvailable
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.topic.TopicCatalog

@Composable
fun SettingsScreen(profile: Profile, viewModel: SettingsViewModel, onBack: () -> Unit) {
    val strings = MathArena.strings
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.settings, onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Section(strings.language) {
                AppLanguage.entries.forEach { language ->
                    Option(strings.languageName(language), profile.language == language) {
                        viewModel.onIntent(SettingsIntent.ChangeLanguage(language))
                    }
                }
            }
            Section(strings.theme) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> strings.themeSystem
                        ThemeMode.LIGHT -> strings.themeLight
                        ThemeMode.DARK -> strings.themeDark
                    }
                    Option(label, profile.themeMode == mode) { viewModel.onIntent(SettingsIntent.ChangeTheme(mode)) }
                }
            }
            Section(strings.voiceSetting) {
                Option(strings.enabled, profile.voiceEnabled) { viewModel.onIntent(SettingsIntent.ChangeVoice(true)) }
                Option(strings.disabled, !profile.voiceEnabled) { viewModel.onIntent(SettingsIntent.ChangeVoice(false)) }
            }
            if (!rememberSpeechAvailable()) {
                Text(strings.voiceUnavailable, style = MaterialTheme.typography.bodyMedium, color = MathArena.extraColors.muted)
            }
            Section(strings.soundSetting) {
                Option(strings.enabled, profile.soundEnabled) { viewModel.onIntent(SettingsIntent.ChangeSound(true)) }
                Option(strings.disabled, !profile.soundEnabled) { viewModel.onIntent(SettingsIntent.ChangeSound(false)) }
            }
            Section(strings.musicSetting) {
                Option(strings.enabled, profile.musicEnabled) { viewModel.onIntent(SettingsIntent.ChangeMusic(true)) }
                Option(strings.disabled, !profile.musicEnabled) { viewModel.onIntent(SettingsIntent.ChangeMusic(false)) }
            }
            Section(strings.reduceMotionSetting) {
                Option(strings.enabled, profile.reduceMotion) { viewModel.onIntent(SettingsIntent.ChangeReduceMotion(true)) }
                Option(strings.disabled, !profile.reduceMotion) { viewModel.onIntent(SettingsIntent.ChangeReduceMotion(false)) }
            }
            AboutCard(Modifier.padding(top = 16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Section(title: String, options: @Composable () -> Unit) {
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options()
    }
}

@Composable
private fun Option(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 12.dp)) },
    )
}
