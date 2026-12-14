package com.focusguard.ui

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.decision.ApprovalSubject
import com.focusguard.decision.Approvals
import com.focusguard.decision.AssessmentBand
import com.focusguard.decision.AssessmentChange
import com.focusguard.decision.BreathPhase
import com.focusguard.decision.BreathingPatterns
import com.focusguard.decision.EndRules
import com.focusguard.decision.ImageSensitivity
import com.focusguard.decision.LimitStatus
import com.focusguard.decision.OnboardingGoal
import com.focusguard.decision.OnboardingWhen
import com.focusguard.decision.ProfileLocks
import com.focusguard.decision.Recovery
import com.focusguard.decision.RedirectAddress
import com.focusguard.decision.TimeRanges
import com.focusguard.decision.UrgeTrigger
import com.focusguard.model.AppCategory
import com.focusguard.model.GuardTargets
import com.focusguard.model.LimitKind
import com.focusguard.model.LockPalettes
import com.focusguard.model.StrictProtection

/*
 * El texto de lo que deciden los módulos puros (`core-model`, `core-decision`): ellos devuelven claves y aquí se ponen
 * las palabras del idioma del teléfono.
 */

internal fun Resources.list(id: Int): List<String> = getStringArray(id).toList()

/** De qué trata una solicitud de aprobación, para enseñarlo en el teléfono. */
internal fun approvalText(res: Resources, actionKey: String): String = when (Approvals.subject(actionKey)) {
    ApprovalSubject.ADULT_OFF -> res.getString(R.string.subject_adult_off)
    ApprovalSubject.APPROVAL_MODE -> res.getString(R.string.subject_approval_mode)
    ApprovalSubject.DAY_START -> res.getString(R.string.subject_day_start)
    ApprovalSubject.NEW_APPS -> res.getString(R.string.subject_new_apps)
    ApprovalSubject.EMBEDDED_BROWSERS -> res.getString(R.string.subject_embedded_browsers)
    ApprovalSubject.IGNORED_APPS -> res.getString(R.string.subject_ignored_apps)
    ApprovalSubject.IGNORED_IN_PANIC -> res.getString(R.string.subject_ignored_in_panic)
    ApprovalSubject.UNSUPPORTED_BROWSERS -> res.getString(R.string.subject_unsupported_browsers)
    ApprovalSubject.FOLD_FLOATING -> res.getString(R.string.subject_fold_floating)
    ApprovalSubject.SAFE_SEARCH_OFF -> res.getString(R.string.subject_safe_search_off)
    ApprovalSubject.DNS_OFF -> res.getString(R.string.subject_dns_off)
    ApprovalSubject.DNS_EXCLUDE -> res.getString(R.string.subject_dns_exclude)
    ApprovalSubject.ADULT_ALLOW -> res.getString(R.string.subject_adult_allow)
    ApprovalSubject.URGE_SHARING_OFF -> res.getString(R.string.subject_urge_sharing_off)
    ApprovalSubject.PARENTAL_OFF -> res.getString(R.string.subject_parental_off)
    ApprovalSubject.LAUNCHER_ICON -> res.getString(R.string.subject_launcher_icon)
    ApprovalSubject.STREAK_RESTORE -> res.getString(R.string.subject_streak_restore)
    ApprovalSubject.SERVER_CHANGE -> res.getString(R.string.subject_server_change)
    ApprovalSubject.ADULT_WORD_REMOVE -> res.getString(R.string.subject_adult_word_remove)
    ApprovalSubject.PARTNER_PANEL -> res.getString(R.string.subject_partner_panel)
    ApprovalSubject.PARTNER_NOTICES_OFF -> res.getString(R.string.subject_partner_notices_off)
    ApprovalSubject.PROFILE_UNLOCK -> res.getString(R.string.subject_profile_unlock)
    ApprovalSubject.ADMIN_OFF -> res.getString(R.string.subject_admin_off)
    ApprovalSubject.ADULT_TEXT_EXEMPT -> res.getString(R.string.subject_adult_text_exempt)
    ApprovalSubject.IMAGE_ADAPTIVE -> res.getString(R.string.subject_image_adaptive)
    ApprovalSubject.IMAGE_VIGILANCE -> res.getString(R.string.subject_image_vigilance)
    ApprovalSubject.IMAGE_PROBE_OFF -> res.getString(R.string.subject_image_probe_off)
    ApprovalSubject.IMAGE_PRIVATE_OFF -> res.getString(R.string.subject_image_private_off)
    ApprovalSubject.IMAGE_SENSITIVITY -> res.getString(R.string.subject_image_sensitivity)
    ApprovalSubject.SIGN_OUT -> res.getString(R.string.subject_sign_out)
    ApprovalSubject.STRICT_PAUSE -> res.getString(R.string.subject_strict_pause, Approvals.pauseMinutes(actionKey))
    ApprovalSubject.STRICT_OFF -> res.getString(R.string.subject_strict_off)
    ApprovalSubject.PROFILE_OFF -> res.getString(R.string.subject_profile_off)
    ApprovalSubject.PROFILE_DELETE -> res.getString(R.string.subject_profile_delete)
    ApprovalSubject.PROFILE_EDIT -> res.getString(R.string.subject_profile_edit)
    ApprovalSubject.PROFILE_PAUSE -> res.getString(R.string.subject_profile_pause)
    ApprovalSubject.SESSION_END -> res.getString(R.string.subject_session_end)
    ApprovalSubject.GENERIC -> res.getString(R.string.subject_generic)
}

