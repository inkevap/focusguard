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

/** Apps ignoradas (A14). [onChange] recibe la lista entera que se quiere. */
@Composable
internal fun IgnoredAppsCard(
    apps: Set<String>,
    inPanic: Boolean,
    onChange: (Set<String>) -> Unit,
    onInPanicChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var picking by remember { mutableStateOf(false) }

    GroupStack(modifier) {
        if (apps.isNotEmpty()) {
            val labels = rememberAppLabels(apps)
            FgGroup {
                apps.sortedBy { labels[it]?.lowercase() }.forEach { pkg ->
                    FgCell { RemovableAppRow(pkg, labels[pkg] ?: pkg, stringResource(R.string.protection_stop_ignoring, labels[pkg] ?: pkg), { onChange(apps - pkg) }) }
                }
            }
        }
        FgGroup(
            footer = stringResource(R.string.protection_ignored_footer),
        ) { FgActionRow(stringResource(R.string.common_choose_apps), { picking = true }) }
        FgGroup(
            footer = stringResource(R.string.protection_panic_footer),
        ) { FgSwitchRow(stringResource(R.string.protection_panic_free), inPanic, onInPanicChange) }
    }

    if (picking) {
        val browsers = remember { BrowserTable.load(context) }
        AppPickerDialog(
            selected = apps,
            onConfirm = { onChange(it); picking = false },
            onDismiss = { picking = false },
            include = { !browsers.isBrowser(it) && !context.packageManager.isWebBrowser(it) },
        )
    }
}
