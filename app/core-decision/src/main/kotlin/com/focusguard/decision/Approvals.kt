package com.focusguard.decision

import com.focusguard.model.ApprovalMode
import com.focusguard.model.ApprovalProgress
import com.focusguard.model.ApprovalRequest
import com.focusguard.model.ApprovalStatus
import com.focusguard.model.RemoteStatus
import java.time.Duration
import java.time.Instant

/** Qué se pide aprobar. */
enum class ApprovalSubject {
    ADULT_OFF,
    APPROVAL_MODE,
    DAY_START,
    NEW_APPS,
    EMBEDDED_BROWSERS,
    IGNORED_APPS,
    IGNORED_IN_PANIC,
    UNSUPPORTED_BROWSERS,
    FOLD_FLOATING,
    SAFE_SEARCH_OFF,
    DNS_OFF,
    DNS_EXCLUDE,
    ADULT_ALLOW,
    URGE_SHARING_OFF,
    PARENTAL_OFF,
    LAUNCHER_ICON,
    STREAK_RESTORE,
    SERVER_CHANGE,
    ADULT_WORD_REMOVE,
    PARTNER_PANEL,
    PARTNER_NOTICES_OFF,
    PROFILE_UNLOCK,
    ADMIN_OFF,
    ADULT_TEXT_EXEMPT,
    IMAGE_ADAPTIVE,
    IMAGE_VIGILANCE,
    IMAGE_PROBE_OFF,
    IMAGE_PRIVATE_OFF,
    IMAGE_SENSITIVITY,
    SIGN_OUT,
    STRICT_PAUSE,
    STRICT_OFF,
    PROFILE_OFF,
    PROFILE_DELETE,
    PROFILE_EDIT,
    PROFILE_PAUSE,
    SESSION_END,
    GENERIC,
}

object Approvals {

    const val DEFAULT_STEPS = 250

    /** Códigos de acción compartidos con el servidor (TABLAS_Y_ALGORITMO sección 7). */
    const val ACTION_ADULT_BLOCK = 1
    const val ACTION_REMOVE_BLOCKED_APP = 1001
    const val ACTION_REMOVE_BLOCKED_WEB = 1002
    const val ACTION_REMOVE_ALLOWED_APP = 1003
    const val ACTION_REMOVE_ALLOWED_WEB = 1004

    /** Códigos locales sin equivalente en la tabla del servidor todavía. */
    const val ACTION_PROFILE_OFF = 2001
    const val ACTION_PROFILE_DELETE = 2002
    const val ACTION_APPROVAL_MODE = 2006
    const val ACTION_SESSION_END = 2007
    const val ACTION_DAY_START = 2008

    /** Cerrar la sesión de la cuenta con un compañero activo: callaría sus avisos. */
    const val ACTION_SIGN_OUT = 2016
    const val ACTION_PARTNER_NOTICES_OFF = 2017
    const val ACTION_ADULT_WORD_REMOVE = 2018
    const val ACTION_ADULT_ALLOW = 2019
    const val ACTION_SERVER_CHANGE = 2020
    const val ACTION_DNS_OFF = 2021
    const val ACTION_DNS_EXCLUDE = 2022
    const val ACTION_STREAK_RESTORE = 2023
    const val ACTION_LAUNCHER_ICON = 2024
    const val ACTION_PARENTAL_OFF = 2025
    const val ACTION_URGE_SHARING_OFF = 2026

    /** Salir del modo estricto (pausarlo o desactivarlo) con el compañero como método de salida. */
    const val ACTION_STRICT_EXIT = 2027

    /** Desactivar el administrador del dispositivo: abre una ventana en la que se puede, y con él desactivado se puede desinstalar la app. */
    const val ACTION_ADMIN_OFF = 2028
    const val ACTION_IMAGE_SENSITIVITY = 2029
    const val ACTION_IMAGE_PROBE_OFF = 2030
    const val ACTION_IMAGE_VIGILANCE = 2031
    const val ACTION_IMAGE_ADAPTIVE = 2032
    const val ACTION_ADULT_TEXT_EXEMPT = 2033

