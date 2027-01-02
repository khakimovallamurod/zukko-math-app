package uz.matharena.app.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.app.common.AvatarPicker
import uz.matharena.app.common.PersonalInfoFields
import uz.matharena.core.model.AppLanguage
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
    val extra = MathArena.extraColors
    val scrollState = rememberScrollState()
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
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = MathArena.dimensions.screenPadding, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PersonalInfoFields(
                info = state.personal,
                onChange = { viewModel.onIntent(NicknameIntent.ChangePersonal(it)) },
                showErrors = state.submitAttempted,
            )
            Text(
                strings.personalPrivacyNote,
                style = MaterialTheme.typography.bodySmall,
                color = extra.muted,
                textAlign = TextAlign.Center,
            )
            // Tanlangan avatar va sarlavha yonma-yon — hamma avatarlar va tugma ekranga sig'ishi uchun ixcham.
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Image(
                    Images.avatar(state.avatarId),
                    contentDescription = strings.avatarDescription,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                )
                Text(
                    strings.chooseAvatar,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            AvatarPicker(
                selected = state.avatarId,
                onSelect = { viewModel.onIntent(NicknameIntent.SelectAvatar(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Asosiy tugma doimo pastda ko'rinib turadi — scroll qilmasdan ham bosish mumkin.
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MathArena.dimensions.screenPadding, vertical = 12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.saveFailed) {
                        Text(
                            strings.errorTitle,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    PrimaryButton(
                        strings.startPlaying,
                        onClick = { viewModel.onIntent(NicknameIntent.Submit(language)) },
                        enabled = !state.isSaving,
                        modifier = Modifier.testTag("start_playing_button"),
                    )
                }
            }
        }
    }
}
