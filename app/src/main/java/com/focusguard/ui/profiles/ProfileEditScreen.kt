package com.focusguard.ui.profiles

import androidx.annotation.StringRes
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.focusguard.decision.ListImport
import com.focusguard.decision.ProfileStatus
import com.focusguard.decision.ScheduleConflicts
import com.focusguard.model.BlockMode
import com.focusguard.model.LimitKind
import com.focusguard.model.LimitPeriod
import com.focusguard.model.LimitScope
import com.focusguard.model.ProfileKind
import org.koin.androidx.compose.koinViewModel
import com.focusguard.model.ScheduleInterval
import com.focusguard.model.UsageLimit
import com.focusguard.model.WebMatchType
import com.focusguard.model.WebRule
import com.focusguard.ui.Days
import com.focusguard.ui.components.AppCheckRow
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.DayCircles
import com.focusguard.ui.components.DayRangeBar
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.FgTextAction
import com.focusguard.ui.components.NumberField
import com.focusguard.ui.components.SecondaryButton
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.TimeButton
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatLocal
import com.focusguard.ui.formatMinutes
import com.focusguard.ui.parseMinutes
import java.time.DayOfWeek
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Las subpantallas de la ficha de un perfil. */
private enum class EditPage(@StringRes val title: Int) {
    NAME(R.string.edit_name_emoji),
    MODE(R.string.session_mode),
    APPS(R.string.profile_apps),
    WEBS(R.string.profile_webs),
    CATEGORIES(R.string.edit_categories),
    SUBAPPS(R.string.edit_subapps),
    SCHEDULE(R.string.preview_schedule),
    CONDITIONS(R.string.preview_conditions),
    LIMIT(R.string.preview_limit),
    PAUSE(R.string.pause_title),
    LOCK(R.string.edit_lock),
}

@Composable
private fun countValue(count: Int) = if (count == 0) stringResource(R.string.profile_none_f) else count.toString()

