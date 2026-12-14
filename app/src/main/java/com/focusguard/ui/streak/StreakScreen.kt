package com.focusguard.ui.streak

import androidx.annotation.StringRes
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.focusguard.ui.icons.FgIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.DayOutcome
import com.focusguard.decision.DayRecord
import com.focusguard.decision.StreakConfig
import com.focusguard.decision.StreakState
import com.focusguard.decision.Streaks
import com.focusguard.ui.Days
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.Hint
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.rememberTrustedNowMs
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Las subpantallas de la racha. */
private enum class StreakPage(@StringRes val title: Int) {
    GOAL(R.string.streak_goal_title),
    CALENDAR(R.string.streak_calendar),
}

@Composable
fun StreakScreen(viewModel: StreakViewModel, onBack: () -> Unit) {
    val records by viewModel.records.collectAsStateWithLifecycle()
    val config by viewModel.config.collectAsStateWithLifecycle()
    // El día cambia a medianoche (o al inicio del día elegido): se vuelve a mirar con el reloj de confianza.
    val nowMs = rememberTrustedNowMs(30_000L)
    val today = remember(nowMs) { viewModel.today() }
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    StreakContent(
        records = records, config = config, today = today,
        onGoal = viewModel::setGoal, onReset = viewModel::reset, onRestore = viewModel::restore,
        onBack = onBack, snackbar = snackbar,
    )
}

