package com.focusguard.ui.settings

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import com.focusguard.ui.icons.FgIcons
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.focusguard.appLabel
import com.focusguard.data.TrustedClock
import com.focusguard.lock.LockScreenContent
import com.focusguard.lock.LockScreenView
import com.focusguard.model.BlockReason
import com.focusguard.model.LockPalette
import com.focusguard.model.LockPalettes
import com.focusguard.model.LockStyle
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.RemovableAppRow
import com.focusguard.ui.paletteTexts
import com.focusguard.ui.profiles.AppPickerDialog
import com.focusguard.ui.profiles.BottomAction
import org.koin.compose.koinInject

/** Personalizar la pantalla de bloqueo (M1, M2, M4) con vista previa. Se guarda al pulsar «Guardar». */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LockStylePage(saved: LockStyle, onSave: (LockStyle) -> Unit, snackbar: SnackbarHostState, onBack: () -> Unit) {
    var draft by remember(saved) { mutableStateOf(saved) }
    var picking by remember { mutableStateOf(false) }
    var pickedApps by remember { mutableStateOf<Set<String>?>(null) }
    val context = LocalContext.current
    val labels = remember(draft.appMessages.keys) { draft.appMessages.keys.associateWith { context.appLabel(it) } }

    FgScreen(
        stringResource(R.string.lock_style_title), onBack = onBack, snackbar = snackbar,
        bottomBar = { BottomAction { PrimaryButton(stringResource(R.string.common_save), { onSave(draft) }, Modifier.fillMaxWidth(), enabled = draft != saved) } },
    ) {
        item {
            FgGroup(header = stringResource(R.string.lock_style_preview), footer = stringResource(R.string.lock_style_preview_footer)) {
                FgCell { LockPreview(draft) }
            }
        }
        item {
            FgGroup(header = stringResource(R.string.lock_style_message_header)) {
                FgCell { MessageField(stringResource(R.string.lock_style_own_message), draft.message, { draft = draft.copy(message = it) }) }
                FgCell {
                    OutlinedTextField(
                        value = draft.emoji,
                        onValueChange = { draft = draft.copy(emoji = it.take(LockStyle.MAX_EMOJI)) },
                        label = { Text(stringResource(R.string.lock_style_emoji)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                FgSwitchRow(
                    title = stringResource(R.string.lock_style_quotes),
                    subtitle = stringResource(R.string.lock_style_quotes_hint),
                    checked = draft.rotating,
                    onCheckedChange = { draft = draft.copy(rotating = it) },
                )
            }
        }
        item {
            FgGroup(header = stringResource(R.string.lock_style_color)) {
                FgCell {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LockPalettes.all.forEach { palette ->
                            PaletteSwatch(palette, palette.id == draft.paletteId) { draft = draft.copy(paletteId = palette.id) }
                        }
                    }
                }
            }
        }
        item {
            FgGroup(header = stringResource(R.string.lock_style_guard_header), footer = stringResource(R.string.lock_style_guard_footer)) {
                FgCell { MessageField(stringResource(R.string.lock_style_guard_message), draft.guardMessage, { draft = draft.copy(guardMessage = it) }) }
            }
        }
        item {
            FgGroup(header = stringResource(R.string.lock_style_app_header), footer = stringResource(R.string.lock_style_app_footer)) {
                draft.appMessages.forEach { (pkg, message) ->
                    val label = labels[pkg] ?: pkg
                    FgCell { RemovableAppRow(pkg, "$label: $message", stringResource(R.string.lock_style_remove_message, label), { draft = draft.copy(appMessages = draft.appMessages - pkg) }) }
                }
                FgActionRow(stringResource(R.string.lock_style_add_app_message), { picking = true })
            }
        }
    }

    if (picking) {
        AppPickerDialog(selected = emptySet(), onConfirm = { picking = false; pickedApps = it.takeIf { apps -> apps.isNotEmpty() } }, onDismiss = { picking = false })
    }
    pickedApps?.let { apps ->
        AppMessageDialog(
            title = stringResource(
                R.string.lock_style_message_for,
                if (apps.size == 1) labels[apps.first()] ?: context.appLabel(apps.first()) else stringResource(R.string.lock_style_apps_count, apps.size),
            ),
            onAdd = { text -> draft = draft.copy(appMessages = draft.appMessages + apps.associateWith { text }); pickedApps = null },
            onDismiss = { pickedApps = null },
        )
    }
}

/** Misma vista que ve quien abre una app bloqueada, a tamaño reducido. */
@Composable
private fun LockPreview(style: LockStyle) {
    val context = LocalContext.current
    val clock: TrustedClock = koinInject()
    val content = remember(style) {
        LockScreenContent.of(
            context = context, reason = BlockReason.PROFILE_APP, target = "", availableAt = null,
            displayName = "Instagram", style = style, now = clock.now(), motivationIndex = 0,
        )
    }
    val previewDescription = stringResource(R.string.lock_style_preview_description)
    key(content) {
        AndroidView(
            factory = { LockScreenView(it, content) {} },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 360.dp)
                .clip(RoundedCornerShape(16.dp))
                .semantics { contentDescription = previewDescription },
        )
    }
}

@Composable
private fun PaletteSwatch(palette: LockPalette, chosen: Boolean, onClick: () -> Unit) {
    val name = stringResource(paletteTexts.getValue(palette.id))
    val description = stringResource(if (chosen) R.string.lock_style_color_chosen else R.string.lock_style_color_item, name)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(palette.background))
            .border(BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline), CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        if (chosen) Icon(FgIcons.Check, contentDescription = null, tint = Color(palette.text))
    }
}

/** Pide el texto del mensaje para las apps elegidas. */
@Composable
private fun AppMessageDialog(title: String, onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { MessageField(stringResource(R.string.lock_style_message_header), text, { text = it }) },
        confirmButton = { TextButton(enabled = text.isNotBlank(), onClick = { onAdd(text.trim()) }) { Text(stringResource(R.string.common_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

@Composable
private fun MessageField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(LockStyle.MAX_MESSAGE)) },
        label = { Text(label) },
        supportingText = { Text("${value.length}/${LockStyle.MAX_MESSAGE}") },
        minLines = 2,
        modifier = modifier.fillMaxWidth(),
    )
}
