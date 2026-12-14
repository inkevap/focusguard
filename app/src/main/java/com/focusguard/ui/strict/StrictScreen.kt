package com.focusguard.ui.strict

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.StrictMode
import com.focusguard.model.ExitMethod
import com.focusguard.model.ExitRequirement
import com.focusguard.model.ScheduleInterval
import com.focusguard.model.StrictAction
import com.focusguard.model.StrictConfig
import com.focusguard.model.StrictProtection
import com.focusguard.model.StrictState
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.HelpAction
import com.focusguard.ui.components.PinField
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.StepperField
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.formatRemaining
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.profiles.GroupStack
import com.focusguard.ui.profiles.IntervalsEditor
import com.focusguard.ui.rememberTrustedNowMs
import java.time.Duration
import java.time.Instant

/** Las subpantallas del modo estricto: la configuración que se edita antes de guardar. */
private enum class StrictPage(@StringRes val title: Int) {
    PROTECTS(R.string.strict_page_protects),
    SCHEDULE(R.string.strict_page_schedule),
    EXIT(R.string.strict_page_exit),
}

/** El borrador de la configuración: vive en la pantalla para que las subpantallas lo compartan hasta pulsar «Guardar». */
private class StrictDraft(config: StrictConfig) {
    var enabled by mutableStateOf(config.enabled)
    var protections by mutableStateOf(config.protections)
    var intervals by mutableStateOf(config.intervals)
    var timerOn by mutableStateOf(config.exitMethods.any { it is ExitMethod.Timer })
    var timerMinutes by mutableStateOf((config.exitMethods.filterIsInstance<ExitMethod.Timer>().firstOrNull()?.minutes ?: 10).toString())
    var cooldownOn by mutableStateOf(config.exitMethods.any { it is ExitMethod.Cooldown })
    var cooldownMinutes by mutableStateOf((config.exitMethods.filterIsInstance<ExitMethod.Cooldown>().firstOrNull()?.minutes ?: 30).toString())
    var followOn by mutableStateOf(ExitMethod.FollowSchedule in config.exitMethods)
    var chargerOn by mutableStateOf(ExitMethod.Charger in config.exitMethods)
    var pinOn by mutableStateOf(ExitMethod.Pin in config.exitMethods)
    var partnerOn by mutableStateOf(ExitMethod.Partner in config.exitMethods)
    var newPin by mutableStateOf("")
    var currentPin by mutableStateOf("")
    var error by mutableStateOf<String?>(null)

    val methodCount get() = listOf(timerOn, cooldownOn, followOn, chargerOn, pinOn, partnerOn).count { it }
}

@Composable
fun StrictScreen(viewModel: StrictViewModel, onBack: () -> Unit, onHelp: () -> Unit = {}) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val request by viewModel.request.collectAsStateWithLifecycle()
    val nowMs = rememberTrustedNowMs()
    val now = Instant.ofEpochMilli(nowMs)
    val state = viewModel.state(now)
    // La configuración se bloquea mientras el modo estricto está activo; si se bloquea con una subpantalla abierta, se vuelve a la raíz.
    val editable = viewModel.canEditConfig(now)
    val draft = remember(config) { StrictDraft(config) }
    var page by rememberSaveable { mutableStateOf<StrictPage?>(null) }

    SubPageHost(
        page = if (editable) page else null,
        onBack = { page = null },
        root = {
            FgScreen(
                stringResource(R.string.strict_title), onBack = onBack,
                actions = { HelpAction(onHelp) },
                bottomBar = {
                    if (editable) {
                        BottomAction {
                            draft.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
                            PrimaryButton(stringResource(R.string.common_save), { save(viewModel, config, draft) }, Modifier.fillMaxWidth())
                        }
                    }
                },
            ) {
                item { StateHero(state, config, now) }
                if (state == StrictState.PAUSED) item { PrimaryButton(stringResource(R.string.strict_resume), viewModel::resume, Modifier.fillMaxWidth()) }
                if (state != StrictState.INACTIVE || request != null) {
                    item { ExitGroups(viewModel, config, request?.action, now, state) }
                }
                if (editable) {
                    item { FgGroup(footer = stringResource(R.string.strict_enable_footer)) { FgSwitchRow(stringResource(R.string.strict_enable), draft.enabled, { draft.enabled = it }) } }
                    item {
                        FgGroup {
                            FgRow(stringResource(R.string.strict_page_protects), value = stringResource(R.string.common_x_of_y, draft.protections.size, StrictProtection.entries.size), onClick = { page = StrictPage.PROTECTS })
                            FgRow(stringResource(R.string.strict_page_schedule), value = if (draft.intervals.isEmpty()) stringResource(R.string.strict_always) else pluralStringResource(R.plurals.strict_schedules, draft.intervals.size, draft.intervals.size), onClick = { page = StrictPage.SCHEDULE })
                            FgRow(stringResource(R.string.strict_page_exit), value = if (draft.methodCount == 0) stringResource(R.string.common_none) else pluralStringResource(R.plurals.strict_methods, draft.methodCount, draft.methodCount), onClick = { page = StrictPage.EXIT })
                        }
                    }
                } else {
                    item { FgNote(stringResource(R.string.strict_config_locked)) }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), onBack = { page = null }) {
                item {
                    when (current) {
                        StrictPage.PROTECTS -> ProtectsGroup(draft)
                        StrictPage.SCHEDULE -> ScheduleGroup(draft)
                        StrictPage.EXIT -> ExitMethodsGroups(draft, viewModel.hasPin)
                    }
                }
            }
        },
    )
}


