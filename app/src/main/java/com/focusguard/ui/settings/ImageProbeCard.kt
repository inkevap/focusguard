package com.focusguard.ui.settings

import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.focusguard.R
import android.content.res.Resources
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import com.focusguard.decision.BrowserPrep
import com.focusguard.service.BrowserPrepRunner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.AdaptiveSettings
import com.focusguard.decision.CaptureRisk
import com.focusguard.decision.CaptureTiming
import com.focusguard.decision.ImageAlerts
import com.focusguard.decision.ImageSensitivity
import com.focusguard.decision.VigilanceScope
import com.focusguard.decision.VigilanceSettings
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.FgSwitchRow
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.profiles.ErrorNote
import com.focusguard.ui.profiles.GroupStack
import com.focusguard.ui.sensitivityLabel
import com.focusguard.vision.ImageProbeSnapshot
import kotlin.math.roundToInt

/**
 * Detección de imágenes en pantalla. Captura la pantalla cada cierto tiempo, la puntúa con modelos en el teléfono y bloquea o avisa. No guarda
 * ninguna imagen. Vive en Protección; comparte el modelo de vista de Ajustes porque ahí están sus ajustes.
 */
@Composable
fun ImageProbeScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val enabled by viewModel.imageProbe.collectAsStateWithLifecycle()
    val stats by viewModel.imageProbeSnapshot.collectAsStateWithLifecycle()
    val sensitivity by viewModel.imageSensitivity.collectAsStateWithLifecycle()
    val notifyMinutes by viewModel.imageNotifyMinutes.collectAsStateWithLifecycle()
    val vigilance by viewModel.imageVigilance.collectAsStateWithLifecycle()
    val adaptive by viewModel.imageAdaptive.collectAsStateWithLifecycle()
    val blockPrivate by viewModel.blockPrivateTabs.collectAsStateWithLifecycle()
    val prepResults by viewModel.browserPrep.collectAsStateWithLifecycle()
    val prepRunning by viewModel.browserPrepRunning.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val prepRows = prepResults.map { (pkg, result) ->
        val label = runCatching { context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
        label to when (result) {
            BrowserPrep.Result.DONE -> stringResource(R.string.images_prep_done)
            BrowserPrep.Result.ALREADY -> stringResource(R.string.images_prep_already)
            BrowserPrep.Result.FAILED -> stringResource(R.string.images_prep_failed)
        }
    }
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    ImageProbeContent(
        enabled, stats, sensitivity, notifyMinutes, vigilance, adaptive,
        viewModel::setImageProbe, viewModel::setImageSensitivity, viewModel::setImageNotifyMinutes, viewModel::setImageVigilance, viewModel::setImageAdaptive,
        viewModel::resetImageProbe,
        blockPrivateTabs = blockPrivate, onBlockPrivateTabs = viewModel::setBlockPrivateTabs,
        prepRows = prepRows, prepRunning = prepRunning,
        // Lo recibe el servicio de accesibilidad, que es quien puede manejar los navegadores; solo dentro de la app.
        onPrepare = { context.sendBroadcast(Intent(BrowserPrepRunner.ACTION_START).setPackage(context.packageName)) },
        onBack = onBack, snackbar = snackbar,
    )
}

private enum class ImagePage(@StringRes val title: Int) {
    ALERTS(R.string.images_page_alerts),
    VIGILANCE(R.string.images_page_vigilance),
    ADAPTIVE(R.string.images_page_adaptive),
    COUNTERS(R.string.images_page_counters),
}

