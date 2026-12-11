package app.rostro.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.rostro.core.designsystem.theme.RostroColors

/** Ícones desenhados à mão (sem biblioteca de ícones). */
enum class Glyph { Scan, Enroll, People, History, Model }

/** Marca do app: contorno de rosto com o ponto vermelhão. */
@Composable
fun FaceMark(size: Dp, modifier: Modifier = Modifier, ink: Color = RostroColors.Ink) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val stroke = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        drawOval(ink, topLeft = Offset(w * 0.18f, w * 0.08f), size = Size(w * 0.64f, w * 0.84f), style = stroke)
        drawLine(ink, Offset(w * 0.38f, w * 0.42f), Offset(w * 0.38f, w * 0.48f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(ink, Offset(w * 0.62f, w * 0.42f), Offset(w * 0.62f, w * 0.48f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawCircle(RostroColors.Vermilion, radius = w * 0.07f, center = Offset(w * 0.5f, w * 0.68f))
    }
}

@Composable
fun GlyphIcon(glyph: Glyph, size: Dp, color: Color, modifier: Modifier = Modifier, accent: Color = RostroColors.Vermilion) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val sw = w * 0.07f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round)
        when (glyph) {
            Glyph.Scan -> {
                val a = w * 0.12f
                val b = w * 0.88f
                val l = w * 0.22f
                listOf(
                    Offset(a, a) to Offset(a + l, a), Offset(a, a) to Offset(a, a + l),
                    Offset(b, a) to Offset(b - l, a), Offset(b, a) to Offset(b, a + l),
                    Offset(a, b) to Offset(a + l, b), Offset(a, b) to Offset(a, b - l),
                    Offset(b, b) to Offset(b - l, b), Offset(b, b) to Offset(b, b - l),
                ).forEach { (s, e) -> drawLine(color, s, e, strokeWidth = sw, cap = StrokeCap.Round) }
                drawOval(color, Offset(w * 0.33f, w * 0.26f), Size(w * 0.34f, w * 0.46f), style = stroke)
                drawCircle(accent, w * 0.05f, Offset(w * 0.5f, w * 0.56f))
            }
            Glyph.Enroll -> {
                drawCircle(color, w * 0.17f, Offset(w * 0.42f, w * 0.34f), style = stroke)
                drawArc(color, 200f, 140f, false, Offset(w * 0.12f, w * 0.56f), Size(w * 0.6f, w * 0.6f), style = stroke)
                drawLine(accent, Offset(w * 0.78f, w * 0.18f), Offset(w * 0.78f, w * 0.46f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(accent, Offset(w * 0.64f, w * 0.32f), Offset(w * 0.92f, w * 0.32f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            Glyph.People -> {
                drawCircle(color, w * 0.13f, Offset(w * 0.35f, w * 0.36f), style = stroke)
                drawCircle(accent, w * 0.11f, Offset(w * 0.68f, w * 0.4f), style = stroke)
                drawArc(color, 200f, 140f, false, Offset(w * 0.1f, w * 0.58f), Size(w * 0.5f, w * 0.5f), style = stroke)
                drawArc(accent, 200f, 140f, false, Offset(w * 0.47f, w * 0.62f), Size(w * 0.42f, w * 0.42f), style = stroke)
            }
            Glyph.History -> {
                drawCircle(color, w * 0.38f, Offset(w * 0.5f, w * 0.5f), style = stroke)
                drawLine(color, Offset(w * 0.5f, w * 0.5f), Offset(w * 0.5f, w * 0.28f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(accent, Offset(w * 0.5f, w * 0.5f), Offset(w * 0.66f, w * 0.6f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            Glyph.Model -> {
                drawRoundRect(color, Offset(w * 0.2f, w * 0.2f), Size(w * 0.6f, w * 0.6f), CornerRadius(w * 0.1f), style = stroke)
                drawCircle(accent, w * 0.09f, Offset(w * 0.5f, w * 0.5f))
                for (i in 0..2) {
                    val p = w * (0.33f + i * 0.17f)
                    drawLine(color, Offset(p, w * 0.06f), Offset(p, w * 0.2f), strokeWidth = sw, cap = StrokeCap.Round)
                    drawLine(color, Offset(p, w * 0.8f), Offset(p, w * 0.94f), strokeWidth = sw, cap = StrokeCap.Round)
                }
            }
        }
    }
}
