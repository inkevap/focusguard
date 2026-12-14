package com.focusguard.ui.assessment

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focusguard.R
import com.focusguard.data.AssessmentResultEntity
import com.focusguard.data.SavedResult
import com.focusguard.decision.Assessment
import com.focusguard.ui.bandAdvice
import com.focusguard.ui.bandLabel
import com.focusguard.ui.comparisonText
import com.focusguard.ui.components.FgActionRow
import com.focusguard.ui.components.FgGroup
import com.focusguard.ui.components.FgHero
import com.focusguard.ui.components.FgNote
import com.focusguard.ui.components.FgProgress
import com.focusguard.ui.components.FgRadioGroup
import com.focusguard.ui.components.FgRow
import com.focusguard.ui.components.FgScreen
import com.focusguard.ui.components.PrimaryButton
import com.focusguard.ui.components.SubPageHost
import com.focusguard.ui.components.rememberMessageSnackbar
import com.focusguard.ui.formatLocal
import com.focusguard.ui.icons.FgIcons
import com.focusguard.ui.list
import com.focusguard.ui.profiles.BottomAction
import java.time.Instant

class AssessmentActions(
    val answer: (question: Int, value: Int) -> Unit,
    val finish: () -> Unit,
    val upload: () -> Unit,
    val again: () -> Unit,
    val clearHistory: () -> Unit,
    val openProgram: () -> Unit,
    val openUrge: () -> Unit,
)


@Composable
fun AssessmentScreen(viewModel: AssessmentViewModel, onBack: () -> Unit, onProgram: () -> Unit, onUrge: () -> Unit) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    val signedIn by viewModel.signedIn.collectAsStateWithLifecycle()
    val snackbar = rememberMessageSnackbar(viewModel.message, viewModel::clearMessage)
    val actions = AssessmentActions(viewModel::answer, viewModel::finish, viewModel::upload, viewModel::again, viewModel::clearHistory, onProgram, onUrge)
    val saved = viewModel.result
    if (saved == null) {
        AssessmentQuestions(viewModel.answers, viewModel.busy, actions, onBack = onBack, snackbar = snackbar)
    } else {
        AssessmentResult(saved, history, signedIn, viewModel.busy, actions, onBack = onBack, snackbar = snackbar)
    }
}

@Composable
internal fun AssessmentQuestions(
    answers: List<Int?>,
    busy: Boolean,
    actions: AssessmentActions,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    snackbar: SnackbarHostState? = null,
) {
    val answered = answers.count { it != null }
    val res = LocalContext.current.resources
    val questions = res.list(R.array.assessment_questions)
    val options = res.list(R.array.assessment_options)
    FgScreen(
        stringResource(R.string.progress_test), modifier, onBack = onBack, snackbar = snackbar,
        bottomBar = {
            BottomAction { PrimaryButton(stringResource(R.string.assessment_see_result), actions.finish, Modifier.fillMaxWidth(), enabled = answered == Assessment.QUESTION_COUNT && !busy) }
        },
    ) {
        item {
            FgHero(
                stringResource(R.string.assessment_intro),
                body = stringResource(R.string.assessment_intro_body, stringResource(R.string.assessment_disclaimer)),
                pill = stringResource(R.string.assessment_answered, answered, Assessment.QUESTION_COUNT),
                extra = { FgProgress({ answered.toFloat() / Assessment.QUESTION_COUNT }, Modifier.fillMaxWidth().padding(top = 8.dp)) },
            )
        }
        questions.forEachIndexed { index, question ->
            item(key = "q$index") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${index + 1}. $question", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 16.dp))
                    FgRadioGroup(
                        options = options.mapIndexed { value, label -> Triple<Int?, String, String?>(value, label, null) },
                        selected = answers[index],
                        onSelect = { value -> value?.let { actions.answer(index, it) } },
                    )
                }
            }
        }
    }
}

private enum class ResultPage(@StringRes val title: Int) { HISTORY(R.string.assessment_history) }

@Composable
internal fun AssessmentResult(
    saved: SavedResult,
    history: List<AssessmentResultEntity>,
    signedIn: Boolean,
    busy: Boolean,
    actions: AssessmentActions,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    snackbar: SnackbarHostState? = null,
) {
    val band = Assessment.band(saved.score)
    val res = LocalContext.current.resources
    val uploaded = history.firstOrNull { it.id == saved.id }?.uploaded == true
    var confirmClear by remember { mutableStateOf(false) }
    var page by rememberSaveable { mutableStateOf<ResultPage?>(null) }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.assessment_delete_title)) },
            text = { Text(stringResource(R.string.assessment_delete_body)) },
            confirmButton = { TextButton(onClick = { confirmClear = false; actions.clearHistory() }) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
    SubPageHost(
        page = page,
        onBack = { page = null },
        root = {
            FgScreen(stringResource(R.string.assessment_result), modifier, onBack = onBack, snackbar = snackbar) {
                item {
                    FgHero(
                        title = stringResource(R.string.assessment_level, bandLabel(res, band).lowercase()),
                        number = stringResource(R.string.assessment_score, saved.score, Assessment.MAX_SCORE),
                        body = listOfNotNull(bandAdvice(res, band), Assessment.comparison(saved.previous, saved.score)?.let { comparisonText(res, it) }).joinToString(" "),
                    )
                }
                item { FgNote(stringResource(R.string.assessment_disclaimer), Modifier.padding(horizontal = 16.dp)) }
                item {
                    FgGroup(header = stringResource(R.string.assessment_now_what)) {
                        FgRow(stringResource(R.string.progress_recovery), icon = FgIcons.Leaf, onClick = actions.openProgram)
                        FgRow(stringResource(R.string.assessment_urge_now), icon = FgIcons.Wind, onClick = actions.openUrge)
                    }
                }
                item {
                    when {
                        uploaded -> FgGroup(header = stringResource(R.string.assessment_account)) { FgRow(stringResource(R.string.assessment_saved)) }
                        signedIn -> FgGroup(
                            header = stringResource(R.string.assessment_account),
                            footer = stringResource(R.string.assessment_upload_footer),
                        ) { FgActionRow(stringResource(R.string.assessment_upload), actions.upload, enabled = !busy) }
                        else -> FgGroup(
                            header = stringResource(R.string.assessment_account),
                            footer = stringResource(R.string.assessment_no_account),
                        ) {}
                    }
                }
                item {
                    FgGroup {
                        if (history.size > 1) FgRow(stringResource(ResultPage.HISTORY.title), value = history.size.toString(), onClick = { page = ResultPage.HISTORY })
                        FgActionRow(stringResource(R.string.assessment_again), actions.again)
                        FgActionRow(stringResource(R.string.assessment_delete_mine), { confirmClear = true }, danger = true)
                    }
                }
            }
        },
        sub = { p ->
            FgScreen(stringResource(p.title), modifier, onBack = { page = null }, snackbar = snackbar) {
                item {
                    FgGroup {
                        history.forEach { FgRow(formatLocal(Instant.ofEpochMilli(it.takenMs), withDay = true), value = stringResource(R.string.assessment_score, it.score, Assessment.MAX_SCORE)) }
                    }
                }
            }
        },
    )
}
