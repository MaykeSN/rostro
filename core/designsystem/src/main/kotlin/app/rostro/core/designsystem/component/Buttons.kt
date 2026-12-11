package app.rostro.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType

enum class ButtonTone { Accent, Ink, Outline, Quiet, OnStage }

@Composable
fun RostroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ButtonTone = ButtonTone.Accent,
    enabled: Boolean = true,
) {
    val padding = PaddingValues(horizontal = 26.dp, vertical = 16.dp)
    val size = modifier.defaultMinSize(minHeight = 56.dp)
    when (tone) {
        ButtonTone.Accent, ButtonTone.Ink, ButtonTone.OnStage -> {
            val (container, content) = when (tone) {
                ButtonTone.Accent -> RostroColors.Vermilion to RostroColors.OnVermilion
                ButtonTone.Ink -> RostroColors.Ink to RostroColors.Paper
                else -> RostroColors.OnStage to RostroColors.Stage
            }
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = CircleShape,
                contentPadding = padding,
                modifier = size,
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = content,
                    disabledContainerColor = if (tone == ButtonTone.OnStage) RostroColors.StageLine else RostroColors.PaperDeep,
                    disabledContentColor = if (tone == ButtonTone.OnStage) RostroColors.OnStageSoft else RostroColors.InkFaint,
                ),
            ) { Text(text, style = RostroType.Button) }
        }
        ButtonTone.Outline -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            modifier = size,
            border = BorderStroke(1.5.dp, if (enabled) RostroColors.Ink else RostroColors.Line),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RostroColors.Ink, disabledContentColor = RostroColors.InkFaint),
        ) { Text(text, style = RostroType.Button) }
        ButtonTone.Quiet -> TextButton(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            modifier = size,
            colors = ButtonDefaults.textButtonColors(contentColor = RostroColors.InkSoft, disabledContentColor = RostroColors.InkFaint),
        ) { Text(text, style = RostroType.Button) }
    }
}

/** Botão redondo pequeno (voltar, fechar). */
@Composable
fun RoundIconButton(glyph: String, onClick: () -> Unit, modifier: Modifier = Modifier, onStage: Boolean = false, description: String? = null) {
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.defaultMinSize(minWidth = 52.dp, minHeight = 52.dp),
        border = BorderStroke(1.5.dp, if (onStage) RostroColors.StageLine else RostroColors.Line),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (onStage) RostroColors.StageRaised else Color.Transparent,
            contentColor = if (onStage) RostroColors.OnStage else RostroColors.Ink,
        ),
    ) { Text(glyph, style = RostroType.Title) }
}
