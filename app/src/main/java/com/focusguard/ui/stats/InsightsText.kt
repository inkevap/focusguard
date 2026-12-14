package com.focusguard.ui.stats

import android.content.res.Resources
import com.focusguard.R
import com.focusguard.decision.Change
import com.focusguard.decision.Trend
import com.focusguard.ui.formatAmountOfTime

/** Los textos de los insights, aparte para probarlos sin Android. */
internal object InsightsText {

    fun trend(res: Resources, trend: Trend) = when (trend) {
        Trend.BETTER -> res.getString(R.string.trend_better)
        Trend.SAME -> res.getString(R.string.trend_same)
        Trend.WORSE -> res.getString(R.string.trend_worse)
        Trend.NO_DATA -> res.getString(R.string.trend_no_data)
    }

    /** «12 % menos que ayer», «5 % más que…», «Igual que…»; «Sin datos de…» sin con qué comparar. */
    fun change(res: Resources, change: Change, than: String): String {
        val percent = change.percent ?: return res.getString(R.string.change_no_data, than)
        return when {
            percent == 0 -> res.getString(R.string.change_same, than)
            percent < 0 -> res.getString(R.string.change_less, -percent, than)
            else -> res.getString(R.string.change_more, percent, than)
        }
    }

    fun minutes(ms: Long) = formatAmountOfTime(ms / 60_000)
}
