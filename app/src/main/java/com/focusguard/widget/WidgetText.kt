package com.focusguard.widget

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.decision.WidgetStatus
import com.focusguard.ui.Days
import com.focusguard.ui.formatLocal
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** Los textos de los widgets, aparte para probarlos sin un teléfono. */
internal object WidgetText {
    private const val MAX_TITLES = 2

    fun title(res: Resources, status: WidgetStatus): String {
        val lock = status.lock
        return when {
            lock != null -> lock.title
            status.activeCount == 0 -> res.getString(R.string.widget_nothing_blocked)
            else -> res.getQuantityString(R.plurals.widget_active_profiles, status.activeCount, status.activeCount)
        }
    }

    /** Hasta qué hora dura el bloqueo sin salida; el resto de líneas se arman en [detail]. */
    fun lockUntil(res: Resources, lock: WidgetStatus.Lock, zone: ZoneId): String =
        res.getString(R.string.widget_until, formatLocal(lock.until, zone = zone))

    /**
     * Lo que queda del bloqueo sin salida, en minutos redondeados hacia arriba. **Nunca negativo**: es un texto fijo, no un cronómetro. El cronómetro de
     * cuenta atrás de un widget sigue contando por debajo de cero si el repintado llega tarde (la alarma es aproximada), y se veía «-0:12».
     */
    fun lockRemaining(res: Resources, lock: WidgetStatus.Lock, now: Instant): String {
        val seconds = Duration.between(now, lock.until).seconds
        if (seconds <= 0) return res.getString(R.string.widget_ending)
        val minutes = ((seconds + 59) / 60).toInt()
        return if (minutes >= 60) "${minutes / 60} h ${minutes % 60} min" else "$minutes min"
    }

    fun detail(res: Resources, status: WidgetStatus, now: Instant, zone: ZoneId): String {
        if (status.lock != null) return res.getString(R.string.widget_all_blocked)
        val lines = buildList {
            if (status.activeCount > 0) add(res.getString(R.string.widget_active_titles, names(res, status.activeTitles)))
            status.nextStart?.let { add(res.getString(R.string.widget_next, it.title, whenWord(res, it.at, now, zone))) }
        }
        return lines.joinToString("\n").ifEmpty { res.getString(R.string.widget_no_schedule) }
    }

    /** Lo que lee el lector de pantalla de cada día: el círculo solo se ve. */
    fun dayDescription(res: Resources, day: DayOfWeek, active: Boolean, today: Boolean): String {
        val name = if (today) res.getString(R.string.widget_day_is_today, Days.word(day)) else Days.word(day)
        return res.getString(if (active) R.string.widget_day_scheduled else R.string.widget_day_unscheduled, name)
    }

    private fun names(res: Resources, titles: List<String>): String {
        val shown = titles.take(MAX_TITLES).joinToString(", ")
        val more = titles.size - MAX_TITLES
        return if (more > 0) res.getQuantityString(R.plurals.widget_more_titles, more, shown, more) else shown
    }

    /** «hoy 20:00», «mañana 08:00» o «lun 08:00». */
    fun whenWord(res: Resources, at: Instant, now: Instant, zone: ZoneId): String {
        val day = at.atZone(zone).toLocalDate()
        val today = now.atZone(zone).toLocalDate()
        val time = formatLocal(at, zone = zone)
        return when (day) {
            today -> res.getString(R.string.widget_today, time)
            today.plusDays(1) -> res.getString(R.string.widget_tomorrow, time)
            else -> "${Days.short(day.dayOfWeek)} $time"
        }
    }
}
