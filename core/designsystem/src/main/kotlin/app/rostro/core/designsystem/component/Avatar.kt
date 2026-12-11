package app.rostro.core.designsystem.component

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import kotlin.math.abs

/** Foto do cadastro; sem foto, iniciais sobre um tom derivado do nome. */
@Composable
fun Avatar(photo: ByteArray?, name: String?, size: Dp, modifier: Modifier = Modifier, ring: Color? = null) {
    val image = remember(photo) {
        photo?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
    }
    val base = modifier.size(size).clip(CircleShape).let { if (ring != null) it.border(3.dp, ring, CircleShape) else it }
    if (image != null) {
        Image(bitmap = image, contentDescription = name, contentScale = ContentScale.Crop, modifier = base)
        return
    }
    val tint = RostroColors.avatarTints[abs((name ?: "?").hashCode()) % RostroColors.avatarTints.size]
    Box(base.background(if (name == null) RostroColors.PaperDeep else tint), contentAlignment = Alignment.Center) {
        Text(
            text = initials(name),
            style = RostroType.Title.copy(fontSize = (size.value * 0.36f).sp),
            color = RostroColors.Ink,
        )
    }
}

private fun initials(name: String?): String {
    if (name.isNullOrBlank()) return "?"
    val parts = name.trim().split(Regex("\\s+"))
    val first = parts.first().take(1)
    val last = if (parts.size > 1) parts.last().take(1) else ""
    return (first + last).uppercase()
}
