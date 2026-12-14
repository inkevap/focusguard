package com.focusguard.ui

import com.focusguard.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.focusguard.decision.Onboarding
import com.focusguard.decision.OnboardingGoal
import com.focusguard.decision.OnboardingWhen
import com.focusguard.permissions.Permission
import com.focusguard.ui.categoryLabel
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgCell
import com.focusguard.ui.components.FgCheckRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.goalHint
import com.focusguard.ui.goalLabel
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.profiles.BottomAction
import com.focusguard.ui.whenHint
import com.focusguard.ui.whenLabel

internal const val ONBOARDING_STEPS = 9

/**
 * Asistente de la primera vez (O3): qué hace la app y qué no, qué quieres conseguir, qué cuidar, cuándo, contenido adulto, compañero,
 * modo estricto, permisos y una prueba del bloqueo. Cada paso cabe en una pantalla; se puede volver atrás, saltarlo todo y repetirlo
 * desde Ajustes. El primer perfil queda creado y se puede cambiar después. El asistente no apaga ninguna protección: lo único que
 * hace es crear un perfil, así que repetirlo no se salta las aprobaciones.
 */
@Composable
fun OnboardingScreen(
    granted: Map<Permission, Boolean>,
    onGrant: (Permission) -> Unit,
    onTestLock: () -> Unit,
    onFinish: (categories: Set<String>, whenToBlock: OnboardingWhen) -> Unit,
    onSkip: () -> Unit,
    startStep: Int = 0,
) {
    var step by rememberSaveable { mutableIntStateOf(startStep) }
    var goal by rememberSaveable { mutableStateOf<OnboardingGoal?>(null) }
    var categories by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var whenToBlock by rememberSaveable { mutableStateOf(OnboardingWhen.WORK_HOURS) }
    val last = step == ONBOARDING_STEPS - 1

    val res = LocalContext.current.resources
    FgScreen(
        title = stepTitle(step),
        large = true,
        bottomBar = {
            BottomAction {
                PrimaryButton(
                    text = if (last) stringResource(R.string.onboarding_finish) else if (step == 0) stringResource(R.string.onboarding_start) else stringResource(R.string.onboarding_next),
                    onClick = { if (last) onFinish(categories, whenToBlock) else step++ },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (step > 0) TextButton(onClick = { step-- }) { Text(stringResource(R.string.onboarding_back)) } else Spacer(Modifier)
                    TextButton(onClick = onSkip) { Text(stringResource(R.string.onboarding_skip)) }
                }
            }
        },
    ) {
        item { FgNote(stringResource(R.string.onboarding_step, step + 1, ONBOARDING_STEPS), Modifier.padding(horizontal = 4.dp)) }
        when (step) {
            0 -> {
                item {
                    Text(
                        stringResource(R.string.onboarding_welcome),
                        style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                item {
                    InfoGroup(
                        stringResource(R.string.onboarding_what),
                        stringResource(R.string.onboarding_does),
                        stringResource(R.string.onboarding_does_not),
                    )
                }
            }
            1 -> item {
                FgRadioGroup<OnboardingGoal?>(
                    options = OnboardingGoal.entries.map { Triple<OnboardingGoal?, String, String?>(it, goalLabel(res, it), goalHint(res, it)) },
                    selected = goal,
                    onSelect = { picked ->
                        picked?.let {
                            goal = it
                            categories = it.categoryIds
                            whenToBlock = it.whenToBlock
                        }
                    },
                    footer = stringResource(R.string.onboarding_goal_footer),
                )
            }
            2 -> item {
                FgGroup(footer = stringResource(R.string.onboarding_categories_footer)) {
                    Onboarding.SUGGESTED_CATEGORIES.forEach { category ->
                        FgCheckRow(
                            title = categoryLabel(res, category),
                            checked = category.id in categories,
                            onCheckedChange = { categories = if (it) categories + category.id else categories - category.id },
                        )
                    }
                }
            }
            3 -> item {
                FgRadioGroup(
                    options = OnboardingWhen.entries.map { Triple<OnboardingWhen, String, String?>(it, whenLabel(res, it), whenHint(res, it)) },
                    selected = whenToBlock,
                    onSelect = { whenToBlock = it },
                    footer = stringResource(R.string.onboarding_hours_footer),
                )
            }
            4 -> item {
                InfoGroup(
                    null,
                    stringResource(R.string.onboarding_adult),
                    stringResource(R.string.onboarding_adult_off),
                )
            }
            5 -> item {
                InfoGroup(
                    null,
                    stringResource(R.string.onboarding_partner),
                    stringResource(R.string.onboarding_partner_later),
                )
            }
            6 -> item {
                InfoGroup(
                    null,
                    stringResource(R.string.onboarding_strict),
                    stringResource(R.string.onboarding_strict_later),
                    stringResource(R.string.onboarding_emergency),
                )
            }
            7 -> item { PermissionRows(Permission.entries.filter { it.required }, granted, onGrant) }
            else -> {
                item {
                    InfoGroup(
                        null,
                        stringResource(R.string.onboarding_try),
                    )
                }
                item { FgGroup { FgActionRow(stringResource(R.string.onboarding_see_block), onTestLock) } }
            }
        }
    }
}

@Composable
private fun stepTitle(step: Int) = when (step) {
    0 -> stringResource(R.string.onboarding_title_welcome)
    1 -> stringResource(R.string.onboarding_title_goal)
    2 -> stringResource(R.string.onboarding_title_care)
    3 -> stringResource(R.string.onboarding_title_when)
    4 -> stringResource(R.string.onboarding_title_adult)
    5 -> stringResource(R.string.onboarding_title_partner)
    6 -> stringResource(R.string.onboarding_title_strict)
    7 -> stringResource(R.string.onboarding_title_permissions)
    else -> stringResource(R.string.onboarding_title_try)
}

/** Un grupo de párrafos cortos. */
@Composable
private fun InfoGroup(header: String?, vararg paragraphs: String) {
    FgGroup(header = header) {
        paragraphs.forEach { FgCell { Text(it, style = MaterialTheme.typography.bodyMedium) } }
    }
}

/** Android pide que actives tú estos permisos: cada fila abre su pantalla de ajustes y, al volver, se comprueba sola. */
@Composable
private fun PermissionRows(permissions: List<Permission>, granted: Map<Permission, Boolean>, onGrant: (Permission) -> Unit) {
    FgGroup(footer = stringResource(R.string.onboarding_permissions_footer)) {
        permissions.forEach { permission ->
            val info = permission.info()
            val ok = granted[permission] == true
            FgRow(
                info.title, subtitle = info.reason,
                icon = if (ok) FgIcons.CheckCircle else FgIcons.Warning,
                iconColor = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                value = if (ok) stringResource(R.string.common_done) else null,
                trailing = if (ok) null else {
                    { TextButton(onClick = { onGrant(permission) }) { Text(info.action) } }
                },
            )
        }
    }
}
