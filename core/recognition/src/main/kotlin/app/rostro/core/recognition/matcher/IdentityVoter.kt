package app.rostro.core.recognition.matcher

sealed interface Vote {
    data class Confirmed(val personId: Long) : Vote
    data object Unknown : Vote
    data object Undecided : Vote
}

/**
 * Suaviza a leitura quadro a quadro: só confirma uma pessoa (ou "desconhecido") quando ela
 * aparece em [minimum] das últimas [window] leituras.
 */
class IdentityVoter(private val window: Int = WINDOW, private val minimum: Int = MINIMUM) {
    private val history = ArrayDeque<Long?>()

    fun reset() = history.clear()

    fun push(personId: Long?): Vote {
        history.addLast(personId)
        if (history.size > window) history.removeFirst()
        val counts = history.groupingBy { it }.eachCount()
        val top = counts.maxByOrNull { it.value } ?: return Vote.Undecided
        if (top.value < minimum) return Vote.Undecided
        return top.key?.let { Vote.Confirmed(it) } ?: Vote.Unknown
    }

    companion object {
        const val WINDOW = 5
        const val MINIMUM = 2
    }
}
