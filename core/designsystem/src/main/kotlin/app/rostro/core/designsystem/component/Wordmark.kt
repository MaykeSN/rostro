package app.rostro.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType

/** "Rostro." — o ponto em vermelhão é a marca. */
@Composable
fun Wordmark(modifier: Modifier = Modifier, style: TextStyle = RostroType.Display, onStage: Boolean = false) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = if (onStage) RostroColors.OnStage else RostroColors.Ink)) { append(APP_NAME) }
            withStyle(SpanStyle(color = RostroColors.Vermilion)) { append(".") }
        },
        style = style,
        modifier = modifier,
    )
}

const val APP_NAME = "Rostro"
