package com.focusguard.ui.urge

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import com.focusguard.ui.icons.FgIcons
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.focusguard.decision.UrgeOutcome
import com.focusguard.decision.UrgeTrigger
import com.focusguard.decision.Urges
import com.focusguard.ui.components.BreathingPanel
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SecondaryButton
import com.focusguard.ui.formatRemaining
import com.focusguard.ui.list
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.rememberTrustedNowMs
import com.focusguard.ui.triggerLabel
import java.time.Duration


@Composable
fun UrgeScreen(viewModel: UrgeViewModel, onBack: () -> Unit, onJournal: () -> Unit, onReport: () -> Unit) {
    when (val stage = viewModel.stage) {
        UrgeStage.Loading -> FgScreen(stringResource(R.string.home_urge), onBack = onBack) {}
        UrgeStage.Intro -> UrgeIntro(viewModel::start, onReport, onBack = onBack)
        is UrgeStage.Running -> {
            val nowMs = rememberTrustedNowMs(1_000L)
            UrgeRunning(
                remainingMs = Urges.remainingMs(stage.urge.startedMs, nowMs),
                elapsedMs = nowMs - stage.urge.startedMs,
                breathing = { BreathingPanel(startRunning = true) },
                onPassed = { viewModel.finish(UrgeOutcome.PASSED) },
                onGaveIn = { viewModel.finish(UrgeOutcome.GAVE_IN) },
                onBack = onBack,
            )
        }
        is UrgeStage.Finished -> UrgeFinished(stage.outcome, stage.trigger, viewModel::setTrigger, onBack, onJournal, onBack = onBack)
    }
}

@Composable
internal fun UrgeIntro(onStart: () -> Unit, onReport: () -> Unit, modifier: Modifier = Modifier, onBack: () -> Unit = {}) {
    FgScreen(
        stringResource(R.string.home_urge), modifier, onBack = onBack,
        bottomBar = { BottomAction { PrimaryButton(stringResource(R.string.urge_start), onStart, Modifier.fillMaxWidth()) } },
    ) {
        item {
            FgHero(
                stringResource(R.string.urge_lasts),
                body = stringResource(R.string.urge_intro),
            )
        }
        item {
            FgGroup(footer = stringResource(R.string.urge_privacy)) {
                FgRow(stringResource(R.string.urge_see_report), icon = FgIcons.Chart, onClick = onReport)
            }
        }
    }
}

@Composable
internal fun UrgeRunning(
    remainingMs: Long,
    elapsedMs: Long,
    /** El ejercicio de respiración (en Impulso arranca solo); un hueco para poder pintar la pantalla sin el reloj ni los ajustes. */
    breathing: @Composable () -> Unit,
    onPassed: () -> Unit,
    onGaveIn: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val over = remainingMs <= 0
    val res = LocalContext.current.resources
    val messages = res.list(R.array.urge_messages)
    val distractions = res.list(R.array.urge_distraction_titles).zip(res.list(R.array.urge_distraction_hints))
    FgScreen(
        stringResource(R.string.urge_hold_on), modifier, onBack = onBack,
        bottomBar = {
            BottomAction {
                FgNote(stringResource(R.string.urge_no_judgement))
                PrimaryButton(stringResource(R.string.urge_passed), onPassed, Modifier.fillMaxWidth())
                SecondaryButton(stringResource(R.string.urge_gave_in), onGaveIn, Modifier.fillMaxWidth())
            }
        },
    ) {
        item {
            FgHero(
                title = if (over) stringResource(R.string.urge_over) else Urges.messageAt(messages, elapsedMs),
                number = if (over) stringResource(R.string.urge_time_up) else formatRemaining(Duration.ofMillis(remainingMs)),
            )
        }
        item { breathing() }
        item {
            FgGroup(header = stringResource(R.string.urge_meanwhile)) {
                distractions.forEach { (title, hint) -> FgRow(title, subtitle = hint) }
            }
        }
    }
}

@Composable
internal fun UrgeFinished(
    outcome: UrgeOutcome,
    trigger: UrgeTrigger?,
    onTrigger: (UrgeTrigger) -> Unit,
    onDone: () -> Unit,
    onJournal: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val res = LocalContext.current.resources
    FgScreen(
        stringResource(R.string.urge_trigger), modifier, onBack = onBack,
        bottomBar = { BottomAction { PrimaryButton(stringResource(R.string.common_done), onDone, Modifier.fillMaxWidth()) } },
    ) {
        item {
            FgHero(
                title = if (outcome == UrgeOutcome.PASSED) stringResource(R.string.urge_let_pass) else stringResource(R.string.urge_noted),
                body = if (outcome == UrgeOutcome.PASSED) stringResource(R.string.urge_well_done) else stringResource(R.string.urge_keep_going),
            )
        }
        item {
            FgRadioGroup(
                options = UrgeTrigger.entries.map { Triple<UrgeTrigger?, String, String?>(it, triggerLabel(res, it), null) },
                selected = trigger,
                onSelect = { it?.let(onTrigger) },
                header = stringResource(R.string.urge_trigger_optional),
            )
        }
        item { FgGroup { FgRow(stringResource(R.string.urge_write_journal), onClick = onJournal) } }
    }
}
