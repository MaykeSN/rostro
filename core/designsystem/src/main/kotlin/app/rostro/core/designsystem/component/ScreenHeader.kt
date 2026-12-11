package app.rostro.core.designsystem.component

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType

/** Cabeçalho de tela: voltar, rótulo pequeno em caixa alta e título serifado. */
@Composable
fun ScreenHeader(
    kicker: String,
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onStage: Boolean = false,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    SystemBarIcons(darkBackground = onStage)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val compact = maxWidth < 600.dp
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = if (compact) 20.dp else 28.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton("←", onBack, onStage = onStage)
            Spacer(Modifier.width(if (compact) 14.dp else 20.dp))
            Column(Modifier.weight(1f)) {
                Text(kicker.uppercase(), style = RostroType.Label, color = if (onStage) RostroColors.OnStageSoft else RostroColors.InkSoft)
                Text(
                    title,
                    style = if (compact) RostroType.Headline.copy(fontSize = 30.sp, lineHeight = 34.sp) else RostroType.Headline,
                    color = if (onStage) RostroColors.OnStage else RostroColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = trailing)
        }
    }
}

/** Ícones da barra de status claros no palco escuro, escuros no papel. */
@Composable
fun SystemBarIcons(darkBackground: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(darkBackground) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = !darkBackground
        controller?.isAppearanceLightNavigationBars = !darkBackground
        onDispose {
            controller?.isAppearanceLightStatusBars = true
            controller?.isAppearanceLightNavigationBars = true
        }
    }
}
