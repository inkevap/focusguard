package com.focusguard.ui.protection

import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.focusguard.decision.RedirectAddress
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.profiles.GroupStack

/** La dirección a la que se envía el navegador al sacarlo de una web bloqueada (B3). */
@Composable
internal fun RedirectCard(address: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val saved = if (address == RedirectAddress.BLANK) "" else address
    var entry by rememberSaveable(address) { mutableStateOf(saved) }
    GroupStack(modifier) {
        FgGroup(
            footer = stringResource(R.string.protection_redirect_footer),
        ) {
            FgCell { OutlinedTextField(value = entry, onValueChange = { entry = it }, label = { Text(stringResource(R.string.protection_address)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            FgActionRow(stringResource(R.string.common_save), { onChange(entry) }, enabled = entry.trim() != saved)
        }
    }
}
