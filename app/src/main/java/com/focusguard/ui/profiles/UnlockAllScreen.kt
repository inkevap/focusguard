package com.focusguard.ui.profiles

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.rememberMessageSnackbar

/** Atajo «Quitar bloqueos» (F5): pide apagar todos los perfiles, con las mismas reglas y aprobaciones que apagarlos uno a uno. */
@Composable
fun UnlockAllScreen(viewModel: ProfilesViewModel, onBack: () -> Unit) {
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    val on = remember(profiles) { profiles.filter { it.enabled } }

    val askAll = stringResource(R.string.unlock_all_action)
    FgScreen(
        stringResource(R.string.profiles_unlock_all),
        onBack = onBack,
        snackbar = rememberMessageSnackbar(message, viewModel::clearMessage),
        bottomBar = {
            BottomAction { PrimaryButton(askAll, { confirm = true }, Modifier.fillMaxWidth(), enabled = on.isNotEmpty()) }
        },
    ) {
        item {
            if (on.isEmpty()) {
                FgNote(stringResource(R.string.unlock_all_empty), Modifier.padding(horizontal = 16.dp))
            } else {
                FgGroup(
                    header = stringResource(R.string.unlock_all_header),
                    footer = stringResource(R.string.unlock_all_footer),
                ) {
                    on.forEach { FgRow("${it.emoji} ${it.title}".trim()) }
                }
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.unlock_all_confirm_title)) },
            text = { Text(stringResource(R.string.unlock_all_confirm_text)) },
            confirmButton = { TextButton(onClick = { confirm = false; viewModel.disableAll() }) { Text(stringResource(R.string.unlock_all_confirm_action)) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.profile_cancel)) } },
        )
    }
}
