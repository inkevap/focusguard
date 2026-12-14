package com.focusguard.ui.journal

import androidx.compose.runtime.Composable
import com.focusguard.R
import androidx.compose.ui.res.stringResource
import com.focusguard.decision.Mood

internal val Mood.emoji: String
    get() = when (this) {
        Mood.VERY_BAD -> "😣"
        Mood.BAD -> "🙁"
        Mood.OK -> "😐"
        Mood.GOOD -> "🙂"
        Mood.GREAT -> "😄"
    }

internal val Mood.label: String
    @Composable get() = when (this) {
        Mood.VERY_BAD -> stringResource(R.string.mood_very_bad)
        Mood.BAD -> stringResource(R.string.mood_bad)
        Mood.OK -> stringResource(R.string.mood_ok)
        Mood.GOOD -> stringResource(R.string.mood_good)
        Mood.GREAT -> stringResource(R.string.mood_great)
    }