@Composable
internal fun StreakContent(
    records: Map<LocalDate, DayRecord>,
    config: StreakConfig,
    today: LocalDate,
    onGoal: (Int) -> Unit,
    onReset: () -> Unit,
    onRestore: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    snackbar: SnackbarHostState? = null,
) {
    val res = LocalContext.current.resources
    val state = remember(records, config, today) { Streaks.state(records, today, config) }
    val restorable = remember(records, config, today) { Streaks.restorable(records, today, config) }
    var page by rememberSaveable { mutableStateOf<StreakPage?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.home_streak), modifier, onBack = onBack, snackbar = snackbar) {
                item { CurrentHero(state) }
                item {
                    FgGroup(footer = StreakText.rules(res)) {
                        FgRow(stringResource(StreakPage.GOAL.title), value = if (config.goalDays > 0) stringResource(R.string.streak_goal_days, config.goalDays) else stringResource(R.string.streak_no_goal), onClick = { page = StreakPage.GOAL })
                        FgRow(stringResource(StreakPage.CALENDAR.title), value = StreakText.monthTitle(YearMonth.from(today)), onClick = { page = StreakPage.CALENDAR })
                    }
                }
                state.lastLoss?.let { loss ->
                    item {
                        FgGroup(
                            header = stringResource(R.string.streak_last_lost),
                            footer = restorable?.let {
                                stringResource(R.string.streak_restore_footer, StreakText.days(res, it.runBefore), Streaks.RESTORE_EVERY_DAYS, Streaks.RESTORE_WINDOW_DAYS)
                            },
                        ) {
                            FgRow(StreakText.date(res, loss.day), subtitle = "${StreakText.lossReason(res, loss.reason)}.")
                            restorable?.let { FgActionRow(stringResource(R.string.streak_restore, StreakText.date(res, it.day)), { onRestore(it.day) }) }
                        }
                    }
                }
                item {
                    FgGroup(footer = stringResource(R.string.streak_reset_footer)) {
                        FgActionRow(stringResource(R.string.streak_reset), { confirmReset = true }, danger = true)
                    }
                }
            }
        },
        sub = { p ->
            FgScreen(stringResource(p.title), modifier, onBack = { page = null }, snackbar = snackbar) {
                when (p) {
                    StreakPage.GOAL -> item { GoalGroup(state.current, config.goalDays, onGoal) }
                    StreakPage.CALENDAR -> item { CalendarGroup(records, config, today) }
                }
            }
        },
    )
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text(stringResource(R.string.streak_reset_title)) },
            text = { Text(stringResource(R.string.streak_reset_body)) },
            confirmButton = { TextButton(onClick = { confirmReset = false; onReset() }) { Text(stringResource(R.string.streak_reset_confirm)) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun CurrentHero(state: StreakState) {
    val res = LocalContext.current.resources
    val scheme = MaterialTheme.colorScheme
    // La racha va en el color de la brasa, como en Inicio.
    FgHero(
        title = stringResource(R.string.streak_days_in_row),
        number = state.current.toString(),
        body = stringResource(R.string.streak_best, StreakText.days(res, state.best), StreakText.nextMilestone(res, state.current)),
        container = scheme.tertiaryContainer,
        content = scheme.onTertiaryContainer,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = res.getString(R.string.streak_current, StreakText.days(res, state.current)) },
        extra = {
            when (val today = state.today) {
                DayOutcome.Achieved, DayOutcome.Forgiven -> Text(stringResource(R.string.streak_today_done), style = MaterialTheme.typography.bodyMedium)
                DayOutcome.InProgress -> {
                    Text(StreakText.todayProgress(res, state.todayProtectedMs), style = MaterialTheme.typography.bodyMedium)
                    FgProgress(
                        progress = { (state.todayProtectedMs.toFloat() / Streaks.MIN_PROTECTED_MS).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        color = scheme.tertiary,
                        trackColor = scheme.onTertiaryContainer.copy(alpha = 0.15f),
                    )
                }
                is DayOutcome.Lost -> Text(stringResource(R.string.streak_today_lost, StreakText.lossReason(res, today.reason)), style = MaterialTheme.typography.titleSmall)
                DayOutcome.NotCounted -> Text(stringResource(R.string.streak_no_data, StreakText.achieveRule(res)), style = MaterialTheme.typography.bodyMedium)
            }
        },
    )
}

@Composable
private fun GoalGroup(current: Int, goal: Int, onGoal: (Int) -> Unit) {
    val res = LocalContext.current.resources
    FgGroup {
        FgCell {
            val options = listOf(0 to stringResource(R.string.streak_no_goal)) + Streaks.GOAL_PRESETS.map { it to stringResource(R.string.streak_goal_days, it) }
            ChipChoices(options = options, selected = goal, onSelect = onGoal)
            if (goal > 0) {
                Text(StreakText.goalProgress(res, current, goal), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                FgProgress(progress = { (current.toFloat() / goal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CalendarGroup(records: Map<LocalDate, DayRecord>, config: StreakConfig, today: LocalDate) {
    val res = LocalContext.current.resources
    // Meses hacia atrás desde el de hoy: así el mes mostrado sigue a «hoy» sin volver a leer ni guardar fechas.
    var monthsBack by rememberSaveable { mutableIntStateOf(0) }
    val shown = YearMonth.from(today).minusMonths(monthsBack.toLong())
    val resolved = remember(records, config) { Streaks.resolve(records, config) }
    val earliest = resolved.startDay?.let { YearMonth.from(it) } ?: YearMonth.from(today)
    FgGroup {
        FgCell {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { monthsBack++ }, enabled = shown.isAfter(earliest)) {
                    Icon(FgIcons.ChevronLeft, contentDescription = stringResource(R.string.streak_prev_month))
                }
                Text(StreakText.monthTitle(shown), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                IconButton(onClick = { monthsBack-- }, enabled = monthsBack > 0) {
                    Icon(FgIcons.ChevronRight, contentDescription = stringResource(R.string.streak_next_month))
                }
            }
            Row(Modifier.fillMaxWidth()) {
                DayOfWeek.values().forEach { day ->
                    Text(Days.letter(day), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            val offset = shown.atDay(1).dayOfWeek.value - 1
            val cells = List(offset) { null } + (1..shown.lengthOfMonth()).map { shown.atDay(it) }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                            if (day != null) DayCell(day, Streaks.outcome(day, today, records, resolved), day == today)
                        }
                    }
                }
            }
            Hint(stringResource(R.string.streak_legend))
        }
    }
}

@Composable
private fun DayCell(day: LocalDate, outcome: DayOutcome, isToday: Boolean) {
    val res = LocalContext.current.resources
    val scheme = MaterialTheme.colorScheme
    val (background, content) = when (outcome) {
        DayOutcome.Achieved, DayOutcome.Forgiven -> scheme.primary to scheme.onPrimary
        is DayOutcome.Lost -> scheme.errorContainer to scheme.onErrorContainer
        DayOutcome.InProgress, DayOutcome.NotCounted -> Color.Transparent to scheme.onSurfaceVariant
    }
    val description = "${StreakText.date(res, day)}: " + when (outcome) {
        DayOutcome.Achieved -> "logrado"
        DayOutcome.Forgiven -> res.getString(R.string.streak_restored)
        is DayOutcome.Lost -> res.getString(R.string.streak_lost, StreakText.lossReason(res, outcome.reason))
        DayOutcome.InProgress -> res.getString(R.string.streak_in_progress)
        DayOutcome.NotCounted -> res.getString(R.string.streak_not_counted)
    } + if (isToday && outcome != DayOutcome.InProgress) res.getString(R.string.streak_today_suffix) else ""
    val modifier = Modifier.fillMaxSize().background(background, CircleShape).then(if (isToday) Modifier.border(2.dp, scheme.primary, CircleShape) else Modifier)
    Box(modifier.semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.labelMedium, color = content)
    }
}
