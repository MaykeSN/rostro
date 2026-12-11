package app.rostro.feature.enroll.view

import androidx.camera.view.PreviewView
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.rostro.core.camera.CameraViewport
import app.rostro.core.designsystem.component.Avatar
import app.rostro.core.designsystem.component.ButtonTone
import app.rostro.core.designsystem.component.EnrollGuide
import app.rostro.core.designsystem.component.FaceMark
import app.rostro.core.designsystem.component.RostroButton
import app.rostro.core.designsystem.component.RostroField
import app.rostro.core.designsystem.component.ScreenHeader
import app.rostro.core.designsystem.component.SectionLabel
import app.rostro.core.designsystem.component.Tag
import app.rostro.core.designsystem.component.TagTone
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import app.rostro.feature.enroll.state.EnrollIssue
import app.rostro.feature.enroll.state.EnrollUiState

data class EnrollActions(
    val onEnter: () -> Unit,
    val onLeave: () -> Unit,
    val onBack: () -> Unit,
    val onEdit: (name: String, note: String) -> Unit,
    val onBegin: () -> Unit,
    val onCapture: () -> Unit,
    val onFinishEarly: () -> Unit,
    val onRetake: () -> Unit,
    val onBackToDetails: () -> Unit,
    val onSaveAnyway: () -> Unit,
    val onStartOver: () -> Unit,
    val onRecognize: () -> Unit,
    val onOpenHub: () -> Unit,
)

private val WIDE_MIN = 840.dp

@Composable
fun EnrollScreen(state: EnrollUiState, poses: List<String>, bindPreview: (PreviewView) -> Unit, actions: EnrollActions) {
    DisposableEffect(Unit) {
        actions.onEnter()
        onDispose { actions.onLeave() }
    }
    Column(Modifier.fillMaxSize().background(RostroColors.Stage).windowInsetsPadding(WindowInsets.safeDrawing)) {
        ScreenHeader(kicker = "Novo rosto", title = "Cadastrar", onBack = actions.onBack, onStage = true)
        when (state) {
            EnrollUiState.Loading -> StageMessage("Carregando o modelo…", "Isso leva alguns segundos na primeira vez.")
            EnrollUiState.NoModel -> StageMessage("Nenhum modelo instalado", "Importe um arquivo .onnx de reconhecimento no início do app.") {
                RostroButton("Ir para o início", actions.onOpenHub, tone = ButtonTone.OnStage)
            }
            is EnrollUiState.Failed -> StageMessage("Algo deu errado", state.message) {
                RostroButton("Recomeçar", actions.onStartOver, tone = ButtonTone.OnStage)
            }
            else -> Workspace(state, poses, bindPreview, actions)
        }
    }
}

@Composable
private fun Workspace(state: EnrollUiState, poses: List<String>, bindPreview: (PreviewView) -> Unit, actions: EnrollActions) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, bottom = 28.dp)) {
        // Só a largura decide: o teclado muda a altura e não pode trocar o layout (perderia o foco).
        val wide = maxWidth >= WIDE_MIN
        if (wide) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                CameraStage(state, poses, bindPreview, Modifier.weight(1.3f).fillMaxHeight())
                StepPanel(state, poses, actions, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                CameraStage(state, poses, bindPreview, Modifier.weight(1f).fillMaxWidth())
                StepPanel(state, poses, actions, Modifier.weight(1.1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CameraStage(state: EnrollUiState, poses: List<String>, bindPreview: (PreviewView) -> Unit, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(36.dp)).background(RostroColors.StageRaised)) {
        CameraViewport(bindPreview, Modifier.fillMaxSize())
        val capturing = state as? EnrollUiState.Capturing
        EnrollGuide(
            done = capturing?.shots ?: if (state is EnrollUiState.Done) poses.size else 0,
            total = poses.size,
            active = capturing?.faceSeen == true,
            modifier = Modifier.fillMaxSize(),
        )
        if (capturing != null) {
            val pose = poses.getOrNull(capturing.shots) ?: poses.last()
            Text(
                pose,
                style = RostroType.BodyStrong,
                color = RostroColors.Stage,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .clip(CircleShape)
                    .background(RostroColors.OnStage)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
            )
            capturing.lastThumb?.let {
                Avatar(it, capturing.name, 76.dp, Modifier.align(Alignment.TopEnd).padding(20.dp), ring = RostroColors.Vermilion)
            }
        }
    }
}

@Composable
private fun StepPanel(state: EnrollUiState, poses: List<String>, actions: EnrollActions, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(36.dp))
            .background(RostroColors.Paper)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        when (state) {
            is EnrollUiState.Details -> DetailsStep(state, actions)
            is EnrollUiState.Capturing -> CaptureStep(state, poses, actions)
            is EnrollUiState.Saving -> {
                SectionLabel("Quase lá")
                Text("Conferindo as fotos…", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
                Text("Comparando com quem já está no banco local.", style = RostroType.Body, color = RostroColors.InkSoft)
            }
            is EnrollUiState.Review -> ReviewStep(state, actions)
            is EnrollUiState.Done -> DoneStep(state, actions)
            else -> Unit
        }
    }
}

@Composable
private fun DetailsStep(state: EnrollUiState.Details, actions: EnrollActions) {
    SectionLabel("Passo 1 de 2")
    Text("Quem é?", style = RostroType.Headline, color = RostroColors.Ink)
    Text("O nome aparece quando o rosto for reconhecido. Tudo fica só neste aparelho.", style = RostroType.Body, color = RostroColors.InkSoft)
    RostroField("Nome", state.name, { actions.onEdit(it, state.note) }, placeholder = "Ex.: Ana Souza")
    RostroField("Observação (opcional)", state.note, { actions.onEdit(state.name, it) }, placeholder = "Ex.: equipe, cargo")
    Spacer(Modifier.height(4.dp))
    RostroButton("Começar fotos", actions.onBegin, Modifier.fillMaxWidth(), enabled = state.name.trim().length >= 2)
}

@Composable
private fun CaptureStep(state: EnrollUiState.Capturing, poses: List<String>, actions: EnrollActions) {
    SectionLabel("Passo 2 de 2 · ${state.name}")
    Text(
        if (state.shots < state.total) "Foto ${state.shots + 1} de ${state.total}" else "Fotos prontas",
        style = RostroType.Headline,
        color = RostroColors.Ink,
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        poses.forEachIndexed { index, pose -> PoseRow(index, pose, done = index < state.shots, current = index == state.shots) }
    }
    state.notice?.let {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tag("Atenção", TagTone.Warn)
            Spacer(Modifier.width(10.dp))
            Text(it, style = RostroType.Small, color = RostroColors.Ink, modifier = Modifier.weight(1f))
        }
    }
    if (!state.faceSeen && state.notice == null) {
        Text("Procurando um rosto no círculo…", style = RostroType.Small, color = RostroColors.InkFaint)
    }
    RostroButton(
        if (state.busy) "Capturando…" else "Capturar foto",
        actions.onCapture,
        Modifier.fillMaxWidth(),
        enabled = !state.busy && state.shots < state.total,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RostroButton("Voltar", actions.onBackToDetails, tone = ButtonTone.Quiet, enabled = !state.busy)
        if (state.shots >= 2 && state.shots < state.total) {
            RostroButton("Concluir com ${state.shots}", actions.onFinishEarly, tone = ButtonTone.Outline, enabled = !state.busy)
        }
    }
}

