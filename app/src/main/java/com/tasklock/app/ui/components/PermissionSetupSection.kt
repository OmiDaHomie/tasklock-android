package com.tasklock.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tasklock.app.system.PermissionHelper
import com.tasklock.app.ui.theme.AmberWarning
import com.tasklock.app.ui.theme.AmberWarningContainer
import com.tasklock.app.ui.theme.CrimsonLocked
import com.tasklock.app.ui.theme.CrimsonLockedContainer
import com.tasklock.app.ui.theme.EmeraldUnlocked
import com.tasklock.app.ui.theme.EmeraldUnlockedContainer
import com.tasklock.app.ui.theme.IndigoAccent
import com.tasklock.app.ui.theme.SlateOutline
import com.tasklock.app.ui.theme.SlateSurface
import com.tasklock.app.ui.theme.SlateSurfaceVariant
import com.tasklock.app.ui.theme.TextSecondary

/**
 * Onboarding & setup checklist guiding the user through the three required system permissions.
 */
@Composable
fun PermissionSetupSection(
    status: PermissionHelper.PermissionStatus,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (status.allGranted) SlateOutline else AmberWarning.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "System Permissions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (status.allGranted) {
                            "All blocking protections are active."
                        } else {
                            "Grant all 3 permissions so TaskLock can intercept distracting apps."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                StatusBadge(granted = status.allGranted, grantedLabel = "Ready", missingLabel = "Setup")
            }

            PermissionRow(
                icon = Icons.Rounded.QueryStats,
                title = "Usage Access",
                description = "Detects foreground app launches reliably.",
                granted = status.usageAccessGranted,
                onOpenSettings = {
                    context.startActivity(PermissionHelper.createUsageAccessSettingsIntent(context))
                }
            )

            PermissionRow(
                icon = Icons.Rounded.Layers,
                title = "Display Over Other Apps",
                description = "Allows launching the lock screen over blocked apps.",
                granted = status.overlayGranted,
                onOpenSettings = {
                    context.startActivity(PermissionHelper.createOverlaySettingsIntent(context))
                }
            )

            PermissionRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = "Accessibility Service",
                description = "Listens to window changes in real time.",
                granted = status.accessibilityGranted,
                onOpenSettings = {
                    context.startActivity(PermissionHelper.createAccessibilitySettingsIntent())
                }
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onOpenSettings: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SlateSurfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) EmeraldUnlocked else AmberWarning,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    StatusBadge(granted = granted)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            if (!granted) {
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IndigoAccent.copy(alpha = 0.2f),
                        contentColor = IndigoAccent
                    )
                ) {
                    Text("Grant", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(
    granted: Boolean,
    grantedLabel: String = "Granted",
    missingLabel: String = "Missing"
) {
    val bgColor = if (granted) EmeraldUnlockedContainer else CrimsonLockedContainer
    val fgColor = if (granted) EmeraldUnlocked else CrimsonLocked
    val icon = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = if (granted) grantedLabel else missingLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fgColor
            )
        }
    }
}
