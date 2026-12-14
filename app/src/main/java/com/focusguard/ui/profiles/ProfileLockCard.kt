package com.focusguard.ui.profiles

import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.ProfileLocks
import com.focusguard.model.ExitMethod
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.PinField
import com.focusguard.ui.components.StepperField
import com.focusguard.ui.components.TimeButton
import com.focusguard.ui.formatLocal
import com.focusguard.ui.formatMinutes
import com.focusguard.ui.rememberTrustedNowMs
import com.focusguard.ui.strict.requirementText
import java.time.Instant

/**
 * Candado de este perfil: mientras está puesto no se apaga, pausa, edita ni borra, con o sin modo estricto. Se quita cumpliendo los métodos
 * que se eligieron al ponerlo.
 */
@Composable
internal fun ProfileLockCard(profileId: Long, viewModel: ProfileLockViewModel) {
    val locks by viewModel.locks.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val nowMs = rememberTrustedNowMs()
    val lock = locks[profileId]?.takeIf { ProfileLocks.isInForce(it, Instant.ofEpochMilli(nowMs)) }
    val until = lock?.until
    GroupStack {
        if (lock == null) {
            LockEditor(profileId, viewModel)
            UntilEditor { viewModel.lockUntil(profileId, it) }
        } else if (until != null) {
            FgGroup(
                header = stringResource(R.string.lock_card_set),
                footer = stringResource(R.string.lock_card_until_footer),
            ) {
                FgRow(stringResource(R.string.lock_card_until), value = formatLocal(until, withDay = true))
            }
        } else {
            FgGroup(
                header = stringResource(R.string.lock_card_set),
                footer = stringResource(R.string.lock_card_footer),
            ) {
                if (requests[profileId] == null) {
                    val res = LocalContext.current.resources
                    FgRow(stringResource(R.string.lock_card_needs), subtitle = lock.exitMethods.joinToString(", ") { methodName(res, it) })
                    FgActionRow(stringResource(R.string.lock_card_ask), { viewModel.requestUnlock(profileId) })
                }
            }
            if (requests[profileId] != null) UnlockProgress(profileId, viewModel, needsPin = lock.exitMethods.any { it is ExitMethod.Pin })
        }
    }
}

/** El resumen del candado para la fila de la ficha. */
@Composable
internal fun profileLockValue(profileId: Long, viewModel: ProfileLockViewModel): String {
    val locks by viewModel.locks.collectAsStateWithLifecycle()
    val nowMs = rememberTrustedNowMs()
    val lock = locks[profileId]?.takeIf { ProfileLocks.isInForce(it, Instant.ofEpochMilli(nowMs)) } ?: return stringResource(R.string.lock_card_none)
    return lock.until?.let { stringResource(R.string.profile_until_date, formatLocal(it, withDay = true)) } ?: stringResource(R.string.lock_card_on)
}

/** E15: bloquear la edición hasta una hora de las próximas 24. Pide confirmación porque no tiene vuelta atrás. */
@Composable
private fun UntilEditor(onConfirm: (minuteOfDay: Int) -> Unit) {
    var minute by remember { mutableStateOf<Int?>(null) }
    var confirm by remember { mutableStateOf(false) }
    FgGroup(
        header = stringResource(R.string.lock_until_header),
        footer = stringResource(R.string.lock_until_footer),
    ) {
        FgCell { TimeButton(stringResource(R.string.lock_until_label), minute, fallbackMinute = 22 * 60, onPick = { minute = it }) }
        FgActionRow(stringResource(R.string.lock_until_action), { confirm = true }, enabled = minute != null)
    }
    val chosen = minute
    if (confirm && chosen != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.lock_until_confirm_title, formatMinutes(chosen))) },
            text = { Text(stringResource(R.string.lock_until_confirm_text)) },
            confirmButton = { TextButton(onClick = { confirm = false; onConfirm(chosen) }) { Text(stringResource(R.string.profile_block)) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.profile_cancel)) } },
        )
    }
}

