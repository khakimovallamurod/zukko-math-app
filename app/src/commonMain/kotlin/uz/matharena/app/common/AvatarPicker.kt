package uz.matharena.app.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.theme.MathArena

/** 12 ta avatar. Tanlangani rangli halqa bilan va ekran o'quvchi uchun "tanlangan" holati bilan. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarPicker(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val description = MathArena.strings.avatarDescription
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(Images.avatarCount) { id ->
            val isSelected = id == selected
            Image(
                Images.avatar(id),
                contentDescription = "$description ${id + 1}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(4.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                    .semantics { this.selected = isSelected }
                    .clickable(role = Role.RadioButton) { onSelect(id) }
                    .padding(2.dp),
            )
        }
    }
}