private fun save(viewModel: StrictViewModel, config: StrictConfig, draft: StrictDraft) {
    val methods = buildList<ExitMethod> {
        if (draft.timerOn) add(ExitMethod.Timer((draft.timerMinutes.toIntOrNull() ?: 0).coerceAtLeast(1)))
        if (draft.cooldownOn) add(ExitMethod.Cooldown((draft.cooldownMinutes.toIntOrNull() ?: 0).coerceAtLeast(1)))
        if (draft.followOn) add(ExitMethod.FollowSchedule)
        if (draft.chargerOn) add(ExitMethod.Charger)
        if (draft.pinOn) add(ExitMethod.Pin)
        if (draft.partnerOn) add(ExitMethod.Partner)
    }
    draft.error = viewModel.save(StrictConfig(draft.enabled, draft.intervals, draft.protections, methods, config.pausedUntil), if (draft.pinOn) draft.newPin else "", draft.currentPin)
    if (draft.error == null) { draft.newPin = ""; draft.currentPin = "" }
}

@Composable
private fun StateHero(state: StrictState, config: StrictConfig, now: Instant) {
    when (state) {
        StrictState.ACTIVE -> FgHero(stringResource(R.string.strict_hero_active), body = stringResource(R.string.strict_hero_active_body), accent = true)
        StrictState.PAUSED -> FgHero(stringResource(R.string.strict_hero_paused), body = stringResource(R.string.strict_hero_paused_body, formatRemaining(Duration.between(now, config.pausedUntil ?: now))))
        StrictState.WAITING -> FgHero(stringResource(R.string.strict_hero_waiting), body = stringResource(R.string.strict_hero_waiting_body))
        StrictState.INACTIVE -> FgHero(stringResource(R.string.strict_hero_off), body = stringResource(R.string.strict_hero_off_body))
    }
}

@Composable
private fun ExitGroups(viewModel: StrictViewModel, config: StrictConfig, action: StrictAction?, now: Instant, state: StrictState) {
    var pin by remember { mutableStateOf("") }
    GroupStack {
        if (action == null) {
            FgGroup(header = stringResource(R.string.strict_exit_header), footer = stringResource(R.string.strict_exit_footer)) {
                if (state == StrictState.ACTIVE) {
                    StrictMode.PAUSE_MINUTES.forEach { minutes ->
                        FgActionRow(stringResource(R.string.strict_pause_option, minutes), { viewModel.requestExit(StrictAction.Pause(minutes)) })
                    }
                }
                FgActionRow(stringResource(R.string.strict_disable), { viewModel.requestExit(StrictAction.Disable) }, danger = true)
            }
            return@GroupStack
        }

        val status = viewModel.status(pin, now)
        val title = when (action) {
            is StrictAction.Pause -> pluralStringResource(R.plurals.strict_pause_title, action.minutes, action.minutes)
            StrictAction.Disable -> stringResource(R.string.strict_disable)
        }
        FgGroup(header = title) {
            status?.pending?.forEach { FgRow(requirementText(it, now)) }
            if (status?.satisfied == true) FgRow(stringResource(R.string.strict_all_met))
            if (config.exitMethods.any { it is ExitMethod.Pin }) FgCell { PinField(stringResource(R.string.strict_pin), pin, { pin = it }) }
        }
        FgGroup {
            FgActionRow(stringResource(R.string.common_confirm), { viewModel.confirm(pin) }, enabled = status?.satisfied == true)
            FgActionRow(stringResource(R.string.common_cancel), viewModel::cancelRequest, danger = true)
        }
    }
}

@Composable
internal fun requirementText(requirement: ExitRequirement, now: Instant) = when (requirement) {
    is ExitRequirement.WaitUntil -> stringResource(R.string.strict_req_wait, formatRemaining(Duration.between(now, requirement.at)))
    ExitRequirement.NeedCharger -> stringResource(R.string.strict_req_charger)
    ExitRequirement.NeedPin -> stringResource(R.string.strict_req_pin)
    ExitRequirement.WaitForScheduleEnd -> stringResource(R.string.strict_req_schedule)
    ExitRequirement.RequestExpired -> stringResource(R.string.strict_req_expired)
    ExitRequirement.NeedPartner -> stringResource(R.string.strict_req_partner)
    ExitRequirement.NoPartner -> stringResource(R.string.strict_req_no_partner)
}

