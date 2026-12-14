package com.focusguard.ui.templates

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusguard.ui.timeRangeText
import com.focusguard.model.BlockMode
import com.focusguard.model.Profile
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.formatAmountOfTime

/** Perfiles listos para crear con un toque: los personales («Para ti», si el APK los trae) y los genéricos. Después se editan como cualquiera. */
@Composable
fun TemplatesScreen(viewModel: TemplatesViewModel, onBack: () -> Unit, onCreated: (profileId: Long) -> Unit) {
    val lists = viewModel.lists
    TemplatesContent(lists, onBack) { viewModel.create(it, onCreated) }
}

@Composable
internal fun TemplatesContent(lists: TemplateLists, onBack: () -> Unit, onCreate: (TemplateItem) -> Unit) {
    FgScreen(stringResource(R.string.templates_title), onBack = onBack) {
        item {
            FgNote(
                stringResource(R.string.templates_intro),
                Modifier.padding(horizontal = 16.dp),
            )
        }
        if (!lists.loaded) item { FgNote(stringResource(R.string.templates_loading), Modifier.padding(horizontal = 16.dp)) }
        if (lists.personal.isNotEmpty()) {
            item { FgGroup(header = stringResource(R.string.templates_for_you)) { lists.personal.forEach { TemplateRow(it, onCreate) } } }
        }
        if (lists.generic.isNotEmpty()) {
            item { FgGroup(header = stringResource(R.string.templates_generic)) { lists.generic.forEach { TemplateRow(it, onCreate) } } }
        }
    }
}

/** Tocar una plantilla crea el perfil y lo abre para editarlo. */
/** Nombre y descripción de las plantillas genéricas, por su id; las personales llevan los suyos. */
private val genericTexts = mapOf(
    "redes" to (R.string.generic_redes to R.string.generic_redes_desc),
    "video" to (R.string.generic_video to R.string.generic_video_desc),
    "juegos" to (R.string.generic_juegos to R.string.generic_juegos_desc),
    "apuestas" to (R.string.generic_apuestas to R.string.generic_apuestas_desc),
    "citas" to (R.string.generic_citas to R.string.generic_citas_desc),
    "noticias" to (R.string.generic_noticias to R.string.generic_noticias_desc),
    "compras" to (R.string.generic_compras to R.string.generic_compras_desc),
    "musica" to (R.string.generic_musica to R.string.generic_musica_desc),
    "mensajeria" to (R.string.generic_mensajeria to R.string.generic_mensajeria_desc),
    "estudio" to (R.string.generic_estudio to R.string.generic_estudio_desc),
    "descanso-nocturno" to (R.string.generic_descanso_nocturno to R.string.generic_descanso_nocturno_desc),
)

private fun TemplateItem.title(res: Resources) = genericTexts[template.id].takeIf { generic }?.let { res.getString(it.first) } ?: template.title

private fun TemplateItem.description(res: Resources) = genericTexts[template.id].takeIf { generic }?.let { res.getString(it.second) } ?: template.description

@Composable
private fun TemplateRow(item: TemplateItem, onCreate: (TemplateItem) -> Unit) {
    val template = item.template
    val res = LocalContext.current.resources
    FgRow(
        "${template.emoji} ${item.title(res)}".trim(),
        subtitle = "${item.description(res)}\n${summary(res, item.preview)}",
        onClick = { onCreate(item.copy(preview = item.preview.copy(title = item.title(res)))) },
    )
}

/** «4 apps instaladas · 14 webs · 45 min al día · De 22:00 a 07:00»: lo que el perfil tendrá en este teléfono. */
internal fun summary(res: Resources, profile: Profile): String {
    val parts = buildList {
        val allow = profile.mode == BlockMode.ALLOW_ONLY
        add(res.getQuantityString(if (allow) R.plurals.templates_only_apps else R.plurals.templates_installed_apps, profile.apps.size, profile.apps.size))
        if (profile.webs.isNotEmpty()) add(res.getQuantityString(R.plurals.templates_webs, profile.webs.size, profile.webs.size))
        profile.limit?.let { add(res.getString(R.string.templates_per_day, formatAmountOfTime(it.amount.toLong()))) }
        profile.intervals.firstOrNull()?.let { add(timeRangeText(res, it.startMinute, it.endMinute)) }
    }
    return parts.joinToString(" · ")
}
