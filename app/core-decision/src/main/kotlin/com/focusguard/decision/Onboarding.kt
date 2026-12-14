package com.focusguard.decision

import com.focusguard.model.AppCategory
import com.focusguard.model.Profile
import com.focusguard.model.ScheduleInterval
import java.time.DayOfWeek

/** Cuándo quiere el usuario que bloquee su primer perfil (O3). */
enum class OnboardingWhen { ALWAYS, WORK_HOURS, EVENINGS, NIGHT }

/** Lo que el usuario quiere conseguir (paso 2 del asistente): rellena de antemano qué cuidar y cuándo, y luego se ajusta. */
enum class OnboardingGoal(categories: List<AppCategory>, val whenToBlock: OnboardingWhen) {
    REDUCE_SOCIAL(listOf(AppCategory.SOCIAL, AppCategory.VIDEO), OnboardingWhen.EVENINGS),
    FOCUS(listOf(AppCategory.SOCIAL, AppCategory.VIDEO, AppCategory.GAMES, AppCategory.NEWS), OnboardingWhen.WORK_HOURS),
    SLEEP(listOf(AppCategory.SOCIAL, AppCategory.VIDEO, AppCategory.GAMES), OnboardingWhen.NIGHT),
    ADULT(emptyList(), OnboardingWhen.ALWAYS),
    EVERYTHING(Onboarding.SUGGESTED_CATEGORIES, OnboardingWhen.EVENINGS),
    ;

    val categoryIds: Set<String> = categories.mapTo(linkedSetOf()) { it.id }
}

/** Primer perfil a partir de dos preguntas: qué cuidar y cuándo. */
object Onboarding {

    /** Lo que más suele quitar el tiempo; el resto de categorías se elige después al editar el perfil. */
    val SUGGESTED_CATEGORIES = listOf(AppCategory.SOCIAL, AppCategory.VIDEO, AppCategory.GAMES, AppCategory.SHOPPING, AppCategory.NEWS)

    fun firstProfile(categories: Set<String>, whenToBlock: OnboardingWhen, title: String): Profile = Profile(
        id = 0,
        title = title,
        emoji = "🌱",
        categories = categories,
        intervals = when (whenToBlock) {
            OnboardingWhen.ALWAYS -> emptyList()
            OnboardingWhen.WORK_HOURS -> DayOfWeek.entries.take(5).map { ScheduleInterval(it, 9 * 60, 17 * 60) }
            OnboardingWhen.EVENINGS -> DayOfWeek.entries.map { ScheduleInterval(it, 18 * 60, 23 * 60) }
            OnboardingWhen.NIGHT -> ScheduleTemplates.all.first { it.id == "night_relax" }.intervals
        },
    )
}
