package uz.matharena.games.common

import androidx.compose.runtime.Composable

/** JVM nishoni faqat testlar uchun: tizim "orqaga" tugmasi yo'q. */
@Composable
actual fun GameBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit
