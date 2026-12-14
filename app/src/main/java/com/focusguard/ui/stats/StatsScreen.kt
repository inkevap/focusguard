package com.focusguard.ui.stats

import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.annotation.StringRes
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.focusguard.data.UsageOverview
import com.focusguard.ui.Days
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.formatAmountOfTime
import java.time.LocalDate

/** Las subpantallas de las estadísticas. */
private enum class StatsPage(@StringRes val title: Int) {
    BLOCKED(R.string.stats_top_blocked),
    USAGE(R.string.stats_phone_use),
    WEBS(R.string.stats_webs_day),
}

@Composable
fun StatsScreen(viewModel: StatsViewModel, onOpenPermissions: () -> Unit, onWeekly: () -> Unit, onBack: () -> Unit) {
    LaunchedEffect(Unit) { viewModel.load() }
    StatsContent(viewModel.state, onOpenPermissions, onDay = viewModel::selectDay, onWeekly = onWeekly, onBack = onBack)
}

@Composable
internal fun StatsContent(
    state: StatsState,
    onOpenPermissions: () -> Unit,
    onDay: (LocalDate) -> Unit = {},
    onWeekly: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val res = LocalContext.current.resources
    var page by rememberSaveable { mutableStateOf<StatsPage?>(null) }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = { StatsRoot(state, onOpenPermissions, onDay, onWeekly, onBack, onOpen = { page = it }) },
        sub = { p ->
            FgScreen(stringResource(p.title), onBack = { page = null }) {
                when (p) {
                    StatsPage.BLOCKED -> blockedItems(res, state)
                    StatsPage.USAGE -> usageItems(res, state, onDay)
                    StatsPage.WEBS -> websItems(res, state)
                }
            }
        },
    )
}

