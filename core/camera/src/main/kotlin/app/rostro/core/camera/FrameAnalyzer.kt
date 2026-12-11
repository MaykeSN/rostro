package app.rostro.core.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.util.concurrent.atomic.AtomicBoolean

/** Entrega no máximo um quadro a cada [minIntervalMs], já girado para ficar em pé. */
class FrameAnalyzer(private val minIntervalMs: Long, private val onFrame: (Bitmap) -> Unit) : ImageAnalysis.Analyzer {
    private val busy = AtomicBoolean(false)
    private var lastAt = 0L

    override fun analyze(image: ImageProxy) {
        image.use {
            val now = System.currentTimeMillis()
            if (now - lastAt < minIntervalMs || !busy.compareAndSet(false, true)) return
            lastAt = now
            try {
                onFrame(toUprightBitmap(it))
            } finally {
                busy.set(false)
            }
        }
    }

    private fun toUprightBitmap(image: ImageProxy): Bitmap {
        val raw = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees
        if (rotation == 0) return raw
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        raw.recycle()
        return upright
    }
}
