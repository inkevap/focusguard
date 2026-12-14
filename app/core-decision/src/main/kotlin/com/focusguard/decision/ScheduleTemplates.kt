package com.focusguard.decision

import com.focusguard.model.LimitKind
import com.focusguard.model.LimitPeriod
import com.focusguard.model.Profile
import com.focusguard.model.ScheduleInterval
import com.focusguard.model.UsageLimit
import java.time.DayOfWeek

/** Punto de partida para un perfil: el horario y, a veces, un límite. Las apps y webs las elige el usuario; el nombre lo pone la pantalla según [id]. */
data class ScheduleTemplate(
    val id: String,
    val emoji: String,
    val intervals: List<ScheduleInterval> = emptyList(),
    val limit: UsageLimit? = null,
) {
    /** Aplica la plantilla a [base] sin tocar sus apps, webs ni modo. */
    fun applyTo(base: Profile, title: String): Profile =
        base.copy(title = title, emoji = emoji, intervals = intervals, limit = limit)
}

/** Las 13 plantillas de horario (E14). */
object ScheduleTemplates {

    private val weekdays = DayOfWeek.entries.take(5)
    private val weekend = DayOfWeek.entries.drop(5)
    private val everyDay = DayOfWeek.entries
    private val friday = listOf(DayOfWeek.FRIDAY)

    /** Si [toHour] es menor o igual que [fromHour], el tramo cruza la medianoche. */
    private fun at(days: List<DayOfWeek>, fromHour: Int, toHour: Int) =
        days.map { ScheduleInterval(it, fromHour * 60, toHour * 60) }

    val all: List<ScheduleTemplate> = listOf(
        ScheduleTemplate("back_to_school", "🎒", at(weekdays, 8, 15)),
        ScheduleTemplate("black_friday", "🛍️", at(friday, 0, 24)),
        ScheduleTemplate("new_year", "🎆", limit = UsageLimit(LimitKind.TIME, 60, LimitPeriod.DAILY)),
        ScheduleTemplate("spring_renewal", "🌱", at(weekend, 9, 13)),
        ScheduleTemplate("summer_vacation", "🏖️", at(everyDay, 10, 14)),
        ScheduleTemplate("focus", "🎯", at(weekdays, 9, 13) + at(weekdays, 15, 18)),
        ScheduleTemplate("app_limit", "⏱️", limit = UsageLimit(LimitKind.TIME, 30, LimitPeriod.DAILY)),
        ScheduleTemplate("me_time", "🧘", at(everyDay, 20, 22)),
        ScheduleTemplate("at_home", "🏠", at(weekdays, 18, 22)),
        ScheduleTemplate("study", "📚", at(weekdays, 16, 20)),
        ScheduleTemplate("digital_detox", "🌿", at(weekend, 0, 24)),
        ScheduleTemplate("night_relax", "🌙", at(everyDay, 22, 7)),
        ScheduleTemplate("mindful_morning", "☀️", at(everyDay, 6, 9)),
    )

    init {
        require(all.map { it.id }.toSet().size == all.size) { "plantillas con identificador repetido" }
    }
}