    /** Quitar el candado de un perfil con el compañero como método de salida. */
    const val ACTION_PROFILE_UNLOCK = 2034

    /** Quitar un aviso o una protección del panel del compañero. */
    const val ACTION_PARTNER_PANEL = 2035

    /** Dejar de bloquear las pestañas privadas con la detección de imágenes encendida. */
    const val ACTION_PRIVATE_TABS_OFF = 2036

    /**
     * Una solicitud existente solo se reutiliza si pide exactamente lo mismo. Si cambia el contenido,
     * la espera ganada por un cambio no puede gastarse en otro más grande: se empieza de cero.
     */
    fun reusable(pending: List<ApprovalRequest>, actionKey: String, payload: String?): ApprovalRequest? =
        // Una solicitud que el compañero rechazó o que caducó no se reutiliza: pedirlo otra vez es una solicitud nueva.
        pending.firstOrNull { it.actionKey == actionKey && it.payload == payload && !finishedWithoutApproval(it) }

    private fun finishedWithoutApproval(request: ApprovalRequest) =
        request.mode == ApprovalMode.PARTNER && (request.remote == RemoteStatus.REJECTED || request.remote == RemoteStatus.EXPIRED)

    /**
     * Cuándo se le puede mandar al compañero una solicitud que él tiene que aprobar, según el modo elegido en las aprobaciones:
     * con una espera (24 h o 72 h) se aguarda antes de mandarle el correo; con cualquier otro modo se le manda ya.
     */
    fun partnerSendAfter(configured: ApprovalMode, createdAt: Instant): Instant? = when (configured) {
        ApprovalMode.DELAY_24H -> createdAt.plus(Duration.ofHours(24))
        ApprovalMode.DELAY_72H -> createdAt.plus(Duration.ofHours(72))
        else -> null
    }

    /** ¿Es una solicitud para el compañero que todavía no ha salido hacia el servidor? */
    fun awaitsSending(request: ApprovalRequest): Boolean = request.mode == ApprovalMode.PARTNER && request.remoteId == null

    /** Las solicitudes que [new] sustituye (misma acción) y que siguen vivas en el servidor: hay que retirarlas para que su enlace deje de valer. */
    fun replacedOnServer(pending: List<ApprovalRequest>, new: ApprovalRequest): List<ApprovalRequest> = pending.filter {
        it.actionKey == new.actionKey && it.id != new.id && it.mode == ApprovalMode.PARTNER && it.remoteId != null && it.remote == RemoteStatus.WAITING
    }

    /** La frase que toca teclear. [phrases] son las del idioma del teléfono: la misma lista para enseñarla y para comprobarla. */
    fun phrase(phrases: List<String>, index: Int): String = phrases[Math.floorMod(index, phrases.size)]

    fun evaluate(request: ApprovalRequest, progress: ApprovalProgress, now: Instant, phrases: List<String>): ApprovalStatus = when (request.mode) {
        ApprovalMode.NONE -> ApprovalStatus.Ready
        ApprovalMode.DELAY_24H -> delay(request, hours = 24, now = now)
        ApprovalMode.DELAY_72H -> delay(request, hours = 72, now = now)
        ApprovalMode.LONG_PHRASE ->
            if (matches(progress.typed, phrase(phrases, request.phraseIndex))) ApprovalStatus.Ready else ApprovalStatus.NeedPhrase
        ApprovalMode.STEPS ->
            if (progress.steps >= request.stepsNeeded) {
                ApprovalStatus.Ready
            } else {
                ApprovalStatus.Walking(progress.steps.coerceAtLeast(0), request.stepsNeeded)
            }
        ApprovalMode.PARTNER -> when (request.remote) {
            RemoteStatus.NOT_SENT ->
                request.sendAfter?.takeIf { now.isBefore(it) }?.let(ApprovalStatus::HoldingBeforePartner) ?: ApprovalStatus.WaitingPartner(sent = false)
            RemoteStatus.WAITING -> ApprovalStatus.WaitingPartner(sent = true)
            RemoteStatus.APPROVED -> ApprovalStatus.Ready
            RemoteStatus.REJECTED -> ApprovalStatus.PartnerRejected
            RemoteStatus.EXPIRED -> ApprovalStatus.PartnerExpired
        }
    }

