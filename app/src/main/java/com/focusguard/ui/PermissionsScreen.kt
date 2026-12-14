package com.focusguard.ui

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import com.focusguard.ui.icons.FgIcons
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusguard.permissions.Permission
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.AppCard
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.StatusChip

internal data class PermissionInfo(val title: String, val reason: String, val action: String)

@Composable
internal fun Permission.info() = when (this) {
    Permission.ACCESSIBILITY -> PermissionInfo(
        stringResource(R.string.perm_accessibility),
        stringResource(R.string.perm_accessibility_why),
        stringResource(R.string.perm_activate),
    )
    Permission.USAGE_STATS -> PermissionInfo(
        stringResource(R.string.perm_usage),
        stringResource(R.string.perm_usage_why),
        stringResource(R.string.perm_grant),
    )
    Permission.OVERLAY -> PermissionInfo(
        stringResource(R.string.perm_overlay),
        stringResource(R.string.perm_overlay_why),
        stringResource(R.string.perm_allow),
    )
    Permission.BATTERY -> PermissionInfo(
        stringResource(R.string.perm_battery),
        stringResource(R.string.perm_battery_why),
        stringResource(R.string.perm_battery_action),
    )
    Permission.ADMIN -> PermissionInfo(
        stringResource(R.string.perm_admin),
        stringResource(R.string.perm_admin_why),
        stringResource(R.string.perm_activate),
    )
    Permission.LOCATION -> PermissionInfo(
        stringResource(R.string.perm_location),
        stringResource(R.string.perm_location_why),
        stringResource(R.string.perm_allow),
    )
    Permission.BLUETOOTH -> PermissionInfo(
        stringResource(R.string.perm_bluetooth),
        stringResource(R.string.perm_bluetooth_why),
        stringResource(R.string.perm_allow),
    )
    Permission.NOTIFICATION_ACCESS -> PermissionInfo(
        stringResource(R.string.perm_notifications),
        stringResource(R.string.perm_notifications_why),
        stringResource(R.string.perm_grant),
    )
    Permission.BACKGROUND_LOCATION -> PermissionInfo(
        stringResource(R.string.perm_background_location),
        stringResource(R.string.perm_background_location_why),
        stringResource(R.string.perm_open_settings),
    )
}

@Composable
fun PermissionsScreen(
    granted: Map<Permission, Boolean>,
    onGrant: (Permission) -> Unit,
    onOpenAppDetails: () -> Unit,
    onBack: () -> Unit,
) {
    val allRequiredGranted = Permission.entries.filter { it.required }.all { granted[it] == true }
    FgScreen(stringResource(R.string.onboarding_title_permissions), onBack = onBack) {
        item {
            FgNote(
                if (allRequiredGranted) stringResource(R.string.perm_all_ready)
                else stringResource(R.string.perm_header),
            )
        }
        item { PermissionGroup(stringResource(R.string.perm_required), Permission.entries.filter { it.required }, granted, onGrant) }
        item { PermissionGroup(stringResource(R.string.perm_recommended), Permission.entries.filterNot { it.required }, granted, onGrant) }
        item {
            FgGroup(
                header = stringResource(R.string.perm_autostart),
                footer = stringResource(R.string.perm_autostart_why),
            ) {
                FgActionRow(stringResource(R.string.perm_open_app_settings), onOpenAppDetails)
            }
        }
    }
}

/** Cada permiso es una fila con su estado; si falta, lleva el botón para concederlo. */
@Composable
private fun PermissionGroup(header: String, permissions: List<Permission>, granted: Map<Permission, Boolean>, onGrant: (Permission) -> Unit) {
    FgGroup(header = header) {
        permissions.forEach { permission ->
            val info = permission.info()
            val ok = granted[permission] == true
            FgRow(
                info.title, subtitle = info.reason,
                icon = if (ok) FgIcons.CheckCircle else FgIcons.Warning,
                iconColor = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                value = if (ok) stringResource(R.string.common_done) else null,
                trailing = if (ok) null else {
                    { TextButton(onClick = { onGrant(permission) }) { Text(info.action) } }
                },
            )
        }
    }
}

internal fun LazyListScope.permissionCards(
    permissions: List<Permission>,
    granted: Map<Permission, Boolean>,
    onGrant: (Permission) -> Unit,
) {
    permissions.forEach { permission ->
        item(key = permission.name) {
            val info = permission.info()
            val ok = granted[permission] == true
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = if (ok) FgIcons.CheckCircle else FgIcons.Warning,
                        contentDescription = if (ok) stringResource(R.string.perm_granted) else stringResource(R.string.perm_missing),
                        tint = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                    )
                    Text(info.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (ok) StatusChip(stringResource(R.string.common_done))
                }
                Text(
                    info.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (!ok) PrimaryButton(info.action, { onGrant(permission) }, Modifier.padding(top = 12.dp))
            }
        }
    }
}
