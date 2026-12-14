package com.focusguard.ui.profiles

import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.focusguard.model.EndPolicy
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgSwitchRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val WAIT_OPTIONS = listOf(15, 30, 60, 120).map { it to "$it min" }

/** El nombre corto de cada forma de terminar, para la fila de Bloquear ya. */
@StringRes
internal fun endPolicyLabel(policy: EndPolicy): Int = when (policy) {
    EndPolicy.ANYTIME -> R.string.end_policy_anytime
    EndPolicy.TIME_ONLY -> R.string.end_policy_time
    EndPolicy.CONDITIONS -> R.string.end_policy_conditions
}

/**
 * «Cómo se puede terminar» un Bloquear ya. Se decide antes de empezar: una vez en marcha no se cambia. Ayúdame y Dormir no pasan por aquí, nunca terminan antes.
 */
@Composable
internal fun EndPolicyCard(viewModel: SessionViewModel, modifier: Modifier = Modifier) {
    val policy = viewModel.endPolicy
    GroupStack(modifier) {
        FgRadioGroup(
            options = listOf(
                Triple(EndPolicy.ANYTIME, stringResource(R.string.end_policy_anytime), stringResource(R.string.end_policy_anytime_hint)),
                Triple(EndPolicy.TIME_ONLY, stringResource(R.string.end_policy_time_title), stringResource(R.string.end_policy_time_hint)),
                Triple(EndPolicy.CONDITIONS, stringResource(R.string.end_policy_conditions_title), stringResource(R.string.end_policy_conditions_hint)),
            ),
            selected = policy,
            onSelect = viewModel::chooseEndPolicy,
            footer = stringResource(R.string.end_policy_footer),
        )
        if (policy == EndPolicy.CONDITIONS) EndConditionsEditor(viewModel)
    }
}

@Composable
private fun EndConditionsEditor(viewModel: SessionViewModel) {
    val ends = viewModel.endConditions
    var placeOpen by remember { mutableStateOf(false) }
    var wifiOpen by remember { mutableStateOf(false) }
    var bluetoothOpen by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val wait = viewModel.endWaitMinutes
    val res = LocalContext.current.resources

    FgGroup(header = stringResource(R.string.end_lifted_if), footer = stringResource(R.string.end_permissions_footer)) {
        FgSwitchRow(stringResource(R.string.end_place), placeOpen || ends.place != null, {
            placeOpen = it
            if (!it) viewModel.clearEndPlace()
        }, subtitle = stringResource(R.string.end_place_hint))
        if (placeOpen || ends.place != null) {
            ends.place?.let { fence ->
                FgCell {
                    Text(stringResource(R.string.conditions_place_saved), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ChipChoices(options = RADIUS_OPTIONS, selected = fence.radiusMeters, onSelect = viewModel::setEndRadius)
                }
            }
            FgActionRow(stringResource(R.string.conditions_use_location), onClick = {
                notice = if (!viewModel.hasLocationPermission) res.getString(R.string.conditions_location_needed)
                else if (!viewModel.useCurrentLocationAsEnd()) res.getString(R.string.conditions_no_position)
                else null
            })
        }

        FgSwitchRow(stringResource(R.string.end_charger), ends.charging, viewModel::setEndCharging, subtitle = stringResource(R.string.end_charger_hint))

        FgSwitchRow(stringResource(R.string.end_wifi), wifiOpen || ends.wifiNames.isNotEmpty(), {
            wifiOpen = it
            if (!it) viewModel.clearEndWifi()
        }, subtitle = stringResource(R.string.end_wifi_hint))
        if (wifiOpen || ends.wifiNames.isNotEmpty()) {
            ends.wifiNames.sorted().forEach { name -> RemovableFgRow(name, stringResource(R.string.conditions_remove_network, name)) { viewModel.removeEndWifi(name) } }
            FgCell { AddNameRow(stringResource(R.string.conditions_network_name), viewModel::addEndWifi) }
            FgActionRow(stringResource(R.string.conditions_use_network), onClick = {
                val current = viewModel.currentWifi()
                if (current == null) notice = res.getString(R.string.conditions_network_unread)
                else { viewModel.addEndWifi(current); notice = null }
            })
        }

        FgSwitchRow(stringResource(R.string.end_bluetooth), bluetoothOpen || ends.bluetoothNames.isNotEmpty(), {
            bluetoothOpen = it
            if (!it) viewModel.clearEndBluetooth()
        }, subtitle = stringResource(R.string.end_bluetooth_hint))
        if (bluetoothOpen || ends.bluetoothNames.isNotEmpty()) {
            // Consultar los emparejados habla con el sistema: una vez y fuera del hilo principal.
            val paired by produceState(emptyList<String>(), viewModel.hasBluetoothPermission) { value = withContext(Dispatchers.IO) { viewModel.pairedBluetooth() } }
            ends.bluetoothNames.sorted().forEach { name -> RemovableFgRow(name, stringResource(R.string.conditions_remove_device, name)) { viewModel.removeEndBluetooth(name) } }
            val toAdd = paired.filter { it !in ends.bluetoothNames }
            if (toAdd.isNotEmpty()) {
                FgCell {
                    Text(stringResource(R.string.conditions_paired), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ChipChoices<String?>(options = toAdd.map { it to it }, selected = null, onSelect = { it?.let(viewModel::addEndBluetooth) })
                }
            }
            FgCell { AddNameRow(stringResource(R.string.conditions_device_name), viewModel::addEndBluetooth) }
        }

        FgSwitchRow(
            title = stringResource(R.string.end_wait),
            checked = wait != null,
            onCheckedChange = { viewModel.setEndWait(if (it) WAIT_OPTIONS[1].first else null) },
            subtitle = stringResource(R.string.end_wait_hint),
        )
        if (wait != null) FgCell { ChipChoices(options = WAIT_OPTIONS, selected = wait, onSelect = viewModel::setEndWait) }
    }
    notice?.let { ErrorNote(it) }
}
