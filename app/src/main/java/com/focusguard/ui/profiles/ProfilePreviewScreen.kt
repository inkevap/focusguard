package com.focusguard.ui.profiles

import android.content.res.Resources
import androidx.compose.ui.platform.LocalContext
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.decision.LimitProgress
import com.focusguard.decision.ProfileStatus
import com.focusguard.model.BlockMode
import com.focusguard.model.LimitKind
import com.focusguard.model.Profile
import com.focusguard.model.ProfileUsage
import com.focusguard.ui.components.AppRow
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.rememberAppLabels
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatAmountOfTime
import com.focusguard.ui.formatLocal
import com.focusguard.ui.rememberTrustedNowMs

/** Lo que enseña la vista previa de un perfil (E11). */
internal data class ProfilePreviewState(
    val profile: Profile,
    val status: ProfileStatus,
    val limit: LimitProgress?,
    /** Con el modo estricto activo no se puede editar: se ve el perfil, no se abre el editor. */
    val editLocked: Boolean = false,
    val pauses: List<PauseRecord> = emptyList(),
)

@Composable
fun ProfilePreviewScreen(viewModel: ProfilePreviewViewModel, profileId: Long, onEdit: () -> Unit, onBack: () -> Unit) {
    val profile by remember(profileId) { viewModel.profile(profileId) }.collectAsStateWithLifecycle(null)
    val nowMs = rememberTrustedNowMs(30_000L)
    val hasLimit = profile?.limit != null
    // Sin el uso cargado no se pinta el límite: enseñaría cero un instante aunque esté agotado.
    val usage by produceState<Map<Long, ProfileUsage>?>(null, nowMs, hasLimit) { value = if (hasLimit) viewModel.usage() else emptyMap() }
    val pauseHistory by remember(profileId) { viewModel.pauseHistory(profileId) }.collectAsStateWithLifecycle(emptyList())
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(message, viewModel::clearMessage)
    val state = remember(profile, usage, nowMs, pauseHistory) {
        val loaded = usage
        if (loaded == null) null else profile?.let { p -> viewModel.state(p, loaded[p.id], nowMs).copy(pauses = pauseHistory) }
    }
    if (state == null) {
        // Mientras carga no hay nada que decir; solo si el perfil no existe se avisa.
        FgScreen(stringResource(R.string.preview_title), onBack = onBack, snackbar = snackbar) {
            if (profile == null && usage != null) item { FgNote(stringResource(R.string.preview_gone), Modifier.padding(horizontal = 16.dp)) }
        }
    } else {
        ProfilePreviewContent(state, onEdit, { viewModel.pause(profileId, it) }, { viewModel.resume(profileId) }, onBack = onBack, snackbar = snackbar)
    }
}

@Composable
internal fun ProfilePreviewContent(
    state: ProfilePreviewState,
    onEdit: () -> Unit,
    onPause: (Int) -> Unit = {},
    onResume: () -> Unit = {},
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
) {
    val profile = state.profile
    val res = LocalContext.current.resources
    FgScreen(stringResource(R.string.preview_title), modifier, onBack = onBack, snackbar = snackbar) {
        item {
            FgHero(
                title = "${profile.emoji} ${profile.title}".trim(),
                body = statusDetail(res, state.status),
                pill = statusLabel(res, state.status),
            )
        }
        item {
            FgGroup(header = stringResource(R.string.preview_how)) {
                FgRow(stringResource(R.string.preview_schedule), subtitle = scheduleSummary(res, profile.intervals))
                conditionsSummary(res, profile)?.let { FgRow(stringResource(R.string.preview_conditions), subtitle = it) }
                profile.limit?.let { FgRow(stringResource(R.string.preview_limit), subtitle = limitValue(res, it)) }
            }
        }
        item {
            FgGroup(header = if (profile.mode == BlockMode.BLOCK) stringResource(R.string.profile_what_blocks) else stringResource(R.string.profile_what_allows)) {
                FgRow(contentSummary(res, profile))
                val appLabels = rememberAppLabels(profile.apps.take(MAX_NAMES))
                appLabels.forEach { (pkg, label) -> FgCell { AppRow(pkg, label) } }
                if (profile.apps.size > MAX_NAMES) FgRow(stringResource(R.string.preview_more, profile.apps.size - MAX_NAMES))
                if (profile.webs.isNotEmpty()) FgRow(profile.webs.take(MAX_NAMES).joinToString(", ") { it.value }, subtitle = stringResource(R.string.profile_webs))
            }
        }
        state.limit?.let { limit -> item { LimitCard(limit) } }
        item { PauseCard(state.status, state.pauses, onPause, onResume, enabled = !state.editLocked) }
        item {
            FgGroup(footer = if (state.editLocked) stringResource(R.string.preview_strict) else null) {
                FgActionRow(stringResource(R.string.preview_edit), onEdit, enabled = !state.editLocked)
            }
        }
    }
}

@Composable
private fun LimitCard(limit: LimitProgress) {
    val opens = limit.kind == LimitKind.OPENS
    val footer = if (limit.exhausted) {
        if (opens) R.string.preview_exhausted_opens else R.string.preview_exhausted_min
    } else {
        if (opens) R.string.preview_used_opens else R.string.preview_used_min
    }
    FgGroup(
        header = stringResource(R.string.preview_limit),
        footer = stringResource(footer, limit.used, limit.allowed),
    ) {
        FgCell {
            FgProgress(
                progress = { (limit.used.toFloat() / limit.allowed).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun statusLabel(res: Resources, status: ProfileStatus) = res.getString(
    when (status) {
        ProfileStatus.Off -> R.string.status_off
        is ProfileStatus.Paused -> R.string.status_paused
        ProfileStatus.Always -> R.string.status_always
        is ProfileStatus.ActiveNow -> R.string.status_active
        is ProfileStatus.StartsIn -> R.string.status_soon
        ProfileStatus.WaitingConditions -> R.string.status_waiting
        ProfileStatus.ActiveByConditions -> R.string.status_active
    },
)

private fun statusDetail(res: Resources, status: ProfileStatus) = when (status) {
    ProfileStatus.Off -> res.getString(R.string.status_off_detail)
    is ProfileStatus.Paused -> res.getString(R.string.status_paused_detail, formatLocal(status.until))
    ProfileStatus.Always -> res.getString(R.string.status_always_detail)
    is ProfileStatus.ActiveNow -> res.getString(R.string.status_ends_in, formatAmountOfTime(status.minutesLeft.toLong()))
    is ProfileStatus.StartsIn -> res.getString(R.string.status_starts_in, formatAmountOfTime(status.minutes.toLong()))
    ProfileStatus.WaitingConditions -> res.getString(R.string.status_waiting_detail)
    ProfileStatus.ActiveByConditions -> res.getString(R.string.status_by_conditions_detail)
}

private const val MAX_NAMES = 8
