package com.focusguard.ui.emergency

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusguard.R
import com.focusguard.decision.EmergencyAvailability
import com.focusguard.decision.EmergencyStep
import com.focusguard.decision.EmergencyUnlock
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.HandTypedField
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SecureWindowEffect
import com.focusguard.ui.formatLocal
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.rememberTrustedNowMs

/** Desbloqueo de emergencia (H12): varios pasos para pararse a pensar, una frase a mano y una espera antes de conceder unos minutos. */
@Composable
fun EmergencyScreen(viewModel: EmergencyViewModel, onBack: () -> Unit) {
    SecureWindowEffect()
    val context = LocalContext.current
    val availability = viewModel.availability
    val step = viewModel.step
    FgScreen(
        stringResource(R.string.emergency_title), onBack = onBack,
        bottomBar = {
            when {
                availability is EmergencyAvailability.Unavailable -> BottomAction { PrimaryButton(stringResource(R.string.common_back), onBack, Modifier.fillMaxWidth()) }
                availability is EmergencyAvailability.Available && step == EmergencyStep.DONE ->
                    BottomAction { PrimaryButton(stringResource(R.string.emergency_back_to_app), { (context as? Activity)?.moveTaskToBack(true); onBack() }, Modifier.fillMaxWidth()) }
                availability is EmergencyAvailability.Available && step != EmergencyStep.WAIT -> BottomAction {
                    PrimaryButton(
                        if (step == EmergencyStep.INTRO) stringResource(R.string.onboarding_start) else stringResource(R.string.onboarding_next),
                        viewModel::advance,
                        Modifier.fillMaxWidth(),
                        enabled = viewModel.canAdvance,
                    )
                }
            }
        },
    ) {
        when (availability) {
            null -> Unit
            is EmergencyAvailability.Available -> item { StepContent(viewModel, availability.left) }
            is EmergencyAvailability.Unavailable -> item { Unavailable(availability) }
        }
    }
}

/** El título de un paso y su explicación, sin tarjeta. */
@Composable
private fun StepTitle(title: String, hint: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Unavailable(state: EmergencyAvailability.Unavailable) {
    StepTitle(
        stringResource(R.string.emergency_unavailable),
        when (state) {
            EmergencyAvailability.ByStrictMode -> stringResource(R.string.emergency_strict)
            EmergencyAvailability.ByPanic -> stringResource(R.string.emergency_panic)
            is EmergencyAvailability.QuotaSpent -> stringResource(R.string.emergency_quota, formatLocal(state.again, withDay = true))
        },
    )
}

@Composable
private fun StepContent(viewModel: EmergencyViewModel, left: Int) {
    val step = viewModel.step
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        if (step != EmergencyStep.DONE) {
            FgProgress(progress = { step.ordinal / EmergencyStep.DONE.ordinal.toFloat() }, modifier = Modifier.fillMaxWidth())
        }
        when (step) {
            EmergencyStep.INTRO -> StepTitle(
                stringResource(R.string.emergency_before),
                stringResource(R.string.emergency_before_body, left, viewModel.perWeek, viewModel.minutes),
            )
            EmergencyStep.WHY -> Reflection(stringResource(R.string.emergency_why), stringResource(R.string.emergency_why_hint), viewModel)
            EmergencyStep.GAIN -> Reflection(stringResource(R.string.emergency_gain), stringResource(R.string.emergency_gain_hint), viewModel)
            EmergencyStep.FEEL -> Reflection(stringResource(R.string.emergency_feel), stringResource(R.string.emergency_feel_hint), viewModel)
            EmergencyStep.PLEDGE -> {
                StepTitle(stringResource(R.string.emergency_commitment_title), stringResource(R.string.emergency_commitment_hint))
                FgGroup {
                    FgCell {
                        Text(stringResource(R.string.emergency_commitment), style = MaterialTheme.typography.bodyLarge)
                        HandTypedField(viewModel.text, viewModel::type, Modifier.padding(top = 4.dp))
                    }
                }
            }
            EmergencyStep.WAIT -> Waiting(viewModel)
            EmergencyStep.DONE -> {
                val until = viewModel.grantedUntil?.let { stringResource(R.string.emergency_until_suffix, formatLocal(it)) }.orEmpty()
                StepTitle(stringResource(R.string.emergency_unlocked), stringResource(R.string.emergency_unlocked_body, viewModel.minutes, until))
            }
        }
    }
}

@Composable
private fun Reflection(title: String, hint: String, viewModel: EmergencyViewModel) {
    StepTitle(title, hint)
    FgGroup {
        FgCell {
            OutlinedTextField(
                value = viewModel.text,
                onValueChange = viewModel::type,
                label = { Text(stringResource(R.string.emergency_answer)) },
                supportingText = { Text(stringResource(R.string.emergency_min_chars, EmergencyUnlock.MIN_ANSWER_CHARS)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Solo este paso mira el reloj cada segundo; el resto de pasos no se repinta. */
@Composable
private fun Waiting(viewModel: EmergencyViewModel) {
    val nowMs = rememberTrustedNowMs()
    val seconds = viewModel.waitLeft(nowMs)
    LaunchedEffect(seconds) { if (seconds == 0) viewModel.finish(nowMs) }
    Icon(FgIcons.Wind, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp).padding(start = 4.dp))
    StepTitle(stringResource(R.string.emergency_breathe), if (seconds > 0) stringResource(R.string.emergency_wait, seconds) else stringResource(R.string.emergency_moment))
}
