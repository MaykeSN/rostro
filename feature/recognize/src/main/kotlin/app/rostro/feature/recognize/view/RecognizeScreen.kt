package app.rostro.feature.recognize.view

import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.rostro.core.camera.CameraViewport
import app.rostro.core.camera.PreviewMapping
import app.rostro.core.designsystem.component.Avatar
import app.rostro.core.designsystem.component.ButtonTone
import app.rostro.core.designsystem.component.FaceBrackets
import app.rostro.core.designsystem.component.FaceMark
import app.rostro.core.designsystem.component.RostroButton
import app.rostro.core.designsystem.component.ScreenHeader
import app.rostro.core.designsystem.component.SectionLabel
import app.rostro.core.designsystem.component.Tag
import app.rostro.core.designsystem.component.TagTone
import app.rostro.core.designsystem.format.TimeLabels
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import app.rostro.feature.recognize.state.FaceFrame
import app.rostro.feature.recognize.state.Reading
import app.rostro.feature.recognize.state.RecognizeUiState
import app.rostro.feature.recognize.state.Sighting

data class RecognizeActions(
    val onEnter: () -> Unit,
    val onLeave: () -> Unit,
    val onBack: () -> Unit,
    val onEnroll: () -> Unit,
    val onOpenHub: () -> Unit,
)

private val WIDE_MIN = 840.dp

@Composable
fun RecognizeScreen(
    state: RecognizeUiState,
    mirrored: Boolean,
    bindPreview: (PreviewView) -> Unit,
    actions: RecognizeActions,
) {
    DisposableEffect(Unit) {
        actions.onEnter()
        onDispose { actions.onLeave() }
    }
    Column(Modifier.fillMaxSize().background(RostroColors.Stage).windowInsetsPadding(WindowInsets.safeDrawing)) {
        ScreenHeader(kicker = "Ao vivo", title = "Reconhecer", onBack = actions.onBack, onStage = true) {
            if (state is RecognizeUiState.Live) {
                Tag("${state.galleryPeople} no banco", TagTone.Stage)
                state.latencyMs?.let { Tag("$it ms", TagTone.Stage) }
            }
        }
        when (state) {
            RecognizeUiState.Loading -> StageMessage("Carregando o modelo…", "Isso leva alguns segundos na primeira vez.")
            RecognizeUiState.NoModel -> StageMessage("Nenhum modelo instalado", "Importe um arquivo .onnx de reconhecimento no início do app.") {
                RostroButton("Ir para o início", actions.onOpenHub, tone = ButtonTone.OnStage)
            }
            is RecognizeUiState.Failed -> StageMessage("Algo deu errado", state.message)
            is RecognizeUiState.Live -> LiveLayout(state, mirrored, bindPreview, actions)
        }
    }
}

