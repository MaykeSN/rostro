package app.rostro.core.ml.face

data class Point(val x: Float, val y: Float)

data class FaceBox(val x: Int, val y: Int, val width: Int, val height: Int)

/** Rosto achado num quadro: caixa e pontos (olhos, nariz, boca) em pixels do quadro. */
data class FaceDetection(val box: FaceBox, val eyes: List<Point>, val nose: Point?, val mouth: Point?)

data class FacePose(val yaw: Float, val pitch: Float, val iod: Float)
