package com.focusguard.ui.protection

import androidx.compose.ui.res.stringResource
import com.focusguard.R
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.focusguard.decision.Fix
import com.focusguard.decision.Problem
import com.focusguard.decision.Severity
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen

/** Solucionador de problemas (O2): lo que falta, de lo imprescindible a lo recomendable, con un botón que lleva a arreglarlo. */
@Composable
fun TroubleshooterScreen(viewModel: TroubleshooterViewModel, onFix: (Fix) -> Unit, onBack: () -> Unit) {
    // Se vuelve a comprobar al regresar de los ajustes del sistema.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    TroubleshooterContent(viewModel.problems, onFix, onBack)
}

@Composable
internal fun TroubleshooterContent(problems: List<Problem>?, onFix: (Fix) -> Unit, onBack: () -> Unit) {
    FgScreen(stringResource(R.string.protection_troubleshoot), onBack = onBack) {
        when {
            problems == null -> item { FgNote(stringResource(R.string.protection_checking)) }
            problems.isEmpty() -> item {
                FgHero(
                    stringResource(R.string.protection_all_good),
                    body = stringResource(R.string.protection_fix_all_good_body),
                    accent = true,
                )
            }
            else -> {
                item { FgNote(stringResource(R.string.protection_fix_intro)) }
                val required = problems.filter { it.severity == Severity.REQUIRED }
                val recommended = problems.filter { it.severity != Severity.REQUIRED }
                if (required.isNotEmpty()) item(key = "required") { ProblemGroup(stringResource(R.string.protection_fix_required), required, onFix) }
                if (recommended.isNotEmpty()) item(key = "recommended") { ProblemGroup(stringResource(R.string.protection_fix_recommended), recommended, onFix) }
            }
        }
    }
}

@Composable
private fun ProblemGroup(header: String, problems: List<Problem>, onFix: (Fix) -> Unit) {
    FgGroup(header = header) {
        problems.forEach { problem ->
            val texts = problem.fix.texts()
            FgRow(
                texts.title, subtitle = texts.reason,
                trailing = { TextButton(onClick = { onFix(problem.fix) }) { Text(texts.action) } },
            )
        }
    }
}