@Composable
fun ProfileEditScreen(viewModel: ProfileEditViewModel, profileId: Long, onDone: () -> Unit, onPreview: (Long) -> Unit) {
    LaunchedEffect(profileId) { viewModel.load(profileId) }
    val profile = viewModel.profile
    var page by rememberSaveable { mutableStateOf<EditPage?>(null) }
    var showAppPicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var limitInvalid by remember { mutableStateOf(false) }
    var showTemplates by remember { mutableStateOf(false) }
    var showBlockMe by remember { mutableStateOf(false) }
    val others by viewModel.others.collectAsState()
    val conflicts = remember(profile.intervals, profile.mode, others) { ScheduleConflicts.of(profile, others) }
    // La pausa actúa sobre lo guardado, no sobre el borrador: la lleva el mismo view model que la vista previa.
    val pauseViewModel = if (profileId != 0L) koinViewModel<ProfilePreviewViewModel>() else null
    val pauseState = pauseViewModel?.let { rememberPauseState(it, profileId) }
    val pauseMessage = pauseViewModel?.message?.collectAsState()?.value
    val snackbar = rememberMessageSnackbar(viewModel.message ?: pauseMessage) {
        if (viewModel.message != null) viewModel.clearMessage() else pauseViewModel?.clearMessage()
    }
    var showPaste by remember { mutableStateOf(false) }
    val context = LocalContext.current.applicationContext
    val res = LocalContext.current.resources
    // Aquí arriba y no en la subpantalla: el resultado tiene que encontrar quien lo recoja al volver del selector.
    val pickList = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFile { readAtMost(context, uri, ListImport.MAX_BYTES + 1) }
    }
    val lockViewModel = if (profileId != 0L) koinViewModel<ProfileLockViewModel>() else null
    val hasLock = lockViewModel != null && profile.kind == ProfileKind.NORMAL

    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(
                title = profile.title.ifBlank { res.getString(if (profileId == 0L) R.string.edit_new_profile else R.string.edit_profile) },
                onBack = onDone,
                backDescription = stringResource(R.string.edit_back),
                snackbar = snackbar,
                actions = {
                    FgTextAction(res.getString(R.string.edit_save), { viewModel.save(onDone) }, enabled = profile.title.isNotBlank() && !limitInvalid)
                },
            ) {
                if (profileId == 0L) {
                    item {
                        FgGroup(header = stringResource(R.string.edit_start_from)) {
                            FgRow(stringResource(R.string.profiles_templates), onClick = { showTemplates = true })
                            FgRow(stringResource(R.string.template_block_me), subtitle = stringResource(R.string.edit_blockme_hint), onClick = { showBlockMe = true })
                        }
                    }
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.edit_name_emoji), value = "${profile.emoji} ${profile.title}".trim().ifBlank { res.getString(R.string.edit_no_name) }, onClick = { page = EditPage.NAME })
                        FgRow(stringResource(R.string.session_mode), value = if (profile.mode == BlockMode.BLOCK) stringResource(R.string.profile_block) else stringResource(R.string.profile_allow_only), onClick = { page = EditPage.MODE })
                    }
                }
                item {
                    FgGroup(header = if (profile.mode == BlockMode.BLOCK) stringResource(R.string.profile_what_blocks) else stringResource(R.string.profile_what_allows)) {
                        FgRow(stringResource(R.string.profile_apps), value = countValue(profile.apps.size), onClick = { page = EditPage.APPS })
                        FgRow(stringResource(R.string.profile_webs), value = countValue(profile.webs.size), onClick = { page = EditPage.WEBS })
                        if (profile.mode == BlockMode.BLOCK) FgRow(stringResource(R.string.edit_categories), value = countValue(profile.categories.size), onClick = { page = EditPage.CATEGORIES })
                        FgRow(stringResource(R.string.edit_subapps), value = countValue(profile.subApps.size), onClick = { page = EditPage.SUBAPPS })
                    }
                }
                item {
                    FgGroup(header = stringResource(R.string.edit_when)) {
                        FgRow(stringResource(R.string.preview_schedule), value = scheduleSummary(res, profile.intervals), onClick = { page = EditPage.SCHEDULE })
                        FgRow(stringResource(R.string.preview_conditions), value = conditionsSummary(res, profile) ?: stringResource(R.string.profile_none_f), onClick = { page = EditPage.CONDITIONS })
                        FgRow(stringResource(R.string.preview_limit), value = profile.limit?.let { limitValue(res, it) } ?: stringResource(R.string.profile_no), onClick = { page = EditPage.LIMIT })
                    }
                }
                if (conflicts.isNotEmpty()) item { ConflictsCard(conflicts) }
                if (hasLock && lockViewModel != null) {
                    item {
                        FgGroup(header = stringResource(R.string.edit_more)) {
                            val paused = pauseState?.status as? ProfileStatus.Paused
                            FgRow(stringResource(R.string.pause_title), value = paused?.let { stringResource(R.string.profile_until_date, formatLocal(it.until)) } ?: stringResource(R.string.profile_no), onClick = { page = EditPage.PAUSE })
                            FgRow(stringResource(R.string.edit_lock), value = profileLockValue(profileId, lockViewModel), onClick = { page = EditPage.LOCK })
                        }
                    }
                }
                if (profileId != 0L) {
                    item {
                        FgGroup {
                            FgRow(stringResource(R.string.preview_title), onClick = { onPreview(profileId) })
                            if (profile.kind == ProfileKind.NORMAL) {
                                FgRow(stringResource(R.string.edit_duplicate), subtitle = stringResource(R.string.edit_duplicate_hint), onClick = { viewModel.duplicate(onDone) })
                            }
                            FgActionRow(stringResource(R.string.edit_delete), { confirmDelete = true }, danger = true)
                        }
                    }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), onBack = { page = null }, snackbar = snackbar) {
                item {
                    when (current) {
                        EditPage.NAME -> NameGroup(profile.emoji, profile.title, viewModel::setEmoji, viewModel::setTitle)
                        EditPage.MODE -> GroupStack { ModePicker(profile.mode, viewModel::setMode) }
                        EditPage.APPS -> GroupStack {
                            SelectedAppsGroups(profile.apps, viewModel::setApps, { showAppPicker = true })
                            if (profile.mode == BlockMode.BLOCK) {
                                FgGroup(footer = stringResource(R.string.edit_new_apps_footer)) {
                                    FgSwitchRow(stringResource(R.string.edit_new_apps), profile.addNewAppsSince != null, viewModel::setAddNewApps)
                                }
                            }
                        }
                        EditPage.WEBS -> GroupStack {
                            ImportGroup(onPaste = { showPaste = true }, onFile = { pickList.launch(LIST_TYPES) })
                            WebRulesEditor(profile.webs, viewModel::addWeb, viewModel::removeWeb)
                        }
                        EditPage.CATEGORIES -> CategoriesCard(profile.categories, viewModel::setCategory)
                        EditPage.SUBAPPS -> SubAppsCard(viewModel.subAppRules, profile.subApps, viewModel::setSubApp)
                        EditPage.SCHEDULE -> ScheduleGroups(profile.intervals, viewModel::addInterval, viewModel::removeInterval)
                        EditPage.CONDITIONS -> ConditionsCard(
                            profile = profile,
                            hasLocationPermission = viewModel.hasLocationPermission,
                            onMode = viewModel::setConditionMode,
                            onAddWifi = viewModel::addWifi,
                            onRemoveWifi = viewModel::removeWifi,
                            readCurrentWifi = viewModel::currentWifi,
                            hasBluetoothPermission = viewModel.hasBluetoothPermission,
                            pairedBluetooth = viewModel::pairedBluetooth,
                            onAddBluetooth = viewModel::addBluetooth,
                            onRemoveBluetooth = viewModel::removeBluetooth,
                            onCharging = viewModel::setRequireCharging,
                            useCurrentLocation = viewModel::useCurrentLocation,
                            onRadius = viewModel::setGeofenceRadius,
                            onInverted = viewModel::setGeofenceInverted,
                            onClearGeofence = viewModel::clearGeofence,
                        )
                        EditPage.LIMIT -> LimitCard(profile.limit, viewModel::setLimit) { limitInvalid = it }
                        EditPage.PAUSE -> if (pauseViewModel != null && pauseState != null) PauseCard(
                            pauseState.status, pauseState.pauses,
                            onPause = { pauseViewModel.pause(profileId, it) },
                            onResume = { pauseViewModel.resume(profileId) },
                            enabled = !pauseState.editLocked,
                        )
                        EditPage.LOCK -> if (lockViewModel != null) ProfileLockCard(profileId, lockViewModel)
                    }
                }
            }
        },
    )

    if (showPaste) {
        PasteListDialog(onImport = { viewModel.importText(it); showPaste = false }, onDismiss = { showPaste = false })
    }
    if (showTemplates) {
        TemplatePickerDialog(
            onPick = { viewModel.applyTemplate(it); showTemplates = false },
            onDismiss = { showTemplates = false },
        )
    }
    if (showBlockMe) {
        BlockMeDialog(
            onConfirm = { viewModel.applyTemplate(it); showBlockMe = false },
            onDismiss = { showBlockMe = false },
        )
    }
    if (viewModel.needsConsciousWait) {
        ConsciousEditDialog(onContinue = viewModel::acknowledgeConscious, onCancel = onDone)
    }
    if (showAppPicker) {
        AppPickerDialog(
            selected = profile.apps,
            onConfirm = { viewModel.setApps(it); showAppPicker = false },
            onDismiss = { showAppPicker = false },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.edit_delete_title, profile.title)) },
            text = { Text(stringResource(R.string.edit_delete_text)) },
            confirmButton = { TextButton(onClick = { confirmDelete = false; viewModel.delete(onDone) }) { Text(stringResource(R.string.edit_delete_action), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.profile_cancel)) } },
        )
    }
}

