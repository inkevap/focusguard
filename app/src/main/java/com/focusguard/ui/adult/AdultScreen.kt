package com.focusguard.ui.adult

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.R
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.HandTypedField
import com.focusguard.ui.components.RemovableAppRow
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberAppLabels
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatLocal
import com.focusguard.ui.profiles.AppPickerDialog
import com.focusguard.ui.profiles.GroupStack
import com.focusguard.ui.profiles.RemovableFgRow
import java.time.Instant

class AdultActions(
    val refreshLists: () -> Unit,
    val addWord: (String) -> Boolean,
    val removeWord: (String) -> Unit,
    val allow: (String, String) -> Boolean,
    val disallow: (String) -> Unit,
    val chooseExemptApps: () -> Unit = {},
    val readAgain: (String) -> Unit = {},
)

@Composable
fun AdultScreen(viewModel: AdultViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    var picking by rememberSaveable { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val browsers = remember { com.focusguard.service.BrowserTable.load(ctx) }
    AdultContentBody(
        state = state,
        syncing = viewModel.syncing,
        actions = AdultActions(viewModel::refreshLists, viewModel::addWord, viewModel::removeWord, viewModel::allow, viewModel::disallow, { picking = true }, viewModel::readAgain),
        onBack = onBack,
        snackbar = snackbar,
    )
    if (picking) {
        AppPickerDialog(
            selected = state.exemptApps.toSet(),
            onConfirm = { chosen ->
                viewModel.exemptApps(chosen, browsers::isBrowser)
                picking = false
            },
            onDismiss = { picking = false },
        )
    }
}

/** Las subpantallas de Contenido adulto. */
private enum class AdultPage(@StringRes val title: Int) {
    WORDS(R.string.adult_page_words),
    ALLOWED(R.string.adult_page_allowed),
    EXEMPT(R.string.adult_page_exempt),
}

@Composable
internal fun AdultContentBody(
    state: AdultUiState,
    syncing: Boolean,
    actions: AdultActions,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
) {
    var page by rememberSaveable { mutableStateOf<AdultPage?>(null) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.adult_title), modifier, onBack = onBack, snackbar = snackbar) {
                state.offUntilMs?.let { until ->
                    item {
                        FgGroup(header = stringResource(R.string.adult_off_header)) {
                            FgRow(stringResource(R.string.adult_turns_on), value = formatLocal(Instant.ofEpochMilli(until), withDay = true))
                        }
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.adult_yours)) {
                        FgRow(stringResource(R.string.adult_your_words), value = state.userWords.size.toString(), onClick = { page = AdultPage.WORDS })
                        FgRow(stringResource(R.string.adult_page_allowed), value = state.allowed.size.toString(), onClick = { page = AdultPage.ALLOWED })
                        FgRow(stringResource(R.string.adult_page_exempt), value = state.exemptApps.size.toString(), onClick = { page = AdultPage.EXEMPT })
                    }
                }
                item {
                    FgGroup(
                        header = stringResource(R.string.adult_server_lists),
                        footer = if (state.domains == 0 && state.words == 0) {
                            stringResource(R.string.adult_lists_empty)
                        } else {
                            stringResource(
                                R.string.adult_lists_summary,
                                pluralStringResource(R.plurals.adult_domains, state.domains, state.domains),
                                pluralStringResource(R.plurals.adult_words, state.words, state.words),
                                state.version,
                            )
                        },
                    ) {
                        FgActionRow(if (syncing) stringResource(R.string.adult_updating) else stringResource(R.string.adult_update), actions.refreshLists, enabled = !syncing)
                    }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), modifier, onBack = { page = null }, snackbar = snackbar) {
                item {
                    when (current) {
                        AdultPage.WORDS -> WordsGroups(state.userWords, actions)
                        AdultPage.ALLOWED -> AllowedGroups(state.allowed, actions)
                        AdultPage.EXEMPT -> ExemptAppsGroups(state.exemptApps, actions)
                    }
                }
            }
        },
    )
}

@Composable
private fun WordsGroups(words: List<String>, actions: AdultActions) {
    var entry by rememberSaveable { mutableStateOf("") }
    GroupStack {
        FgGroup(footer = stringResource(R.string.adult_words_footer)) {
            FgCell { OutlinedTextField(value = entry, onValueChange = { entry = it }, label = { Text(stringResource(R.string.adult_word_or_web)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            FgActionRow(stringResource(R.string.common_add), { if (actions.addWord(entry)) entry = "" }, enabled = entry.isNotBlank())
        }
        if (words.isNotEmpty()) {
            FgGroup { words.forEach { word -> RemovableFgRow(word, stringResource(R.string.common_remove_item, word)) { actions.removeWord(word) } } }
        }
    }
}

@Composable
private fun AllowedGroups(allowed: List<String>, actions: AdultActions) {
    var entry by rememberSaveable { mutableStateOf("") }
    var phrase by rememberSaveable { mutableStateOf("") }
    GroupStack {
        FgGroup(footer = stringResource(R.string.adult_allowed_footer)) {
            FgCell {
                Text(stringResource(R.string.adult_allow_phrase))
                OutlinedTextField(value = entry, onValueChange = { entry = it }, label = { Text(stringResource(R.string.adult_allow_entry)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                HandTypedField(phrase, { phrase = it })
            }
            FgActionRow(stringResource(R.string.adult_allow), { if (actions.allow(entry, phrase)) { phrase = ""; entry = "" } }, enabled = entry.isNotBlank() && phrase.isNotBlank())
        }
        if (allowed.isNotEmpty()) {
            FgGroup { allowed.forEach { item -> RemovableFgRow(item, stringResource(R.string.adult_disallow, item)) { actions.disallow(item) } } }
        }
    }
}

@Composable
private fun ExemptAppsGroups(apps: List<String>, actions: AdultActions) {
    GroupStack {
        if (apps.isNotEmpty()) {
            val labels = rememberAppLabels(apps)
            FgGroup {
                apps.forEach { app -> FgCell { RemovableAppRow(app, labels[app] ?: app, stringResource(R.string.adult_read_again, labels[app] ?: app), { actions.readAgain(app) }) } }
            }
        }
        FgGroup(
            footer = stringResource(R.string.adult_exempt_footer),
        ) {
            FgActionRow(stringResource(R.string.common_choose_apps), actions.chooseExemptApps)
        }
    }
}
