package app.rostro.core.data.model

data class RecognitionEntry(
    val id: Long,
    val personId: Long?,
    val name: String?,
    val confidence: Int?,
    val distance: Float?,
    val at: Long,
    val avatar: ByteArray?,
) {
    /** Teve identidade confirmada (mesmo que o cadastro tenha sido apagado depois). */
    val known: Boolean get() = name != null
}
