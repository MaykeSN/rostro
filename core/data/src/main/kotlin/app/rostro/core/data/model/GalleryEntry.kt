package app.rostro.core.data.model

/** Um vetor de rosto guardado, com a pessoa a quem pertence. */
data class GalleryEntry(val personId: Long, val name: String, val vector: FloatArray)
