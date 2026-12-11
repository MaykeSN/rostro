package app.rostro.feature.recognize.state

/** Caixa do rosto em pixels do quadro de análise. */
data class FaceFrame(val x: Int, val y: Int, val width: Int, val height: Int, val frameWidth: Int, val frameHeight: Int)

sealed interface Reading {
    data object NoFace : Reading
    data object Searching : Reading
    data class Known(val personId: Long, val name: String, val confidence: Int, val avatar: ByteArray?) : Reading
    data object Unknown : Reading
}

data class Sighting(val personId: Long?, val name: String?, val avatar: ByteArray?, val confidence: Int?, val at: Long)

sealed interface RecognizeUiState {
    data object Loading : RecognizeUiState
    data object NoModel : RecognizeUiState
    data class Failed(val message: String) : RecognizeUiState
    data class Live(
        val face: FaceFrame?,
        val reading: Reading,
        val galleryPeople: Int,
        val modelName: String,
        val sightings: List<Sighting>,
        val latencyMs: Long?,
        /** Distância até a pessoa mais próxima do banco e o limiar de aceite (diagnóstico). */
        val nearest: Float? = null,
        val threshold: Float = 0f,
    ) : RecognizeUiState
}
