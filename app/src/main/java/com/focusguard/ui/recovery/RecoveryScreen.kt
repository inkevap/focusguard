package com.focusguard.ui.recovery

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.Recovery
import com.focusguard.decision.RecoveryStep
import com.focusguard.decision.StepInput
import com.focusguard.decision.StepRecord
import com.focusguard.decision.StepStatus
import com.focusguard.decision.UrgeTrigger
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.momentLabel
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.recoveryStepText
import com.focusguard.ui.rememberTrustedNowMs
import com.focusguard.ui.streak.StreakText
import com.focusguard.ui.triggerLabel
import java.time.LocalDate

class RecoveryActions(val complete: (step: Int, answer: String) -> Unit, val restart: () -> Unit, val openJournal: () -> Unit, val openAccount: () -> Unit)

@Composable
fun RecoveryScreen(viewModel: RecoveryViewModel, onBack: () -> Unit, onJournal: () -> Unit, onAccount: () -> Unit) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    // El día se vuelve a mirar cada minuto: pasada la medianoche, el paso siguiente se abre sin salir de la pantalla.
    val nowMs = rememberTrustedNowMs(60_000L)
    val today = remember(nowMs / 60_000L) { viewModel.today }
    // Hasta leer el disco no se enseña nada: un programa vacío por un momento daría a entender que se perdió.
    val loaded = progress
    if (loaded == null) {
        FgScreen(stringResource(R.string.progress_recovery), onBack = onBack, snackbar = snackbar) {}
    } else {
        RecoveryContent(loaded, today, RecoveryActions(viewModel::complete, viewModel::restart, onJournal, onAccount), onBack = onBack, snackbar = snackbar)
    }
}

