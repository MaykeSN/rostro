package app.rostro.feature.hub.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.rostro.core.data.model.RecognitionEntry
import app.rostro.core.designsystem.component.Avatar
import app.rostro.core.designsystem.component.ButtonTone
import app.rostro.core.designsystem.component.Glyph
import app.rostro.core.designsystem.component.GlyphIcon
import app.rostro.core.designsystem.component.RostroButton
import app.rostro.core.designsystem.component.RostroCard
import app.rostro.core.designsystem.component.SectionLabel
import app.rostro.core.designsystem.component.Tag
import app.rostro.core.designsystem.component.TagTone
import app.rostro.core.designsystem.component.Wordmark
import app.rostro.core.designsystem.format.TimeLabels
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import app.rostro.feature.hub.viewmodel.HubUiState
import app.rostro.feature.hub.viewmodel.ModelStatus

data class HubActions(
    val onRecognize: () -> Unit,
    val onEnroll: () -> Unit,
    val onPeople: () -> Unit,
    val onHistory: () -> Unit,
    val onImportModel: (Uri) -> Unit,
    val onDismissNotice: () -> Unit,
)

@Composable
fun HubScreen(state: HubUiState, actions: HubActions) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(actions.onImportModel) }
    val pickModel = { picker.launch(arrayOf("application/octet-stream", "*/*")) }

    BoxWithConstraints(Modifier.fillMaxSize().background(RostroColors.Paper).windowInsetsPadding(WindowInsets.safeDrawing)) {
        val wide = maxWidth > 900.dp
        if (wide) {
            Row(Modifier.fillMaxSize().padding(40.dp), horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                    Intro(state)
                    Spacer(Modifier.height(32.dp))
                    ModelCard(state, pickModel, actions.onDismissNotice)
                    Spacer(Modifier.height(32.dp))
                    RecentList(state.recent)
                }
                Tiles(state, actions, Modifier.weight(1.35f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
                Intro(state)
                Spacer(Modifier.height(28.dp))
                CompactTiles(state, actions)
                Spacer(Modifier.height(28.dp))
                ModelCard(state, pickModel, actions.onDismissNotice)
                Spacer(Modifier.height(28.dp))
                RecentList(state.recent)
            }
        }
    }
}

