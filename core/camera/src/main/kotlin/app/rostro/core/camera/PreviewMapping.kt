package app.rostro.core.camera

import kotlin.math.max

/** Caixa normalizada (0..1) no espaço da prévia. */
data class ViewBox(val left: Float, val top: Float, val right: Float, val bottom: Float)

/**
 * Converte uma caixa em pixels do quadro de análise para a prévia FILL_CENTER de [viewW]x[viewH],
 * espelhando quando a prévia é espelhada.
 */
object PreviewMapping {
    fun map(
        x: Int,
        y: Int,
        w: Int,
        h: Int,
        frameW: Int,
        frameH: Int,
        viewW: Float,
        viewH: Float,
        mirrored: Boolean,
    ): ViewBox? {
        if (frameW <= 0 || frameH <= 0 || viewW <= 0f || viewH <= 0f) return null
        val scale = max(viewW / frameW, viewH / frameH)
        val dx = (viewW - frameW * scale) / 2f
        val dy = (viewH - frameH * scale) / 2f
        var l = x * scale + dx
        var r = (x + w) * scale + dx
        if (mirrored) {
            val ml = viewW - r
            val mr = viewW - l
            l = ml
            r = mr
        }
        val t = y * scale + dy
        val b = (y + h) * scale + dy
        return ViewBox(l / viewW, t / viewH, r / viewW, b / viewH)
    }
}
