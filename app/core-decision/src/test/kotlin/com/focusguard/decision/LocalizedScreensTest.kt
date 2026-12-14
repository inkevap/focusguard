package com.focusguard.decision

import com.focusguard.model.StrictProtection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Las pantallas protegidas y el asistente de navegadores con el teléfono en portugués y en francés. */
class LocalizedScreensTest {

    private val app = "FocusGuard"

    private fun screen(vararg texts: String, pkg: String = "com.android.settings") = ScreenInfo(pkg, texts.toList(), emptySet())

    @Test
    fun accesibilidad() {
        assertTrue(SensitiveScreens.isAccessibilityScreen(screen("Acessibilidade", app), app))
        assertTrue(SensitiveScreens.isAccessibilityScreen(screen("Accessibilité", app, pkg = "com.samsung.android.settings"), app))
    }

    @Test
    fun administradorDelDispositivo() {
        listOf(
            "Apps de administração do dispositivo", "Aplicações de administração do dispositivo", "Administradores do dispositivo",
            "Applis d'administration de l'appareil", "Applications d’administration de l’appareil", "Administrateurs de l’appareil",
        ).forEach { assertTrue(it, SensitiveScreens.isDeviceAdminScreen(screen(it, app), app)) }
    }

    @Test
    fun desinstalar() {
        val installer = "com.google.android.packageinstaller"
        listOf(
            "Deseja desinstalar este app?", "Pretende desinstalar esta aplicação?",
            "Voulez-vous désinstaller cette application ?", "Désinstaller cette application ?",
        ).forEach { assertTrue(it, SensitiveScreens.isUninstallScreen(screen(it, pkg = installer))) }
    }

    @Test
    fun laFichaDeLaAppNoEsNingunaDeEsas() {
        listOf(
            screen(app, "Notificações", "Desinstalar", "Forçar parada", "Limpar dados"),
            screen(app, "Notifications", "Désinstaller", "Forcer l'arrêt", "Effacer les données"),
        ).forEach {
            assertFalse(SensitiveScreens.isAccessibilityScreen(it, app))
            assertFalse(SensitiveScreens.isDeviceAdminScreen(it, app))
            assertFalse(SensitiveScreens.isUninstallScreen(it))
        }
    }

    @Test
    fun restablecerDeFabrica() {
        listOf(
            "Apagar todos os dados (redefinição de fábrica)", "Restaurar padrão de fábrica", "Reposição de dados de fábrica", "Repor telemóvel",
            "Effacer toutes les données (rétablir la configuration d'usine)", "Réinitialiser les données d’usine", "Réinitialiser l’appareil",
        ).forEach { assertEquals(it, StrictProtection.SETTINGS_GUARD, SensitiveScreens.classify(screen(it), app)) }
        assertNull(SensitiveScreens.classify(screen("Réinitialiser les paramètres réseau"), app))
        assertNull(SensitiveScreens.classify(screen("Redefinir configurações de rede"), app))
    }

    @Test
    fun fechaYHora() {
        assertTrue(SensitiveScreens.isDateTimeSettings(screen("Data e hora", "Fuso horário")))
        assertTrue(SensitiveScreens.isDateTimeSettings(screen("Definir hora automaticamente", "Fuso horário")))
        assertTrue(SensitiveScreens.isDateTimeSettings(screen("Date et heure", "Fuseau horaire")))
        assertTrue(SensitiveScreens.isDateTimeSettings(screen("Définir l’heure automatiquement", "Fuseau horaire")))
        assertFalse(SensitiveScreens.isDateTimeSettings(screen("Sistema", "Idiomas", "Data e hora", "Backup")))
        assertFalse(SensitiveScreens.isDateTimeSettings(screen("Système", "Langues", "Date et heure", "Sauvegarde")))
    }

    @Test
    fun administradorDeTareas() {
        listOf("Serviços em execução", "Adicionar utilizador", "Services en cours d’exécution", "Ajouter un invité").forEach {
            assertEquals(it, StrictProtection.TASK_MANAGER, SensitiveScreens.classify(screen(it), app))
        }
    }

    @Test
    fun opcionesDelNavegador() {
        listOf("Padrão", "Predefinição", "Par défaut").forEach { assertEquals(it, BrowserPrep.Choice.DEFAULT, BrowserPrep.choiceOf(it)) }
        listOf("Ativado", "Activé").forEach { assertEquals(it, BrowserPrep.Choice.ENABLED, BrowserPrep.choiceOf(it)) }
        listOf("Desativado", "Désactivé").forEach { assertEquals(it, BrowserPrep.Choice.DISABLED, BrowserPrep.choiceOf(it)) }
        assertEquals(0, BrowserPrep.findRelaunch(listOf(BrowserPrep.UiText("Relancer", true))))
    }
}
