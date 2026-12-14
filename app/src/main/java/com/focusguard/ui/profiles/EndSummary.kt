package com.focusguard.ui.profiles

import com.focusguard.R
import android.content.res.Resources
import com.focusguard.model.EndPolicy
import com.focusguard.model.Profile
import com.focusguard.ui.formatLocal
import java.time.Instant
import java.time.ZoneId

/** Cómo se puede terminar un Bloquear ya, en una línea para Inicio; null si es lo de siempre (con «Terminar», cuando se quiera). */
internal fun endSummary(res: Resources, profile: Profile, now: Instant, zone: ZoneId = ZoneId.systemDefault()): String? = when (profile.endPolicy) {
    EndPolicy.ANYTIME -> null
    EndPolicy.TIME_ONLY -> res.getString(R.string.end_summary_time)
    EndPolicy.CONDITIONS -> {
        val ends = profile.endConditions
        val reads = buildList {
            if (ends.place != null) add(res.getString(R.string.end_summary_place))
            if (ends.charging) add(res.getString(R.string.end_summary_charger))
            if (ends.wifiNames.isNotEmpty()) add(if (ends.wifiNames.size == 1) res.getString(R.string.end_summary_wifi_one, ends.wifiNames.first()) else res.getQuantityString(R.plurals.end_summary_wifi_many, ends.wifiNames.size, ends.wifiNames.size))
            if (ends.bluetoothNames.isNotEmpty()) add(if (ends.bluetoothNames.size == 1) res.getString(R.string.end_summary_bluetooth_one, ends.bluetoothNames.first()) else res.getQuantityString(R.plurals.end_summary_bluetooth_many, ends.bluetoothNames.size, ends.bluetoothNames.size))
        }
        val wait = ends.waitUntil?.let { until ->
            if (now.isBefore(until)) res.getString(R.string.end_summary_ask_at, formatLocal(until, zone = zone)) else res.getString(R.string.end_summary_ask_now)
        }
        when {
            reads.isEmpty() && wait != null -> wait.replaceFirstChar { it.uppercase() }
            wait == null -> res.getString(R.string.end_summary_early, joinOr(res, reads))
            else -> res.getString(R.string.end_summary_early_wait, joinOr(res, reads), wait)
        }
    }
}

private fun joinOr(res: Resources, items: List<String>): String =
    if (items.size <= 1) items.joinToString() else items.dropLast(1).joinToString(", ") + res.getString(R.string.profile_join_or) + items.last()
