package app.rostro.core.ml.pipeline

import android.content.Context
import android.graphics.Bitmap
import app.rostro.core.ml.face.BlazeFaceDetector
import app.rostro.core.ml.face.FaceCropper
import app.rostro.core.ml.face.FaceDetection
import app.rostro.core.ml.face.FacePoseGate
import app.rostro.core.ml.face.OnnxEmbedder
import app.rostro.core.ml.model.ActiveModel
import app.rostro.core.ml.model.EmbedderSpec

/** Leitura de um quadro: onde está o rosto e o vetor dele. */
data class FaceRead(val detection: FaceDetection, val embedding: FloatArray, val frameWidth: Int, val frameHeight: Int)

sealed interface EnrollCapture {
    data object NoFace : EnrollCapture
    data class BadPose(val hint: String) : EnrollCapture
    data class Ready(val embedding: FloatArray, val thumbnail: ByteArray) : EnrollCapture
}

/** Detector + rede de embedding, tudo no aparelho. */
class FacePipeline(context: Context, model: ActiveModel) : AutoCloseable {
    private val detector = BlazeFaceDetector(context)
    private val embedder = OnnxEmbedder(model.file, model.spec)

    val spec: EmbedderSpec get() = embedder.spec

    fun detect(frame: Bitmap): FaceDetection? = detector.detectLargest(frame)

    fun read(frame: Bitmap): FaceRead? {
        val detection = detector.detectLargest(frame) ?: return null
        return FaceRead(detection, embed(frame, detection), frame.width, frame.height)
    }

    fun captureForEnrollment(frame: Bitmap): EnrollCapture {
        val detection = detector.detectLargest(frame) ?: return EnrollCapture.NoFace
        FacePoseGate.hint(detection)?.let { return EnrollCapture.BadPose(it) }
        return EnrollCapture.Ready(embed(frame, detection), FaceCropper.thumbnail(frame, detection))
    }

    private fun embed(frame: Bitmap, detection: FaceDetection): FloatArray {
        val face = FaceCropper.crop(frame, detection, spec)
        try {
            return embedder.embed(face)
        } finally {
            face.recycle()
        }
    }

    override fun close() {
        detector.close()
        embedder.close()
    }
}