@Composable
private fun NameGroup(emoji: String, title: String, onEmoji: (String) -> Unit, onTitle: (String) -> Unit) {
    GroupStack {
        FgGroup(footer = stringResource(R.string.edit_name_footer)) {
            FgCell {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = onEmoji,
                        label = { Text(stringResource(R.string.edit_emoji)) },
                        singleLine = true,
                        modifier = Modifier.width(96.dp),
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = onTitle,
                        label = { Text(stringResource(R.string.edit_name)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private val LIST_TYPES = arrayOf("text/*", "application/csv", "application/vnd.ms-excel")

/** Como mucho [limit] bytes del archivo elegido; null si no se puede leer. */
private fun readAtMost(context: Context, uri: Uri, limit: Int): ByteArray? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        val buffer = ByteArray(limit)
        var size = 0
        while (size < limit) {
            val read = input.read(buffer, size, limit - size)
            if (read < 0) break
            size += read
        }
        buffer.copyOf(size)
    }
}.getOrNull()

/** B7: añadir muchas webs o palabras de una vez. */
@Composable
private fun ImportGroup(onPaste: () -> Unit, onFile: () -> Unit) {
    FgGroup(
        header = stringResource(R.string.import_header),
        footer = stringResource(R.string.import_footer, ListImport.MAX_ENTRIES),
    ) {
        FgActionRow(stringResource(R.string.import_paste), onPaste)
        FgActionRow(stringResource(R.string.import_file), onFile)
    }
}

@Composable
private fun PasteListDialog(onImport: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.import_paste_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.import_paste_label)) },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onImport(text) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.import_action)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.profile_cancel)) } },
    )
}

