package com.focusguard.ui.settings

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.data.AccountRepository
import com.focusguard.data.PartnerRepository
import com.focusguard.data.PartnerState
import com.focusguard.decision.NoticeSettings
import com.focusguard.decision.NotificationSettings
import com.focusguard.decision.StatsSettings
import com.focusguard.diagnostics.Faults
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.PatternPad
import com.focusguard.ui.components.PinField
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatMinutes
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.parseMinutes
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.profiles.GroupStack
import org.koin.compose.koinInject

/** Las subpantallas de Ajustes: cada bloque que no cabe en una fila. */
private enum class SettingsPage(@StringRes val title: Int) {
    NOTICES(R.string.settings_page_notices),
    NOTIFICATIONS(R.string.settings_page_notifications),
    LOCK(R.string.settings_page_lock),
    ICON(R.string.settings_page_icon),
    PIN(R.string.settings_page_pin),
    DAY_START(R.string.settings_page_day_start),
    STATS(R.string.settings_page_stats),
    FILE(R.string.settings_page_file),
    FAULTS(R.string.settings_page_faults),
}

private const val DONATE_URL = "https://ko-fi.com/kevinpocon"

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    hasNotificationAccess: Boolean,
    onGrantNotificationAccess: () -> Unit,
    onOpenSavedNotifications: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenHelp: () -> Unit,
) {
    val dayStart by viewModel.dayStartMinute.collectAsStateWithLifecycle()
    val pinEnabled by viewModel.appPinEnabled.collectAsStateWithLifecycle()
    val lockStyle by viewModel.lockStyle.collectAsStateWithLifecycle()
    val notices by viewModel.notices.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val faults by Faults.log.collectAsStateWithLifecycle()
    // Solo para el resumen de la raíz: la cuenta y el compañero se gestionan en su pantalla.
    val account by koinInject<AccountRepository>().state.collectAsStateWithLifecycle()
    val partner by koinInject<PartnerRepository>().state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    val exportName = stringResource(R.string.settings_export_filename)
    LaunchedEffect(Unit) { viewModel.refreshLauncherIcon() }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(viewModel::export)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::import)
    }
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)

    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.settings_title), large = true, snackbar = snackbar) {
                item {
                    FgGroup {
                        FgRow(
                            stringResource(R.string.settings_account), icon = FgIcons.Globe, onClick = onOpenAccount,
                            subtitle = account.email ?: stringResource(R.string.settings_no_account),
                        )
                    }
                }
                item {
                    FgGroup {
                        FgRow(
                            stringResource(R.string.settings_partner), icon = FgIcons.Users, onClick = onOpenAccount,
                            value = when (partner) {
                                PartnerState.None -> stringResource(R.string.common_none)
                                is PartnerState.Invited -> stringResource(R.string.common_partner_invited)
                                is PartnerState.Active -> stringResource(R.string.common_partner_active)
                            },
                        )
                        FgRow(stringResource(R.string.settings_backup), icon = FgIcons.Shield, onClick = onOpenBackup)
                        FgRow(stringResource(R.string.settings_page_file), icon = FgIcons.Book, onClick = { page = SettingsPage.FILE })
                    }
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.settings_page_notices), icon = FgIcons.Bell, value = stringResource(R.string.common_x_of_y, notices.activeCount(), 8), onClick = { page = SettingsPage.NOTICES })
                        FgRow(
                            stringResource(R.string.settings_page_notifications), icon = FgIcons.Info,
                            value = if (notifications.captureBlocked || notifications.hideBackgroundNotice) stringResource(R.string.settings_on_plural) else stringResource(R.string.common_no),
                            onClick = { page = SettingsPage.NOTIFICATIONS },
                        )
                        FgRow(stringResource(R.string.settings_page_lock), icon = FgIcons.Block, onClick = { page = SettingsPage.LOCK })
                        FgRow(stringResource(R.string.settings_page_icon), icon = FgIcons.Apps, value = viewModel.launcherIcon.title(), onClick = { page = SettingsPage.ICON })
                        FgRow(stringResource(R.string.settings_page_pin), icon = FgIcons.Lock, value = if (pinEnabled) stringResource(R.string.settings_on) else stringResource(R.string.common_no), onClick = { page = SettingsPage.PIN })
                    }
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.settings_page_day_start), value = formatMinutes(dayStart), onClick = { page = SettingsPage.DAY_START })
                        FgRow(
                            stringResource(R.string.settings_page_stats),
                            value = if (stats.webs || stats.incognito) stringResource(R.string.settings_on_plural) else stringResource(R.string.common_no),
                            onClick = { page = SettingsPage.STATS },
                        )
                    }
                }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.settings_help), icon = FgIcons.Lifebuoy, onClick = onOpenHelp)
                        // Sin navegador que abra el enlace, openUri lanza.
                        FgRow(stringResource(R.string.settings_donate), icon = FgIcons.Info, value = "Ko-fi", onClick = { runCatching { uriHandler.openUri(DONATE_URL) } })
                        FgRow(stringResource(R.string.settings_page_faults), icon = FgIcons.Info, value = if (faults.isEmpty()) stringResource(R.string.common_none) else "${faults.size}", onClick = { page = SettingsPage.FAULTS })
                        FgActionRow(
                            stringResource(R.string.settings_restart_onboarding), viewModel::restartOnboarding,
                            subtitle = stringResource(R.string.settings_restart_onboarding_hint),
                        )
                    }
                }
            }
        },
        sub = { current ->
            SettingsSubPage(
                current, viewModel, snackbar, onBack = { page = null },
                dayStart = dayStart, pinEnabled = pinEnabled, lockStyle = lockStyle, notices = notices, stats = stats, notifications = notifications,
                hasNotificationAccess = hasNotificationAccess, onGrantNotificationAccess = onGrantNotificationAccess,
                onOpenSavedNotifications = onOpenSavedNotifications,
                onExport = { exporter.launch(exportName) },
                onImport = { importer.launch(arrayOf("application/json", "text/plain")) },
            )
        },
    )
}

