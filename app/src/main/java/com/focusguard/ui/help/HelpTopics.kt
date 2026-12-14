package com.focusguard.ui.help

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.ui.Routes
import java.text.Normalizer

/**
 * Una ficha de la sección Ayuda. [route] lleva a la pantalla de la función (null si no tiene una propia). [notes] son las excepciones y
 * lo que hay que tener en cuenta; [keywords] solo sirven al buscador (palabras con las que alguien buscaría esto sin saber cómo se llama).
 */
internal data class HelpTopic(
    val id: String,
    val title: String,
    val summary: String,
    val example: String,
    val notes: List<String>,
    val route: String? = null,
    val keywords: String = "",
)

/** Las fichas de la ayuda, en un solo sitio: la pantalla, el buscador y la prueba que exige una ficha por función salen de esta lista. El texto está en `strings_help.xml`. */
internal object HelpTopics {

    private class Entry(
        val id: String,
        val title: Int,
        val summary: Int,
        val example: Int,
        val notes: Int,
        val keywords: Int,
        val route: String? = null,
    )

    private val entries = listOf(
        Entry(
            "perfiles", R.string.help_perfiles_title, R.string.help_perfiles_summary, R.string.help_perfiles_example,
            R.array.help_perfiles_notes, R.string.help_perfiles_keywords,
        ),
        Entry(
            "horarios", R.string.help_horarios_title, R.string.help_horarios_summary, R.string.help_horarios_example,
            R.array.help_horarios_notes, R.string.help_horarios_keywords,
        ),
        Entry(
            "limites", R.string.help_limites_title, R.string.help_limites_summary, R.string.help_limites_example,
            R.array.help_limites_notes, R.string.help_limites_keywords,
        ),
        Entry(
            "categorias", R.string.help_categorias_title, R.string.help_categorias_summary, R.string.help_categorias_example,
            R.array.help_categorias_notes, R.string.help_categorias_keywords,
        ),
        Entry(
            "bloquear-ya", R.string.help_bloquear_ya_title, R.string.help_bloquear_ya_summary, R.string.help_bloquear_ya_example,
            R.array.help_bloquear_ya_notes, R.string.help_bloquear_ya_keywords, Routes.QUICK_BLOCK,
        ),
        Entry(
            "enfoque", R.string.help_enfoque_title, R.string.help_enfoque_summary, R.string.help_enfoque_example,
            R.array.help_enfoque_notes, R.string.help_enfoque_keywords, "session/pomodoro",
        ),
        Entry(
            "dormir-ayudame", R.string.help_dormir_ayudame_title, R.string.help_dormir_ayudame_summary, R.string.help_dormir_ayudame_example,
            R.array.help_dormir_ayudame_notes, R.string.help_dormir_ayudame_keywords, Routes.PANIC,
        ),
        Entry(
            "adulto", R.string.help_adulto_title, R.string.help_adulto_summary, R.string.help_adulto_example,
            R.array.help_adulto_notes, R.string.help_adulto_keywords, Routes.ADULT,
        ),
        Entry(
            "dns", R.string.help_dns_title, R.string.help_dns_summary, R.string.help_dns_example,
            R.array.help_dns_notes, R.string.help_dns_keywords, Routes.DNS,
        ),
        Entry(
            "aprobaciones", R.string.help_aprobaciones_title, R.string.help_aprobaciones_summary, R.string.help_aprobaciones_example,
            R.array.help_aprobaciones_notes, R.string.help_aprobaciones_keywords, "approvals",
        ),
        Entry(
            "companero", R.string.help_companero_title, R.string.help_companero_summary, R.string.help_companero_example,
            R.array.help_companero_notes, R.string.help_companero_keywords, Routes.ACCOUNT,
        ),
        Entry(
            "modo-estricto", R.string.help_modo_estricto_title, R.string.help_modo_estricto_summary, R.string.help_modo_estricto_example,
            R.array.help_modo_estricto_notes, R.string.help_modo_estricto_keywords, "strict",
        ),
        Entry(
            "emergencia", R.string.help_emergencia_title, R.string.help_emergencia_summary, R.string.help_emergencia_example,
            R.array.help_emergencia_notes, R.string.help_emergencia_keywords, Routes.EMERGENCY,
        ),
        Entry(
            "impulso", R.string.help_impulso_title, R.string.help_impulso_summary, R.string.help_impulso_example,
            R.array.help_impulso_notes, R.string.help_impulso_keywords, Routes.URGE,
        ),
        Entry(
            "racha", R.string.help_racha_title, R.string.help_racha_summary, R.string.help_racha_example,
            R.array.help_racha_notes, R.string.help_racha_keywords, Routes.STREAK,
        ),
        Entry(
            "estadisticas", R.string.help_estadisticas_title, R.string.help_estadisticas_summary, R.string.help_estadisticas_example,
            R.array.help_estadisticas_notes, R.string.help_estadisticas_keywords, Routes.WEEKLY,
        ),
        Entry(
            "copia", R.string.help_copia_title, R.string.help_copia_summary, R.string.help_copia_example,
            R.array.help_copia_notes, R.string.help_copia_keywords, Routes.BACKUP,
        ),
        Entry(
            "permisos", R.string.help_permisos_title, R.string.help_permisos_summary, R.string.help_permisos_example,
            R.array.help_permisos_notes, R.string.help_permisos_keywords, Routes.TROUBLESHOOTER,
        ),
        Entry(
            "desinstalar", R.string.help_desinstalar_title, R.string.help_desinstalar_summary, R.string.help_desinstalar_example,
            R.array.help_desinstalar_notes, R.string.help_desinstalar_keywords, "permissions",
        ),
        Entry(
            "privacidad", R.string.help_privacidad_title, R.string.help_privacidad_summary, R.string.help_privacidad_example,
            R.array.help_privacidad_notes, R.string.help_privacidad_keywords,
        ),
        Entry(
            "imagenes", R.string.help_imagenes_title, R.string.help_imagenes_summary, R.string.help_imagenes_example,
            R.array.help_imagenes_notes, R.string.help_imagenes_keywords,
        ),
        Entry(
            "adulto-apps", R.string.help_adulto_apps_title, R.string.help_adulto_apps_summary, R.string.help_adulto_apps_example,
            R.array.help_adulto_apps_notes, R.string.help_adulto_apps_keywords, Routes.ADULT,
        ),
        Entry(
            "bloqueo-apps", R.string.help_bloqueo_apps_title, R.string.help_bloqueo_apps_summary, R.string.help_bloqueo_apps_example,
            R.array.help_bloqueo_apps_notes, R.string.help_bloqueo_apps_keywords,
        ),
        Entry(
            "bloqueo-webs", R.string.help_bloqueo_webs_title, R.string.help_bloqueo_webs_summary, R.string.help_bloqueo_webs_example,
            R.array.help_bloqueo_webs_notes, R.string.help_bloqueo_webs_keywords,
        ),
        Entry(
            "subapps", R.string.help_subapps_title, R.string.help_subapps_summary, R.string.help_subapps_example,
            R.array.help_subapps_notes, R.string.help_subapps_keywords,
        ),
        Entry(
            "condiciones", R.string.help_condiciones_title, R.string.help_condiciones_summary, R.string.help_condiciones_example,
            R.array.help_condiciones_notes, R.string.help_condiciones_keywords,
        ),
        Entry(
            "plantillas", R.string.help_plantillas_title, R.string.help_plantillas_summary, R.string.help_plantillas_example,
            R.array.help_plantillas_notes, R.string.help_plantillas_keywords, Routes.TEMPLATES,
        ),
        Entry(
            "atajos", R.string.help_atajos_title, R.string.help_atajos_summary, R.string.help_atajos_example,
            R.array.help_atajos_notes, R.string.help_atajos_keywords,
        ),
        Entry(
            "notificaciones", R.string.help_notificaciones_title, R.string.help_notificaciones_summary, R.string.help_notificaciones_example,
            R.array.help_notificaciones_notes, R.string.help_notificaciones_keywords, Routes.NOTIFICATIONS,
        ),
        Entry(
            "insights", R.string.help_insights_title, R.string.help_insights_summary, R.string.help_insights_example,
            R.array.help_insights_notes, R.string.help_insights_keywords, Routes.WEEKLY,
        ),
        Entry(
            "recuperacion", R.string.help_recuperacion_title, R.string.help_recuperacion_summary, R.string.help_recuperacion_example,
            R.array.help_recuperacion_notes, R.string.help_recuperacion_keywords, Routes.RECOVERY,
        ),
        Entry(
            "pantalla-bloqueo", R.string.help_pantalla_bloqueo_title, R.string.help_pantalla_bloqueo_summary, R.string.help_pantalla_bloqueo_example,
            R.array.help_pantalla_bloqueo_notes, R.string.help_pantalla_bloqueo_keywords,
        ),
        Entry(
            "pin-icono", R.string.help_pin_icono_title, R.string.help_pin_icono_summary, R.string.help_pin_icono_example,
            R.array.help_pin_icono_notes, R.string.help_pin_icono_keywords,
        ),
        Entry(
            "varios-companeros", R.string.help_varios_companeros_title, R.string.help_varios_companeros_summary, R.string.help_varios_companeros_example,
            R.array.help_varios_companeros_notes, R.string.help_varios_companeros_keywords, Routes.ACCOUNT,
        ),
        Entry(
            "parental", R.string.help_parental_title, R.string.help_parental_summary, R.string.help_parental_example,
            R.array.help_parental_notes, R.string.help_parental_keywords, Routes.ACCOUNT,
        ),
        Entry(
            "ayudas", R.string.help_ayudas_title, R.string.help_ayudas_summary, R.string.help_ayudas_example,
            R.array.help_ayudas_notes, R.string.help_ayudas_keywords, Routes.ACCOUNT,
        ),
        Entry(
            "sincronizacion", R.string.help_sincronizacion_title, R.string.help_sincronizacion_summary, R.string.help_sincronizacion_example,
            R.array.help_sincronizacion_notes, R.string.help_sincronizacion_keywords, Routes.ACCOUNT,
        ),
        Entry(
            "ajustes", R.string.help_ajustes_title, R.string.help_ajustes_summary, R.string.help_ajustes_example,
            R.array.help_ajustes_notes, R.string.help_ajustes_keywords,
        ),
        Entry(
            "asistente", R.string.help_asistente_title, R.string.help_asistente_summary, R.string.help_asistente_example,
            R.array.help_asistente_notes, R.string.help_asistente_keywords, Routes.TROUBLESHOOTER,
        ),
    )

    fun exists(id: String): Boolean = entries.any { it.id == id }

    /** Las fichas con el texto en el idioma del teléfono. */
    fun all(res: Resources): List<HelpTopic> = entries.map {
        HelpTopic(
            id = it.id,
            title = res.getString(it.title),
            summary = res.getString(it.summary),
            example = res.getString(it.example),
            notes = res.getStringArray(it.notes).toList(),
            route = it.route,
            keywords = res.getString(it.keywords),
        )
    }

    /** Las fichas que contienen todas las palabras de [query], sin distinguir mayúsculas ni acentos. Sin texto, todas. */
    fun search(query: String, topics: List<HelpTopic>): List<HelpTopic> {
        val words = normalize(query).split(' ').filter { it.isNotBlank() }
        if (words.isEmpty()) return topics
        return topics.filter { topic ->
            val haystack = normalize((listOf(topic.title, topic.summary, topic.example, topic.keywords) + topic.notes).joinToString(" "))
            words.all { it in haystack }
        }
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}
