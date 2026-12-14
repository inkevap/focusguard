package com.focusguard.ui.settings

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Resources
import android.widget.Toast
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.focusguard.BuildConfig
import com.focusguard.R
import com.focusguard.decision.Fault
import com.focusguard.ui.appLocale
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.profiles.GroupStack
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun at(res: Resources, ms: Long): String =
    DateTimeFormatter.ofPattern(res.getString(R.string.fault_time_pattern), appLocale()).format(Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()))

private fun Fault.times(res: Resources): String =
    if (count == 1) at(res, lastMs) else res.getQuantityString(R.plurals.fault_times, count, count, at(res, firstMs), at(res, lastMs))

/** El registro como texto plano, el más reciente primero: para pegarlo donde haga falta. */
internal fun faultText(res: Resources, log: List<Fault>): String = buildString {
    append(res.getString(R.string.fault_header, BuildConfig.VERSION_NAME)).append('\n')
    log.asReversed().forEach { append("\n[${it.source}] ${it.times(res)}\n${it.message}\n") }
}

/**
 * El registro de fallos de la app (el más reciente arriba). Sirve para saber qué falló aunque haya pasado tiempo: se guarda solo en el teléfono y solo sale
 * de él si se copia.
 */
@Composable
internal fun FaultLogContent(log: List<Fault>, onClear: () -> Unit) {
    val context = LocalContext.current
    GroupStack {
        FgNote(pluralStringResource(R.plurals.fault_recent_note, com.focusguard.decision.FaultLog.MAX_ENTRIES, com.focusguard.decision.FaultLog.MAX_ENTRIES))
        if (log.isEmpty()) {
            FgGroup { FgCell { Text(stringResource(R.string.fault_none), style = MaterialTheme.typography.bodyMedium) } }
        } else {
            FgGroup {
                FgActionRow(stringResource(R.string.fault_copy), { copy(context, faultText(context.resources, log)) }, subtitle = stringResource(R.string.fault_copy_hint))
                FgActionRow(stringResource(R.string.fault_clear), onClear, danger = true)
            }
            FgGroup {
                log.asReversed().forEach { fault ->
                    FgCell {
                        Text(fault.source, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                        Text(fault.times(context.resources), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(fault.message, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

private fun copy(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.fault_clip_label), text))
    Toast.makeText(context, context.getString(R.string.fault_copied), Toast.LENGTH_SHORT).show()
}