    /** De qué trata una solicitud; la pantalla pone el texto en el idioma del teléfono. */
    fun subject(actionKey: String): ApprovalSubject = when {
        actionKey == "adult_off" -> ApprovalSubject.ADULT_OFF
        actionKey == "approval_mode" -> ApprovalSubject.APPROVAL_MODE
        actionKey == "day_start" -> ApprovalSubject.DAY_START
        actionKey == "new_apps" -> ApprovalSubject.NEW_APPS
        actionKey == "embedded_browsers" -> ApprovalSubject.EMBEDDED_BROWSERS
        actionKey == "ignored_apps" -> ApprovalSubject.IGNORED_APPS
        actionKey == "ignored_in_panic" -> ApprovalSubject.IGNORED_IN_PANIC
        actionKey == "unsupported_browsers" -> ApprovalSubject.UNSUPPORTED_BROWSERS
        actionKey == "fold_floating" -> ApprovalSubject.FOLD_FLOATING
        actionKey == "safe_search_off" -> ApprovalSubject.SAFE_SEARCH_OFF
        actionKey == "dns_off" -> ApprovalSubject.DNS_OFF
        actionKey == "dns_exclude" -> ApprovalSubject.DNS_EXCLUDE
        actionKey == "adult_allow" -> ApprovalSubject.ADULT_ALLOW
        actionKey == "urge_sharing_off" -> ApprovalSubject.URGE_SHARING_OFF
        actionKey == "parental_off" -> ApprovalSubject.PARENTAL_OFF
        actionKey == "launcher_icon" -> ApprovalSubject.LAUNCHER_ICON
        actionKey.startsWith("streak_restore:") -> ApprovalSubject.STREAK_RESTORE
        actionKey == "server_change" -> ApprovalSubject.SERVER_CHANGE
        actionKey == "adult_word_remove" -> ApprovalSubject.ADULT_WORD_REMOVE
        actionKey == "partner_panel" -> ApprovalSubject.PARTNER_PANEL
        actionKey == "partner_notices_off" -> ApprovalSubject.PARTNER_NOTICES_OFF
        actionKey.startsWith("profile_unlock:") -> ApprovalSubject.PROFILE_UNLOCK
        actionKey == "admin_off" -> ApprovalSubject.ADMIN_OFF
        actionKey == "adult_text_exempt" -> ApprovalSubject.ADULT_TEXT_EXEMPT
        actionKey == "image_adaptive" -> ApprovalSubject.IMAGE_ADAPTIVE
        actionKey == "image_vigilance" -> ApprovalSubject.IMAGE_VIGILANCE
        actionKey == "image_probe_off" -> ApprovalSubject.IMAGE_PROBE_OFF
        actionKey == "image_private_off" -> ApprovalSubject.IMAGE_PRIVATE_OFF
        actionKey == "image_sensitivity" -> ApprovalSubject.IMAGE_SENSITIVITY
        actionKey == "sign_out" -> ApprovalSubject.SIGN_OUT
        actionKey.startsWith("strict_exit:pause:") -> ApprovalSubject.STRICT_PAUSE
        actionKey.startsWith("strict_exit:") -> ApprovalSubject.STRICT_OFF
        actionKey.startsWith("profile_off:") -> ApprovalSubject.PROFILE_OFF
        actionKey.startsWith("profile_delete:") -> ApprovalSubject.PROFILE_DELETE
        actionKey.startsWith("profile_edit:") -> ApprovalSubject.PROFILE_EDIT
        actionKey.startsWith("profile_pause:") -> ApprovalSubject.PROFILE_PAUSE
        actionKey.startsWith("session_end:") -> ApprovalSubject.SESSION_END
        else -> ApprovalSubject.GENERIC
    }