/** Lo usan los perfiles y las sesiones. Va dentro de un bloque ([GroupStack]): no pinta tarjeta propia. */
@Composable
internal fun ModePicker(mode: BlockMode, onChange: (BlockMode) -> Unit) {
    FgRadioGroup(
        options = listOf(
            Triple(BlockMode.BLOCK, stringResource(R.string.mode_block), stringResource(R.string.mode_block_hint)),
            Triple(BlockMode.ALLOW_ONLY, stringResource(R.string.mode_allow), stringResource(R.string.mode_allow_hint)),
        ),
        selected = mode,
        onSelect = onChange,
    )
}

/** Lo usan los perfiles y las sesiones. */
@Composable
internal fun WebRulesEditor(webs: List<WebRule>, onAdd: (String, WebMatchType) -> Unit, onRemove: (WebRule) -> Unit, modifier: Modifier = Modifier) {
    var text by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(WebMatchType.EXACT) }
    GroupStack(modifier) {
        FgGroup(
            header = stringResource(R.string.web_header),
            footer = if (type == WebMatchType.EXACT) stringResource(R.string.web_exact_hint)
            else stringResource(R.string.web_contains_hint),
        ) {
            FgCell { ChipChoices(listOf(WebMatchType.EXACT to stringResource(R.string.web_exact), WebMatchType.CONTAINS to stringResource(R.string.web_contains)), type, { type = it }) }
            FgCell {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(if (type == WebMatchType.EXACT) stringResource(R.string.web_exact_example) else stringResource(R.string.web_contains_example)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryButton(stringResource(R.string.profile_add), { onAdd(text, type); text = "" }, enabled = text.isNotBlank())
                }
            }
        }
        if (webs.isNotEmpty()) {
            FgGroup(header = stringResource(R.string.web_added)) {
                webs.forEach { rule ->
                    RemovableFgRow(
                        title = stringResource(if (rule.matchType == WebMatchType.EXACT) R.string.web_exact_tag else R.string.web_contains_tag, rule.value),
                        removeDescription = stringResource(R.string.profile_remove_app, rule.value),
                        onRemove = { onRemove(rule) },
                    )
                }
            }
        }
    }
}

/** Los horarios de la ficha: los que hay, y un formulario para añadir otro. Hace lo mismo que [IntervalsEditor], con listas agrupadas. */
@Composable
private fun ScheduleGroups(
    intervals: List<ScheduleInterval>,
    onAdd: (days: Set<DayOfWeek>, startMinute: Int, endMinute: Int) -> Unit,
    onRemove: (ScheduleInterval) -> Unit,
) {
    var days by remember { mutableStateOf(emptySet<DayOfWeek>()) }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("17:00") }
    val startMinute = remember(start) { parseMinutes(start)?.takeIf { it < 24 * 60 } }
    val endMinute = remember(end) { parseMinutes(end) }
    GroupStack {
        if (intervals.isEmpty()) {
            FgNote(stringResource(R.string.schedule_always_note), Modifier.padding(horizontal = 16.dp))
        } else {
            FgGroup(header = stringResource(R.string.schedule_header), footer = stringResource(R.string.schedule_footer)) {
                intervals.sortedWith(compareBy({ it.day.value }, { it.startMinute })).forEach { interval ->
                    RemovableFgRow(
                        title = stringResource(R.string.schedule_item, Days.word(interval.day).replaceFirstChar { it.uppercase() }, formatMinutes(interval.startMinute), formatMinutes(interval.endMinute)),
                        removeDescription = stringResource(R.string.schedule_remove, Days.word(interval.day)),
                        onRemove = { onRemove(interval) },
                    )
                }
            }
        }
        FgGroup(
            header = stringResource(R.string.schedule_add_header),
            footer = stringResource(R.string.schedule_blocks_hint) + " " + stringResource(R.string.schedule_time_hint),
        ) {
            FgCell {
                DayChips(days) { days = it }
                TimeRangeFields(start, end, { start = it }, { end = it }, startMinute != null, endMinute != null)
            }
            FgActionRow(
                stringResource(R.string.schedule_add),
                onClick = { onAdd(days, startMinute!!, endMinute!!) },
                enabled = days.isNotEmpty() && startMinute != null && endMinute != null,
            )
        }
    }
}

