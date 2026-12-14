package com.focusguard.ui.protection

import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.focusguard.decision.UnsupportedBrowserPolicy
import com.focusguard.service.BrowserTable
import com.focusguard.service.isWebBrowser
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.RemovableAppRow
import com.focusguard.ui.components.rememberAppLabels
import com.focusguard.ui.profiles.AppPickerDialog
import com.focusguard.ui.profiles.GroupStack

/** Navegadores no compatibles (B5): bloquea enteros los que no se pueden leer, salvo las excepciones. */
@Composable
internal fun UnsupportedBrowsersCard(policy: UnsupportedBrowserPolicy, onChange: (UnsupportedBrowserPolicy) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var picking by remember { mutableStateOf(false) }

    GroupStack(modifier) {
        FgGroup(
            footer = stringResource(R.string.protection_unsupported_footer),
        ) {
            FgSwitchRow(stringResource(R.string.protection_unsupported_switch), policy.enabled, { onChange(policy.copy(enabled = it)) })
        }
        if (policy.enabled) {
            if (policy.exceptions.isNotEmpty()) {
                val labels = rememberAppLabels(policy.exceptions)
                FgGroup(header = stringResource(R.string.protection_exceptions)) {
                    policy.exceptions.sortedBy { labels[it]?.lowercase() }.forEach { pkg ->
                        FgCell { RemovableAppRow(pkg, labels[pkg] ?: pkg, stringResource(R.string.common_remove_item, labels[pkg] ?: pkg), { onChange(policy.copy(exceptions = policy.exceptions - pkg)) }) }
                    }
                }
            }
            FgGroup { FgActionRow(stringResource(R.string.protection_choose_exceptions), { picking = true }) }
        }
    }

    if (picking) {
        val browsers = remember { BrowserTable.load(context) }
        AppPickerDialog(
            selected = policy.exceptions,
            onConfirm = { onChange(policy.copy(exceptions = it)); picking = false },
            onDismiss = { picking = false },
            // Solo lo que se bloquearía.
            include = { !browsers.isBrowser(it) && context.packageManager.isWebBrowser(it) },
        )
    }
}
