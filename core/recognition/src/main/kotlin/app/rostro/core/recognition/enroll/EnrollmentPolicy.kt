package app.rostro.core.recognition.enroll

import app.rostro.core.data.model.GalleryEntry
import app.rostro.core.recognition.matcher.FaceMatcher

sealed interface EnrollmentVerdict {
    data object Ok : EnrollmentVerdict

    /** As fotos não parecem ser da mesma pessoa (ou alguma saiu ruim). */
    data class Inconsistent(val spread: Float) : EnrollmentVerdict

    /** Rosto muito parecido com alguém já cadastrado. */
    data class Similar(val personId: Long, val name: String, val distance: Float) : EnrollmentVerdict
}

object EnrollmentPolicy {
    const val MIN_NAME = 2

    val poses: List<String> = listOf(
        "Olhe de frente, rosto no centro do círculo.",
        "Ainda de frente, afaste-se um passo.",
        "Gire só um pouco para a esquerda.",
        "Gire só um pouco para a direita.",
        "De frente de novo, chegue um pouco mais perto.",
    )

    fun isValidName(value: String): Boolean = value.trim().length >= MIN_NAME

    fun evaluate(vectors: List<FloatArray>, gallery: List<GalleryEntry>, maxSpread: Float, similarThreshold: Float): EnrollmentVerdict {
        val spread = spread(vectors)
        if (spread > maxSpread) return EnrollmentVerdict.Inconsistent(spread)
        var nearest: Pair<GalleryEntry, Float>? = null
        for (vector in vectors) {
            for (entry in gallery) {
                val d = FaceMatcher.distance(vector, entry.vector)
                if (nearest == null || d < nearest.second) nearest = entry to d
            }
        }
        val found = nearest ?: return EnrollmentVerdict.Ok
        return if (found.second < similarThreshold) {
            EnrollmentVerdict.Similar(found.first.personId, found.first.name, found.second)
        } else {
            EnrollmentVerdict.Ok
        }
    }

    /** Maior distância entre duas fotos do mesmo cadastro. */
    fun spread(vectors: List<FloatArray>): Float {
        var worst = 0f
        for (i in vectors.indices) for (j in i + 1 until vectors.size) {
            worst = maxOf(worst, FaceMatcher.distance(vectors[i], vectors[j]))
        }
        return worst
    }
}