@Composable
private fun Intro(state: HubUiState) {
    Wordmark()
    Spacer(Modifier.height(10.dp))
    Text(
        "Reconhecimento facial que fica no aparelho.",
        style = RostroType.HeadlineItalic.copy(fontSize = RostroType.Title.fontSize * 1.25f),
        color = RostroColors.InkSoft,
    )
    Spacer(Modifier.height(32.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
        Stat(state.people, if (state.people == 1) "pessoa" else "pessoas")
        Stat(state.today, if (state.today == 1) "leitura hoje" else "leituras hoje")
    }
}

@Composable
private fun Stat(value: Int, label: String) {
    Column {
        Text("$value", style = RostroType.Display, color = RostroColors.Ink)
        SectionLabel(label)
    }
}

@Composable
private fun Tiles(state: HubUiState, actions: HubActions, modifier: Modifier) {
    val ready = state.model is ModelStatus.Ready
    Column(modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Tile(
            glyph = Glyph.Scan,
            title = "Reconhecer",
            body = if (ready) "Câmera ao vivo identificando quem está na frente." else "Instale um modelo para começar.",
            onClick = actions.onRecognize,
            hero = true,
            modifier = Modifier.weight(1.25f).fillMaxWidth(),
        )
        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Tile(Glyph.Enroll, "Cadastrar", "Cinco fotos guiadas.", actions.onEnroll, modifier = Modifier.weight(1f).fillMaxHeight())
            Tile(Glyph.People, "Pessoas", "${state.people} no banco.", actions.onPeople, modifier = Modifier.weight(1f).fillMaxHeight())
            Tile(Glyph.History, "Histórico", "Quem passou e quando.", actions.onHistory, modifier = Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/** Celular: herói mais baixo e os outros atalhos como linhas de largura cheia. */
@Composable
private fun CompactTiles(state: HubUiState, actions: HubActions) {
    val ready = state.model is ModelStatus.Ready
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Tile(
            glyph = Glyph.Scan,
            title = "Reconhecer",
            body = if (ready) "Câmera ao vivo identificando quem está na frente." else "Instale um modelo para começar.",
            onClick = actions.onRecognize,
            hero = true,
            compact = true,
            modifier = Modifier.fillMaxWidth().height(240.dp),
        )
        RowTile(Glyph.Enroll, "Cadastrar", "Cinco fotos guiadas.", actions.onEnroll)
        RowTile(Glyph.People, "Pessoas", "${state.people} no banco.", actions.onPeople)
        RowTile(Glyph.History, "Histórico", "Quem passou e quando.", actions.onHistory)
    }
}

@Composable
private fun RowTile(glyph: Glyph, title: String, body: String, onClick: () -> Unit) {
    RostroCard(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).clickable(onClick = onClick)) {
        Row(Modifier.padding(horizontal = 22.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            GlyphIcon(glyph, 40.dp, RostroColors.Ink)
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = RostroType.Title.copy(fontSize = RostroType.Title.fontSize * 1.15f), color = RostroColors.Ink)
                Text(body, style = RostroType.Small, color = RostroColors.InkSoft)
            }
            Text("→", style = RostroType.Title, color = RostroColors.InkSoft)
        }
    }
}

@Composable
private fun Tile(glyph: Glyph, title: String, body: String, onClick: () -> Unit, modifier: Modifier = Modifier, hero: Boolean = false, compact: Boolean = false) {
    val bg = if (hero) RostroColors.Ink else RostroColors.Card
    val fg = if (hero) RostroColors.Paper else RostroColors.Ink
    val soft = if (hero) RostroColors.OnStageSoft else RostroColors.InkSoft
    RostroCard(
        modifier.clip(RoundedCornerShape(28.dp)).clickable(onClick = onClick),
        color = bg,
        outline = if (hero) null else RostroColors.Line,
    ) {
        Column(Modifier.fillMaxSize().padding(if (hero && !compact) 36.dp else 24.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                GlyphIcon(glyph, if (hero && !compact) 72.dp else 48.dp, fg)
                Box(Modifier.weight(1f))
                Text("→", style = RostroType.Headline, color = if (hero) RostroColors.Vermilion else soft)
            }
            Box(Modifier.weight(1f))
            Text(title, style = if (hero && !compact) RostroType.Display else RostroType.Headline, color = fg, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Text(body, style = RostroType.Body, color = soft, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ModelCard(state: HubUiState, onPick: () -> Unit, onDismiss: () -> Unit) {
    RostroCard(Modifier.fillMaxWidth(), color = RostroColors.PaperDeep, outline = null) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlyphIcon(Glyph.Model, 36.dp, RostroColors.Ink)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    SectionLabel("Modelo de reconhecimento")
                    when (val model = state.model) {
                        ModelStatus.Checking -> Text("Verificando…", style = RostroType.Title, color = RostroColors.Ink)
                        ModelStatus.Missing -> Text("Nenhum instalado", style = RostroType.Title, color = RostroColors.Vermilion)
                        is ModelStatus.Installing -> Text("Instalando…", style = RostroType.Title, color = RostroColors.Ink)
                        is ModelStatus.Ready -> Text(model.model.spec.name, style = RostroType.Title, color = RostroColors.Ink)
                    }
                }
                when (state.model) {
                    is ModelStatus.Ready -> Tag("Ativo", TagTone.Good)
                    is ModelStatus.Installing, ModelStatus.Checking -> CircularProgressIndicator(
                        color = RostroColors.Vermilion,
                        strokeWidth = 3.dp,
                        modifier = Modifier.width(26.dp).height(26.dp),
                    )
                    ModelStatus.Missing -> Tag("Pendente", TagTone.Bad)
                }
            }
            val detail = when (val model = state.model) {
                is ModelStatus.Ready -> "${model.model.fileName} · ${model.model.sizeMb} MB · entrada ${model.model.spec.inputSize}px" +
                    if (model.model.bundled) " · embutido" else " · importado"
                ModelStatus.Missing -> "Importe o arquivo .onnx do FaceNet (160px) ou AdaFace/ArcFace (112px). Ele é copiado para o aparelho e nada sai daqui."
                is ModelStatus.Installing -> "Copiando e validando o arquivo. Modelos grandes levam alguns segundos."
                ModelStatus.Checking -> ""
            }
            if (detail.isNotEmpty()) Text(detail, style = RostroType.Small, color = RostroColors.InkSoft)
            state.notice?.let {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(RostroColors.Card).clickable(onClick = onDismiss).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(it, style = RostroType.Small, color = RostroColors.Ink, modifier = Modifier.weight(1f))
                    Text("×", style = RostroType.Title, color = RostroColors.InkSoft, modifier = Modifier.padding(start = 12.dp))
                }
            }
            val busy = state.model is ModelStatus.Installing || state.model == ModelStatus.Checking
            RostroButton(
                if (state.model is ModelStatus.Ready) "Trocar modelo" else "Importar modelo .onnx",
                onPick,
                tone = if (state.model is ModelStatus.Ready) ButtonTone.Outline else ButtonTone.Accent,
                enabled = !busy,
            )
        }
    }
}

@Composable
private fun RecentList(recent: List<RecognitionEntry>) {
    if (recent.isEmpty()) return
    SectionLabel("Últimas leituras")
    Spacer(Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        recent.forEach { entry ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(entry.avatar, entry.name, 44.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.name ?: "Rosto desconhecido", style = RostroType.BodyStrong, color = RostroColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(TimeLabels.relative(entry.at), style = RostroType.Small, color = RostroColors.InkFaint)
                }
                Box(Modifier.width(10.dp).height(10.dp).clip(RoundedCornerShape(5.dp)).background(if (entry.known) RostroColors.Moss else RostroColors.Vermilion))
            }
        }
    }
}
