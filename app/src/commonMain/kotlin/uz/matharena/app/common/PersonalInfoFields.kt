package uz.matharena.app.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.designsystem.theme.MathArena

/** Ism (majburiy), familiya va yosh (ixtiyoriy). Onboarding va profilni tahrirlashda ishlatiladi. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalInfoFields(
    info: PersonalInfo,
    onChange: (PersonalInfo) -> Unit,
    showErrors: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = MathArena.strings
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NameField(strings.firstNameLabel, info.firstName) { onChange(info.copy(firstName = it)) }
        if (showErrors && info.firstName.isBlank()) {
            Text(strings.nameRequired, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        NameField(strings.lastNameLabel, info.lastName) { onChange(info.copy(lastName = it)) }
        Text(strings.optionalHint, style = MaterialTheme.typography.bodySmall, color = MathArena.extraColors.muted)
        Text(strings.ageTitle, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PersonalInfo.ages.forEach { age ->
                FilterChip(
                    selected = info.age == age,
                    onClick = { onChange(info.copy(age = if (info.age == age) null else age)) },
                    label = { Text(age.toString(), style = MaterialTheme.typography.titleMedium) },
                )
            }
        }
    }
}

@Composable
private fun NameField(label: String, value: String, onValueChange: (String) -> Unit) {
    val valid = PersonalInfo.isValidName(value)
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.take(PersonalInfo.MAX_NAME_LENGTH)) },
        label = { Text(label) },
        singleLine = true,
        isError = !valid,
        supportingText = if (valid) null else ({ Text(MathArena.strings.nameInvalid) }),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
}
