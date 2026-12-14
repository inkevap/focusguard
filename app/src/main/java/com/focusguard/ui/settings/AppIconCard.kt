package com.focusguard.ui.settings

import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.runtime.Composable
import com.focusguard.data.LauncherIcon
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.profiles.GroupStack

/** El icono y el nombre de la app en el lanzador (H10). Solo cambia cómo se ve ahí: el bloqueo sigue igual. */
@Composable
internal fun AppIconContent(selected: LauncherIcon, onSelect: (LauncherIcon) -> Unit) {
    GroupStack {
        FgRadioGroup(
            options = LauncherIcon.entries.map { Triple(it, it.title(), it.hint()) },
            selected = selected,
            onSelect = onSelect,
            footer = stringResource(R.string.settings_icon_footer),
        )
    }
}

/** El nombre con el que se ve la app en el lanzador con ese icono: el mismo recurso que usa el manifiesto. */
@Composable
internal fun LauncherIcon.title(): String = stringResource(
    when (this) {
        LauncherIcon.DEFAULT -> R.string.app_name
        LauncherIcon.CALCULATOR -> R.string.icon_label_calculator
        LauncherIcon.NOTES -> R.string.icon_label_notes
        LauncherIcon.CLOCK -> R.string.icon_label_clock
    },
)

@Composable
private fun LauncherIcon.hint(): String = stringResource(
    when (this) {
        LauncherIcon.DEFAULT -> R.string.settings_icon_default_hint
        LauncherIcon.CALCULATOR -> R.string.settings_icon_calculator_hint
        LauncherIcon.NOTES -> R.string.settings_icon_notes_hint
        LauncherIcon.CLOCK -> R.string.settings_icon_clock_hint
    },
)