@Composable
internal fun ImageProbeContent(
    enabled: Boolean,
    stats: ImageProbeSnapshot,
    sensitivity: Int,
    notifyMinutes: Int,
    vigilance: VigilanceSettings,
    adaptive: AdaptiveSettings,
    onChange: (Boolean) -> Unit,
    onSensitivity: (Int) -> Unit,
    onNotifyMinutes: (Int) -> Unit,
    onVigilance: (VigilanceSettings) -> Unit,
    onAdaptive: (AdaptiveSettings) -> Unit,
    onReset: () -> Unit,
    blockPrivateTabs: Boolean = true,
    onBlockPrivateTabs: (Boolean) -> Unit = {},
    prepRows: List<Pair<String, String>> = emptyList(),
    prepRunning: Boolean = false,
    onPrepare: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
) {
    var page by rememberSaveable { mutableStateOf<ImagePage?>(null) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.images_title), onBack = onBack, snackbar = snackbar) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                    item { ErrorNote(stringResource(R.string.images_needs_android)) }
                    return@FgScreen
                }
                item {
                    FgGroup(
                        footer = stringResource(R.string.images_footer, (CaptureTiming().holdMs / 60_000).toInt(), (CaptureTiming().maxMs / 1000).toInt()),
                    ) {
                        FgSwitchRow(
                            stringResource(R.string.images_detect), enabled, onChange,
                            subtitle = stringResource(R.string.images_detect_hint),
                        )
                    }
                }
                item {
                    FgGroup(
                        footer = stringResource(R.string.images_private_footer),
                    ) {
                        FgSwitchRow(stringResource(R.string.images_block_private), blockPrivateTabs, onBlockPrivateTabs, subtitle = stringResource(R.string.images_on_by_default))
                    }
                }
                item {
                    FgGroup(
                        footer = stringResource(R.string.images_prepare_footer),
                    ) {
                        FgActionRow(
                            if (prepRunning) stringResource(R.string.images_preparing) else stringResource(R.string.images_prepare), onPrepare, enabled = !prepRunning,
                            subtitle = stringResource(R.string.images_prepare_hint),
                        )
                        prepRows.forEach { (name, state) -> FgRow(name, value = state) }
                    }
                }
                if (enabled) {
                    if (stats.nudenetMissing) item { ErrorNote(stringResource(R.string.images_no_nudenet)) }
                    if (stats.modelMissing) item { ErrorNote(stringResource(R.string.images_no_model)) }
                }
                item { SensitivityGroup(sensitivity, onSensitivity) }
                item {
                    FgGroup {
                        FgRow(stringResource(R.string.images_page_alerts), value = stringResource(R.string.images_alerts_value, notifyMinutes), onClick = { page = ImagePage.ALERTS })
                        FgRow(stringResource(R.string.images_page_vigilance), value = if (vigilance.enabled) stringResource(R.string.common_yes) else stringResource(R.string.common_no), onClick = { page = ImagePage.VIGILANCE })
                        FgRow(stringResource(R.string.images_page_adaptive), value = if (adaptive.enabled) stringResource(R.string.common_yes) else stringResource(R.string.common_no), onClick = { page = ImagePage.ADAPTIVE })
                        if (enabled) FgRow(stringResource(R.string.images_page_counters), value = stringResource(R.string.images_attempts_value, stats.attempts), onClick = { page = ImagePage.COUNTERS })
                    }
                }
            }
        },
        sub = { current ->
            FgScreen(stringResource(current.title), onBack = { page = null }, snackbar = snackbar) {
                item {
                    when (current) {
                        ImagePage.ALERTS -> AlertsGroup(notifyMinutes, onNotifyMinutes)
                        ImagePage.VIGILANCE -> VigilanceGroups(vigilance, onVigilance)
                        ImagePage.ADAPTIVE -> AdaptiveGroups(adaptive, onAdaptive)
                        ImagePage.COUNTERS -> CountersGroups(stats, onReset)
                    }
                }
            }
        },
    )
}

internal fun summary(res: Resources, stats: ImageProbeSnapshot): String {
    val lines = mutableListOf<String>()
    stats.rhythmRisk?.let { lines += res.getString(R.string.images_sum_rhythm, "%.1f".format(stats.rhythmMs / 1000.0), res.getString(riskLabel(it))) }
    if (stats.vigilanceLeftMs > 0) lines += res.getString(R.string.images_sum_vigilance, stats.vigilanceLeftMs / 60_000)
    if (stats.adaptiveLevel > 0) lines += res.getString(R.string.images_sum_adaptive, stats.adaptiveLevel, stats.adaptiveIncidents, sensitivityLabel(res, stats.effectiveSensitivity))
    lines += res.getString(R.string.images_sum_attempts, stats.attempts, stats.scored)
    val lastError = stats.lastError?.let { " " + res.getString(R.string.images_sum_last_error, it.toString()) }.orEmpty()
    lines += res.getString(R.string.images_sum_skipped, stats.skipped, stats.unchanged, stats.failed) + lastError
    if (stats.scored > 0) {
        lines += res.getString(R.string.images_sum_timing, stats.averageCaptureMs, stats.averageScoreMs, stats.maxScoreMs)
        lines += res.getString(R.string.images_sum_found, stats.flagged, stats.suggestive, stats.doubtful)
        lines += res.getString(R.string.images_sum_blocked, stats.blocked, stats.offered)
        lines += res.getString(R.string.images_sum_buckets, stats.buckets.joinToString(" "))
    }
    return lines.joinToString("\n")
}

@StringRes
private fun riskLabel(risk: CaptureRisk) = when (risk) {
    CaptureRisk.LOW -> R.string.images_risk_low
    CaptureRisk.NORMAL -> R.string.images_risk_normal
    CaptureRisk.HIGH -> R.string.images_risk_high
}

@Composable
private fun CountersGroups(stats: ImageProbeSnapshot, onReset: () -> Unit) {
    GroupStack {
        FgGroup { FgCell { Text(summary(LocalContext.current.resources, stats), style = MaterialTheme.typography.bodyMedium) } }
        FgGroup { FgActionRow(stringResource(R.string.images_reset), onReset, danger = true) }
    }
}

/**
 * De «Mínima» a «Máxima». Subirla es libre y se aplica al soltar; bajarla debilita la protección y pasa por el compañero, el modo estricto o las
 * aprobaciones (si no se concede, el control vuelve a su sitio y se explica por qué).
 */
