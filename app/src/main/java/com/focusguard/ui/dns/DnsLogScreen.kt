package com.focusguard.ui.dns

import androidx.compose.ui.res.pluralStringResource
import android.content.res.Resources
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.R
import com.focusguard.data.DnsDay
import com.focusguard.data.DnsQueryEntity
import com.focusguard.dns.DnsTally
import com.focusguard.ui.components.ChipChoices
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.streak.StreakText
import java.time.LocalDate

class DnsLogActions(val selectDay: (Long) -> Unit, val showBlocked: (Boolean) -> Unit, val clear: () -> Unit)

@Composable
fun DnsLogScreen(viewModel: DnsLogViewModel, onBack: () -> Unit) {
    val days by viewModel.days.collectAsStateWithLifecycle()
    val selected by viewModel.selectedDay.collectAsStateWithLifecycle()
    val blocked by viewModel.showBlocked.collectAsStateWithLifecycle()
    val hosts by viewModel.hosts.collectAsStateWithLifecycle()
    DnsLogContent(
        days, selected, blocked, hosts, remember(days) { viewModel.today },
        DnsLogActions(viewModel::selectDay, viewModel::showBlocked, viewModel::clear),
        onBack = onBack,
    )
}

@Composable
internal fun DnsLogContent(
    days: List<DnsDay>,
    selected: Long?,
    showBlocked: Boolean,
    hosts: List<DnsQueryEntity>,
    today: Long,
    actions: DnsLogActions,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
) {
    val res = LocalContext.current.resources
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.dns_log_clear_title)) },
            text = { Text(stringResource(R.string.dns_log_clear_text)) },
            confirmButton = { TextButton(onClick = { confirmClear = false; actions.clear() }) { Text(stringResource(R.string.dns_log_clear)) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
    FgScreen(stringResource(R.string.dns_log_title), modifier, onBack = onBack, snackbar = snackbar) {
        item {
            FgNote(stringResource(R.string.dns_log_note))
        }
        if (days.isEmpty()) {
            item { FgNote(stringResource(R.string.dns_log_empty)) }
            return@FgScreen
        }
        item {
            FgGroup(header = stringResource(R.string.dns_log_day)) {
                FgCell {
                    ChipChoices(
                        options = days.map { it.day to dayLabel(res, it.day, today) },
                        selected = selected ?: days.first().day,
                        onSelect = actions.selectDay,
                    )
                }
            }
        }
        val day = days.firstOrNull { it.day == selected } ?: days.first()
        item {
            FgGroup {
                FgRow(stringResource(R.string.dns_log_blocked), value = pluralStringResource(R.plurals.dns_log_queries, day.blocked, day.blocked))
                FgRow(stringResource(R.string.dns_log_allowed), value = pluralStringResource(R.plurals.dns_log_queries, day.allowed, day.allowed))
            }
        }
        item {
            FgGroup(header = stringResource(R.string.dns_log_view)) {
                FgCell {
                    ChipChoices(
                        options = listOf(true to stringResource(R.string.dns_log_blocked), false to stringResource(R.string.dns_log_allowed)),
                        selected = showBlocked,
                        onSelect = actions.showBlocked,
                    )
                }
            }
        }
        if (hosts.isEmpty()) {
            item { FgNote(if (showBlocked) stringResource(R.string.dns_log_none_blocked) else stringResource(R.string.dns_log_none_allowed)) }
        } else {
            item {
                val others = stringResource(R.string.dns_other_domains)
                    FgGroup { hosts.forEach { FgRow(if (it.host == DnsTally.OTHERS) others else it.host, value = pluralStringResource(R.plurals.dns_log_times, it.count, it.count)) } }
            }
        }
        item { FgGroup { FgActionRow(stringResource(R.string.dns_log_clear_row), { confirmClear = true }, danger = true) } }
    }
}

private fun dayLabel(res: Resources, day: Long, today: Long) = when (day) {
    today -> res.getString(R.string.dns_log_today)
    today - 1 -> res.getString(R.string.dns_log_yesterday)
    else -> StreakText.date(res, LocalDate.ofEpochDay(day))
}