    /** Los minutos de una [ApprovalSubject.STRICT_PAUSE]. */
    fun pauseMinutes(actionKey: String): String = actionKey.substringAfterLast(':')

    /** Código de la solicitud para el servidor, que pone el texto en el idioma de la cuenta (`server/src/i18n`). */
    fun summaryCode(actionKey: String): String = subject(actionKey).name.lowercase()

    /** Los minutos que acompañan al código de una pausa; null en lo demás. */
    fun summaryMinutes(actionKey: String): Int? = if (subject(actionKey) == ApprovalSubject.STRICT_PAUSE) pauseMinutes(actionKey).toIntOrNull() else null

    /** El `summary` en español que acompaña al código, para un servidor antiguo. Lo que se ve en el teléfono sale de [subject]. */
    fun describe(actionKey: String): String = when (subject(actionKey)) {
        ApprovalSubject.ADULT_OFF -> "Apagar el bloqueo de contenido adulto"
        ApprovalSubject.APPROVAL_MODE -> "Cambiar el modo de aprobación"
        ApprovalSubject.DAY_START -> "Cambiar el inicio del día"
        ApprovalSubject.NEW_APPS -> "Quitar o aflojar el bloqueo de apps recién instaladas"
        ApprovalSubject.EMBEDDED_BROWSERS -> "Quitar o aflojar el bloqueo de navegadores dentro de apps"
        ApprovalSubject.IGNORED_APPS -> "Dejar apps fuera de los bloqueos de perfiles y de las estadísticas"
        ApprovalSubject.IGNORED_IN_PANIC -> "Dejar las apps ignoradas libres también durante Ayúdame y Dormir"
        ApprovalSubject.UNSUPPORTED_BROWSERS -> "Quitar o aflojar el bloqueo de navegadores no compatibles"
        ApprovalSubject.FOLD_FLOATING -> "Dejar de cerrar las ventanas flotantes"
        ApprovalSubject.SAFE_SEARCH_OFF -> "Dejar de forzar la búsqueda segura en los buscadores"
        ApprovalSubject.DNS_OFF -> "Apagar el filtro DNS (deja de aplicarse a todo el teléfono)"
        ApprovalSubject.DNS_EXCLUDE -> "Dejar una app fuera del filtro DNS"
        ApprovalSubject.ADULT_ALLOW -> "Dejar pasar algo del filtro de contenido adulto"
        ApprovalSubject.URGE_SHARING_OFF -> "Dejar de enseñarte el resumen semanal de sus impulsos"
        ApprovalSubject.PARENTAL_OFF -> "Quitar el modo parental (los cambios dejarían de pasar por ti)"
        ApprovalSubject.LAUNCHER_ICON -> "Cambiar el icono y el nombre de la app en el teléfono (la disimula)"
        ApprovalSubject.STREAK_RESTORE -> "Restaurar un día perdido de tu racha"
        ApprovalSubject.SERVER_CHANGE -> "Cambiar el servidor de FocusGuard (de él salen las listas de bloqueo)"
        ApprovalSubject.ADULT_WORD_REMOVE -> "Quitar una palabra o web de tu lista de contenido adulto"
        ApprovalSubject.PARTNER_PANEL -> "Mandarle menos avisos o quitar protecciones que valían con compañero (lo que cambie dejaría de vigilarse)"
        ApprovalSubject.PARTNER_NOTICES_OFF -> "Dejar de enviarte avisos de lo que pasa en el teléfono"
        ApprovalSubject.PROFILE_UNLOCK -> "Quitar el candado de un perfil (dejaría de estar protegido)"
        ApprovalSubject.ADMIN_OFF -> "Poder desactivar el administrador del dispositivo o la accesibilidad (con ellos desactivados se podría desinstalar FocusGuard)"
        ApprovalSubject.ADULT_TEXT_EXEMPT -> "Dejar de leer el texto de una app en el filtro de contenido adulto (lo que ponga ahí no se revisará)"
        ApprovalSubject.IMAGE_ADAPTIVE -> "Reducir el modo dinámico de la detección de imágenes (apagarlo, acortar el periodo o bajar el nivel máximo)"
        ApprovalSubject.IMAGE_VIGILANCE -> "Vigilar menos tras detectar contenido explícito (acortar, bajar la intensidad o apagar la vigilancia)"
        ApprovalSubject.IMAGE_PROBE_OFF -> "Apagar la detección de imágenes (dejaría de bloquear lo explícito en pantalla)"
        ApprovalSubject.IMAGE_PRIVATE_OFF -> "Dejar de bloquear las pestañas privadas de los navegadores (la detección de imágenes no puede revisarlas y se podría ver lo que sea en ellas)"
        ApprovalSubject.IMAGE_SENSITIVITY -> "Bajar la sensibilidad de la detección de imágenes (se marcaría menos)"
        ApprovalSubject.SIGN_OUT -> "Cerrar la sesión de la cuenta en este teléfono (dejaría de enviarte avisos)"
        ApprovalSubject.STRICT_PAUSE -> "Pausar el modo estricto ${pauseMinutes(actionKey)} minutos (se salta tus reglas durante ese tiempo)"
        ApprovalSubject.STRICT_OFF -> "Desactivar el modo estricto (dejarían de protegerse tus reglas)"
        ApprovalSubject.PROFILE_OFF -> "Apagar un perfil"
        ApprovalSubject.PROFILE_DELETE -> "Borrar un perfil"
        ApprovalSubject.PROFILE_EDIT -> "Aplicar cambios que debilitan un perfil"
        ApprovalSubject.PROFILE_PAUSE -> "Pausar un perfil"
        ApprovalSubject.SESSION_END -> "Terminar un bloqueo antes de tiempo"
        ApprovalSubject.GENERIC -> "Debilitar una protección"
    }