internal fun bandLabel(res: Resources, band: AssessmentBand): String = res.getString(
    when (band) {
        AssessmentBand.LOW -> R.string.band_low
        AssessmentBand.MODERATE -> R.string.band_moderate
        AssessmentBand.HIGH -> R.string.band_high
        AssessmentBand.VERY_HIGH -> R.string.band_very_high
    },
)

internal fun bandAdvice(res: Resources, band: AssessmentBand): String = res.getString(
    when (band) {
        AssessmentBand.LOW -> R.string.band_low_advice
        AssessmentBand.MODERATE -> R.string.band_moderate_advice
        AssessmentBand.HIGH -> R.string.band_high_advice
        AssessmentBand.VERY_HIGH -> R.string.band_very_high_advice
    },
)

internal fun comparisonText(res: Resources, change: AssessmentChange): String = when (change.trend) {
    AssessmentChange.Trend.BETTER -> res.getQuantityString(R.plurals.assessment_better, change.points, change.points)
    AssessmentChange.Trend.WORSE -> res.getQuantityString(R.plurals.assessment_worse, change.points, change.points)
    AssessmentChange.Trend.SAME -> res.getString(R.string.assessment_same)
}

/** Texto corto del límite, para la notificación. */
internal fun limitStatusText(res: Resources, status: LimitStatus): String = with(status) {
    when (kind) {
        LimitKind.TIME ->
            if (exhausted) res.getString(R.string.limit_time_exhausted, used, amount) else res.getString(R.string.limit_time_used, used, amount, left)
        LimitKind.OPENS -> when {
            exhausted -> res.getString(R.string.limit_opens_exhausted, used, amount)
            left == 0 -> res.getString(R.string.limit_opens_last, used, amount)
            else -> res.getString(R.string.limit_opens_used, used, amount, left)
        }
        LimitKind.CONTINUOUS ->
            if (exhausted) res.getString(R.string.limit_continuous_exhausted, used) else res.getString(R.string.limit_continuous_used, used, amount, left)
    }
}

internal fun lockInvalidText(res: Resources, reason: ProfileLocks.Invalid): String = res.getString(
    when (reason) {
        ProfileLocks.Invalid.NO_METHOD -> R.string.lock_invalid_no_method
        ProfileLocks.Invalid.FOLLOW_SCHEDULE -> R.string.lock_invalid_follow_schedule
    },
)