@Composable
private fun SettingsSubPage(
    page: SettingsPage,
    viewModel: SettingsViewModel,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    dayStart: Int,
    pinEnabled: Boolean,
    lockStyle: com.focusguard.model.LockStyle,
    notices: NoticeSettings,
    stats: StatsSettings,
    notifications: NotificationSettings,
    hasNotificationAccess: Boolean,
    onGrantNotificationAccess: () -> Unit,
    onOpenSavedNotifications: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    when (page) {
        SettingsPage.DAY_START -> DayStartPage(dayStart, viewModel::setDayStartMinute, snackbar, onBack)
        SettingsPage.PIN -> AppPinPage(viewModel, pinEnabled, snackbar, onBack)
        SettingsPage.LOCK -> LockStylePage(lockStyle, viewModel::saveLockStyle, snackbar, onBack)
        else -> FgScreen(stringResource(page.title), onBack = onBack, snackbar = snackbar) {
            item {
                when (page) {
                    SettingsPage.NOTICES -> NoticesCard(notices, viewModel::setNotices)
                    SettingsPage.NOTIFICATIONS -> NotificationsCard(notifications, viewModel::setNotifications, hasNotificationAccess, onGrantNotificationAccess, onOpenSavedNotifications)
                    SettingsPage.ICON -> AppIconContent(viewModel.launcherIcon, viewModel::changeLauncherIcon)
                    SettingsPage.STATS -> StatsCard(stats, viewModel::setStats, viewModel::clearWebStats)
                    SettingsPage.FILE -> FileGroups(onExport, onImport)
                    SettingsPage.FAULTS -> {
                        val faults by Faults.log.collectAsStateWithLifecycle()
                        FaultLogContent(faults, Faults::clear)
                    }
                    else -> Unit
                }
            }
        }
    }
}

private fun NoticeSettings.activeCount() = listOf(
    scheduleStarting, limitNearing, limitStatus, scheduleEnded, pauseEnding, dailyMotivation, weeklyReport, streak,
).count { it }

/** Exportar e importar la configuración en un archivo (sin cuenta ni servidor). */
@Composable
private fun FileGroups(onExport: () -> Unit, onImport: () -> Unit) {
    GroupStack {
        FgGroup(
            footer = stringResource(R.string.settings_file_footer),
        ) {
            FgActionRow(stringResource(R.string.settings_export), onExport)
            FgActionRow(stringResource(R.string.settings_import), onImport)
        }
    }
}

