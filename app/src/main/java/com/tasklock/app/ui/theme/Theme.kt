package com.tasklock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBackground = Color(0xFF0B0E14)
val SlateSurface = Color(0xFF131822)
val SlateSurfaceVariant = Color(0xFF1C2331)
val SlateOutline = Color(0xFF2B3548)

val EmeraldUnlocked = Color(0xFF10B981)
val EmeraldUnlockedContainer = Color(0xFF0A2E23)

val CrimsonLocked = Color(0xFFEF4444)
val CrimsonLockedContainer = Color(0xFF331418)

val AmberWarning = Color(0xFFF59E0B)
val AmberWarningContainer = Color(0xFF33250B)

val IndigoAccent = Color(0xFF6366F1)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)

private val TaskLockDarkColorScheme = darkColorScheme(
    primary = IndigoAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E224A),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = EmeraldUnlocked,
    onSecondary = Color(0xFF052E1E),
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = SlateOutline,
    error = CrimsonLocked,
    onError = Color.White
)

@Composable
fun TaskLockTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TaskLockDarkColorScheme,
        content = content
    )
}