@Composable
internal fun RecoveryContent(
    progress: Map<Int, StepRecord>,
    today: Long,
    actions: RecoveryActions,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    snackbar: SnackbarHostState? = null,
) {
    val statuses = Recovery.statuses(progress, today)
    val done = Recovery.doneCount(progress)
    var confirmRestart by remember { mutableStateOf(false) }
    // El paso abierto (su número); nulo es la lista.
    var stepPage by rememberSaveable { mutableStateOf<Int?>(null) }
    if (confirmRestart) {
        AlertDialog(
            onDismissRequest = { confirmRestart = false },
            title = { Text(stringResource(R.string.recovery_restart_title)) },
            text = { Text(stringResource(R.string.recovery_restart_body)) },
            confirmButton = { TextButton(onClick = { confirmRestart = false; actions.restart() }) { Text(stringResource(R.string.recovery_restart)) } },
            dismissButton = { TextButton(onClick = { confirmRestart = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
    SubPageHost(
        page = stepPage,
        onBack = { stepPage = null },
        root = {
            FgScreen(stringResource(R.string.progress_recovery), modifier, onBack = onBack, snackbar = snackbar) {
                item {
                    FgHero(
                        title = if (done == Recovery.STEPS.size) stringResource(R.string.recovery_completed) else stringResource(R.string.recovery_seven),
                        body = stringResource(R.string.recovery_intro),
                        pill = stringResource(R.string.recovery_progress, done, Recovery.STEPS.size),
                        extra = { FgProgress({ done.toFloat() / Recovery.STEPS.size }, Modifier.fillMaxWidth().padding(top = 8.dp)) },
                    )
                }
                item {
                    FgGroup {
                        Recovery.STEPS.forEach { step -> StepRow(step, statuses[step.id - 1], today, onOpen = { stepPage = step.id }) }
                    }
                }
                if (progress.isNotEmpty()) {
                    item { FgGroup { FgActionRow(stringResource(R.string.recovery_restart), { confirmRestart = true }, danger = true) } }
                }
            }
        },
        sub = { id ->
            val step = Recovery.STEPS.firstOrNull { it.id == id }
            if (step == null) {
                stepPage = null
            } else {
                StepPage(step, statuses[step.id - 1], actions, modifier, onBack = { stepPage = null }, snackbar = snackbar)
            }
        },
    )
}

@Composable
private fun StepRow(step: RecoveryStep, status: StepStatus, today: Long, onOpen: () -> Unit) {
    val res = LocalContext.current.resources
    val scheme = MaterialTheme.colorScheme
    val title = "${step.id}. ${recoveryStepText(res, step.id).title}"
    when (status) {
        is StepStatus.Done -> FgRow(title, icon = FgIcons.Check, value = stringResource(R.string.recovery_done), onClick = onOpen)
        StepStatus.Open -> FgRow(title, icon = FgIcons.Target, value = stringResource(R.string.recovery_now), onClick = onOpen)
        is StepStatus.Locked -> {
            val openDay = status.openDay
            FgRow(
                title, icon = FgIcons.Lock, iconColor = scheme.outline, titleColor = scheme.onSurfaceVariant,
                subtitle = when {
                    openDay == null -> res.getString(R.string.recovery_locked_previous)
                    openDay <= today + 1 -> res.getString(R.string.recovery_locked_tomorrow)
                    else -> res.getString(R.string.recovery_locked_on, StreakText.date(res, LocalDate.ofEpochDay(openDay)))
                },
            )
        }
    }
}

@Composable
private fun StepPage(step: RecoveryStep, status: StepStatus, actions: RecoveryActions, modifier: Modifier, onBack: () -> Unit, snackbar: SnackbarHostState?) {
    // Con `rememberSaveable`: lo escrito sobrevive a girar el teléfono y a ir al diario o a la cuenta desde el paso y volver.
    var chosen by rememberSaveable(step.id) { mutableStateOf("") }
    var note by rememberSaveable(step.id) { mutableStateOf("") }
    val choices = Recovery.decodeChoices(chosen).toSet()
    val answer = if (step.input == StepInput.NOTE) note else chosen
    val open = status == StepStatus.Open
    val res = LocalContext.current.resources
    val text = recoveryStepText(res, step.id)
    FgScreen(
        stringResource(R.string.recovery_step, step.id), modifier, onBack = onBack, snackbar = snackbar,
        bottomBar = {
            if (open) {
                BottomAction {
                    PrimaryButton(
                        if (step.input == StepInput.NONE) stringResource(R.string.recovery_read) else stringResource(R.string.recovery_done),
                        { actions.complete(step.id, answer); onBack() },
                        Modifier.fillMaxWidth(),
                        enabled = Recovery.canComplete(step, Recovery.normalize(step, answer)),
                    )
                }
            }
        },
    ) {
        item { FgHero(title = text.title, body = text.intro) }
        if (text.points.isNotEmpty()) item { FgGroup { text.points.forEach { FgRow("• $it") } } }
        if (status is StepStatus.Done) {
            item { DoneGroup(step, status.record) }
        }
        if (open) {
            when (step.input) {
                StepInput.TRIGGERS -> item {
                    FgGroup(header = stringResource(R.string.recovery_triggers)) {
                        UrgeTrigger.entries.forEach { trigger ->
                            FgCheckRow(
                                triggerLabel(res, trigger), trigger.name in choices,
                                { on -> chosen = Recovery.encodeChoices(if (on) choices + trigger.name else choices - trigger.name) },
                            )
                        }
                    }
                }
                StepInput.MOMENTS -> item {
                    FgGroup(header = stringResource(R.string.recovery_moments_header)) {
                        Recovery.MOMENTS.forEach { moment ->
                            FgCheckRow(momentLabel(res, moment), moment in choices, { on -> chosen = Recovery.encodeChoices(if (on) choices + moment else choices - moment) })
                        }
                    }
                }
                StepInput.NOTE -> item {
                    FgGroup {
                        FgCell {
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it.take(Recovery.MAX_NOTE) },
                                label = { Text(text.prompt ?: stringResource(R.string.emergency_answer)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                StepInput.NONE -> Unit
            }
            if (step.id == 4) item { FgGroup { FgActionRow(stringResource(R.string.recovery_to_journal), actions.openJournal) } }
            if (step.id == 5) item { FgGroup { FgActionRow(stringResource(R.string.recovery_see_partner), actions.openAccount) } }
        }
    }
}

@Composable
private fun DoneGroup(step: RecoveryStep, record: StepRecord) {
    val res = LocalContext.current.resources
    val summary = when (step.input) {
        StepInput.TRIGGERS -> Recovery.decodeChoices(record.answer).joinToString(", ") { name -> UrgeTrigger.entries.firstOrNull { it.name == name }?.let { triggerLabel(res, it) } ?: name }
        StepInput.MOMENTS -> Recovery.decodeChoices(record.answer).joinToString(", ") { momentLabel(res, it) }
        StepInput.NOTE -> "${recoveryStepText(res, step.id).prompt ?: ""} ${record.answer}".trim()
        StepInput.NONE -> ""
    }
    FgGroup {
        if (summary.isNotEmpty()) FgRow(stringResource(R.string.emergency_answer), subtitle = summary)
        FgRow(stringResource(R.string.recovery_done_on, StreakText.date(res, LocalDate.ofEpochDay(record.doneDay))))
    }
}
