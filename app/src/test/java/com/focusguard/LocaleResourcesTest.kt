package com.focusguard

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.focusguard.ui.streak.StreakText
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Cada idioma del teléfono cae en su carpeta: las dos variantes del portugués en `values-pt`, y lo no traducido en inglés. */
@RunWith(Parameterized::class)
class LocaleResourcesTest(locale: String, private val title: String, private val noDays: String) {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(locale = locale))

    @Test
    fun resuelveElIdioma() {
        val res = paparazzi.context.resources
        assertEquals(title, res.getString(R.string.lock_report))
        // En francés y en portugués de Brasil el cero va en singular; en el resto, no.
        assertEquals(noDays, StreakText.days(res, 0))
        // Un marcador escapado de más (`%%1$d`) se vería tal cual en pantalla.
        assertTrue(res.getQuantityString(R.plurals.days_count, 3, 3).startsWith("3 "))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun locales() = listOf(
            arrayOf("en", "This shouldn’t be blocked", "0 days"),
            arrayOf("de", "This shouldn’t be blocked", "0 days"),
            arrayOf("es", "No debería bloquearse", "0 días"),
            arrayOf("pt-rBR", "Não deveria estar bloqueado", "0 dia"),
            arrayOf("pt-rPT", "Não deveria estar bloqueado", "0 dias"),
            arrayOf("fr", "Ce ne devrait pas être bloqué", "0 jour"),
        )
    }
}