internal fun redirectRejectionText(res: Resources, rejection: RedirectAddress.Rejection): String = res.getString(
    when (rejection) {
        RedirectAddress.Rejection.ADULT -> R.string.redirect_rejected_adult
        RedirectAddress.Rejection.IN_PROFILE -> R.string.redirect_rejected_profile
    },
)

/** El aviso de que una salida elegida ya se cumple. */
internal fun alreadyMetText(res: Resources, met: List<EndRules.Met>): String {
    val names = met.map {
        res.getString(
            when (it) {
                EndRules.Met.CHARGER -> R.string.end_met_charger
                EndRules.Met.PLACE -> R.string.end_met_place
                EndRules.Met.WIFI -> R.string.end_met_wifi
                EndRules.Met.BLUETOOTH -> R.string.end_met_bluetooth
            },
        )
    }
    return res.getString(R.string.end_already_met, names.joinToString(res.getString(R.string.end_met_joiner)))
}

/** «De 23:00 a 07:00 · 8 h · sigue al día siguiente». */
internal fun timeRangeText(res: Resources, startMinute: Int, endMinute: Int): String = res.getString(
    if (TimeRanges.crossesMidnight(startMinute, endMinute)) R.string.time_range_overnight else R.string.time_range,
    formatMinutes(startMinute),
    formatMinutes(endMinute),
    formatAmountOfTime(TimeRanges.lengthMinutes(startMinute, endMinute).toLong()),
)

internal fun whenLabel(res: Resources, option: OnboardingWhen): String = res.getString(
    when (option) {
        OnboardingWhen.ALWAYS -> R.string.onboarding_when_always
        OnboardingWhen.WORK_HOURS -> R.string.onboarding_when_work
        OnboardingWhen.EVENINGS -> R.string.onboarding_when_evenings
        OnboardingWhen.NIGHT -> R.string.onboarding_when_night
    },
)

internal fun whenHint(res: Resources, option: OnboardingWhen): String = res.getString(
    when (option) {
        OnboardingWhen.ALWAYS -> R.string.onboarding_when_always_hint
        OnboardingWhen.WORK_HOURS -> R.string.onboarding_when_work_hint
        OnboardingWhen.EVENINGS -> R.string.onboarding_when_evenings_hint
        OnboardingWhen.NIGHT -> R.string.onboarding_when_night_hint
    },
)

internal fun goalLabel(res: Resources, goal: OnboardingGoal): String = res.getString(
    when (goal) {
        OnboardingGoal.REDUCE_SOCIAL -> R.string.onboarding_goal_social
        OnboardingGoal.FOCUS -> R.string.onboarding_goal_focus
        OnboardingGoal.SLEEP -> R.string.onboarding_goal_sleep
        OnboardingGoal.ADULT -> R.string.onboarding_goal_adult
        OnboardingGoal.EVERYTHING -> R.string.onboarding_goal_everything
    },
)

internal fun goalHint(res: Resources, goal: OnboardingGoal): String = res.getString(
    when (goal) {
        OnboardingGoal.REDUCE_SOCIAL -> R.string.onboarding_goal_social_hint
        OnboardingGoal.FOCUS -> R.string.onboarding_goal_focus_hint
        OnboardingGoal.SLEEP -> R.string.onboarding_goal_sleep_hint
        OnboardingGoal.ADULT -> R.string.onboarding_goal_adult_hint
        OnboardingGoal.EVERYTHING -> R.string.onboarding_goal_everything_hint
    },
)

