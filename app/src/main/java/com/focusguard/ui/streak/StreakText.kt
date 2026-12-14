package com.focusguard.ui.streak

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.decision.LossReason
import com.focusguard.decision.Streaks
import com.focusguard.ui.appLocale
import com.focusguard.ui.formatAmountOfTime
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

/** Los textos de la pantalla de racha, aparte para probarlos sin un teléfono. */
internal object StreakText {
    fun days(res: Resources, count: Int): String = res.getQuantityString(R.plurals.streak_days, count, count)

    fun lossReason(res: Resources, reason: LossReason): String = when (reason) {
        LossReason.TOO_LITTLE -> res.getString(R.string.streak_loss_too_little, hour())
        LossReason.LONG_PAUSE -> res.getString(R.string.streak_loss_long_pause, Streaks.MAX_PAUSE_MINUTES)
        LossReason.MANY_PAUSES -> res.getString(R.string.streak_loss_many_pauses, Streaks.MAX_PAUSES)
    }

    private fun hour() = formatAmountOfTime(Streaks.MIN_PROTECTED_MS / 60_000)

    /** Cuándo se logra un día. */
    fun achieveRule(res: Resources): String = res.getString(R.string.streak_achieve_rule, hour())

    /** Cuándo se logra un día y cuándo se pierde. */
    fun rules(res: Resources): String = res.getString(R.string.streak_rules, achieveRule(res), Streaks.MAX_PAUSE_MINUTES, Streaks.MAX_PAUSES)

    /** «27 de octubre». */
    fun date(res: Resources, day: LocalDate): String =
        DateTimeFormatter.ofPattern(res.getString(R.string.streak_date_pattern), appLocale()).format(day)

    private fun monthName(month: Month) = month.getDisplayName(TextStyle.FULL, appLocale())

    /** «octubre 2026». */
    fun monthTitle(month: YearMonth) = "${monthName(month.month)} ${month.year}"

    fun todayProgress(res: Resources, protectedMs: Long): String {
        val done = minOf(protectedMs, Streaks.MIN_PROTECTED_MS) / 60_000
        return res.getString(R.string.streak_today_progress, formatAmountOfTime(done), hour())
    }

    fun nextMilestone(res: Resources, current: Int): String {
        val next = Streaks.nextMilestone(current) ?: return res.getString(R.string.streak_all_milestones)
        val missing = next - current
        return res.getQuantityString(R.plurals.streak_next_milestone, missing, days(res, next), missing)
    }

    fun goalProgress(res: Resources, current: Int, goal: Int): String =
        res.getString(if (current >= goal) R.string.streak_goal_done else R.string.streak_goal, current, days(res, goal))
}
