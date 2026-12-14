package com.focusguard.ui.profiles

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.focusguard.model.SubAppRule
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup

/** Bloquear solo una parte de una app (Shorts, Reels, Stories…) sin bloquear la app entera. */
@Composable
internal fun SubAppsCard(
    rules: List<SubAppRule>,
    selected: Set<String>,
    onToggle: (id: String, blocked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupStack(modifier) {
        FgGroup(footer = stringResource(R.string.profile_subapps_footer)) {
            rules.forEach { rule -> FgCheckRow(rule.label, rule.id in selected, { onToggle(rule.id, it) }) }
        }
    }
}