@Composable
private fun LockEditor(profileId: Long, viewModel: ProfileLockViewModel) {
    var timerOn by remember { mutableStateOf(false) }
    var timerMinutes by remember { mutableStateOf("30") }
    var cooldownOn by remember { mutableStateOf(false) }
    var cooldownMinutes by remember { mutableStateOf("30") }
    var chargerOn by remember { mutableStateOf(false) }
    var pinOn by remember { mutableStateOf(false) }
    var partnerOn by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    FgGroup(
        header = stringResource(R.string.lock_editor_header),
        footer = stringResource(R.string.lock_editor_footer),
    ) {
        FgCheckRow(stringResource(R.string.lock_editor_wait), timerOn, { timerOn = it })
        if (timerOn) FgCell { StepperField(stringResource(R.string.lock_editor_wait_minutes), timerMinutes, { timerMinutes = it }, step = 5) }
        FgCheckRow(stringResource(R.string.lock_editor_cooldown), cooldownOn, { cooldownOn = it }, subtitle = stringResource(R.string.lock_editor_cooldown_hint))
        if (cooldownOn) FgCell { StepperField(stringResource(R.string.lock_editor_cooldown_minutes), cooldownMinutes, { cooldownMinutes = it }, step = 5) }
        FgCheckRow(stringResource(R.string.lock_editor_charger), chargerOn, { chargerOn = it })
        FgCheckRow(stringResource(R.string.lock_editor_pin), pinOn, { pinOn = it })
        FgCheckRow(
            stringResource(R.string.lock_editor_partner), partnerOn, { partnerOn = it },
            subtitle = stringResource(R.string.lock_editor_partner_hint),
        )
        if (pinOn && !viewModel.hasPin) FgCell { PinField(stringResource(R.string.lock_editor_new_pin), newPin, { newPin = it }) }
    }
    error?.let { ErrorNote(it) }
    FgGroup {
        FgActionRow(stringResource(R.string.lock_editor_action), onClick = {
            val methods = buildList<ExitMethod> {
                if (timerOn) add(ExitMethod.Timer((timerMinutes.toIntOrNull() ?: 0).coerceAtLeast(1)))
                if (cooldownOn) add(ExitMethod.Cooldown((cooldownMinutes.toIntOrNull() ?: 0).coerceAtLeast(1)))
                if (chargerOn) add(ExitMethod.Charger)
                if (pinOn) add(ExitMethod.Pin)
                if (partnerOn) add(ExitMethod.Partner)
            }
            error = viewModel.lock(profileId, methods, newPin)
            if (error == null) newPin = ""
        })
    }
}

@Composable
private fun UnlockProgress(profileId: Long, viewModel: ProfileLockViewModel, needsPin: Boolean) {
    val nowMs = rememberTrustedNowMs()
    var pin by remember { mutableStateOf("") }
    val status = viewModel.status(profileId, pin, Instant.ofEpochMilli(nowMs))
    FgGroup(header = stringResource(R.string.lock_progress_header)) {
        status?.pending?.forEach { FgRow(requirementText(it, Instant.ofEpochMilli(nowMs))) }
        if (needsPin) FgCell { PinField("PIN", pin, { pin = it }) }
        FgActionRow(stringResource(R.string.lock_progress_remove), { viewModel.confirmUnlock(profileId, pin) }, enabled = status?.satisfied == true)
        FgActionRow(stringResource(R.string.profile_cancel), { viewModel.cancelRequest(profileId) })
    }
    if (status?.satisfied == true) FgNote(stringResource(R.string.lock_progress_done), Modifier.padding(horizontal = 16.dp))
}

private fun methodName(res: Resources, method: ExitMethod) = when (method) {
    is ExitMethod.Timer -> res.getString(R.string.lock_method_wait, method.minutes)
    is ExitMethod.Cooldown -> res.getString(R.string.lock_method_cooldown, method.minutes)
    ExitMethod.Charger -> res.getString(R.string.lock_method_charger)
    ExitMethod.Pin -> "PIN"
    ExitMethod.Partner -> res.getString(R.string.lock_method_partner)
    ExitMethod.FollowSchedule -> res.getString(R.string.lock_method_schedule)
}