@Composable
private fun LiveLayout(state: RecognizeUiState.Live, mirrored: Boolean, bindPreview: (PreviewView) -> Unit, actions: RecognizeActions) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, bottom = 28.dp)) {
        val wide = maxWidth >= WIDE_MIN
        if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                CameraStage(state, mirrored, bindPreview, Modifier.weight(1.55f).fillMaxHeight())
                ResultPanel(state, actions, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                CameraStage(state, mirrored, bindPreview, Modifier.weight(1.2f).fillMaxWidth())
                ResultPanel(state, actions, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CameraStage(state: RecognizeUiState.Live, mirrored: Boolean, bindPreview: (PreviewView) -> Unit, modifier: Modifier) {
    BoxWithConstraints(modifier.clip(RoundedCornerShape(36.dp)).background(RostroColors.StageRaised)) {
        CameraViewport(bindPreview, Modifier.fillMaxSize())
        val density = LocalDensity.current
        val viewW = with(density) { maxWidth.toPx() }
        val viewH = with(density) { maxHeight.toPx() }
        val box = state.face?.toViewRect(viewW, viewH, mirrored)
        val color = when (state.reading) {
            is Reading.Known -> RostroColors.Moss
            Reading.Unknown -> RostroColors.Vermilion
            else -> RostroColors.OnStage
        }
        FaceBrackets(box, color, Modifier.fillMaxSize())
        Row(
            Modifier.align(Alignment.TopStart).padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiveDot()
            Tag("Ao vivo", TagTone.Stage)
        }
        Tag(state.modelName, TagTone.Stage, Modifier.align(Alignment.BottomStart).padding(20.dp))
        if (state.face != null) {
            val nearest = state.nearest?.let { "%.2f".format(it) } ?: "—"
            Tag("dist $nearest / limiar ${"%.2f".format(state.threshold)}", TagTone.Stage, Modifier.align(Alignment.BottomEnd).padding(20.dp))
        }
    }
}

@Composable
private fun LiveDot() {
    Box(Modifier.size(10.dp).clip(CircleShape).background(RostroColors.Vermilion))
}

private fun FaceFrame.toViewRect(viewW: Float, viewH: Float, mirrored: Boolean): Rect? {
    val b = PreviewMapping.map(x, y, width, height, frameWidth, frameHeight, viewW, viewH, mirrored) ?: return null
    return Rect(b.left, b.top, b.right, b.bottom)
}

@Composable
private fun ResultPanel(state: RecognizeUiState.Live, actions: RecognizeActions, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(36.dp))
            .background(RostroColors.Paper)
            .verticalScroll(rememberScrollState())
            .padding(28.dp),
    ) {
        AnimatedContent(
            targetState = state.reading,
            contentKey = { it.key() },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "reading",
        ) { reading ->
            ReadingCard(reading, state.galleryPeople, actions.onEnroll)
        }
        Spacer(Modifier.height(28.dp))
        SectionLabel("Últimas leituras")
        Spacer(Modifier.height(12.dp))
        if (state.sightings.isEmpty()) {
            Text("Ninguém passou por aqui ainda.", style = RostroType.Small, color = RostroColors.InkFaint)
        }
        state.sightings.forEach { SightingRow(it) }
    }
}

private fun Reading.key(): String = when (this) {
    is Reading.Known -> "k$personId"
    Reading.Unknown -> "u"
    Reading.Searching -> "s"
    Reading.NoFace -> "n"
}

@Composable
private fun ReadingCard(reading: Reading, galleryPeople: Int, onEnroll: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        when (reading) {
            is Reading.Known -> {
                Avatar(reading.avatar, reading.name, 132.dp, ring = RostroColors.Moss)
                Tag("Reconhecido", TagTone.Good)
                Text(reading.name, style = RostroType.Headline, color = RostroColors.Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                ConfidenceMeter(reading.confidence)
            }
            Reading.Unknown -> {
                Box(Modifier.size(132.dp).clip(CircleShape).background(RostroColors.VermilionSoft), contentAlignment = Alignment.Center) {
                    FaceMark(72.dp, ink = RostroColors.Vermilion)
                }
                Tag("Não cadastrado", TagTone.Bad)
                Text("Rosto desconhecido", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
                Text(
                    if (galleryPeople == 0) "O banco está vazio. Cadastre a primeira pessoa." else "Não bate com ninguém do banco local.",
                    style = RostroType.Body,
                    color = RostroColors.InkSoft,
                )
                RostroButton("Cadastrar este rosto", onEnroll)
            }
            Reading.Searching -> {
                Box(Modifier.size(132.dp).clip(CircleShape).background(RostroColors.PaperDeep), contentAlignment = Alignment.Center) {
                    FaceMark(72.dp)
                }
                Tag("Analisando", TagTone.Warn)
                Text("Um instante…", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
                Text("Mantenha o rosto parado e de frente.", style = RostroType.Body, color = RostroColors.InkSoft)
            }
            Reading.NoFace -> {
                Box(Modifier.size(132.dp).clip(CircleShape).background(RostroColors.PaperDeep), contentAlignment = Alignment.Center) {
                    FaceMark(72.dp, ink = RostroColors.InkFaint)
                }
                Tag("Aguardando", TagTone.Neutral)
                Text("Aproxime-se", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
                Text("Fique de frente para a câmera, a um braço de distância.", style = RostroType.Body, color = RostroColors.InkSoft)
            }
        }
    }
}

@Composable
private fun ConfidenceMeter(confidence: Int) {
    val fraction by animateFloatAsState(confidence / 100f, label = "confidence")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$confidence", style = RostroType.Figure, color = RostroColors.Ink)
            Text("%", style = RostroType.Title, color = RostroColors.InkSoft, modifier = Modifier.padding(bottom = 8.dp, start = 2.dp))
            Spacer(Modifier.width(12.dp))
            SectionLabel("confiança", Modifier.padding(bottom = 12.dp))
        }
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(RostroColors.PaperDeep)) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(RostroColors.Moss))
        }
    }
}

@Composable
private fun SightingRow(sighting: Sighting) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(sighting.avatar, sighting.name, 40.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(sighting.name ?: "Desconhecido", style = RostroType.BodyStrong, color = RostroColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(TimeLabels.clock(sighting.at), style = RostroType.Small, color = RostroColors.InkFaint)
        }
        if (sighting.confidence != null) Tag("${sighting.confidence}%", TagTone.Good) else Tag("novo", TagTone.Bad)
    }
}

@Composable
private fun StageMessage(title: String, body: String, action: (@Composable () -> Unit)? = null) {
    Column(
        Modifier.fillMaxSize().padding(48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FaceMark(84.dp, ink = RostroColors.OnStage)
        Spacer(Modifier.height(24.dp))
        Text(title, style = RostroType.HeadlineItalic, color = RostroColors.OnStage, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(body, style = RostroType.Body, color = RostroColors.OnStageSoft, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}
