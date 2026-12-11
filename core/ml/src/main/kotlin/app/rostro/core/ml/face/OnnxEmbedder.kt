package app.rostro.core.ml.face

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.graphics.Bitmap
import app.rostro.core.ml.model.ChannelOrder
import app.rostro.core.ml.model.EmbedderSpec
import java.io.File
import java.nio.FloatBuffer
import kotlin.math.sqrt

/** Roda a rede de embedding (.onnx) no aparelho e devolve o vetor normalizado (L2). */
class OnnxEmbedder(file: File, val spec: EmbedderSpec) : AutoCloseable {
    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession = env.createSession(file.absolutePath, sessionOptions())
    private val inputName: String = session.inputNames.first()

    fun embed(face: Bitmap): FloatArray {
        val n = spec.inputSize
        require(face.width == n && face.height == n) { "recorte deve ser ${n}x$n, veio ${face.width}x${face.height}" }
        val plane = n * n
        val pixels = IntArray(plane)
        face.getPixels(pixels, 0, n, 0, 0, n, n)

        val bgr = spec.channelOrder == ChannelOrder.BGR
        val chw = FloatArray(3 * plane)
        for (i in 0 until plane) {
            val p = pixels[i]
            val r = ((p shr 16 and 0xFF) - spec.mean) / spec.std
            val g = ((p shr 8 and 0xFF) - spec.mean) / spec.std
            val b = ((p and 0xFF) - spec.mean) / spec.std
            chw[i] = if (bgr) b else r
            chw[plane + i] = g
            chw[2 * plane + i] = if (bgr) r else b
        }

        OnnxTensor.createTensor(env, FloatBuffer.wrap(chw), longArrayOf(1, 3, n.toLong(), n.toLong())).use { tensor ->
            session.run(mapOf(inputName to tensor)).use { result ->
                @Suppress("UNCHECKED_CAST")
                val raw = (result[0].value as Array<FloatArray>)[0]
                return l2Normalize(raw)
            }
        }
    }

    override fun close() = session.close()

    companion object {
        private val INTRA_OP_THREADS = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)

        private fun sessionOptions() = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(INTRA_OP_THREADS)
            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.BASIC_OPT)
        }

        /** Lê o tamanho de entrada (lado da imagem) do .onnx sem rodar a rede. */
        fun probeInputSize(file: File): Int? {
            val env = OrtEnvironment.getEnvironment()
            OrtSession.SessionOptions().use { options ->
                env.createSession(file.absolutePath, options).use { session ->
                    val info = session.inputInfo.values.firstOrNull()?.info as? TensorInfo ?: return null
                    return info.shape.lastOrNull()?.toInt()?.takeIf { it > 0 }
                }
            }
        }

        fun l2Normalize(v: FloatArray): FloatArray {
            var sum = 0f
            for (x in v) sum += x * x
            val norm = sqrt(sum).takeIf { it > 0f } ?: 1f
            return FloatArray(v.size) { v[it] / norm }
        }
    }
}
