package com.focusguard.ui.profiles

import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusguard.decision.Pomodoro
import com.focusguard.model.BlockMode
import com.focusguard.model.EndPolicy
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.StepperField
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.formatAmountOfTime

private val presetMinutes = listOf(15, 30, 60, 120)

/** Las subpantallas de Bloquear ya y de Enfoque. */
private enum class SessionPage(@StringRes val title: Int) {
    DURATION(R.string.session_duration),
    MODE(R.string.session_mode),
    APPS(R.string.profile_apps),
    WEBS(R.string.profile_webs),
    END(R.string.session_end),
}

@Composable
fun SessionScreen(viewModel: SessionViewModel, pomodoro: Boolean, onDone: () -> Unit) {
    var page by rememberSaveable { mutableStateOf<SessionPage?>(null) }
    var showAppPicker by remember { mutableStateOf(false) }
    var minutes by remember { mutableStateOf("30") }
    var focus by remember { mutableStateOf("25") }
    var rest by remember { mutableStateOf("5") }
    var sessions by remember { mutableStateOf("4") }
    var confirmFirm by remember { mutableStateOf(false) }

    val minutesValue = minutes.toIntOrNull()?.takeIf { it > 0 }
    val focusValue = focus.toIntOrNull() ?: 0
    val restValue = rest.toIntOrNull() ?: -1
    val sessionsValue = sessions.toIntOrNull() ?: 0
    val pomodoroValid = focusValue > 0 && restValue >= 0 && sessionsValue > 0
    val title = if (pomodoro) stringResource(R.string.session_focus) else stringResource(R.string.session_block_now)
    val res = LocalContext.current.resources

    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(
                title,
                onBack = onDone,
                bottomBar = {
                    BottomAction {
                        viewModel.message?.let { ErrorNote(it, Modifier.padding(bottom = 4.dp)) }
                        PrimaryButton(
                            text = if (pomodoro) stringResource(R.string.session_start_focus) else stringResource(R.string.session_start_block),
                            onClick = {
                                viewModel.clearMessage()
                                if (pomodoro) viewModel.startPomodoro(focus.toInt(), rest.toInt(), sessions.toInt(), onDone)
                                // Sin vuelta atrás (o solo con condiciones): se pide confirmar antes de empezar.
                                else if (viewModel.endPolicy == EndPolicy.ANYTIME) viewModel.startQuickBlock(minutesValue ?: return@PrimaryButton, onDone)
                                else confirmFirm = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = if (pomodoro) pomodoroValid else minutesValue != null,
                        )
                    }
                },
            ) {
                if (pomodoro) {
                    item {
                        FgGroup(header = stringResource(R.string.preview_how), footer = stringResource(R.string.session_focus_footer)) {
                            FgCell {
                                ChipChoices(
                                    options = Pomodoro.PRESETS.map { (f, r) -> "$f/$r" to "$f/$r" },
                                    selected = "$focusValue/$restValue",
                                    onSelect = { choice -> choice.split('/').let { focus = it[0]; rest = it[1] } },
                                )
                            }
                            FgCell { StepperField(stringResource(R.string.session_focus_minutes), focus, { focus = it }, step = 5, minimum = 1, maximum = 240) }
                            FgCell { StepperField(stringResource(R.string.session_break_minutes), rest, { rest = it }, step = 5, minimum = 0, maximum = 120) }
                            FgCell { StepperField(stringResource(R.string.session_count), sessions, { sessions = it }, step = 1, minimum = 1, maximum = 20) }
                        }
                    }
                    if (pomodoroValid) {
                        item {
                            val total = Pomodoro.totalMinutes(focusValue, restValue, sessionsValue)
                            FgNote(stringResource(R.string.session_total, pluralStringResource(R.plurals.count_blocks, sessionsValue, sessionsValue), formatAmountOfTime(total.toLong())), Modifier.padding(horizontal = 16.dp))
                        }
                    }
                } else {
                    item {
                        FgGroup(header = stringResource(R.string.profile_how_long)) {
                            FgCell {
                                ChipChoices(
                                    options = presetMinutes.map { it.toString() to formatAmountOfTime(it.toLong()) },
                                    selected = minutes,
                                    onSelect = { minutes = it },
                                )
                            }
                            FgRow(
                                stringResource(R.string.session_other_duration),
                                value = minutesValue?.let { formatAmountOfTime(it.toLong()) } ?: stringResource(R.string.session_not_chosen),
                                onClick = { page = SessionPage.DURATION },
                            )
                        }
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.session_what)) {
                        FgRow(stringResource(R.string.session_mode), value = if (viewModel.mode == BlockMode.BLOCK) stringResource(R.string.profile_block) else stringResource(R.string.profile_allow_only), onClick = { page = SessionPage.MODE })
                        FgRow(stringResource(R.string.profile_apps), value = if (viewModel.apps.isEmpty()) stringResource(R.string.profile_none_f) else viewModel.apps.size.toString(), onClick = { page = SessionPage.APPS })
                        FgRow(stringResource(R.string.profile_webs), value = if (viewModel.webs.isEmpty()) stringResource(R.string.profile_none_f) else viewModel.webs.size.toString(), onClick = { page = SessionPage.WEBS })
                    }
                }
                if (!pomodoro) {
                    item {
                        FgGroup {
                            FgRow(stringResource(R.string.session_how_end), value = stringResource(endPolicyLabel(viewModel.endPolicy)), onClick = { page = SessionPage.END })
                        }
                    }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), onBack = { page = null }) {
                item {
                    when (current) {
                        SessionPage.DURATION -> GroupStack {
                            FgGroup(footer = stringResource(R.string.session_duration_footer)) {
                                FgCell { DurationChoice(minutes, { minutes = it }, presetMinutes) }
                            }
                        }
                        SessionPage.MODE -> GroupStack { ModePicker(viewModel.mode, viewModel::chooseMode) }
                        SessionPage.APPS -> SelectedAppsGroups(viewModel.apps, viewModel::chooseApps, { showAppPicker = true })
                        SessionPage.WEBS -> WebRulesEditor(viewModel.webs, viewModel::addWeb, viewModel::removeWeb)
                        SessionPage.END -> EndPolicyCard(viewModel)
                    }
                }
            }
        },
    )

    if (confirmFirm) {
        val onlyTime = viewModel.endPolicy == EndPolicy.TIME_ONLY
        AlertDialog(
            onDismissRequest = { confirmFirm = false },
            title = { Text(stringResource(R.string.session_confirm_title, minutesValue?.let { formatAmountOfTime(it.toLong()) } ?: "")) },
            text = {
                Text(
                    if (onlyTime) stringResource(R.string.session_confirm_time)
                    else stringResource(R.string.session_confirm_conditions),
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmFirm = false; viewModel.startQuickBlock(minutesValue ?: return@TextButton, onDone) }) { Text(stringResource(R.string.profile_block)) }
            },
            dismissButton = { TextButton(onClick = { confirmFirm = false }) { Text(stringResource(R.string.profile_cancel)) } },
        )
    }

    if (showAppPicker) {
        AppPickerDialog(
            selected = viewModel.apps,
            onConfirm = { viewModel.chooseApps(it); showAppPicker = false },
            onDismiss = { showAppPicker = false },
        )
    }
}