    private const val MAX_CHARS_PER_CHANGE = 12

    /** Pegar mete de golpe mucho texto y teclear no: se ignora el cambio que añade demasiado de una vez. */
    fun isTypedChange(previous: String, new: String): Boolean {
        // Lo que cambió es lo que queda entre el principio y el final comunes: pegar un bloque sobre una selección también cuenta.
        val prefix = previous.commonPrefixWith(new).length
        val suffix = previous.substring(prefix).commonSuffixWith(new.substring(prefix)).length
        return new.length - prefix - suffix <= MAX_CHARS_PER_CHANGE
    }

    /** Igual que el texto original salvo espacios sobrantes; respeta mayúsculas y acentos a propósito. */
    fun matches(typed: String, phrase: String): Boolean = normalize(typed) == normalize(phrase)

    private fun normalize(text: String) = text.trim().replace(Regex("\\s+"), " ")

    private fun delay(request: ApprovalRequest, hours: Long, now: Instant): ApprovalStatus {
        val at = request.createdAt.plus(Duration.ofHours(hours))
        return if (now.isBefore(at)) ApprovalStatus.WaitingUntil(at) else ApprovalStatus.Ready
    }

    /**
     * Pasos recorridos desde que empezó la solicitud. El contador del sensor es acumulado
     * desde el último arranque: si bajó respecto al valor inicial, el teléfono se reinició y
     * lo contado ya es el total actual.
     */
    fun stepsSince(baseline: Long, current: Long): Int =
        (if (current >= baseline) current - baseline else current).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}
