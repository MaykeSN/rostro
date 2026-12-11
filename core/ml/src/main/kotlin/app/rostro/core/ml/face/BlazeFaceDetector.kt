package app.rostro.core.ml.face

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facedetector.FaceDetector
import kotlin.math.max
import kotlin.math.min

class BlazeFaceDetector(context: Context) : AutoCloseable {
    private val detector: FaceDetector = FaceDetector.createFromOptions(
        context,
        FaceDetector.FaceDetectorOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(MODEL_ASSET).build())
            .setRunningMode(RunningMode.IMAGE)
            .setMinDetectionConfidence(MIN_CONFIDENCE)
            .build(),
    )

    /** O maior rosto do quadro (o mais perto da câmera), ou null. */
    fun detectLargest(frame: Bitmap): FaceDetection? {
        val result = detector.detect(BitmapImageBuilder(frame).build())
        val best = result.detections()
            .maxByOrNull { it.boundingBox().width() * it.boundingBox().height() }
            ?: return null

        val width = frame.width
        val height = frame.height
        val bb = best.boundingBox()
        val fx = max(0, bb.left.toInt())
        val fy = max(0, bb.top.toInt())
        val fw = min(bb.width().toInt(), width - fx)
        val fh = min(bb.height().toInt(), height - fy)
        if (fw <= 0 || fh <= 0) return null

        val keypoints = best.keypoints().orElse(emptyList()).map { Point(it.x() * width, it.y() * height) }
        return FaceDetection(
            box = FaceBox(fx, fy, fw, fh),
            eyes = keypoints.take(2),
            nose = keypoints.getOrNull(2),
            mouth = keypoints.getOrNull(3),
        )
    }

    override fun close() = detector.close()

    companion object {
        const val MODEL_ASSET = "blaze_face_short_range.tflite"
        const val MIN_CONFIDENCE = 0.5f
    }
}
