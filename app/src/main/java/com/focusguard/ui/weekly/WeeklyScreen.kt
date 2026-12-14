package com.focusguard.ui.weekly

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.focusguard.decision.DayFigures
import com.focusguard.ui.Days
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.stats.InsightsText

@Composable
fun WeeklyScreen(viewModel: WeeklyViewModel, onBack: () -> Unit, onOpenPermissions: () -> Unit) {
    LaunchedEffect(Unit) { viewModel.load() }
    WeeklyContent(viewModel.ui, onOpenPermissions, onBack = onBack)
}

@Composable
internal fun WeeklyContent(ui: WeeklyUi, onOpenPermissions: () -> Unit, modifier: Modifier = Modifier, onBack: () -> Unit = {}) {
    val res = LocalContext.current.resources
    FgScreen(stringResource(R.string.progress_weekly), modifier, onBack = onBack) {
        val report = ui.report
        if (report == null && ui.loaded) {
            item {
                FgGroup(header = stringResource(R.string.stats_no_usage_access), footer = stringResource(R.string.weekly_grant)) {
                    FgActionRow(stringResource(R.string.perm_grant), onOpenPermissions)
                }
            }
        }
        if (report != null) {
            item {
                FgHero(
                    title = stringResource(R.string.weekly_daily),
                    number = InsightsText.minutes(report.thisWeek.averageUsageMs),
                    body = InsightsText.change(res, report.usageChange, stringResource(R.string.stats_than_last_week)),
                    pill = stringResource(R.string.weekly_total, InsightsText.minutes(report.thisWeek.usageMs)),
                )
            }
            item {
                FgGroup(header = stringResource(R.string.weekly_screen)) {
                    FgRow(stringResource(R.string.stats_unlocks), value = stringResource(R.string.weekly_before, report.thisWeek.unlocks, report.lastWeek.unlocks))
                    FgRow(stringResource(R.string.weekly_blocks), value = stringResource(R.string.weekly_before, report.thisWeek.blocks, report.lastWeek.blocks))
                }
            }
            if (report.bestDay != null && report.worstDay != null && report.bestDay != report.worstDay) {
                item {
                    FgGroup(header = stringResource(R.string.weekly_days)) {
                        FgRow(stringResource(R.string.weekly_least), value = dayText(report.bestDay!!))
                        FgRow(stringResource(R.string.weekly_most), value = dayText(report.worstDay!!))
                    }
                }
            }
        }
        if (ui.loaded) item {
            FgGroup(header = stringResource(R.string.weekly_streak_urges)) {
                FgRow(stringResource(R.string.weekly_streak), value = pluralStringResource(R.plurals.weekly_of_seven, ui.streakDays, ui.streakDays))
                FgRow(stringResource(R.string.weekly_passed), value = ui.urgesPassed.toString())
                FgRow(stringResource(R.string.weekly_gave_in), value = ui.urgesGaveIn.toString())
            }
        }
        if (ui.loaded) item { FgNote(stringResource(R.string.weekly_note)) }
    }
}

private fun dayText(day: DayFigures) = "${Days.word(day.day.dayOfWeek)} ${day.day.dayOfMonth}: ${InsightsText.minutes(day.usageMs)}"
