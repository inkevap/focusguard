package com.focusguard.ui.protection

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.EmbeddedBrowserPolicy
import com.focusguard.decision.NewAppsPolicy
import com.focusguard.decision.RedirectAddress
import com.focusguard.decision.UnsupportedBrowserPolicy
import com.focusguard.model.ApprovalMode
import com.focusguard.model.StrictState
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatAmountOfTime
import com.focusguard.ui.formatLocal
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.label
import com.focusguard.ui.profiles.GroupStack
import com.focusguard.ui.rememberTrustedNowMs
import java.time.Instant

/** Todo lo que Protección necesita para dibujarse. */
data class ProtectionUiState(
    val adultBlock: Boolean,
    val newApps: NewAppsPolicy,
    val embedded: EmbeddedBrowserPolicy,
    val detectedWebViewApps: Set<String>,
    val foldFloating: Boolean,
    val approvalMode: ApprovalMode,
    val pendingApprovals: Int,
    val strictState: StrictState,
    val missingPermissions: Int,
    /** Hasta cuándo se puede desactivar el administrador del dispositivo (ms, hora de confianza); 0 si no hay permiso. */
    val adminGrantUntilMs: Long = 0,
    val nowMs: Long = 0,
    /** Con el acceso a notificaciones, al bloquear una app se pausa lo que esté sonando en ella (A8). */
    val mediaPauseGranted: Boolean = false,
    /** Lo que se abre en el navegador al sacarlo de una web bloqueada (B3). */
    val redirectAddress: String = RedirectAddress.BLANK,
    val safeSearch: Boolean = false,
    val unsupportedBrowsers: UnsupportedBrowserPolicy = UnsupportedBrowserPolicy(),
    val ignoredApps: Set<String> = emptySet(),
    val ignoredInPanic: Boolean = true,
)

@Composable
fun ProtectionScreen(
    viewModel: ProtectionViewModel,
    missingPermissions: Int,
    onOpenPermissions: () -> Unit,
    onOpenStrict: () -> Unit,
    onOpenApprovals: () -> Unit,
    onOpenTroubleshooter: () -> Unit,
    onOpenAdult: () -> Unit,
    onOpenDns: () -> Unit,
    onOpenImages: () -> Unit,
    mediaPauseGranted: Boolean,
    onGrantMediaAccess: () -> Unit,
) {
    val adultBlock by viewModel.adultBlockEnabled.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val newApps by viewModel.newApps.collectAsStateWithLifecycle()
    val embedded by viewModel.embeddedBrowsers.collectAsStateWithLifecycle()
    val detected by viewModel.detectedWebViewApps.collectAsStateWithLifecycle()
    val foldFloating by viewModel.foldFloating.collectAsStateWithLifecycle()
    val redirect by viewModel.redirectAddress.collectAsStateWithLifecycle()
    val safeSearch by viewModel.safeSearch.collectAsStateWithLifecycle()
    val unsupported by viewModel.unsupportedBrowsers.collectAsStateWithLifecycle()
    val ignored by viewModel.ignoredApps.collectAsStateWithLifecycle()
    val ignoredInPanic by viewModel.ignoredInPanic.collectAsStateWithLifecycle()
    val approvalMode by viewModel.approvalMode.collectAsStateWithLifecycle()
    val pending by viewModel.pendingApprovals.collectAsStateWithLifecycle()
    // El estado del modo estricto solo cambia en los límites de su horario.
    val nowMs = rememberTrustedNowMs(10_000L)
    val strictState = remember(nowMs) { viewModel.strictState(nowMs) }
    val adminGrantUntilMs by viewModel.adminOffGrantUntilMs.collectAsStateWithLifecycle()

    ProtectionContent(
        state = ProtectionUiState(adultBlock, newApps, embedded, detected, foldFloating, approvalMode, pending.size, strictState, missingPermissions, adminGrantUntilMs, nowMs, mediaPauseGranted, redirect, safeSearch, unsupported, ignored, ignoredInPanic),
        snackbar = rememberMessageSnackbar(message, viewModel::clearMessage),
        onOpenPermissions = onOpenPermissions,
        onOpenStrict = onOpenStrict,
        onOpenApprovals = onOpenApprovals,
        onOpenTroubleshooter = onOpenTroubleshooter,
        onOpenAdult = onOpenAdult,
        onOpenDns = onOpenDns,
        onOpenImages = onOpenImages,
        onAdultBlockChange = viewModel::setAdultBlock,
        onNewAppsChange = viewModel::setNewApps,
        onEmbeddedChange = viewModel::setEmbeddedBrowsers,
        onFoldFloatingChange = viewModel::setFoldFloating,
        onRequestAdminOff = viewModel::requestAdminOff,
        onGrantMediaAccess = onGrantMediaAccess,
        onRedirectChange = viewModel::setRedirectAddress,
        onSafeSearchChange = viewModel::setSafeSearch,
        onUnsupportedChange = viewModel::setUnsupportedBrowsers,
        onIgnoredChange = viewModel::setIgnoredApps,
        onIgnoredInPanicChange = viewModel::setIgnoredInPanic,
    )
}