@Composable
private fun ProtectsGroup(draft: StrictDraft) {
    FgGroup {
        ProtectionRow(draft, stringResource(R.string.strict_p_edit), stringResource(R.string.strict_p_edit_hint), StrictProtection.EDIT_LOCK)
        ProtectionRow(draft, stringResource(R.string.strict_p_settings), stringResource(R.string.strict_p_settings_hint), StrictProtection.SETTINGS_GUARD)
        ProtectionRow(draft, stringResource(R.string.strict_p_recents), null, StrictProtection.RECENTS)
        ProtectionRow(draft, stringResource(R.string.strict_p_split), stringResource(R.string.strict_p_split_hint), StrictProtection.SPLIT_SCREEN)
        ProtectionRow(draft, stringResource(R.string.strict_p_power), stringResource(R.string.strict_p_power_hint), StrictProtection.POWER_MENU)
        ProtectionRow(draft, stringResource(R.string.strict_p_purchases), stringResource(R.string.strict_p_purchases_hint), StrictProtection.PURCHASE_DIALOGS)
        ProtectionRow(draft, stringResource(R.string.strict_p_tasks), stringResource(R.string.strict_p_tasks_hint), StrictProtection.TASK_MANAGER)
        ProtectionRow(draft, stringResource(R.string.strict_p_battery), stringResource(R.string.strict_p_battery_hint), StrictProtection.BATTERY_SAVER)
        ProtectionRow(draft, stringResource(R.string.strict_p_shade), stringResource(R.string.strict_p_shade_hint), StrictProtection.NOTIFICATION_SHADE)
    }
}

@Composable
private fun ProtectionRow(draft: StrictDraft, title: String, hint: String?, protection: StrictProtection) =
    FgCheckRow(
        title, protection in draft.protections,
        { draft.protections = if (it) draft.protections + protection else draft.protections - protection },
        subtitle = hint,
    )

@Composable
private fun ScheduleGroup(draft: StrictDraft) {
    GroupStack {
        FgNote(if (draft.intervals.isEmpty()) stringResource(R.string.strict_always_note) else stringResource(R.string.strict_only_times))
        FgGroup {
            FgCell {
                IntervalsEditor(
                    intervals = draft.intervals,
                    onAdd = { days, start, end -> draft.intervals = (draft.intervals + days.sortedBy { it.value }.map { ScheduleInterval(it, start, end) }).distinct() },
                    onRemove = { draft.intervals = draft.intervals - it },
                )
            }
        }
    }
}

@Composable
private fun ExitMethodsGroups(draft: StrictDraft, hasPin: Boolean) {
    GroupStack {
        FgGroup(header = stringResource(R.string.strict_required), footer = stringResource(R.string.strict_required_footer)) {
            FgCheckRow(stringResource(R.string.strict_timer), draft.timerOn, { draft.timerOn = it })
            if (draft.timerOn) FgCell { StepperField(stringResource(R.string.strict_timer_minutes), draft.timerMinutes, { draft.timerMinutes = it }, step = 5) }
            FgCheckRow(stringResource(R.string.strict_cooldown), draft.cooldownOn, { draft.cooldownOn = it }, subtitle = stringResource(R.string.strict_cooldown_hint))
            if (draft.cooldownOn) FgCell { StepperField(stringResource(R.string.strict_cooldown_minutes), draft.cooldownMinutes, { draft.cooldownMinutes = it }, step = 5) }
            FgCheckRow(stringResource(R.string.strict_follow), draft.followOn, { draft.followOn = it }, subtitle = stringResource(R.string.strict_follow_hint))
            FgCheckRow(stringResource(R.string.strict_charger), draft.chargerOn, { draft.chargerOn = it })
            FgCheckRow(stringResource(R.string.strict_enter_pin), draft.pinOn, { draft.pinOn = it })
            FgCheckRow(
                stringResource(R.string.strict_partner), draft.partnerOn, { draft.partnerOn = it },
                subtitle = stringResource(R.string.strict_partner_hint),
            )
        }
        if (draft.pinOn) {
            FgGroup(header = stringResource(R.string.strict_pin)) {
                FgCell {
                    if (hasPin) PinField(stringResource(R.string.strict_current_pin), draft.currentPin, { draft.currentPin = it })
                    PinField(
                        label = if (hasPin) stringResource(R.string.strict_new_pin) else stringResource(R.string.strict_pin_digits),
                        value = draft.newPin,
                        onChange = { draft.newPin = it },
                    )
                }
            }
        }
    }
}
