package app.rostro.core.data.model

data class Person(
    val id: Long,
    val name: String,
    val note: String?,
    val createdAt: Long,
    val avatar: ByteArray?,
    val faceCount: Int,
)