@Composable
private fun StatsRoot(
    state: StatsState,
    onOpenPermissions: () -> Unit,
    onDay: (LocalDate) -> Unit,
    onWeekly: () -> Unit,
    onBack: () -> Unit,
    onOpen: (StatsPage) -> Unit,
) {
    val res = LocalContext.current.resources
    val total = state.perDay.sumOf { it.second }
    FgScreen(stringResource(R.string.progress_stats), onBack = onBack) {
        state.overview?.let { overview ->
            item { OverviewHero(overview) }
            item {
                FgGroup {
                    FgRow(stringResource(R.string.stats_daily_average), value = InsightsText.minutes(overview.report.thisWeek.averageUsageMs), subtitle = InsightsText.change(res, overview.report.usageChange, stringResource(R.string.stats_than_last_week)))
                    FgRow(stringResource(R.string.stats_see_weekly), onClick = onWeekly)
                }
            }
        }

        item {
            FgGroup(header = stringResource(R.string.stats_last7)) {
                FgCell {
                    Text(if (total == 0) stringResource(R.string.stats_no_blocks) else pluralStringResource(R.plurals.blocks_count, total, total), style = MaterialTheme.typography.titleMedium)
                    val max = (state.perDay.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                    state.perDay.forEach { (day, count) -> DayBar(day, count, max) }
                }
            }
        }

        if (state.day != null) {
            item {
                FgGroup(header = stringResource(R.string.stats_day)) {
                    FgCell { ChipChoices(options = state.days.map { it to dayLabel(res, it, state.days.last()) }, selected = state.day, onSelect = onDay) }
                }
            }
        }

        item {
            FgGroup {
                FgRow(stringResource(R.string.stats_top_blocked), value = state.topBlocked.firstOrNull()?.label ?: stringResource(R.string.stats_nothing), onClick = { onOpen(StatsPage.BLOCKED) })
                if (state.usage.usageAvailable) {
                    FgRow(stringResource(R.string.stats_phone_use), value = state.usage.unlocks?.let { pluralStringResource(R.plurals.unlocks_count, it, it) }, onClick = { onOpen(StatsPage.USAGE) })
                } else {
                    FgRow(stringResource(R.string.stats_no_usage_access), subtitle = stringResource(R.string.stats_grant_usage))
                    FgActionRow(stringResource(R.string.perm_grant), onOpenPermissions)
                }
                state.usage.webs?.let { webs -> FgRow(stringResource(R.string.stats_webs), value = webs.size.toString(), onClick = { onOpen(StatsPage.WEBS) }) }
                state.usage.incognitoMinutes?.let { FgRow(stringResource(R.string.stats_incognito), value = formatAmountOfTime(it)) }
            }
        }
    }
}

@Composable
private fun OverviewHero(overview: UsageOverview) {
    val res = LocalContext.current.resources
    FgHero(
        title = stringResource(R.string.stats_today),
        number = InsightsText.minutes(overview.todayMs),
        body = InsightsText.change(res, overview.dayChange, stringResource(R.string.stats_than_yesterday_now)),
        pill = InsightsText.trend(res, overview.trend),
        modifier = Modifier.semantics(mergeDescendants = true) {},
    )
}

private fun androidx.compose.foundation.lazy.LazyListScope.blockedItems(res: Resources, state: StatsState) {
    item {
        FgGroup {
            if (state.topBlocked.isEmpty()) FgRow(stringResource(R.string.stats_nothing_days))
            state.topBlocked.forEach { FgRow(it.label, value = res.getQuantityString(R.plurals.times_count, it.count, it.count)) }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.usageItems(res: Resources, state: StatsState, onDay: (LocalDate) -> Unit) {
    if (state.day != null) {
        item { FgGroup { FgCell { ChipChoices(options = state.days.map { it to dayLabel(res, it, state.days.last()) }, selected = state.day, onSelect = onDay) } } }
    }
    item {
        FgGroup {
            state.usage.unlocks?.let { FgRow(stringResource(R.string.stats_unlocks), value = it.toString()) }
            state.usage.insight?.let { insight ->
                FgRow(stringResource(R.string.stats_longest_use), value = InsightsText.minutes(insight.longestUseMs))
                FgRow(stringResource(R.string.stats_longest_rest), value = InsightsText.minutes(insight.longestRestMs))
                FgRow(stringResource(R.string.stats_block_sessions), value = insight.blockSessions.toString())
            }
        }
    }
    item {
        FgGroup(header = stringResource(R.string.stats_apps)) {
            if (state.usage.topApps.isEmpty()) FgRow(stringResource(R.string.stats_no_use_day))
            state.usage.topApps.forEach { FgRow(it.label, value = "${formatAmountOfTime(it.minutes)} · ${res.getQuantityString(R.plurals.opens_count, it.opens, it.opens)}") }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.websItems(res: Resources, state: StatsState) {
    val webs = state.usage.webs.orEmpty()
    item {
        FgGroup {
            if (webs.isEmpty()) FgRow(stringResource(R.string.stats_no_webs_day))
            webs.forEach { FgRow(it.host, value = "${formatAmountOfTime(it.minutes)} · ${res.getQuantityString(R.plurals.visits_count, it.visits, it.visits)}") }
        }
    }
}

private fun dayLabel(res: Resources, day: LocalDate, today: LocalDate) = if (day == today) res.getString(R.string.stats_today_label) else Days.short(day.dayOfWeek)

@Composable
private fun DayBar(day: LocalDate, count: Int, max: Int) {
    val res = LocalContext.current.resources
    val name = Days.short(day.dayOfWeek)
    // La barra es visual; el lector de pantalla lee solo el resumen.
    Row(
        modifier = Modifier.padding(top = 4.dp).semantics(mergeDescendants = true) {
            contentDescription = "$name: ${res.getQuantityString(R.plurals.blocks_count, count, count)}"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(name, modifier = Modifier.widthIn(min = 40.dp).clearAndSetSemantics { }, style = MaterialTheme.typography.bodyMedium)
        FgProgress(progress = { count.toFloat() / max }, modifier = Modifier.weight(1f).clearAndSetSemantics { })
        Text("$count", modifier = Modifier.widthIn(min = 32.dp).clearAndSetSemantics { }, style = MaterialTheme.typography.bodyMedium)
    }
}
