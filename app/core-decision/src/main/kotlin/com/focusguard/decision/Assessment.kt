package com.focusguard.decision

/** Qué tanto pesa el hábito según el test (L6). */
enum class AssessmentBand { LOW, MODERATE, HIGH, VERY_HIGH }

/** Cómo va respecto a la vez anterior: [points] es la diferencia, siempre positiva (0 si es igual). */
data class AssessmentChange(val trend: Trend, val points: Int) {
    enum class Trend { BETTER, WORSE, SAME }
}

/**
 * Test de adicción (L6): diez preguntas sobre el último mes, cada una de 0 («nunca») a 4 («casi siempre»), que suman de 0 a 40. Las preguntas
 * son propias y no vienen de un test clínico: sirve para ver cómo vas y compararte contigo mismo con el tiempo, no para diagnosticar.
 */
object Assessment {
    const val MAX_SCORE = 40

    /** Cuántas preguntas y cuántas respuestas posibles hay; los textos, en este orden, los pone la pantalla. */
    const val QUESTION_COUNT = 10
    const val OPTION_COUNT = 5

    /** La puntuación, o `null` si falta alguna respuesta, sobra alguna o alguna está fuera de 0 a 4. */
    fun score(answers: List<Int?>): Int? {
        if (answers.size != QUESTION_COUNT) return null
        var total = 0
        for (answer in answers) {
            if (answer == null || answer !in 0 until OPTION_COUNT) return null
            total += answer
        }
        return total
    }

    fun band(score: Int): AssessmentBand = when {
        score < 10 -> AssessmentBand.LOW
        score < 20 -> AssessmentBand.MODERATE
        score < 30 -> AssessmentBand.HIGH
        else -> AssessmentBand.VERY_HIGH
    }

    /** Cómo va respecto a la vez anterior; `null` si es la primera. */
    fun comparison(previous: Int?, current: Int): AssessmentChange? = when {
        previous == null -> null
        current < previous -> AssessmentChange(AssessmentChange.Trend.BETTER, previous - current)
        current > previous -> AssessmentChange(AssessmentChange.Trend.WORSE, current - previous)
        else -> AssessmentChange(AssessmentChange.Trend.SAME, 0)
    }
}
