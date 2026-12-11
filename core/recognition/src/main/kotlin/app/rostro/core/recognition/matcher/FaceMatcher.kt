package app.rostro.core.recognition.matcher

import app.rostro.core.data.model.GalleryEntry
import kotlin.math.sqrt

sealed interface MatchResult {
    data class Known(val personId: Long, val name: String, val distance: Float, val confidence: Int) : MatchResult
    data class Unknown(val nearestDistance: Float?) : MatchResult
}

/**
 * Compara um vetor com a galeria local (vizinho mais próximo, distância L2).
 * Aceita quando a pessoa mais próxima está abaixo do limiar E com folga sobre a segunda.
 */
class FaceMatcher(private val gallery: List<GalleryEntry>, private val threshold: Float, private val margin: Float) {
    val isEmpty: Boolean get() = gallery.isEmpty()

    fun match(embedding: FloatArray): MatchResult {
        if (gallery.isEmpty()) return MatchResult.Unknown(null)
        val bestPerPerson = HashMap<Long, Pair<String, Float>>()
        for (entry in gallery) {
            val d = distance(embedding, entry.vector)
            val current = bestPerPerson[entry.personId]
            if (current == null || d < current.second) bestPerPerson[entry.personId] = entry.name to d
        }
        val ranked = bestPerPerson.entries.sortedBy { it.value.second }
        val best = ranked.first()
        val bestDistance = best.value.second
        val secondDistance = ranked.getOrNull(1)?.value?.second
        val clearWinner = secondDistance == null || secondDistance - bestDistance >= margin
        return if (bestDistance <= threshold && clearWinner) {
            MatchResult.Known(best.key, best.value.first, bestDistance, ConfidencePolicy.fromDistance(bestDistance, threshold))
        } else {
            MatchResult.Unknown(bestDistance)
        }
    }

    companion object {
        fun distance(a: FloatArray, b: FloatArray): Float {
            if (a.size != b.size) return Float.MAX_VALUE
            var sum = 0f
            for (i in a.indices) {
                val d = a[i] - b[i]
                sum += d * d
            }
            return sqrt(sum)
        }
    }
}
