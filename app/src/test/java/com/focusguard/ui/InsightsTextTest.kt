package com.focusguard.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.focusguard.decision.Change
import com.focusguard.decision.Trend
import com.focusguard.ui.stats.InsightsText
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule

class InsightsTextTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = "es"))

    private val res get() = paparazzi.context.resources

    @Test
    fun diceElCambioConSuSigno() {
        assertEquals("12 % menos que ayer", InsightsText.change(res, Change(-12), "ayer"))
        assertEquals("5 % más que ayer", InsightsText.change(res, Change(5), "ayer"))
        assertEquals("Igual que ayer", InsightsText.change(res, Change(0), "ayer"))
        assertEquals("Sin datos de ayer", InsightsText.change(res, Change(null), "ayer"))
    }

    @Test
    fun cadaTendenciaTieneSuFrase() {
        assertEquals(4, Trend.entries.map { InsightsText.trend(res, it) }.toSet().size)
    }

    @Test
    fun pasaLosMinutosAHorasYMinutos() {
        assertEquals("1 h 30 min", InsightsText.minutes(90 * 60_000L))
        assertEquals("45 min", InsightsText.minutes(45 * 60_000L))
    }
}
