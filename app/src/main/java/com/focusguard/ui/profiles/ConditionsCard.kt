package com.focusguard.ui.profiles

import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.focusguard.decision.Conditions
import com.focusguard.model.ConditionMode
import com.focusguard.model.Profile
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.SecondaryButton

internal val RADIUS_OPTIONS = listOf(50, 100, 200, 500).map { it to "$it m" }

/** Condiciones extra además del horario: Wi-Fi, Bluetooth, cargador y lugar. Todo se evalúa en el teléfono. */
@Composable
internal fun ConditionsCard(
    profile: Profile,
    hasLocationPermission: Boolean,
    onMode: (ConditionMode) -> Unit,
    onAddWifi: (String) -> Unit,
    onRemoveWifi: (String) -> Unit,
    readCurrentWifi: () -> String?,
    hasBluetoothPermission: Boolean,
    pairedBluetooth: () -> List<String>,
    onAddBluetooth: (String) -> Unit,
    onRemoveBluetooth: (String) -> Unit,
    onCharging: (Boolean) -> Unit,
    useCurrentLocation: () -> Boolean,
    onRadius: (Int) -> Unit,
    onInverted: (Boolean) -> Unit,
    onClearGeofence: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var notice by remember { mutableStateOf<String?>(null) }
    val fence = profile.geofence
    val res = LocalContext.current.resources

    GroupStack(modifier) {
        FgNote(
            stringResource(R.string.conditions_intro),
            Modifier.padding(horizontal = 16.dp),
        )
        if (!hasLocationPermission) ErrorNote(stringResource(R.string.conditions_location_missing))
        if (Conditions.count(profile) >= 2) {
            FgRadioGroup(
                options = listOf(
                    Triple(ConditionMode.ALL, stringResource(R.string.conditions_all), null),
                    Triple(ConditionMode.ANY, stringResource(R.string.conditions_any), null),
                ),
                selected = profile.conditionMode,
                onSelect = onMode,
                header = stringResource(R.string.conditions_when),
            )
        }

        FgGroup(header = stringResource(R.string.conditions_wifi_header)) {
            remember(profile.wifiNames) { profile.wifiNames.sorted() }.forEach { name -> RemovableFgRow(name, stringResource(R.string.conditions_remove_network, name)) { onRemoveWifi(name) } }
            FgCell { AddNameRow(stringResource(R.string.conditions_network_name), onAddWifi) }
            FgActionRow(
                stringResource(R.string.conditions_use_network),
                onClick = {
                    val current = readCurrentWifi()
                    if (current == null) notice = res.getString(R.string.conditions_network_unread)
                    else { onAddWifi(current); notice = null }
                },
            )
        }

        BluetoothSection(profile.bluetoothNames, hasBluetoothPermission, pairedBluetooth, onAddBluetooth, onRemoveBluetooth)

        FgGroup(footer = stringResource(R.string.conditions_charging_footer)) {
            FgSwitchRow(stringResource(R.string.conditions_charging), profile.requireCharging, onCharging)
        }

        FgGroup(
            header = stringResource(R.string.conditions_place),
            footer = if (fence == null) stringResource(R.string.conditions_place_empty)
            else stringResource(R.string.conditions_place_saved),
        ) {
            if (fence != null) {
                FgCell {
                    Text(stringResource(R.string.conditions_radius), style = MaterialTheme.typography.bodyLarge)
                    ChipChoices(options = RADIUS_OPTIONS, selected = fence.radiusMeters, onSelect = onRadius)
                }
                FgSwitchRow(stringResource(R.string.conditions_outside), fence.inverted, onInverted, subtitle = stringResource(R.string.conditions_outside_hint))
            }
            FgActionRow(
                stringResource(R.string.conditions_use_location),
                onClick = {
                    notice = if (!hasLocationPermission) res.getString(R.string.conditions_location_needed)
                    else if (!useCurrentLocation()) res.getString(R.string.conditions_no_position)
                    else null
                },
            )
            if (fence != null) FgActionRow(stringResource(R.string.conditions_remove_place), onClearGeofence, danger = true)
        }
        notice?.let { ErrorNote(it) }
    }
}

/** Un campo de nombre con su botón «Añadir»; el texto escrito se queda aquí y se vacía al añadir. */
@Composable
internal fun AddNameRow(label: String, onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(label) }, singleLine = true, modifier = Modifier.weight(1f))
        SecondaryButton(stringResource(R.string.profile_add), { onAdd(text); text = "" }, enabled = text.isNotBlank())
    }
}

/** Dispositivos Bluetooth (auriculares, el coche…): el perfil se activa mientras alguno esté conectado. */
@Composable
private fun BluetoothSection(
    names: Set<String>,
    hasPermission: Boolean,
    pairedBluetooth: () -> List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    // Consultar los emparejados habla con el sistema: una vez y fuera del hilo principal, no cada vez que cambia la lista.
    val allPaired by produceState(emptyList<String>(), hasPermission) { value = withContext(Dispatchers.IO) { pairedBluetooth() } }
    val paired = allPaired.filter { it !in names }
    FgGroup(header = "Bluetooth", footer = if (paired.isNotEmpty()) stringResource(R.string.conditions_paired) else null) {
        names.sorted().forEach { name -> RemovableFgRow(name, stringResource(R.string.conditions_remove_device, name)) { onRemove(name) } }
        if (paired.isNotEmpty()) FgCell { ChipChoices<String?>(options = paired.map { it to it }, selected = null, onSelect = { it?.let(onAdd) }) }
        FgCell { AddNameRow(stringResource(R.string.conditions_device_name), onAdd) }
    }
    if (!hasPermission) ErrorNote(stringResource(R.string.conditions_bluetooth_missing))
}