/** Avisos de lo que está por pasar (J3, E10). Cada uno se puede apagar. */
@Composable
internal fun NoticesCard(settings: NoticeSettings, onChange: (NoticeSettings) -> Unit) {
    GroupStack {
        FgGroup(header = stringResource(R.string.settings_notices_schedules)) {
            FgSwitchRow(stringResource(R.string.settings_notice_starting), settings.scheduleStarting, { onChange(settings.copy(scheduleStarting = it)) }, subtitle = stringResource(R.string.settings_notice_starting_hint))
            FgSwitchRow(stringResource(R.string.settings_notice_ended), settings.scheduleEnded, { onChange(settings.copy(scheduleEnded = it)) }, subtitle = stringResource(R.string.settings_notice_ended_hint))
            FgSwitchRow(stringResource(R.string.settings_notice_pause), settings.pauseEnding, { onChange(settings.copy(pauseEnding = it)) }, subtitle = stringResource(R.string.settings_notice_pause_hint))
        }
        FgGroup(header = stringResource(R.string.settings_notices_limits)) {
            FgSwitchRow(stringResource(R.string.settings_notice_limit), settings.limitNearing, { onChange(settings.copy(limitNearing = it)) }, subtitle = stringResource(R.string.settings_notice_limit_hint))
            FgSwitchRow(
                stringResource(R.string.settings_notice_status), settings.limitStatus, { onChange(settings.copy(limitStatus = it)) },
                subtitle = stringResource(R.string.settings_notice_status_hint),
            )
        }
        FgGroup(header = stringResource(R.string.settings_notices_mood)) {
            FgSwitchRow(stringResource(R.string.settings_notice_daily), settings.dailyMotivation, { onChange(settings.copy(dailyMotivation = it)) }, subtitle = stringResource(R.string.settings_notice_daily_hint))
            FgSwitchRow(stringResource(R.string.settings_notice_weekly), settings.weeklyReport, { onChange(settings.copy(weeklyReport = it)) }, subtitle = stringResource(R.string.settings_notice_weekly_hint))
            FgSwitchRow(
                stringResource(R.string.settings_notice_streak), settings.streak, { onChange(settings.copy(streak = it)) },
                subtitle = stringResource(R.string.settings_notice_streak_hint),
            )
        }
    }
}

/** Notificaciones de apps bloqueadas (J1) y aviso de segundo plano (J2). Necesitan el acceso a notificaciones. */
@Composable
internal fun NotificationsCard(
    settings: NotificationSettings,
    onChange: (NotificationSettings) -> Unit,
    hasAccess: Boolean,
    onGrantAccess: () -> Unit,
    onOpenSaved: () -> Unit,
) {
    val needsAccess = !hasAccess && (settings.captureBlocked || settings.hideBackgroundNotice)
    GroupStack {
        FgGroup(footer = if (needsAccess) stringResource(R.string.settings_notifications_needs_access) else null) {
            FgSwitchRow(
                stringResource(R.string.settings_capture), settings.captureBlocked, { onChange(settings.copy(captureBlocked = it)) },
                subtitle = stringResource(R.string.settings_capture_hint),
            )
            FgSwitchRow(
                stringResource(R.string.settings_hide_background), settings.hideBackgroundNotice, { onChange(settings.copy(hideBackgroundNotice = it)) },
                subtitle = stringResource(R.string.settings_hide_background_hint),
            )
            if (needsAccess) FgActionRow(stringResource(R.string.settings_give_access), onGrantAccess)
        }
        FgGroup { FgRow(stringResource(R.string.settings_see_saved), onClick = onOpenSaved) }
    }
}

/** Estadísticas de navegación (K2): apagadas por defecto, solo dominios y solo en este teléfono. */
@Composable
internal fun StatsCard(settings: StatsSettings, onChange: (StatsSettings) -> Unit, onClear: () -> Unit) {
    GroupStack {
        FgGroup(footer = stringResource(R.string.settings_stats_footer)) {
            FgSwitchRow(stringResource(R.string.settings_stats_webs), settings.webs, { onChange(settings.copy(webs = it)) }, subtitle = stringResource(R.string.settings_stats_webs_hint))
            FgSwitchRow(stringResource(R.string.settings_stats_incognito), settings.incognito, { onChange(settings.copy(incognito = it)) }, subtitle = stringResource(R.string.settings_stats_incognito_hint))
        }
        FgGroup { FgActionRow(stringResource(R.string.settings_stats_clear), onClear, danger = true) }
    }
}

