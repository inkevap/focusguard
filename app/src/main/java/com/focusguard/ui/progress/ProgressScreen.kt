package com.focusguard.ui.progress

import com.focusguard.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.Streaks
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.streak.StreakText
import com.focusguard.ui.streak.StreakViewModel

/** La pestaña Progreso: la racha arriba y, debajo, cómo vas y las herramientas para aguantar. */
@Composable
fun ProgressScreen(
    streakViewModel: StreakViewModel,
    onStreak: () -> Unit,
    onStats: () -> Unit,
    onWeekly: () -> Unit,
    onUrgeReport: () -> Unit,
    onJournal: () -> Unit,
    onRecovery: () -> Unit,
    onAssessment: () -> Unit,
    onHabits: () -> Unit,
) {
    val records by streakViewModel.records.collectAsStateWithLifecycle()
    val config by streakViewModel.config.collectAsStateWithLifecycle()
    val today = remember(records) { streakViewModel.today() }
    val streak = remember(records, config, today) { Streaks.current(records, today, config) }
    ProgressContent(streak, onStreak, onStats, onWeekly, onUrgeReport, onJournal, onRecovery, onAssessment, onHabits)
}

@Composable
internal fun ProgressContent(
    streak: Int,
    onStreak: () -> Unit,
    onStats: () -> Unit,
    onWeekly: () -> Unit,
    onUrgeReport: () -> Unit,
    onJournal: () -> Unit,
    onRecovery: () -> Unit,
    onAssessment: () -> Unit,
    onHabits: () -> Unit,
) {
    val res = LocalContext.current.resources
    val scheme = MaterialTheme.colorScheme
    FgScreen(stringResource(R.string.nav_progress), large = true) {
        item {
            FgHero(
                pluralStringResource(R.plurals.progress_streak, streak),
                number = streak.toString(),
                body = if (streak == 0) StreakText.achieveRule(res) else StreakText.nextMilestone(res, streak),
                onClick = onStreak,
            )
        }
        item {
            FgGroup(header = stringResource(R.string.progress_how)) {
                FgRow(stringResource(R.string.progress_stats), icon = FgIcons.Chart, onClick = onStats)
                FgRow(stringResource(R.string.progress_weekly), icon = FgIcons.Timer, iconColor = scheme.secondary, onClick = onWeekly)
                FgRow(stringResource(R.string.progress_urges), icon = FgIcons.Wind, iconColor = scheme.tertiary, onClick = onUrgeReport)
            }
        }
        item {
            FgGroup(header = stringResource(R.string.progress_tools)) {
                FgRow(stringResource(R.string.progress_journal), icon = FgIcons.Book, onClick = onJournal)
                FgRow(stringResource(R.string.progress_recovery), icon = FgIcons.Leaf, onClick = onRecovery)
                FgRow(stringResource(R.string.progress_test), icon = FgIcons.Check, iconColor = scheme.secondary, onClick = onAssessment)
                FgRow(stringResource(R.string.progress_habits), icon = FgIcons.Bell, iconColor = scheme.tertiary, onClick = onHabits)
            }
        }
    }
}
