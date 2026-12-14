package com.focusguard

import java.util.Locale
import org.junit.rules.ExternalResource

/** Fija el idioma de la JVM (nombres de días y meses) para las pruebas que comparan frases en español, sea cual sea el del equipo. */
class SpanishLocale : ExternalResource() {
    private lateinit var previous: Locale

    override fun before() {
        previous = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("es"))
    }

    override fun after() = Locale.setDefault(previous)
}
