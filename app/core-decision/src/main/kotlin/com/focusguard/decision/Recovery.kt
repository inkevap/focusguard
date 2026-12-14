package com.focusguard.decision

/** Qué se le pide al usuario en un paso del programa de recuperación (L5). */
enum class StepInput {
    /** Solo leer y marcarlo como hecho. */
    NONE,

    /** Elegir qué lo desencadena, de [UrgeTrigger]. */
    TRIGGERS,

    /** Elegir en qué momentos es más difícil, de [Recovery.MOMENTS]. */
    MOMENTS,

    /** Escribir una frase propia. */
    NOTE,
}

/** Un paso del programa; el título, el texto y los puntos los pone la pantalla según [id]. */
data class RecoveryStep(val id: Int, val input: StepInput)

/** Lo que el usuario contestó en un paso: el día (lógico, desde 1970) en que lo hizo y la respuesta. */
data class StepRecord(val doneDay: Long, val answer: String)

sealed interface StepStatus {
    data class Done(val record: StepRecord) : StepStatus

    /** El siguiente paso, ya disponible. */
    data object Open : StepStatus

    /** Aún no: se abre en [openDay] (un paso por día, para que cada uno se asiente). */
    data class Locked(val openDay: Long?) : StepStatus
}

/**
 * Programa de recuperación por pasos (L5): siete pasos cortos, uno por día como mucho, que llevan de entender el hábito a tener un plan para
 * los momentos difíciles. Todo se guarda solo en el teléfono. El paso siguiente se abre el día después de hacer el anterior.
 */
object Recovery {
    const val MAX_NOTE = 500

    /** Momentos de riesgo que se pueden marcar en el paso 3. Se guardan tal cual en las respuestas: son claves; la pantalla los traduce. */
    val MOMENTS = listOf(
        "Por la noche, en la cama",
        "Al despertar",
        "Solo en casa",
        "En una pausa del trabajo o del estudio",
        "Después de discutir o de un mal día",
        "Aburrido en el sofá",
        "Esperando o de viaje",
    )

    val STEPS = listOf(
        RecoveryStep(1, StepInput.NONE),
        RecoveryStep(2, StepInput.TRIGGERS),
        RecoveryStep(3, StepInput.MOMENTS),
        RecoveryStep(4, StepInput.NOTE),
        RecoveryStep(5, StepInput.NOTE),
        RecoveryStep(6, StepInput.NOTE),
        RecoveryStep(7, StepInput.NONE),
    )

    /**
     * El estado de cada paso con lo hecho hasta ahora ([progress], por número de paso) y el día de hoy. Se hacen en orden: solo el primero
     * pendiente puede estar abierto, y lo está si el anterior se hizo antes de hoy; los demás esperan.
     */
    fun statuses(progress: Map<Int, StepRecord>, today: Long): List<StepStatus> {
        val firstPending = STEPS.firstOrNull { it.id !in progress }?.id
        return STEPS.map { step ->
            val done = progress[step.id]
            when {
                done != null -> StepStatus.Done(done)
                step.id == firstPending -> {
                    val before = progress[step.id - 1]
                    if (before == null || before.doneDay < today) StepStatus.Open else StepStatus.Locked(before.doneDay + 1)
                }
                else -> StepStatus.Locked(null)
            }
        }
    }

    /** ¿Se puede dar por hecho el paso con esta respuesta? Elegir algo o escribir algo cuando el paso lo pide. */
    fun canComplete(step: RecoveryStep, answer: String): Boolean = when (step.input) {
        StepInput.NONE -> true
        StepInput.TRIGGERS, StepInput.MOMENTS -> answer.split(SEPARATOR).any { it.isNotBlank() }
        StepInput.NOTE -> answer.trim().length >= MIN_NOTE
    }

    /**
     * La respuesta tal como se guarda: lo elegido solo puede ser de las opciones del paso (sin repetidos ni inventos) y lo escrito va
     * recortado y en una línea. Es el único sitio que decide qué se guarda; la pantalla y el almacén pasan por aquí.
     */
    fun normalize(step: RecoveryStep, raw: String): String = when (step.input) {
        StepInput.NONE -> ""
        StepInput.TRIGGERS -> encodeChoices(decodeChoices(raw).filter { it in TRIGGER_NAMES }.distinct())
        StepInput.MOMENTS -> encodeChoices(decodeChoices(raw).filter { it in MOMENTS }.distinct())
        StepInput.NOTE -> cleanNote(raw)
    }

    /** La respuesta de un paso de elegir, como texto guardable. */
    fun encodeChoices(choices: Collection<String>): String = choices.joinToString(SEPARATOR.toString())

    fun decodeChoices(answer: String): List<String> = answer.split(SEPARATOR).filter { it.isNotBlank() }

    /** Lo escrito, recortado y en una sola línea, para guardar. */
    fun cleanNote(text: String): String = text.replace(WHITESPACE, " ").trim().take(MAX_NOTE)

    /** Cuántos pasos se hicieron. */
    fun doneCount(progress: Map<Int, StepRecord>) = STEPS.count { progress.containsKey(it.id) }

    private const val SEPARATOR = '|'
    private val TRIGGER_NAMES = UrgeTrigger.entries.map { it.name }.toSet()
    private val WHITESPACE = Regex("\\s+")
    private const val MIN_NOTE = 3
}
