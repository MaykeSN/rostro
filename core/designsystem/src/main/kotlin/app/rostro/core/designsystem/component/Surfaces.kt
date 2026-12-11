package app.rostro.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType

/** Cartão base: canto grande, contorno fino. */
@Composable
fun RostroCard(
    modifier: Modifier = Modifier,
    color: Color = RostroColors.Card,
    outline: Color? = RostroColors.Line,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color)
            .let { if (outline != null) it.border(1.dp, outline, shape) else it },
        content = content,
    )
}

enum class TagTone { Neutral, Good, Warn, Bad, Accent, Stage }

@Composable
fun Tag(text: String, tone: TagTone = TagTone.Neutral, modifier: Modifier = Modifier) {
    val (bg, fg) = when (tone) {
        TagTone.Neutral -> RostroColors.PaperDeep to RostroColors.InkSoft
        TagTone.Good -> RostroColors.MossSoft to RostroColors.Moss
        TagTone.Warn -> RostroColors.AmberSoft to RostroColors.Amber
        TagTone.Bad -> RostroColors.VermilionSoft to RostroColors.Vermilion
        TagTone.Accent -> RostroColors.Vermilion to RostroColors.OnVermilion
        TagTone.Stage -> RostroColors.StageRaised to RostroColors.OnStage
    }
    Text(
        text = text.uppercase(),
        style = RostroType.Label,
        color = fg,
        modifier = modifier.clip(CircleShape).background(bg).padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = RostroColors.InkSoft) {
    Text(text.uppercase(), style = RostroType.Label, color = color, modifier = modifier)
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(
        modifier = modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.padding(bottom = 8.dp)) { FaceMark(size = 72.dp) }
        Text(title, style = RostroType.HeadlineItalic, color = RostroColors.Ink, textAlign = TextAlign.Center)
        Text(body, style = RostroType.Body, color = RostroColors.InkSoft, textAlign = TextAlign.Center)
        if (action != null) Box(Modifier.padding(top = 12.dp)) { action() }
    }
}
