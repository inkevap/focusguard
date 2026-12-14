package com.focusguard.ui.backup

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PasswordField
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SecondaryButton
import com.focusguard.ui.components.SecureWindowEffect
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatLocal
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.profiles.GroupStack
import java.time.Instant

class BackupActions(
    val save: (String, String) -> Unit,
    val restore: (String) -> Unit,
    val deleteAll: () -> Unit,
    val enableSync: (String, String) -> Unit,
    val syncNow: () -> Unit,
    val disableSync: () -> Unit,
    val deleteSyncRemote: () -> Unit,
)

@Composable
fun BackupScreen(viewModel: BackupViewModel, onBack: () -> Unit) {
    val last by viewModel.lastBackupMs.collectAsStateWithLifecycle()
    val syncEnabled by viewModel.syncEnabled.collectAsStateWithLifecycle()
    val lastSync by viewModel.lastSyncMs.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    // Pide una frase: sin capturas de pantalla ni vista previa en apps recientes.
    SecureWindowEffect()
    BackupContent(
        last, syncEnabled, lastSync, viewModel.busy,
        BackupActions(viewModel::save, viewModel::restore, viewModel::deleteAll, viewModel::enableSync, viewModel::syncNow, viewModel::disableSync, viewModel::deleteSyncRemote),
        onBack = onBack, snackbar = snackbar,
    )
}

/** Las subpantallas de la copia de seguridad. */
private enum class BackupPage(@StringRes val title: Int) {
    SAVE(R.string.backup_page_save),
    SYNC(R.string.backup_page_sync),
}

@Composable
internal fun BackupContent(
    lastBackupMs: Long?, syncEnabled: Boolean, lastSyncMs: Long?, busy: Boolean, actions: BackupActions, modifier: Modifier = Modifier,
    onBack: () -> Unit = {}, snackbar: SnackbarHostState? = null,
) {
    var page by rememberSaveable { mutableStateOf<BackupPage?>(null) }
    // Con `remember`, no `rememberSaveable`: la frase no debe acabar en el estado guardado de la actividad.
    var passphrase by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    val lastBackup = lastBackupMs?.let { stringResource(R.string.backup_last, formatLocal(Instant.ofEpochMilli(it), withDay = true)) }
        ?: stringResource(R.string.backup_never)
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.backup_title), modifier = modifier, onBack = onBack, snackbar = snackbar) {
                item {
                    FgHero(
                        stringResource(R.string.backup_hero),
                        body = stringResource(R.string.backup_hero_body),
                        pill = lastBackup,
                    )
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.backup_page_save), icon = FgIcons.Shield, onClick = { page = BackupPage.SAVE })
                        FgRow(stringResource(R.string.backup_sync_row), icon = FgIcons.Apps, value = if (syncEnabled) stringResource(R.string.backup_sync_on_value) else stringResource(R.string.common_no), onClick = { page = BackupPage.SYNC })
                    }
                }
                item {
                    FgGroup(footer = stringResource(R.string.backup_delete_footer)) {
                        FgActionRow(stringResource(R.string.backup_delete), actions.deleteAll, danger = true, enabled = !busy)
                    }
                }
            }
        },
        sub = { current ->
            when (current) {
                BackupPage.SAVE -> FgScreen(
                    stringResource(current.title), onBack = { page = null }, snackbar = snackbar,
                    bottomBar = {
                        BottomAction {
                            PrimaryButton(stringResource(R.string.backup_save_now), { actions.save(passphrase, repeat) }, Modifier.fillMaxWidth(), enabled = !busy)
                            SecondaryButton(stringResource(R.string.backup_restore_last), { actions.restore(passphrase) }, Modifier.fillMaxWidth(), enabled = !busy)
                        }
                    },
                ) {
                    item {
                        FgGroup(footer = stringResource(R.string.backup_restore_footer)) {
                            FgCell { PasswordField(stringResource(R.string.backup_passphrase), passphrase, { passphrase = it }) }
                            FgCell { PasswordField(stringResource(R.string.backup_passphrase_repeat), repeat, { repeat = it }) }
                        }
                    }
                }
                BackupPage.SYNC -> FgScreen(stringResource(current.title), onBack = { page = null }, snackbar = snackbar) {
                    item { SyncCard(syncEnabled, lastSyncMs, busy, actions) }
                }
            }
        },
    )
}

/** La sincronización entre dispositivos (N4): activarla con una frase, o ver cuándo fue la última y dejarla. */
@Composable
internal fun SyncCard(syncEnabled: Boolean, lastSyncMs: Long?, busy: Boolean, actions: BackupActions) {
    // Con `remember`, no `rememberSaveable`: la frase no debe acabar en el estado guardado de la actividad.
    var syncPassphrase by remember { mutableStateOf("") }
    var syncRepeat by remember { mutableStateOf("") }
    val explanation = stringResource(R.string.backup_sync_explanation)
    GroupStack {
        if (syncEnabled) {
            FgGroup(footer = explanation) {
                FgRow(
                    stringResource(R.string.backup_sync_enabled),
                    subtitle = lastSyncMs?.let { stringResource(R.string.backup_sync_last, formatLocal(Instant.ofEpochMilli(it), withDay = true)) }
                        ?: stringResource(R.string.backup_sync_never),
                )
                FgActionRow(stringResource(R.string.backup_sync_now), actions.syncNow, enabled = !busy)
            }
            FgGroup {
                FgActionRow(stringResource(R.string.backup_sync_stop), actions.disableSync, danger = true, enabled = !busy)
                FgActionRow(stringResource(R.string.backup_sync_delete), actions.deleteSyncRemote, danger = true, enabled = !busy)
            }
        } else {
            FgGroup(
                footer = stringResource(R.string.backup_sync_setup, explanation),
            ) {
                FgCell { PasswordField(stringResource(R.string.backup_sync_passphrase), syncPassphrase, { syncPassphrase = it }) }
                FgCell { PasswordField(stringResource(R.string.backup_sync_repeat), syncRepeat, { syncRepeat = it }) }
            }
            PrimaryButton(stringResource(R.string.backup_activate), { actions.enableSync(syncPassphrase, syncRepeat) }, Modifier.fillMaxWidth(), enabled = !busy)
        }
    }
}
