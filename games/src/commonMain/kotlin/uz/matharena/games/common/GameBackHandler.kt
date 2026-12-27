package uz.matharena.games.common

import androidx.compose.runtime.Composable

/** Telefonning "orqaga" tugmasini ushlaydi (o'yin vaqtida chiqishdan oldin so'rash uchun). */
@Composable
expect fun GameBackHandler(enabled: Boolean, onBack: () -> Unit)
