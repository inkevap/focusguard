package com.focusguard.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.focusguard.SpanishLocale
import com.focusguard.decision.LossReason
import com.focusguard.ui.streak.StreakText
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule

class StreakTextTest {

    @get:Rule
    val spanish = SpanishLocale()

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "es"))

    private val res get() = paparazzi.context.resources

    @Test
    fun cuentaLosDiasEnSingularYPlural() {
        assertEquals("1 día", StreakText.days(res, 1))
        assertEquals("0 días", StreakText.days(res, 0))
        assertEquals("12 días", StreakText.days(res, 12))
    }

    @Test
    fun poneLaFechaYElMesEnEspanol() {
        assertEquals("27 de octubre", StreakText.date(res, LocalDate.of(2026, 10, 27)))
        assertEquals("octubre 2026", StreakText.monthTitle(YearMonth.of(2026, 10)))
    }

    @Test
    fun explicaCadaMotivoDePerdida() {
        assertEquals("no llegó a 1 h de bloqueo activo", StreakText.lossReason(res, LossReason.TOO_LITTLE))
        assertEquals("hubo una pausa de más de 15 minutos", StreakText.lossReason(res, LossReason.LONG_PAUSE))
        assertEquals("hubo más de 3 pausas", StreakText.lossReason(res, LossReason.MANY_PAUSES))
    }

    @Test
    fun diceCuantoFaltaParaElSiguienteHito() {
        assertEquals("Próximo hito: 7 días (te faltan 2).", StreakText.nextMilestone(res, 5))
        assertEquals("Próximo hito: 3 días (te falta 1).", StreakText.nextMilestone(res, 2))
        assertEquals("Has superado todos los hitos. ¡Enhorabuena!", StreakText.nextMilestone(res, 120))
    }

    @Test
    fun cuentaElProgresoDeHoyYDeLaMeta() {
        assertEquals("Hoy llevas 20 min de 1 h de bloqueo activo.", StreakText.todayProgress(res, 20 * 60_000L))
        assertEquals("12 de 30 días.", StreakText.goalProgress(res, 12, 30))
        assertEquals("Meta cumplida: 30 de 30 días.", StreakText.goalProgress(res, 30, 30))
    }
}
