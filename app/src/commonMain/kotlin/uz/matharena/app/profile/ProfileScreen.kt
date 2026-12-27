package uz.matharena.app.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.app.common.AvatarPicker
import uz.matharena.app.common.PersonalInfoFields
import uz.matharena.core.profile.Profile
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.components.XpBar
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.score.LevelProgress
import uz.matharena.rewards.Badge

@Composable
fun ProfileScreen(profile: Profile, viewModel: ProfileViewModel, onBadges: () -> Unit, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val level = LevelProgress.fromTotalXp(profile.totalXp)
    val personal = profile.personal
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.profileTitle, onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(Images.avatar(profile.avatarId), contentDescription = strings.avatarDescription, modifier = Modifier.size(120.dp).clip(CircleShape))
            Text(personal.fullName.ifEmpty { profile.nickname }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text("${strings.level(level.level)} · ${strings.gradeLabel(profile.grade.value)}", style = MaterialTheme.typography.titleMedium)
            XpBar(level.fraction)
            Text(strings.xpProgress(level.xpIntoLevel, level.xpForNextLevel), style = MaterialTheme.typography.bodyMedium)

            InfoCard {
                InfoRow(strings.nicknameLabel, profile.nickname)
                InfoRow(strings.firstNameLabel, personal.firstName.ifEmpty { strings.notSet })
                InfoRow(strings.lastNameLabel, personal.lastName.ifEmpty { strings.notSet })
                InfoRow(strings.ageTitle, personal.age?.let { strings.ageLabel(it) } ?: strings.notSet)
                Text(strings.personalPrivacyNote, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
                SecondaryButton(strings.editProfile, onClick = { viewModel.onIntent(ProfileIntent.StartEdit(personal)) })
            }

            InfoCard {
                Text(strings.statsTitle, style = MaterialTheme.typography.titleLarge)
                InfoRow(strings.totalCorrectLabel, state.stats.totalCorrect.toString())
                InfoRow(strings.gamesPlayedLabel, state.stats.gamesFinished.toString())
                InfoRow(strings.streakLabel, strings.streakDescription(state.stats.streakDays))
                InfoRow(strings.coinsLabel, profile.coins.toString())
                InfoRow(strings.badgesTitle, "${state.stats.badges} / ${Badge.entries.size}")
                SecondaryButton(strings.badgesTitle, onClick = onBadges)
            }

            Text(strings.chooseAvatar, style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())
            AvatarPicker(selected = profile.avatarId, onSelect = { viewModel.onIntent(ProfileIntent.ChangeAvatar(it)) })
        }
    }

    state.editing?.let { editing ->
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(ProfileIntent.CancelEdit) },
            title = { Text(strings.editProfile) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PersonalInfoFields(
                        info = editing,
                        onChange = { viewModel.onIntent(ProfileIntent.ChangeEditing(it)) },
                        showAgeError = state.editAttempted,
                    )
                    if (state.saveFailed) Text(strings.saveFailed, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = { TextButton(onClick = { viewModel.onIntent(ProfileIntent.SaveEdit) }) { Text(strings.save) } },
            dismissButton = { TextButton(onClick = { viewModel.onIntent(ProfileIntent.CancelEdit) }) { Text(strings.cancel) } },
        )
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MathArena.extraColors.muted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.End)
    }
}
