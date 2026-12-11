package app.rostro.core.recognition.matcher

import kotlin.math.roundToInt

/**
 * Converte distância em uma porcentagem legível: 100% = idêntico, 60% = no limiar,
 * caindo até 0% em 1,6x o limiar.
 */
object ConfidencePolicy {
    fun fromDistance(distance: Float, threshold: Float): Int {
        if (threshold <= 0f) return 0
        val value = if (distance <= threshold) {
            100f - 40f * (distance / threshold)
        } else {
            60f - 60f * ((distance - threshold) / (0.6f * threshold))
        }
        return value.coerceIn(0f, 100f).roundToInt()
    }
}
