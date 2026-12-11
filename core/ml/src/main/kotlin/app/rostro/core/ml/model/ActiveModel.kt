package app.rostro.core.ml.model

import java.io.File

data class ActiveModel(val spec: EmbedderSpec, val file: File, val fileName: String, val bundled: Boolean) {
    val sizeMb: Int get() = (file.length() / (1024 * 1024)).toInt()
}