/** Nombre y descripción de cada plantilla de horario, por su id. */
internal val templateTexts: Map<String, Pair<Int, Int>> = mapOf(
    "back_to_school" to (R.string.template_back_to_school to R.string.template_back_to_school_desc),
    "black_friday" to (R.string.template_black_friday to R.string.template_black_friday_desc),
    "new_year" to (R.string.template_new_year to R.string.template_new_year_desc),
    "spring_renewal" to (R.string.template_spring_renewal to R.string.template_spring_renewal_desc),
    "summer_vacation" to (R.string.template_summer_vacation to R.string.template_summer_vacation_desc),
    "focus" to (R.string.template_focus to R.string.template_focus_desc),
    "app_limit" to (R.string.template_app_limit to R.string.template_app_limit_desc),
    "me_time" to (R.string.template_me_time to R.string.template_me_time_desc),
    "at_home" to (R.string.template_at_home to R.string.template_at_home_desc),
    "study" to (R.string.template_study to R.string.template_study_desc),
    "digital_detox" to (R.string.template_digital_detox to R.string.template_digital_detox_desc),
    "night_relax" to (R.string.template_night_relax to R.string.template_night_relax_desc),
    "mindful_morning" to (R.string.template_mindful_morning to R.string.template_mindful_morning_desc),
    "block_me" to (R.string.template_block_me to R.string.template_block_me_desc),
)

internal fun templateTitle(res: Resources, id: String): String = res.getString(templateTexts.getValue(id).first)

internal fun templateDescription(res: Resources, id: String): String = res.getString(templateTexts.getValue(id).second)

/** Nombre y descripción de cada ritmo de respiración, por su id. */
internal val breathingTexts: Map<String, Pair<Int, Int>> = mapOf(
    BreathingPatterns.CALM.id to (R.string.breath_calm to R.string.breath_calm_desc),
    BreathingPatterns.RELAX.id to (R.string.breath_relax to R.string.breath_relax_desc),
    BreathingPatterns.BOX.id to (R.string.breath_box to R.string.breath_box_desc),
    BreathingPatterns.COHERENT.id to (R.string.breath_soft to R.string.breath_soft_desc),
)

internal fun phaseLabel(res: Resources, phase: BreathPhase): String = res.getString(
    when (phase) {
        BreathPhase.INHALE -> R.string.breath_inhale
        BreathPhase.HOLD, BreathPhase.REST -> R.string.breath_hold
        BreathPhase.EXHALE -> R.string.breath_exhale
    },
)

/** Lo que se ve de un paso del programa de recuperación. */
internal data class RecoveryStepText(val title: String, val intro: String, val points: List<String>, val prompt: String?)

private class StepIds(val title: Int, val intro: Int, val points: Int, val prompt: Int? = null)

private val recoverySteps = mapOf(
    1 to StepIds(R.string.recovery_step1_title, R.string.recovery_step1_intro, R.array.recovery_step1_points),
    2 to StepIds(R.string.recovery_step2_title, R.string.recovery_step2_intro, R.array.recovery_step2_points),
    3 to StepIds(R.string.recovery_step3_title, R.string.recovery_step3_intro, R.array.recovery_step3_points),
    4 to StepIds(R.string.recovery_step4_title, R.string.recovery_step4_intro, R.array.recovery_step4_points, R.string.recovery_step4_prompt),
    5 to StepIds(R.string.recovery_step5_title, R.string.recovery_step5_intro, R.array.recovery_step5_points, R.string.recovery_step5_prompt),
    6 to StepIds(R.string.recovery_step6_title, R.string.recovery_step6_intro, R.array.recovery_step6_points, R.string.recovery_step6_prompt),
    7 to StepIds(R.string.recovery_step7_title, R.string.recovery_step7_intro, R.array.recovery_step7_points),
)

internal fun recoveryStepText(res: Resources, id: Int): RecoveryStepText = recoverySteps.getValue(id).let {
    RecoveryStepText(res.getString(it.title), res.getString(it.intro), res.list(it.points), it.prompt?.let(res::getString))
}