/** Lo usan los perfiles y el modo estricto. */
@Composable
internal fun IntervalsEditor(
    intervals: List<ScheduleInterval>,
    onAdd: (days: Set<DayOfWeek>, startMinute: Int, endMinute: Int) -> Unit,
    onRemove: (ScheduleInterval) -> Unit,
) {
    var days by remember { mutableStateOf(emptySet<DayOfWeek>()) }
    var start by remember { mutableStateOf("09:00") }
    var end by remember { mutableStateOf("17:00") }
    val startMinute = remember(start) { parseMinutes(start)?.takeIf { it < 24 * 60 } }
    val endMinute = remember(end) { parseMinutes(end) }

    intervals.sortedWith(compareBy({ it.day.value }, { it.startMinute })).forEach { interval ->
        com.focusguard.ui.components.RemovableRow(
            text = stringResource(R.string.schedule_item, Days.word(interval.day).replaceFirstChar { it.uppercase() }, formatMinutes(interval.startMinute), formatMinutes(interval.endMinute)),
            removeDescription = stringResource(R.string.schedule_remove, Days.word(interval.day)),
            onRemove = { onRemove(interval) },
        )
    }

    Text(stringResource(R.string.schedule_add_header), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
    com.focusguard.ui.components.Hint(stringResource(R.string.schedule_blocks_hint))
    DayChips(days) { days = it }
    TimeRangeFields(start, end, { start = it }, { end = it }, startMinute != null, endMinute != null)
    com.focusguard.ui.components.Hint(stringResource(R.string.schedule_time_hint))
    SecondaryButton(
        text = stringResource(R.string.schedule_add),
        onClick = { onAdd(days, startMinute!!, endMinute!!) },
        enabled = days.isNotEmpty() && startMinute != null && endMinute != null,
    )
}

/** Los días de la semana como círculos con atajos; sirve para elegir varios. */
@Composable
internal fun DayChips(days: Set<DayOfWeek>, onChange: (Set<DayOfWeek>) -> Unit) = DayCircles(days, onChange)

/**
 * «Desde» y «hasta» como botones que abren el selector de hora, y debajo la barra de 24 h con el rango marcado. Los textos siguen siendo
 * HH:mm para quien llama; [startValid] y [endValid] dicen si se entienden.
 */
@Composable
internal fun TimeRangeFields(start: String, end: String, onStart: (String) -> Unit, onEnd: (String) -> Unit, startValid: Boolean, endValid: Boolean) {
    val startMinute = parseMinutes(start)?.takeIf { it < 24 * 60 }.takeIf { startValid }
    val endMinute = parseMinutes(end).takeIf { endValid }
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TimeButton(stringResource(R.string.profile_from), startMinute, fallbackMinute = 9 * 60, onPick = { onStart(formatMinutes(it)) }, modifier = Modifier.weight(1f))
        TimeButton(stringResource(R.string.profile_to), endMinute, fallbackMinute = 17 * 60, onPick = { onEnd(formatMinutes(it)) }, modifier = Modifier.weight(1f))
    }
    DayRangeBar(startMinute, endMinute, Modifier.padding(top = 8.dp))
}

@Composable
private fun LimitCard(limit: UsageLimit?, onChange: (UsageLimit?) -> Unit, onInvalid: (Boolean) -> Unit) {
    // Sin límite no hay campo que validar.
    LaunchedEffect(limit == null) { if (limit == null) onInvalid(false) }
    GroupStack {
        FgGroup(footer = stringResource(R.string.limit_footer)) {
            FgSwitchRow(
                title = stringResource(R.string.preview_limit),
                checked = limit != null,
                onCheckedChange = { on -> onChange(if (on) UsageLimit(LimitKind.TIME, 30) else null) },
            )
        }
        if (limit != null) LimitFields(limit, onChange, onInvalid)
    }
}

