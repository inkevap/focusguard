package com.focusguard.ui

import androidx.compose.runtime.Composable
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import com.focusguard.decision.Approvals
import com.focusguard.model.ApprovalMode
import com.focusguard.model.StrictState

/** Título corto de cada modo de aprobación, igual en Protección y en Aprobaciones. */
@Composable
internal fun ApprovalMode.label() = when (this) {
    ApprovalMode.NONE -> stringResource(R.string.mode_none)
    ApprovalMode.DELAY_24H -> stringResource(R.string.mode_delay_24)
    ApprovalMode.DELAY_72H -> stringResource(R.string.mode_delay_72)
    ApprovalMode.LONG_PHRASE -> stringResource(R.string.mode_phrase)
    ApprovalMode.STEPS -> stringResource(R.string.mode_steps, Approvals.DEFAULT_STEPS)
    ApprovalMode.PARTNER -> stringResource(R.string.mode_partner)
}

@Composable
internal fun ApprovalMode.hint() = when (this) {
    ApprovalMode.NONE -> stringResource(R.string.mode_none_hint)
    ApprovalMode.DELAY_24H -> stringResource(R.string.mode_delay_24_hint)
    ApprovalMode.DELAY_72H -> stringResource(R.string.mode_delay_72_hint)
    ApprovalMode.LONG_PHRASE -> stringResource(R.string.mode_phrase_hint)
    ApprovalMode.STEPS -> stringResource(R.string.mode_steps_hint)
    ApprovalMode.PARTNER -> stringResource(R.string.mode_partner_hint)
}

@Composable
internal fun StrictState.label() = when (this) {
    StrictState.INACTIVE -> stringResource(R.string.strict_state_inactive)
    StrictState.WAITING -> stringResource(R.string.strict_state_waiting)
    StrictState.ACTIVE -> stringResource(R.string.strict_state_active)
    StrictState.PAUSED -> stringResource(R.string.strict_state_paused)
}
