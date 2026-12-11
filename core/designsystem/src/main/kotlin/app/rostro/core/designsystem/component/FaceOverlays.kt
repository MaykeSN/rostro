package app.rostro.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import app.rostro.core.designsystem.theme.RostroColors
import kotlin.math.min

/**
 * Colchetes em volta do rosto. [box] vem normalizado (0..1) no espaço da prévia; null esconde.
 */
@Composable
fun FaceBrackets(box: Rect?, color: Color, modifier: Modifier = Modifier) {
    if (box == null) return
    Canvas(modifier) {
        val r = Rect(box.left * size.width, box.top * size.height, box.right * size.width, box.bottom * size.height)
        val l = min(r.width, r.height) * 0.22f
        val sw = 5.dp(this.density)
        listOf(
            r.topLeft to Offset(1f, 1f),
            r.topRight to Offset(-1f, 1f),
            r.bottomLeft to Offset(1f, -1f),
            r.bottomRight to Offset(-1f, -1f),
        ).forEach { (corner, dir) ->
            drawLine(color, corner, corner + Offset(l * dir.x, 0f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(color, corner, corner + Offset(0f, l * dir.y), strokeWidth = sw, cap = StrokeCap.Round)
        }
    }
}

/**
 * Guia oval do cadastro com anel de progresso em segmentos (um por foto).
 * Fora do oval o palco escurece.
 */
@Composable
fun EnrollGuide(done: Int, total: Int, active: Boolean, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "guide").animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse",
    )
    Canvas(modifier) {
        val ovalW = size.width * 0.52f
        val ovalH = min(size.height * 0.74f, ovalW * 1.32f)
        val topLeft = Offset((size.width - ovalW) / 2f, (size.height - ovalH) / 2f)
        val sw = 4.dp(density)
        drawOval(
            color = if (active) RostroColors.OnStage.copy(alpha = pulse) else RostroColors.OnStage.copy(alpha = 0.5f),
            topLeft = topLeft,
            size = Size(ovalW, ovalH),
            style = Stroke(width = sw),
        )
        if (total <= 0) return@Canvas
        val ringPad = 18.dp(density)
        val ringTopLeft = Offset(topLeft.x - ringPad, topLeft.y - ringPad)
        val ringSize = Size(ovalW + ringPad * 2, ovalH + ringPad * 2)
        val gap = 6f
        val sweep = 360f / total - gap
        for (i in 0 until total) {
            drawArc(
                color = if (i < done) RostroColors.Vermilion else RostroColors.StageLine,
                startAngle = -90f + i * (sweep + gap) + gap / 2,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = ringTopLeft,
                size = ringSize,
                style = Stroke(width = 8.dp(density), cap = StrokeCap.Round),
            )
        }
    }
}

private fun Int.dp(density: Float): Float = this * density
