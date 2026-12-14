package com.focusguard.decision

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AssessmentTest {
    private fun answers(value: Int?) = List(Assessment.QUESTION_COUNT) { value }

    @Test fun haceFaltaContestarLasDiezYElMaximoEsCuarenta() {
        assertEquals(10, Assessment.QUESTION_COUNT)
        assertEquals(5, Assessment.OPTION_COUNT)
        assertEquals(Assessment.MAX_SCORE, Assessment.score(answers(4)))
        assertEquals(0, Assessment.score(answers(0)))
    }

    @Test fun laPuntuacionEsLaSumaDeLasRespuestas() {
        assertEquals(1 + 2 + 3 + 4 + 0 + 1 + 2 + 3 + 4 + 0, Assessment.score(listOf(1, 2, 3, 4, 0, 1, 2, 3, 4, 0)))
    }

    @Test fun sinTodasLasRespuestasOFueraDeRangoNoHayPuntuacion() {
        assertNull(Assessment.score(emptyList()))
        assertNull(Assessment.score(answers(2).dropLast(1)))
        assertNull(Assessment.score(answers(2) + 1))
        assertNull(Assessment.score(answers(2).toMutableList().also { it[3] = null }))
        assertNull(Assessment.score(answers(2).toMutableList().also { it[0] = 5 }))
        assertNull(Assessment.score(answers(2).toMutableList().also { it[0] = -1 }))
    }

    @Test fun losTramosCubrenDe0A40SinHuecosNiSolapes() {
        assertEquals(AssessmentBand.LOW, Assessment.band(0))
        assertEquals(AssessmentBand.LOW, Assessment.band(9))
        assertEquals(AssessmentBand.MODERATE, Assessment.band(10))
        assertEquals(AssessmentBand.MODERATE, Assessment.band(19))
        assertEquals(AssessmentBand.HIGH, Assessment.band(20))
        assertEquals(AssessmentBand.HIGH, Assessment.band(29))
        assertEquals(AssessmentBand.VERY_HIGH, Assessment.band(30))
        assertEquals(AssessmentBand.VERY_HIGH, Assessment.band(Assessment.MAX_SCORE))
    }

    @Test fun lasComparacionesSeDicenSinJuzgar() {
        assertNull(Assessment.comparison(null, 20))
        assertEquals(AssessmentChange(AssessmentChange.Trend.BETTER, 5), Assessment.comparison(25, 20))
        assertEquals(AssessmentChange(AssessmentChange.Trend.BETTER, 1), Assessment.comparison(21, 20))
        assertEquals(AssessmentChange(AssessmentChange.Trend.WORSE, 2), Assessment.comparison(10, 12))
        assertEquals(AssessmentChange(AssessmentChange.Trend.SAME, 0), Assessment.comparison(7, 7))
    }
}