/** Las subpantallas de Protección: lo que no cabe en una fila. */
private enum class ProtectionPage(@StringRes val title: Int) {
    UNINSTALL(R.string.protection_page_uninstall),
    NEW_APPS(R.string.protection_page_new_apps),
    EMBEDDED(R.string.protection_page_embedded),
    REDIRECT(R.string.protection_page_redirect),
    UNSUPPORTED(R.string.protection_page_unsupported),
    IGNORED(R.string.protection_page_ignored),
}

@Composable
internal fun ProtectionContent(
    state: ProtectionUiState,
    snackbar: SnackbarHostState,
    onOpenPermissions: () -> Unit,
    onOpenStrict: () -> Unit,
    onOpenApprovals: () -> Unit,
    onOpenTroubleshooter: () -> Unit,
    onOpenAdult: () -> Unit,
    onOpenDns: () -> Unit,
    onOpenImages: () -> Unit,
    onAdultBlockChange: (Boolean) -> Unit,
    onNewAppsChange: (NewAppsPolicy) -> Unit,
    onEmbeddedChange: (EmbeddedBrowserPolicy) -> Unit,
    onFoldFloatingChange: (Boolean) -> Unit,
    onRequestAdminOff: () -> Unit = {},
    onGrantMediaAccess: () -> Unit = {},
    onRedirectChange: (String) -> Unit = {},
    onSafeSearchChange: (Boolean) -> Unit = {},
    onUnsupportedChange: (UnsupportedBrowserPolicy) -> Unit = {},
    onIgnoredChange: (Set<String>) -> Unit = {},
    onIgnoredInPanicChange: (Boolean) -> Unit = {},
) {
    var page by rememberSaveable { mutableStateOf<ProtectionPage?>(null) }
    val adminGranted = state.adminGrantUntilMs > state.nowMs
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.protection_title), large = true, snackbar = snackbar) {
                item { PermissionsHero(state.missingPermissions, onOpenPermissions) }
                item {
                    FgGroup(header = stringResource(R.string.protection_commitment)) {
                        FgRow(stringResource(R.string.protection_strict), icon = FgIcons.Lock, value = if (state.strictState == StrictState.INACTIVE) stringResource(R.string.protection_strict_inactive) else state.strictState.label(), onClick = onOpenStrict)
                        FgRow(
                            stringResource(R.string.protection_approvals), icon = FgIcons.CheckCircle, value = state.approvalMode.label(),
                            subtitle = if (state.pendingApprovals == 0) null else pluralStringResource(R.plurals.protection_waiting, state.pendingApprovals, state.pendingApprovals),
                            onClick = onOpenApprovals,
                        )
                        FgRow(stringResource(R.string.protection_page_uninstall), icon = FgIcons.Shield, value = if (adminGranted) stringResource(R.string.protection_uninstall_open) else stringResource(R.string.protection_protected), onClick = { page = ProtectionPage.UNINSTALL })
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.protection_filters)) {
                        FgSwitchRow(
                            stringResource(R.string.protection_adult), state.adultBlock, onAdultBlockChange,
                            subtitle = stringResource(R.string.protection_adult_hint),
                        )
                        FgSwitchRow(
                            stringResource(R.string.protection_safe_search), state.safeSearch, onSafeSearchChange,
                            subtitle = stringResource(R.string.protection_safe_search_hint),
                        )
                        FgRow(stringResource(R.string.protection_lists), subtitle = stringResource(R.string.protection_lists_hint), onClick = onOpenAdult)
                        FgRow(stringResource(R.string.protection_dns), icon = FgIcons.Globe, onClick = onOpenDns)
                        FgRow(stringResource(R.string.protection_images), icon = FgIcons.Block, onClick = onOpenImages)
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.protection_more)) {
                        FgRow(stringResource(R.string.protection_page_new_apps), value = if (state.newApps.enabled) formatAmountOfTime(state.newApps.hours * 60L) else stringResource(R.string.common_no), onClick = { page = ProtectionPage.NEW_APPS })
                        FgRow(
                            stringResource(R.string.protection_page_embedded),
                            value = when {
                                !state.embedded.enabled -> stringResource(R.string.common_no)
                                state.embedded.allApps -> stringResource(R.string.protection_all)
                                else -> stringResource(R.string.protection_some)
                            },
                            onClick = { page = ProtectionPage.EMBEDDED },
                        )
                        FgRow(
                            stringResource(R.string.protection_page_unsupported), value = if (state.unsupportedBrowsers.enabled) stringResource(R.string.protection_blocked_value) else stringResource(R.string.common_no),
                            onClick = { page = ProtectionPage.UNSUPPORTED },
                        )
                        FgRow(
                            stringResource(R.string.protection_page_redirect), value = if (state.redirectAddress == RedirectAddress.BLANK) stringResource(R.string.protection_blank) else stringResource(R.string.protection_other_web),
                            onClick = { page = ProtectionPage.REDIRECT },
                        )
                        FgRow(stringResource(R.string.protection_page_ignored), value = state.ignoredApps.size.toString(), onClick = { page = ProtectionPage.IGNORED })
                        FgSwitchRow(
                            stringResource(R.string.protection_floating), state.foldFloating, onFoldFloatingChange,
                            subtitle = stringResource(R.string.protection_floating_hint),
                        )
                        FgRow(
                            stringResource(R.string.protection_media), value = if (state.mediaPauseGranted) stringResource(R.string.protection_media_on) else stringResource(R.string.protection_media_missing),
                            subtitle = stringResource(R.string.protection_media_hint),
                            onClick = onGrantMediaAccess,
                        )
                    }
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.protection_troubleshoot), icon = FgIcons.Info, subtitle = stringResource(R.string.protection_troubleshoot_hint), onClick = onOpenTroubleshooter)
                        FgRow(stringResource(R.string.protection_permissions), value = if (state.missingPermissions > 0) stringResource(R.string.protection_missing_value, state.missingPermissions) else stringResource(R.string.protection_ready), onClick = onOpenPermissions)
                    }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), onBack = { page = null }, snackbar = snackbar) {
                item {
                    when (current) {
                        ProtectionPage.UNINSTALL -> UninstallGroups(adminGranted, state.adminGrantUntilMs, onRequestAdminOff)
                        ProtectionPage.NEW_APPS -> NewAppsCard(state.newApps, onNewAppsChange)
                        ProtectionPage.EMBEDDED -> EmbeddedBrowsersCard(state.embedded, state.detectedWebViewApps, onEmbeddedChange)
                        ProtectionPage.REDIRECT -> RedirectCard(state.redirectAddress, onRedirectChange)
                        ProtectionPage.UNSUPPORTED -> UnsupportedBrowsersCard(state.unsupportedBrowsers, onUnsupportedChange)
                        ProtectionPage.IGNORED -> IgnoredAppsCard(state.ignoredApps, state.ignoredInPanic, onIgnoredChange, onIgnoredInPanicChange)
                    }
                }
            }
        },
    )
}

/** Lo que falta o «Todo en orden»; si faltan permisos, un toque los abre. */
@Composable
private fun PermissionsHero(missing: Int, onOpenPermissions: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    if (missing > 0) {
        FgHero(
            pluralStringResource(R.plurals.protection_missing_title, missing, missing),
            body = stringResource(R.string.protection_missing_body), pill = stringResource(R.string.protection_grant),
            container = scheme.tertiaryContainer, content = scheme.onTertiaryContainer, onClick = onOpenPermissions,
        )
    } else {
        FgHero(stringResource(R.string.protection_all_good), body = stringResource(R.string.protection_all_good_body), accent = true)
    }
}

@Composable
private fun UninstallGroups(granted: Boolean, grantUntilMs: Long, onRequestAdminOff: () -> Unit) {
    GroupStack {
        FgNote(
            stringResource(R.string.protection_uninstall_note),
        )
        if (granted) {
            FgNote(stringResource(R.string.protection_uninstall_granted, formatLocal(Instant.ofEpochMilli(grantUntilMs))))
        } else {
            FgGroup { FgActionRow(stringResource(R.string.protection_uninstall_request), onRequestAdminOff) }
        }
    }
}
