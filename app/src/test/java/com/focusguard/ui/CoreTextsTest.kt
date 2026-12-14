package com.focusguard.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.focusguard.R
import com.focusguard.decision.Approvals
import com.focusguard.decision.Assessment
import com.focusguard.decision.AssessmentBand
import com.focusguard.decision.BlockMe
import com.focusguard.decision.BreathingPatterns
import com.focusguard.decision.LimitStatus
import com.focusguard.decision.Recovery
import com.focusguard.decision.ScheduleTemplates
import com.focusguard.decision.Urges
import com.focusguard.model.GuardTargets
import com.focusguard.model.LimitKind
import com.focusguard.model.LockPalettes
import com.focusguard.model.StrictProtection
import java.time.DayOfWeek
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test

/** Las frases en español de lo que deciden los módulos puros, y que cada clave suya tenga texto. */
class CoreTextsTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "es"))

    private val res get() = paparazzi.context.resources

    @Test
    fun aprobaciones() {
        assertEquals("Apagar el bloqueo de contenido adulto", approvalText(res, "adult_off"))
        assertEquals("Pausar el modo estricto 15 minutos (se salta tus reglas durante ese tiempo)", approvalText(res, "strict_exit:pause:15"))
        assertEquals("Debilitar una protección", approvalText(res, "algo_nuevo"))
        // Lo que se ve y el `summary` del servidor dicen lo mismo en español.
        listOf("adult_off", "sign_out", "profile_off:7", "strict_exit:disable", "admin_off", "partner_panel").forEach {
            assertEquals(Approvals.describe(it), approvalText(res, it), it)
        }
        val phrases = res.list(R.array.approval_phrases)
        assertTrue(phrases.all { it.length >= 150 })
        assertEquals(phrases.size, phrases.toSet().size)
    }

    @Test
    fun limitesYRangos() {
        fun status(kind: LimitKind, amount: Int, used: Int, left: Int, exhausted: Boolean = false) =
            limitStatusText(res, LimitStatus(kind, amount, used, left, exhausted))
        assertEquals("Llevas 18 de 30 min · quedan 12 min", status(LimitKind.TIME, 30, 18, 12))
        assertEquals("Límite agotado: 30 de 30 min", status(LimitKind.TIME, 30, 30, 0, exhausted = true))
        assertEquals("Llevas 3 de 3 aperturas · la próxima bloquea", status(LimitKind.OPENS, 3, 3, 0))
        assertEquals("De 09:00 a 17:00 · 8 h", timeRangeText(res, 9 * 60, 17 * 60))
        assertEquals("De 23:00 a 07:00 · 8 h · sigue al día siguiente", timeRangeText(res, 23 * 60, 7 * 60))
        assertEquals("De 09:00 a 10:30 · 1 h 30 min", timeRangeText(res, 9 * 60, 10 * 60 + 30))
    }

    @Test
    fun testDeAdiccion() {
        assertEquals("Mejor que la última vez: 5 puntos menos.", comparisonText(res, Assessment.comparison(25, 20)!!))
        assertEquals("Mejor que la última vez: 1 punto menos.", comparisonText(res, Assessment.comparison(21, 20)!!))
        assertTrue(comparisonText(res, Assessment.comparison(10, 12)!!).startsWith("Un poco más que la última vez: 2 puntos más."))
        assertEquals("Igual que la última vez.", comparisonText(res, Assessment.comparison(7, 7)!!))
        assertTrue("profesional" in bandAdvice(res, AssessmentBand.VERY_HIGH))
        assertTrue("diagnóstico" in res.getString(R.string.assessment_disclaimer))
        assertEquals(Assessment.QUESTION_COUNT, res.list(R.array.assessment_questions).size)
        assertEquals(Assessment.OPTION_COUNT, res.list(R.array.assessment_options).size)
    }

    @Test
    fun cadaClaveTieneTexto() {
        val templates = ScheduleTemplates.all.map { it.id } + BlockMe.template(setOf(DayOfWeek.MONDAY), 0, 60, 0).id
        assertEquals(templates.toSet(), templateTexts.keys)
        assertEquals(BreathingPatterns.ALL.map { it.id }.toSet(), breathingTexts.keys)
        assertEquals(LockPalettes.all.map { it.id }.toSet(), paletteTexts.keys)
        Recovery.STEPS.forEach { assertTrue(recoveryStepText(res, it.id).points.isNotEmpty()) }
        assertEquals(Recovery.MOMENTS, res.list(R.array.recovery_moments))
        assertTrue("20 minutos" in Urges.messageAt(res.list(R.array.urge_messages), 0))
        assertEquals(Urges.DISTRACTION_COUNT, res.list(R.array.urge_distraction_titles).size)
        assertEquals(Urges.DISTRACTION_COUNT, res.list(R.array.urge_distraction_hints).size)
        assertTrue(res.list(R.array.lock_motivations).size >= 12)
        val screens = StrictProtection.entries.map { it.screenName } + GuardTargets.UNINSTALL + GuardTargets.ADMIN + GuardTargets.ACCESSIBILITY
        screens.forEach { assertEquals(it, targetName(res, it)) }
        assertEquals("com.ejemplo", targetName(res, "com.ejemplo"))
        assertNotEquals("", res.getString(R.string.emergency_commitment))
    }
}
