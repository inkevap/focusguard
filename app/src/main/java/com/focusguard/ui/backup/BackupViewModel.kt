package com.focusguard.ui.backup

import android.content.res.Resources
import com.focusguard.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusguard.data.RestoreResult
import com.focusguard.data.ServerBackupRepository
import com.focusguard.data.SyncRepository
import com.focusguard.data.SyncResult
import com.focusguard.ui.messageOr
import com.focusguard.ui.text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BackupViewModel(
    private val backups: ServerBackupRepository,
    private val sync: SyncRepository,
    private val resources: Resources,
) : ViewModel() {
    val lastBackupMs: StateFlow<Long?> = backups.lastBackupMs
    val syncEnabled: StateFlow<Boolean> = sync.enabled
    val lastSyncMs: StateFlow<Long?> = sync.lastSyncMs

    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun clearMessage() {
        message = null
    }

    /** Guarda la copia. La frase se pide dos veces: una equivocada deja la copia sin poder abrirse. */
    fun save(passphrase: String, repeat: String) {
        val problem = passphraseProblem(passphrase, repeat, repeatRequired = true)
        if (problem != null) message = problem else run { backups.save(passphrase.toCharArray()).messageOr(resources, resources.getString(R.string.backup_saved)) }
    }

    fun restore(passphrase: String) {
        if (passphrase.isEmpty()) {
            message = resources.getString(R.string.backup_enter_passphrase)
            return
        }
        run {
            when (val result = backups.restore(passphrase.toCharArray())) {
                is RestoreResult.Done -> listOfNotNull(
                    resources.getQuantityString(R.plurals.backup_restored, result.profiles, result.profiles),
                    resources.getString(R.string.backup_strict_needs_pin).takeIf { result.strictNeedsPin },
                    resources.getString(R.string.backup_strict_needs_partner).takeIf { result.strictNeedsPartner },
                ).joinToString(" ")
                RestoreResult.NoBackup -> resources.getString(R.string.backup_none_readable)
                RestoreResult.WrongPassphrase -> resources.getString(R.string.backup_wrong_passphrase)
                is RestoreResult.Failed -> result.error.text(resources)
            }
        }
    }

    /** Activa la sincronización. La frase tiene que ser la misma en todos los dispositivos; en el primero, repetirla evita una errata. */
    fun enableSync(passphrase: String, repeat: String) {
        val problem = passphraseProblem(passphrase, repeat, repeatRequired = false)
        if (problem != null) message = problem else run { syncMessage(sync.enable(passphrase.toCharArray(), repeat.toCharArray()), resources.getString(R.string.backup_sync_started)) }
    }

    fun syncNow() = run { syncMessage(sync.syncNow(), resources.getString(R.string.backup_synced)) }

    fun disableSync() {
        sync.disable()
        message = resources.getString(R.string.backup_sync_stopped)
    }

    fun deleteSyncRemote() = run { sync.deleteRemote().messageOr(resources, resources.getString(R.string.backup_sync_deleted)) }

    private fun syncMessage(result: SyncResult, done: String) = when (result) {
        SyncResult.Done -> done
        SyncResult.NotEnabled -> resources.getString(R.string.backup_sync_not_enabled)
        SyncResult.WrongPassphrase -> resources.getString(R.string.backup_sync_wrong)
        SyncResult.NeedsRepeat -> resources.getString(R.string.backup_sync_needs_repeat)
        is SyncResult.Failed -> result.error.text(resources)
    }

    fun deleteAll() = run { backups.deleteAll().messageOr(resources, resources.getString(R.string.backup_deleted)) }

    private fun run(action: suspend () -> String) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                message = action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = resources.getString(R.string.backup_failed)
            } finally {
                busy = false
            }
        }
    }

    /** Con [repeatRequired] la repetición tiene que coincidir siempre; sin él, solo si se escribió (en la sincronización la pide el servidor al crear el documento). */
    private fun passphraseProblem(passphrase: String, repeat: String, repeatRequired: Boolean) = when {
        passphrase.length < MIN_PASSPHRASE -> resources.getString(R.string.backup_passphrase_short, MIN_PASSPHRASE)
        (repeatRequired || repeat.isNotEmpty()) && passphrase != repeat -> resources.getString(R.string.backup_passphrase_mismatch)
        else -> null
    }

    private companion object {
        const val MIN_PASSPHRASE = 10
    }
}