/** El momento de riesgo guardado ([Recovery.MOMENTS] son las claves), en el idioma del teléfono. */
internal fun momentLabel(res: Resources, moment: String): String =
    res.list(R.array.recovery_moments).getOrNull(Recovery.MOMENTS.indexOf(moment)) ?: moment

internal fun triggerLabel(res: Resources, trigger: UrgeTrigger): String = res.getString(
    when (trigger) {
        UrgeTrigger.BOREDOM -> R.string.trigger_boredom
        UrgeTrigger.STRESS -> R.string.trigger_stress
        UrgeTrigger.LONELINESS -> R.string.trigger_loneliness
        UrgeTrigger.TIREDNESS -> R.string.trigger_tiredness
        UrgeTrigger.ANXIETY -> R.string.trigger_anxiety
        UrgeTrigger.OTHER -> R.string.trigger_other
    },
)

internal fun sensitivityLabel(res: Resources, level: Int): String = res.getString(
    when (ImageSensitivity.clamp(level)) {
        1 -> R.string.sensitivity_1
        2 -> R.string.sensitivity_2
        3 -> R.string.sensitivity_3
        4 -> R.string.sensitivity_4
        else -> R.string.sensitivity_5
    },
)

internal fun categoryLabel(res: Resources, category: AppCategory): String = res.getString(
    when (category) {
        AppCategory.SOCIAL -> R.string.category_social
        AppCategory.VIDEO -> R.string.category_video
        AppCategory.COMMUNICATION -> R.string.category_communication
        AppCategory.SHOPPING -> R.string.category_shopping
        AppCategory.MUSIC -> R.string.category_music
        AppCategory.PHOTO -> R.string.category_photo
        AppCategory.GAMES -> R.string.category_games
        AppCategory.NEWS -> R.string.category_news
        AppCategory.DATING -> R.string.category_dating
        AppCategory.TRAVEL -> R.string.category_travel
        AppCategory.EDUCATION -> R.string.category_education
    },
)

/** Nombre de cada color de la pantalla de bloqueo, por su id. */
internal val paletteTexts: Map<String, Int> = mapOf(
    LockPalettes.DEFAULT_ID to R.string.palette_guard,
    "night" to R.string.palette_night,
    "forest" to R.string.palette_forest,
    "wine" to R.string.palette_wine,
    "graphite" to R.string.palette_graphite,
    "sand" to R.string.palette_sand,
    "sky" to R.string.palette_sky,
)

/**
 * El nombre de una pantalla cerrada. El [target] es la clave que se guarda en el historial y se compara, así que no cambia:
 * solo se traduce al enseñarlo. Lo que no es una pantalla (una app, una web) vuelve igual.
 */
internal fun targetName(res: Resources, target: String): String {
    val id = when (target) {
        // La clave que apunta el servicio al cerrar los ajustes de fecha y hora.
        "fecha y hora" -> R.string.screen_date_time
        GuardTargets.UNINSTALL -> R.string.screen_uninstall
        GuardTargets.ADMIN -> R.string.screen_admin
        GuardTargets.ACCESSIBILITY -> R.string.screen_accessibility
        else -> when (StrictProtection.entries.firstOrNull { it.screenName == target }) {
            StrictProtection.EDIT_LOCK, StrictProtection.SETTINGS_GUARD -> R.string.screen_settings
            StrictProtection.RECENTS -> R.string.screen_recents
            StrictProtection.SPLIT_SCREEN -> R.string.screen_split
            StrictProtection.POWER_MENU -> R.string.screen_power
            StrictProtection.NOTIFICATION_SHADE -> R.string.screen_shade
            StrictProtection.PURCHASE_DIALOGS -> R.string.screen_purchases
            StrictProtection.TASK_MANAGER -> R.string.screen_tasks
            StrictProtection.BATTERY_SAVER -> R.string.screen_battery
            null -> return target
        }
    }
    return res.getString(id)
}
