package app.rostro.core.data.contract

import app.rostro.core.data.model.RecognitionEntry
import kotlinx.coroutines.flow.StateFlow

interface IRecognitionLog {
    val revision: StateFlow<Int>

    fun add(personId: Long?, name: String?, confidence: Int?, distance: Float?, at: Long)
    fun recent(limit: Int): List<RecognitionEntry>
    fun countSince(since: Long): Int
    fun clear()
}
