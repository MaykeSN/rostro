package app.rostro.core.ml.face

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import app.rostro.core.ml.model.EmbedderSpec
import app.rostro.core.ml.model.FaceCrop
import java.io.ByteArrayOutputStream
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min

/** Recorta o rosto do quadro no formato que a rede espera. */
object FaceCropper {
    /** Gabarito ArcFace 112x112: olho esq., olho dir., nariz, centro da boca (média dos cantos). */
    private val ARCFACE_TEMPLATE = listOf(
        Point(38.2946f, 51.6963f),
        Point(73.5318f, 51.5014f),
        Point(56.0252f, 71.7366f),
        Point(56.1396f, 92.2848f),
    )

    fun crop(frame: Bitmap, detection: FaceDetection, spec: EmbedderSpec): Bitmap {
        val matrix = when (spec.crop) {
            FaceCrop.ARCFACE -> arcFaceMatrix(detection, spec.inputSize) ?: boxMatrix(detection, spec.inputSize, ARCFACE_FALLBACK_SCALE)
            FaceCrop.BOX -> boxMatrix(detection, spec.inputSize, spec.boxScale)
        }
        val out = Bitmap.createBitmap(spec.inputSize, spec.inputSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.BLACK)
        canvas.drawBitmap(frame, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }

    /** Miniatura quadrada do rosto para a foto do cadastro (JPEG). */
    fun thumbnail(frame: Bitmap, detection: FaceDetection, size: Int = THUMB_SIZE): ByteArray {
        val box = detection.box
        val side = max(box.width, box.height) * THUMB_SCALE
        val cx = box.x + box.width / 2f
        val cy = box.y + box.height / 2f
        val left = (cx - side / 2f).toInt().coerceIn(0, frame.width - 1)
        val top = (cy - side / 2f).toInt().coerceIn(0, frame.height - 1)
        val w = min(side.toInt(), frame.width - left).coerceAtLeast(1)
        val h = min(side.toInt(), frame.height - top).coerceAtLeast(1)
        val square = Bitmap.createBitmap(frame, left, top, w, h)
        val scaled = Bitmap.createScaledBitmap(square, size, size, true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, THUMB_QUALITY, out)
        if (scaled !== square) scaled.recycle()
        if (square !== frame) square.recycle()
        return out.toByteArray()
    }

    private fun boxMatrix(detection: FaceDetection, size: Int, boxScale: Float): Matrix {
        val box = detection.box
        val centerX = box.x + box.width / 2f
        val centerY = box.y + box.height / 2f
        val side = max(box.width, box.height) * boxScale
        val scale = size / side
        return Matrix().apply {
            postTranslate(-centerX, -centerY)
            postScale(scale, scale)
            postRotate(-eyeAngleDeg(detection.eyes))
            postTranslate(size / 2f, size / 2f)
        }
    }

    /** Similaridade (escala + rotação + translação) por mínimos quadrados dos pontos para o gabarito. */
    private fun arcFaceMatrix(detection: FaceDetection, size: Int): Matrix? {
        if (detection.eyes.size < 2) return null
        val nose = detection.nose ?: return null
        val mouth = detection.mouth ?: return null
        val (left, right) = sortedEyes(detection.eyes)
        val src = listOf(left, right, nose, mouth)
        val k = size / 112f
        val dst = ARCFACE_TEMPLATE.map { Point(it.x * k, it.y * k) }

        val sx = src.sumOf { it.x.toDouble() } / src.size
        val sy = src.sumOf { it.y.toDouble() } / src.size
        val dx = dst.sumOf { it.x.toDouble() } / dst.size
        val dy = dst.sumOf { it.y.toDouble() } / dst.size
        var a = 0.0
        var b = 0.0
        var norm = 0.0
        for (i in src.indices) {
            val px = src[i].x - sx
            val py = src[i].y - sy
            val qx = dst[i].x - dx
            val qy = dst[i].y - dy
            a += px * qx + py * qy
            b += px * qy - py * qx
            norm += px * px + py * py
        }
        if (norm <= 1e-6) return null
        val c = a / norm
        val s = b / norm
        val tx = dx - (c * sx - s * sy)
        val ty = dy - (s * sx + c * sy)
        return Matrix().apply {
            setValues(floatArrayOf(c.toFloat(), (-s).toFloat(), tx.toFloat(), s.toFloat(), c.toFloat(), ty.toFloat(), 0f, 0f, 1f))
        }
    }

    private fun sortedEyes(eyes: List<Point>): Pair<Point, Point> =
        if (eyes[0].x <= eyes[1].x) eyes[0] to eyes[1] else eyes[1] to eyes[0]

    private fun eyeAngleDeg(eyes: List<Point>): Float {
        if (eyes.size < 2) return 0f
        val (a, b) = sortedEyes(eyes)
        val dx = b.x - a.x
        val dy = b.y - a.y
        if (dx <= 0f || !dx.isFinite() || !dy.isFinite()) return 0f
        return Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
    }

    private const val ARCFACE_FALLBACK_SCALE = 1.1f
    private const val THUMB_SIZE = 256
    private const val THUMB_SCALE = 1.5f
    private const val THUMB_QUALITY = 88
}