@Composable
private fun DayStartPage(dayStart: Int, onSave: (Int) -> Unit, snackbar: SnackbarHostState, onBack: () -> Unit) {
    var text by remember(dayStart) { mutableStateOf(formatMinutes(dayStart)) }
    val minute = parseMinutes(text)?.takeIf { it < 24 * 60 }
    FgScreen(
        stringResource(R.string.settings_page_day_start), onBack = onBack, snackbar = snackbar,
        bottomBar = { BottomAction { PrimaryButton(stringResource(R.string.settings_save_time), { minute?.let(onSave) }, Modifier.fillMaxWidth(), enabled = minute != null) } },
    ) {
        item {
            FgGroup(footer = stringResource(R.string.settings_day_start_footer)) {
                FgCell {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(stringResource(R.string.settings_time_label)) },
                        singleLine = true,
                        isError = minute == null,
                        supportingText = { if (minute == null) Text(stringResource(R.string.settings_time_invalid)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppPinPage(viewModel: SettingsViewModel, enabled: Boolean, snackbar: SnackbarHostState, onBack: () -> Unit) {
    var newPin by remember { mutableStateOf("") }
    var currentPin by remember { mutableStateOf("") }
    var newDots by remember { mutableStateOf(emptyList<Int>()) }
    var currentDots by remember { mutableStateOf(emptyList<Int>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var usesPattern by remember { mutableStateOf(viewModel.usesPattern) }
    var choosePattern by remember { mutableStateOf(usesPattern) }
    val finish = { result: String? ->
        error = result
        if (result == null) {
            newPin = ""
            currentPin = ""
            newDots = emptyList()
            currentDots = emptyList()
            usesPattern = viewModel.usesPattern
        }
    }
    val changing = enabled && choosePattern == usesPattern

    FgScreen(
        stringResource(R.string.settings_page_pin), onBack = onBack, snackbar = snackbar,
        bottomBar = {
            BottomAction {
                val label = when {
                    changing -> if (choosePattern) R.string.settings_change_pattern else R.string.settings_change_pin
                    enabled -> if (choosePattern) R.string.settings_use_pattern else R.string.settings_use_pin
                    else -> if (choosePattern) R.string.settings_enable_pattern else R.string.settings_enable_pin
                }
                PrimaryButton(
                    text = stringResource(label),
                    onClick = {
                        finish(
                            if (choosePattern) viewModel.enableAppPattern(newDots, currentPin, currentDots)
                            else viewModel.enableAppPin(newPin, currentPin, currentDots),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) {
        item {
            GroupStack {
                FgRadioGroup(
                    options = listOf(
                        Triple(false, stringResource(R.string.settings_pin), stringResource(R.string.settings_pin_hint)),
                        Triple(true, stringResource(R.string.settings_pattern), stringResource(R.string.settings_pattern_hint)),
                    ),
                    selected = choosePattern,
                    onSelect = { choosePattern = it; error = null },
                    header = stringResource(R.string.settings_to_enter),
                )
                // Con patrón, el PIN actual solo hace falta para volver a entrar con PIN.
                val asksPin = viewModel.hasPin && (!choosePattern || !usesPattern)
                if (asksPin || usesPattern) {
                    FgGroup(header = stringResource(R.string.settings_current)) {
                        if (asksPin) FgCell { PinField(stringResource(R.string.settings_current_pin), currentPin, { currentPin = it }) }
                        if (usesPattern) FgCell { PatternPad(stringResource(R.string.settings_current_pattern), currentDots, { currentDots = it }, Modifier.fillMaxWidth()) }
                    }
                }
                FgGroup(footer = stringResource(R.string.settings_lock_footer)) {
                    FgCell {
                        if (choosePattern) {
                            PatternPad(stringResource(R.string.settings_new_pattern), newDots, { newDots = it }, Modifier.fillMaxWidth(), error = error)
                        } else {
                            PinField(
                                label = if (viewModel.hasPin) stringResource(R.string.settings_new_pin) else stringResource(R.string.settings_pin_digits),
                                value = newPin,
                                onChange = { newPin = it },
                                error = error,
                            )
                        }
                    }
                }
                if (enabled) {
                    FgGroup {
                        FgActionRow(
                            if (usesPattern) stringResource(R.string.settings_remove_pattern) else stringResource(R.string.settings_remove_pin),
                            { finish(viewModel.disableAppPin(currentPin, currentDots)) },
                            danger = true,
                        )
                    }
                }
            }
        }
    }
}
