package uz.matharena.app.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.core.model.AppLanguage
import uz.matharena.app.common.AvatarPicker
import uz.matharena.app.common.PersonalInfoFields
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena

@Composable
fun NicknameScreen(
    viewModel: NicknameViewModel,
    language: AppLanguage,
    onProfileCreated: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                NicknameEffect.ProfileCreated -> onProfileCreated()
            }
        }
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        BackTopBar(strings.profileTitle, onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PersonalInfoFields(
                info = state.personal,
                onChange = { viewModel.onIntent(NicknameIntent.ChangePersonal(it)) },
                showAgeError = state.submitAttempted,
            )
            Text(strings.personalPrivacyNote, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Image(Images.avatar(state.avatarId), contentDescription = strings.avatarDescription, modifier = Modifier.size(112.dp))
            Text(strings.chooseAvatar, style = MaterialTheme.typography.titleMedium)
            AvatarPicker(selected = state.avatarId, onSelect = { viewModel.onIntent(NicknameIntent.SelectAvatar(it)) })
            Text(strings.nicknameTitle, style = MaterialTheme.typography.titleMedium)
            Text(strings.nicknameSubtitle, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            OutlinedTextField(
                value = state.nickname,
                onValueChange = { viewModel.onIntent(NicknameIntent.Change(it)) },
                singleLine = true,
                isError = !state.isValid,
                supportingText = { if (!state.isValid) Text(strings.nicknameInvalid) },
                textStyle = MaterialTheme.typography.titleLarge,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = { viewModel.onIntent(NicknameIntent.Regenerate) }) {
                Text(strings.nicknameRegenerate, style = MaterialTheme.typography.titleMedium)
            }
            if (state.saveFailed) {
                Text(strings.errorTitle, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
            }
            PrimaryButton(
                strings.startPlaying,
                onClick = { viewModel.onIntent(NicknameIntent.Submit(language)) },
                enabled = state.isValid && !state.isSaving,
            )
        }
    }
}
