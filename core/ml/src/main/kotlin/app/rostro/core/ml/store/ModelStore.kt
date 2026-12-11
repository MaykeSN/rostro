package app.rostro.core.ml.store

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import app.rostro.core.data.contract.ISettingsStore
import app.rostro.core.ml.face.OnnxEmbedder
import app.rostro.core.ml.model.ActiveModel
import app.rostro.core.ml.model.EmbedderSpec
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda qual rede de embedding está em uso. A rede vem de um .onnx empacotado em assets
 * ou de um arquivo que a pessoa importa pelo próprio aparelho — nada é baixado.
 */
class ModelStore(private val context: Context, private val settings: ISettingsStore) {
    private val dir = File(context.filesDir, "models").also { it.mkdirs() }

    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    fun active(): ActiveModel? {
        val path = settings.get(KEY_PATH) ?: return null
        val spec = EmbedderSpec.byKey(settings.get(KEY_SPEC)) ?: return null
        val file = File(path)
        if (!file.isFile) return null
        return ActiveModel(
            spec = spec,
            file = file,
            fileName = settings.get(KEY_NAME) ?: file.name,
            bundled = settings.get(KEY_BUNDLED) == "1",
        )
    }

    /** Na primeira abertura, ativa um .onnx que tenha vindo dentro do APK. */
    @Synchronized
    fun ensureBundled(): ActiveModel? {
        active()?.let { return it }
        val asset = context.assets.list("").orEmpty().firstOrNull { it.endsWith(".onnx", ignoreCase = true) } ?: return null
        val target = File(dir, "bundled.onnx")
        val temp = File(dir, "bundled.onnx.tmp")
        context.assets.open(asset).use { input -> temp.outputStream().use { input.copyTo(it, 1 shl 16) } }
        return activate(temp, target, asset, bundled = true)
    }

    @Synchronized
    fun import(uri: Uri): ActiveModel {
        val name = displayName(uri) ?: "modelo.onnx"
        if (!name.endsWith(".onnx", ignoreCase = true)) throw IOException("Escolha um arquivo .onnx.")
        val temp = File(dir, "import.onnx.tmp")
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Não foi possível abrir o arquivo.")
        input.use { source -> temp.outputStream().use { source.copyTo(it, 1 shl 16) } }
        return activate(temp, File(dir, "imported.onnx"), name, bundled = false)
    }

    private fun activate(temp: File, target: File, name: String, bundled: Boolean): ActiveModel {
        val size = try {
            OnnxEmbedder.probeInputSize(temp)
        } catch (error: Throwable) {
            temp.delete()
            throw IOException("O arquivo não é um modelo ONNX válido.", error)
        }
        val spec = size?.let { EmbedderSpec.forInputSize(it) }
        if (spec == null) {
            temp.delete()
            throw IOException("Entrada ${size ?: "?"}px não suportada. Use FaceNet (160px) ou AdaFace/ArcFace (112px).")
        }
        if (target.exists()) target.delete()
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        settings.put(KEY_PATH, target.absolutePath)
        settings.put(KEY_SPEC, spec.key)
        settings.put(KEY_NAME, name)
        settings.put(KEY_BUNDLED, if (bundled) "1" else "0")
        dir.listFiles().orEmpty().filter { it != target && it.name.endsWith(".onnx") }.forEach { it.delete() }
        _revision.value++
        return ActiveModel(spec, target, name, bundled)
    }

    private fun displayName(uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }

    private companion object {
        const val KEY_PATH = "model.path"
        const val KEY_SPEC = "model.spec"
        const val KEY_NAME = "model.name"
        const val KEY_BUNDLED = "model.bundled"
    }
}
