package com.focusguard.ui.habits

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.MoodPromptSettings
import com.focusguard.decision.NudgeSettings
import com.focusguard.decision.Reminder
import com.focusguard.decision.Reminders
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.FgTextAction
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatMinutes
import com.focusguard.ui.parseTimeOfDay
import com.focusguard.ui.profiles.AppPickerDialog


// Las subpantallas se guardan como texto: «add», «mood» o «r:<id del recordatorio>».
private const val PAGE_ADD = "add"
private const val PAGE_MOOD = "mood"
private const val PAGE_REMINDER = "r:"

@Composable
fun HabitsScreen(viewModel: HabitsViewModel, onBack: () -> Unit) {
    val nudge by viewModel.nudge.collectAsStateWithLifecycle()
    val moodPrompt by viewModel.moodPrompt.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    HabitsContent(
        nudge, moodPrompt, reminders,
        onNudge = viewModel::setNudge, onMoodPrompt = viewModel::setMoodPrompt,
        onAdd = viewModel::addReminder, onToggle = viewModel::setReminderEnabled, onDelete = viewModel::deleteReminder,
        onBack = onBack, snackbar = snackbar,
    )
}

@Composable
internal fun HabitsContent(
    nudge: NudgeSettings,
    moodPrompt: MoodPromptSettings,
    reminders: List<Reminder>,
    onNudge: (NudgeSettings) -> Unit,
    onMoodPrompt: (MoodPromptSettings) -> Unit,
    onAdd: (Int, String, () -> Unit) -> Unit,
    onToggle: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    snackbar: SnackbarHostState? = null,
) {
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Reminder?>(null) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.progress_habits), modifier, onBack = onBack, snackbar = snackbar) {
                item {
                    FgGroup(header = stringResource(R.string.habits_nudge), footer = stringResource(R.string.habits_nudge_footer)) {
                        FgSwitchRow(stringResource(R.string.habits_nudge_switch), nudge.enabled, { onNudge(nudge.copy(enabled = it)) })
                        if (nudge.enabled) {
                            FgRow(stringResource(R.string.stats_apps), value = if (nudge.apps.isEmpty()) stringResource(R.string.habits_none) else nudge.apps.size.toString(), onClick = { picking = true })
                        }
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.habits_reminders), footer = stringResource(R.string.habits_reminders_footer)) {
                        reminders.forEach { reminder ->
                            FgRow(
                                reminder.text, subtitle = formatMinutes(reminder.minuteOfDay), value = if (reminder.enabled) null else stringResource(R.string.habits_off),
                                onClick = { page = PAGE_REMINDER + reminder.id },
                                trailing = {
                                    IconButton(onClick = { deleting = reminder }) { Icon(FgIcons.Delete, contentDescription = stringResource(R.string.habits_delete_item, reminder.text)) }
                                },
                            )
                        }
                        if (reminders.size < Reminders.MAX) {
                            FgActionRow(stringResource(R.string.habits_add), { page = PAGE_ADD })
                        } else {
                            FgRow(stringResource(R.string.habits_max, Reminders.MAX))
                        }
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.habits_mood), footer = stringResource(R.string.habits_mood_footer)) {
                        FgSwitchRow(stringResource(R.string.habits_mood_switch), moodPrompt.enabled, { onMoodPrompt(moodPrompt.copy(enabled = it)) })
                        if (moodPrompt.enabled) {
                            FgRow(stringResource(R.string.habits_time), value = formatMinutes(moodPrompt.minuteOfDay), onClick = { page = PAGE_MOOD })
                        }
                    }
                }
                item { FgNote(stringResource(R.string.habits_note)) }
            }
        },
        sub = { p ->
            when {
                p == PAGE_ADD -> AddReminderPage(onAdd, modifier, onBack = { page = null }, snackbar = snackbar)
                p == PAGE_MOOD -> MoodTimePage(moodPrompt, onMoodPrompt, modifier, onBack = { page = null }, snackbar = snackbar)
                p.startsWith(PAGE_REMINDER) -> {
                    val reminder = reminders.firstOrNull { it.id.toString() == p.removePrefix(PAGE_REMINDER) }
                    if (reminder == null) {
                        // Se borró (o aún no ha llegado): se vuelve a la lista.
                        LaunchedEffect(Unit) { page = null }
                        FgScreen(stringResource(R.string.habits_reminder), modifier, onBack = { page = null }) {}
                    } else {
                        FgScreen(stringResource(R.string.habits_reminder), modifier, onBack = { page = null }, snackbar = snackbar) {
                            item {
                                FgGroup(header = "${formatMinutes(reminder.minuteOfDay)} · ${reminder.text}") {
                                    FgSwitchRow(stringResource(R.string.habits_active), reminder.enabled, { onToggle(reminder.id, it) })
                                }
                            }
                            item { FgGroup { FgActionRow(stringResource(R.string.habits_delete_reminder), { onDelete(reminder.id); page = null }, danger = true) } }
                        }
                    }
                }
                else -> LaunchedEffect(Unit) { page = null }
            }
        },
    )
    if (picking) {
        AppPickerDialog(
            selected = nudge.apps,
            onConfirm = { onNudge(nudge.copy(apps = it)); picking = false },
            onDismiss = { picking = false },
        )
    }
    deleting?.let { reminder ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.habits_delete_title, reminder.text)) },
            text = { Text(stringResource(R.string.habits_delete_body, formatMinutes(reminder.minuteOfDay))) },
            confirmButton = { TextButton(onClick = { deleting = null; onDelete(reminder.id) }) { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun AddReminderPage(onAdd: (Int, String, () -> Unit) -> Unit, modifier: Modifier, onBack: () -> Unit, snackbar: SnackbarHostState?) {
    var time by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    val minute = parseTimeOfDay(time)
    FgScreen(
        stringResource(R.string.habits_new), modifier, onBack = onBack, snackbar = snackbar,
        actions = {
            FgTextAction(stringResource(R.string.habits_add_action), { minute?.let { onAdd(it, text) { time = ""; text = ""; onBack() } } }, enabled = minute != null && Reminders.clean(text).isNotEmpty())
        },
    ) {
        item {
            FgGroup {
                FgCell {
                    Row(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = time, onValueChange = { time = it.take(5) }, label = { Text(stringResource(R.string.habits_time)) }, placeholder = { Text("09:00") }, singleLine = true,
                            isError = time.isNotEmpty() && minute == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    OutlinedTextField(
                        value = text, onValueChange = { text = it.take(Reminders.MAX_TEXT_CHARS) }, label = { Text(stringResource(R.string.habits_what)) }, singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodTimePage(settings: MoodPromptSettings, onChange: (MoodPromptSettings) -> Unit, modifier: Modifier, onBack: () -> Unit, snackbar: SnackbarHostState?) {
    // Lo escrito se guarda con el botón: guardar con cada tecla válida («21:3» ya es 21:03) cambiaría el campo mientras se escribe.
    var time by rememberSaveable { mutableStateOf(formatMinutes(settings.minuteOfDay)) }
    val minute = parseTimeOfDay(time)
    FgScreen(
        stringResource(R.string.habits_question_time), modifier, onBack = onBack, snackbar = snackbar,
        actions = { FgTextAction(stringResource(R.string.common_save), { minute?.let { onChange(settings.copy(minuteOfDay = it)) } }, enabled = minute != null && minute != settings.minuteOfDay) },
    ) {
        item {
            FgGroup {
                FgCell {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it.take(5) },
                        label = { Text(stringResource(R.string.habits_time)) }, singleLine = true, isError = minute == null, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