@Composable
private fun PoseRow(index: Int, pose: String, done: Boolean, current: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(
                    when {
                        done -> RostroColors.Vermilion
                        current -> RostroColors.Ink
                        else -> RostroColors.PaperDeep
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (done) "✓" else "${index + 1}",
                style = RostroType.Small,
                color = if (done || current) RostroColors.Paper else RostroColors.InkSoft,
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            pose,
            style = if (current) RostroType.BodyStrong else RostroType.Body,
            color = if (current) RostroColors.Ink else if (done) RostroColors.InkFaint else RostroColors.InkSoft,
        )
    }
}

@Composable
private fun ReviewStep(state: EnrollUiState.Review, actions: EnrollActions) {
    when (val issue = state.issue) {
        is EnrollIssue.Inconsistent -> {
            Tag("Fotos divergentes", TagTone.Bad)
            Text("As fotos não combinam", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
            Text(
                "Parece que nem todas as fotos são da mesma pessoa, ou alguma saiu tremida. Refaça com boa luz e sem trocar de pessoa no meio.",
                style = RostroType.Body,
                color = RostroColors.InkSoft,
            )
            RostroButton("Refazer fotos", actions.onRetake, Modifier.fillMaxWidth())
        }
        is EnrollIssue.Similar -> {
            Tag("Possível duplicado", TagTone.Warn)
            Text("Parece com ${issue.name}", style = RostroType.HeadlineItalic, color = RostroColors.Ink)
            Text(
                "Este rosto ficou muito perto de um cadastro que já existe. Se for outra pessoa (gêmeos, por exemplo), salve mesmo assim.",
                style = RostroType.Body,
                color = RostroColors.InkSoft,
            )
            RostroButton("Salvar mesmo assim", actions.onSaveAnyway, Modifier.fillMaxWidth(), tone = ButtonTone.Ink)
            RostroButton("Refazer fotos", actions.onRetake, Modifier.fillMaxWidth(), tone = ButtonTone.Outline)
        }
    }
    RostroButton("Cancelar cadastro", actions.onStartOver, tone = ButtonTone.Quiet)
}

@Composable
private fun DoneStep(state: EnrollUiState.Done, actions: EnrollActions) {
    Avatar(state.avatar, state.name, 120.dp, ring = RostroColors.Vermilion)
    Tag("Salvo", TagTone.Good)
    Text("Pronto.", style = RostroType.Display, color = RostroColors.Ink)
    Text("${state.name} foi cadastrado(a) com ${state.shots} fotos, guardadas só neste aparelho.", style = RostroType.Body, color = RostroColors.InkSoft)
    RostroButton("Testar reconhecimento", actions.onRecognize, Modifier.fillMaxWidth())
    RostroButton("Cadastrar outra pessoa", actions.onStartOver, Modifier.fillMaxWidth(), tone = ButtonTone.Outline)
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
