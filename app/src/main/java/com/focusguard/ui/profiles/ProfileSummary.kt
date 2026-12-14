package com.focusguard.ui.profiles

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.model.BlockMode
import com.focusguard.model.ConditionMode
import com.focusguard.model.LimitKind
import com.focusguard.model.LimitPeriod
import com.focusguard.model.Profile
import com.focusguard.model.ScheduleInterval
import com.focusguard.model.UsageLimit
import com.focusguard.ui.Days
import com.focusguard.ui.formatAmountOfTime
import com.focusguard.ui.appLocale
import java.time.DayOfWeek

/** "Lun a vie", "Sáb, Dom" o "Todos los días". Rachas de tres o más días seguidos se abrevian. */
internal fun dayRangeLabel(res: Resources, days: Set<DayOfWeek>): String {
    if (days.size == 7) return res.getString(R.string.summary_every_day)
    val sorted = days.map { it.value }.sorted()
    val runs = mutableListOf<MutableList<Int>>()
    for (day in sorted) {
        if (runs.isNotEmpty() && runs.last().last() == day - 1) runs.last().add(day) else runs.add(mutableListOf(day))
    }
    return runs.joinToString(", ") { run ->
        if (run.size >= 3) {
            val last = Days.short(run.last())
            // En inglés los días van siempre con mayúscula.
            res.getString(R.string.summary_day_range, Days.short(run.first()), if (appLocale().language == "en") last else last.lowercase())
        }
        else run.joinToString(", ") { Days.short(it) }
    }
}

private fun time(minutes: Int) = "%d:%02d".format(minutes / 60 % 24, minutes % 60)

private fun hours(res: Resources, interval: ScheduleInterval): String =
    if (interval.startMinute == 0 && interval.endMinute == 24 * 60) res.getString(R.string.summary_all_day)
    else "${time(interval.startMinute)}–${time(interval.endMinute)}"

/** "Lun a vie · 9:00–17:00"; con muchos horarios distintos, solo cuántos hay. */
internal fun scheduleSummary(res: Resources, intervals: List<ScheduleInterval>): String {
    if (intervals.isEmpty()) return res.getString(R.string.summary_always)
    val groups = intervals.groupBy { it.startMinute to it.endMinute }
    if (groups.size > 2) return res.getString(R.string.summary_schedules, groups.size)
    return groups.values.joinToString(res.getString(R.string.summary_schedule_joiner)) { group ->
        "${dayRangeLabel(res, group.map { it.day }.toSet())} · ${hours(res, group.first())}"
    }
}

/** "Con la red Casa y cargando"; null si el perfil no usa Wi-Fi, Bluetooth, cargador ni lugar. */
internal fun conditionsSummary(res: Resources, profile: Profile): String? {
    val parts = buildList {
        if (profile.wifiNames.isNotEmpty()) {
            add(if (profile.wifiNames.size == 1) res.getString(R.string.summary_wifi_one, profile.wifiNames.first()) else res.getQuantityString(R.plurals.summary_wifi_many, profile.wifiNames.size, profile.wifiNames.size))
        }
        if (profile.bluetoothNames.isNotEmpty()) {
            add(if (profile.bluetoothNames.size == 1) res.getString(R.string.summary_bluetooth_one, profile.bluetoothNames.first()) else res.getQuantityString(R.plurals.summary_bluetooth_many, profile.bluetoothNames.size, profile.bluetoothNames.size))
        }
        if (profile.requireCharging) add(res.getString(R.string.summary_charging))
        profile.geofence?.let { add(res.getString(if (it.inverted) R.string.summary_outside else R.string.summary_inside)) }
    }
    if (parts.isEmpty()) return null
    val joiner = res.getString(if (profile.conditionMode == ConditionMode.ANY) R.string.profile_join_or else R.string.profile_join_and)
    return parts.joinToString(joiner).replaceFirstChar { it.uppercase() }
}

/** Qué hace el perfil, en una línea: "Bloquea 4 apps y 2 webs". */
internal fun contentSummary(res: Resources, profile: Profile): String {
    val verb = res.getString(if (profile.mode == BlockMode.BLOCK) R.string.summary_blocks else R.string.summary_allows)
    val parts = buildList {
        if (profile.apps.isNotEmpty()) add(res.getQuantityString(R.plurals.count_apps, profile.apps.size, profile.apps.size))
        if (profile.mode == BlockMode.BLOCK && profile.addNewAppsSince != null) add(res.getString(R.string.summary_new_apps))
        if (profile.webs.isNotEmpty()) add(res.getQuantityString(R.plurals.count_webs, profile.webs.size, profile.webs.size))
        if (profile.mode == BlockMode.BLOCK && profile.categories.isNotEmpty()) add(res.getQuantityString(R.plurals.count_categories, profile.categories.size, profile.categories.size))
        if (profile.subApps.isNotEmpty()) add(res.getQuantityString(R.plurals.count_sections, profile.subApps.size, profile.subApps.size))
    }
    return if (parts.isEmpty()) res.getString(R.string.summary_nothing, verb)
    else res.getString(R.string.summary_content, verb, parts.joinToString(res.getString(R.string.profile_join_and)))
}

/** "Límite: 1 h al día"; null si el perfil no tiene límite. */
internal fun limitSummary(res: Resources, limit: UsageLimit?): String? =
    limit?.let { res.getString(R.string.summary_limit, limitValue(res, it)) }

/** El límite sin el «Límite:» delante, para las filas que ya lo dicen en su título. */
internal fun limitValue(res: Resources, limit: UsageLimit): String {
    val period = res.getString(
        when (limit.period) {
            LimitPeriod.HOURLY -> R.string.summary_hourly
            LimitPeriod.DAILY -> R.string.summary_daily
            LimitPeriod.WEEKLY -> R.string.summary_weekly
        },
    )
    val each = if (limit.scope == com.focusguard.model.LimitScope.PER_TARGET) res.getString(R.string.summary_per_app) else ""
    return when (limit.kind) {
        LimitKind.TIME -> "${formatAmountOfTime(limit.amount.toLong())} $period$each"
        LimitKind.OPENS -> "${res.getQuantityString(R.plurals.count_opens, limit.amount, limit.amount)} $period$each"
        LimitKind.CONTINUOUS -> res.getString(R.string.summary_continuous, formatAmountOfTime(limit.amount.toLong()))
    }
}