@Composable
private fun LimitFields(limit: UsageLimit, onChange: (UsageLimit) -> Unit, onInvalid: (Boolean) -> Unit) {
    // El texto que se escribe vive solo en esta subpantalla; al salir el borrador se queda con el último importe válido.
    DisposableEffect(Unit) { onDispose { onInvalid(false) } }
    GroupStack {
        FgRadioGroup(
            options = listOf(
                Triple(LimitKind.TIME, stringResource(R.string.limit_time), null),
                Triple(LimitKind.OPENS, stringResource(R.string.limit_opens), null),
                Triple(LimitKind.CONTINUOUS, stringResource(R.string.limit_continuous), null),
            ),
            selected = limit.kind,
            onSelect = { onChange(limit.copy(kind = it)) },
            header = stringResource(R.string.limit_counted),
        )
        FgRadioGroup(
            options = listOf(
                Triple(LimitScope.SHARED, stringResource(R.string.limit_shared), null),
                Triple(LimitScope.PER_TARGET, stringResource(R.string.limit_per_target), null),
            ),
            selected = limit.scope,
            onSelect = { onChange(limit.copy(scope = it)) },
            header = stringResource(R.string.limit_split),
            footer = if (limit.scope == LimitScope.SHARED) stringResource(R.string.limit_shared_hint)
            else stringResource(R.string.limit_per_target_hint),
        )
        var amount by remember(limit.kind) { mutableStateOf(limit.amount.toString()) }
        FgGroup(header = stringResource(R.string.limit_amount)) {
            FgCell {
                NumberField(
                    label = if (limit.kind == LimitKind.OPENS) stringResource(R.string.limit_opens_allowed) else stringResource(R.string.duration_minutes),
                    value = amount,
                    onChange = { text ->
                        amount = text
                        val value = text.toIntOrNull()?.takeIf { it > 0 }
                        // Si el texto no es válido se avisa para no guardar con el importe anterior.
                        onInvalid(value == null)
                        value?.let { onChange(limit.copy(amount = it)) }
                    },
                )
            }
        }
        if (limit.kind != LimitKind.CONTINUOUS) {
            FgRadioGroup(
                options = listOf(
                    Triple(LimitPeriod.HOURLY, stringResource(R.string.limit_per_hour), null),
                    Triple(LimitPeriod.DAILY, stringResource(R.string.limit_per_day), null),
                    Triple(LimitPeriod.WEEKLY, stringResource(R.string.limit_per_week), null),
                ),
                selected = limit.period,
                onSelect = { onChange(limit.copy(period = it)) },
                header = stringResource(R.string.limit_every),
            )
        }
    }
}

@Composable
internal fun AppPickerDialog(
    selected: Set<String>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    /** Las apps instaladas que se ofrecen; de serie, todas. */
    include: (String) -> Boolean = { true },
) {
    val context = LocalContext.current
    // Resolver los nombres de cientos de apps tarda: se hace fuera del hilo principal.
    val apps by produceState<List<InstalledApp>?>(initialValue = null) {
        value = withContext(Dispatchers.Default) { loadInstalledApps(context).filter { include(it.packageName) } }
    }
    var chosen by remember { mutableStateOf(selected) }
    var query by remember { mutableStateOf("") }
    val shown = remember(query, apps) { apps?.filter { it.label.contains(query.trim(), ignoreCase = true) }.orEmpty() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_choose_apps)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.picker_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                when {
                    apps == null -> CircularProgressIndicator(Modifier.padding(top = 16.dp))
                    shown.isEmpty() -> Text(stringResource(R.string.picker_no_match), modifier = Modifier.padding(top = 12.dp))
                }
                LazyColumn(Modifier.padding(top = 8.dp)) {
                    items(shown, key = { it.packageName }) { app ->
                        AppCheckRow(
                            packageName = app.packageName,
                            label = app.label,
                            checked = app.packageName in chosen,
                            onCheckedChange = { chosen = if (it) chosen + app.packageName else chosen - app.packageName },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(chosen) }) { Text(stringResource(R.string.picker_accept, chosen.size)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.profile_cancel)) } },
    )
}
