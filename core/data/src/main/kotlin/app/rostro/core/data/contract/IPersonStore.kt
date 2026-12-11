package app.rostro.core.data.contract

import app.rostro.core.data.model.GalleryEntry
import app.rostro.core.data.model.Person
import kotlinx.coroutines.flow.StateFlow

interface IPersonStore {
    /** Muda a cada escrita: telas e o reconhecedor usam para recarregar. */
    val revision: StateFlow<Int>

    fun list(): List<Person>
    fun get(id: Long): Person?
    fun count(): Int
    fun create(name: String, note: String?, avatar: ByteArray?, space: String, vectors: List<FloatArray>): Long
    fun update(id: Long, name: String, note: String?)
    fun delete(id: Long)
    fun gallery(space: String): List<GalleryEntry>
}
