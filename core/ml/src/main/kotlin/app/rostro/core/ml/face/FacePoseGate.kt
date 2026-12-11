package app.rostro.core.ml.face

import kotlin.math.abs
import kotlin.math.hypot

/** Recusa fotos de cadastro com o rosto virado ou inclinado demais. */
object FacePoseGate {
    const val YAW_MAX = 0.38f
    const val PITCH_MIN = 0.28f
    const val PITCH_MAX = 1.0f

    fun estimate(detection: FaceDetection): FacePose? {
        if (detection.eyes.size < 2) return null
        val nose = detection.nose ?: return null
        val (left, right) = if (detection.eyes[0].x <= detection.eyes[1].x) {
            detection.eyes[0] to detection.eyes[1]
        } else {
            detection.eyes[1] to detection.eyes[0]
        }
        val iod = hypot(right.x - left.x, right.y - left.y)
        if (iod <= 0f || !iod.isFinite()) return null

        val ux = (right.x - left.x) / iod
        val uy = (right.y - left.y) / iod
        val midX = (left.x + right.x) / 2f
        val midY = (left.y + right.y) / 2f
        val dx = nose.x - midX
        val dy = nose.y - midY
        val along = dx * ux + dy * uy
        val down = -dx * uy + dy * ux
        return FacePose(yaw = along / iod, pitch = down / iod, iod = iod)
    }

    fun hint(detection: FaceDetection): String? {
        val pose = estimate(detection) ?: return null
        return when {
            abs(pose.yaw) > YAW_MAX -> "Virou demais. Gire só um pouco — o nariz fica entre os olhos."
            pose.pitch < PITCH_MIN -> "Queixo alto demais. Abaixe um pouco."
            pose.pitch > PITCH_MAX -> "Queixo baixo demais. Levante um pouco."
            else -> null
        }
    }
}