@Composable
private fun SensitivityGroup(sensitivity: Int, onSensitivity: (Int) -> Unit) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val shown = dragging ?: sensitivity.toFloat()
    val description = stringResource(R.string.images_sensitivity_description)
    FgGroup(
        header = stringResource(R.string.images_sensitivity_header, sensitivityLabel(LocalContext.current.resources, shown.roundToInt())),
        footer = stringResource(R.string.images_sensitivity_footer),
    ) {
        FgCell {
            Slider(
                value = shown,
                onValueChange = { dragging = it },
                onValueChangeFinished = {
                    dragging?.let { onSensitivity(it.roundToInt()) }
                    dragging = null
                },
                valueRange = ImageSensitivity.MIN.toFloat()..ImageSensitivity.MAX.toFloat(),
                steps = ImageSensitivity.MAX - ImageSensitivity.MIN - 1,
                modifier = Modifier.semantics { contentDescription = description },
            )
        }
    }
}

/** Cada cuántos minutos como mucho se ofrece bloquear algo sugerente. Solo regula los avisos: lo explícito se bloquea siempre. */
@Composable
private fun AlertsGroup(minutes: Int, onChange: (Int) -> Unit) {
    FgGroup(
        header = stringResource(R.string.images_alerts_header),
        footer = stringResource(R.string.images_alerts_footer),
    ) {
        FgCell { ChipChoices(options = ImageAlerts.OPTIONS.map { it to "$it min" }, selected = minutes, onSelect = onChange) }
    }
}

/**
 * La vigilancia tras lo explícito: si aparece contenido explícito es probable que sea un momento de impulso, así que durante un tiempo se captura más seguido
 * lo que puede ser un riesgo. Vigilar más es libre; vigilar menos pasa por el compañero, el modo estricto o las aprobaciones.
 */
@Composable
private fun VigilanceGroups(settings: VigilanceSettings, onChange: (VigilanceSettings) -> Unit) {
    GroupStack {
        FgGroup(
            footer = stringResource(R.string.images_vigilance_footer),
        ) {
            FgSwitchRow(stringResource(R.string.images_vigilance_switch), settings.enabled, { onChange(settings.copy(enabled = it)) }, subtitle = stringResource(R.string.images_vigilance_switch_hint))
        }
        if (settings.enabled) {
            FgGroup(header = stringResource(R.string.images_vigilance_duration)) {
                FgCell { ChipChoices(options = VigilanceSettings.OPTIONS_MINUTES.map { it to "$it min" }, selected = settings.minutes, onSelect = { onChange(settings.copy(minutes = it)) }) }
            }
            FgGroup(header = stringResource(R.string.images_vigilance_intensity)) {
                FgCell {
                    ChipChoices(
                        options = listOf(1 to stringResource(R.string.images_intensity_soft), 2 to stringResource(R.string.images_intensity_medium), 3 to stringResource(R.string.images_intensity_high)),
                        selected = settings.intensity,
                        onSelect = { onChange(settings.copy(intensity = it)) },
                    )
                }
            }
            FgGroup(header = stringResource(R.string.images_scope_header)) {
                FgCell {
                    ChipChoices(
                        options = listOf(VigilanceScope.RISKY to stringResource(R.string.images_scope_risky), VigilanceScope.ALL to stringResource(R.string.images_scope_all)),
                        selected = settings.scope,
                        onSelect = { onChange(settings.copy(scope = it)) },
                    )
                }
            }
            FgGroup {
                FgSwitchRow(stringResource(R.string.images_after_suggestive), settings.afterSuggestive, { onChange(settings.copy(afterSuggestive = it)) }, subtitle = stringResource(R.string.images_after_suggestive_hint))
            }
        }
    }
}

/**
 * El modo dinámico: la detección se adapta a cómo se comporta el usuario. Cuantas más veces se bloquea algo explícito en el periodo, más sube el nivel de alerta
 * (se captura más seguido, el enfriamiento dura más y la sensibilidad sube); sin incidentes, baja solo. Adaptar más es libre; adaptar menos pasa por el compañero,
 * el modo estricto o las aprobaciones.
 */
@Composable
private fun AdaptiveGroups(settings: AdaptiveSettings, onChange: (AdaptiveSettings) -> Unit) {
    GroupStack {
        FgGroup(
            footer = stringResource(R.string.images_adaptive_footer),
        ) {
            FgSwitchRow(stringResource(R.string.images_adaptive_switch), settings.enabled, { onChange(settings.copy(enabled = it)) }, subtitle = stringResource(R.string.images_adaptive_switch_hint))
        }
        if (settings.enabled) {
            FgGroup(header = stringResource(R.string.images_adaptive_window)) {
                FgCell {
                    ChipChoices(
                        options = AdaptiveSettings.OPTIONS_HOURS.map { it to if (it < 24) "$it h" else pluralStringResource(R.plurals.images_days, it / 24, it / 24) },
                        selected = settings.windowHours,
                        onSelect = { onChange(settings.copy(windowHours = it)) },
                    )
                }
            }
            FgGroup(header = stringResource(R.string.images_adaptive_max)) {
                FgCell {
                    ChipChoices(
                        options = (1..AdaptiveSettings.MAX_LEVEL).map { it to stringResource(R.string.images_level, it) },
                        selected = settings.maxLevel,
                        onSelect = { onChange(settings.copy(maxLevel = it)) },
                    )
                }
            }
        }
    }
}
