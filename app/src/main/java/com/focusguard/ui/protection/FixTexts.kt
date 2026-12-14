package com.focusguard.ui.protection

import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.runtime.Composable
import com.focusguard.decision.Fix
import com.focusguard.permissions.Permission
import com.focusguard.ui.PermissionInfo
import com.focusguard.ui.info

/** El permiso que se concede para arreglar cada problema; null si se arregla en los ajustes de la app. */
internal fun Fix.permission(): Permission? = when (this) {
    Fix.ACCESSIBILITY, Fix.RESTART_SERVICE -> Permission.ACCESSIBILITY
    Fix.USAGE_STATS -> Permission.USAGE_STATS
    Fix.OVERLAY -> Permission.OVERLAY
    Fix.BATTERY -> Permission.BATTERY
    Fix.ADMIN -> Permission.ADMIN
    Fix.LOCATION -> Permission.LOCATION
    Fix.BLUETOOTH -> Permission.BLUETOOTH
    Fix.NOTIFICATIONS, Fix.AUTOSTART -> null
}

/** Título, motivo y botón de cada problema; los permisos reutilizan los textos de la pantalla de permisos. */
@Composable
internal fun Fix.texts(): PermissionInfo = when (this) {
    Fix.RESTART_SERVICE -> PermissionInfo(
        stringResource(R.string.protection_fix_restart),
        stringResource(R.string.protection_fix_restart_why),
        stringResource(R.string.protection_fix_open_accessibility),
    )
    Fix.NOTIFICATIONS -> PermissionInfo(
        stringResource(R.string.protection_fix_notifications),
        stringResource(R.string.protection_fix_notifications_why),
        stringResource(R.string.protection_fix_open_app),
    )
    Fix.AUTOSTART -> PermissionInfo(
        stringResource(R.string.protection_fix_autostart),
        stringResource(R.string.protection_fix_autostart_why),
        stringResource(R.string.protection_fix_open_app),
    )
    Fix.ACCESSIBILITY -> Permission.ACCESSIBILITY.info()
    Fix.USAGE_STATS -> Permission.USAGE_STATS.info()
    Fix.OVERLAY -> Permission.OVERLAY.info()
    Fix.BATTERY -> Permission.BATTERY.info()
    Fix.ADMIN -> Permission.ADMIN.info()
    Fix.LOCATION -> Permission.LOCATION.info()
    Fix.BLUETOOTH -> Permission.BLUETOOTH.info()
}
