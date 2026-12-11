package app.rostro.feature.enroll.state

sealed interface EnrollUiState {
    data object Loading : EnrollUiState
    data object NoModel : EnrollUiState
    data class Failed(val message: String) : EnrollUiState

    data class Details(val name: String = "", val note: String = "") : EnrollUiState

    data class Capturing(
        val name: String,
        val note: String,
        val shots: Int,
        val total: Int,
        val faceSeen: Boolean,
        val busy: Boolean,
        val notice: String?,
        val lastThumb: ByteArray?,
    ) : EnrollUiState

    data class Review(val name: String, val issue: EnrollIssue, val shots: Int) : EnrollUiState

    data class Saving(val name: String) : EnrollUiState

    data class Done(val personId: Long, val name: String, val avatar: ByteArray?, val shots: Int) : EnrollUiState
}

sealed interface EnrollIssue {
    data class Inconsistent(val spread: Float) : EnrollIssue
    data class Similar(val name: String, val distance: Float) : EnrollIssue
}
