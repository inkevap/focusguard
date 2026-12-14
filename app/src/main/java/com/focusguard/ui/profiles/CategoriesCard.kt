package com.focusguard.ui.profiles

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.focusguard.model.AppCategory
import com.focusguard.ui.categoryLabel
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup

/** Bloquear por categoría (A12): todas las apps y webs conocidas de cada tipo, aunque se instalen o aparezcan después. */
@Composable
internal fun CategoriesCard(selected: Set<String>, onToggle: (id: String, blocked: Boolean) -> Unit, modifier: Modifier = Modifier) {
    GroupStack(modifier) {
        FgGroup(
            footer = stringResource(R.string.profile_categories_footer),
        ) {
            AppCategory.entries.forEach { category ->
                FgCheckRow(categoryLabel(LocalContext.current.resources, category), category.id in selected, { onToggle(category.id, it) })
            }
        }
    }
}
