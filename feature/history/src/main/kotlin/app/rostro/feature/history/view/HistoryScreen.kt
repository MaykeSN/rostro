package app.rostro.feature.history.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.rostro.core.data.model.RecognitionEntry
import app.rostro.core.designsystem.component.Avatar
import app.rostro.core.designsystem.component.ButtonTone
import app.rostro.core.designsystem.component.ConfirmDialog
import app.rostro.core.designsystem.component.EmptyState
import app.rostro.core.designsystem.component.RostroButton
import app.rostro.core.designsystem.component.ScreenHeader
import app.rostro.core.designsystem.component.SectionLabel
import app.rostro.core.designsystem.component.Tag
import app.rostro.core.designsystem.component.TagTone
import app.rostro.core.designsystem.format.TimeLabels
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import app.rostro.feature.history.viewmodel.HistoryUiState

data class HistoryActions(
    val onBack: () -> Unit,
    val onToggleUnknown: () -> Unit,
    val onAskClear: () -> Unit,
    val onCancelClear: () -> Unit,
    val onClear: () -> Unit,
)

@Composable
fun HistoryScreen(state: HistoryUiState, actions: HistoryActions) {
    Column(Modifier.fillMaxSize().background(RostroColors.Paper).windowInsetsPadding(WindowInsets.safeDrawing)) {
        ScreenHeader(kicker = "Registro local", title = "Histórico", onBack = actions.onBack) {
            if (state.entries.isNotEmpty()) {
                RostroButton(
                    if (state.onlyUnknown) "Mostrar todos" else "Só desconhecidos",
                    actions.onToggleUnknown,
                    tone = ButtonTone.Outline,
                )
                RostroButton("Limpar", actions.onAskClear, tone = ButtonTone.Quiet)
            }
        }
        if (!state.loading && state.entries.isEmpty()) {
            EmptyState("Sem leituras ainda", "Cada pessoa reconhecida (ou rosto desconhecido) na tela Reconhecer aparece aqui.")
            return@Column
        }
        Row(Modifier.padding(horizontal = 28.dp), horizontalArrangement = Arrangement.spacedBy(36.dp)) {
            Figure(state.entries.size, "leituras")
            Figure(state.knownCount, "reconhecidas")
            Figure(state.unknownCount, "desconhecidas")
        }
        Spacer(Modifier.height(20.dp))
        val groups = state.visible.groupBy { TimeLabels.startOfDay(it.at) }
        LazyColumn(
            contentPadding = PaddingValues(start = 28.dp, end = 28.dp, bottom = 28.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            groups.forEach { (day, entries) ->
                item(key = "d$day") {
                    Column(Modifier.padding(top = 18.dp, bottom = 6.dp)) {
                        Text(TimeLabels.day(day), style = RostroType.HeadlineItalic.copy(fontSize = RostroType.Title.fontSize * 1.3f), color = RostroColors.Ink)
                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider(color = RostroColors.Line)
                    }
                }
                items(entries, key = { it.id }) { EntryRow(it) }
            }
        }
    }
    if (state.confirmClear) {
        ConfirmDialog(
            title = "Limpar histórico?",
            body = "Todas as leituras saem do banco local. Os cadastros de pessoas continuam.",
            confirm = "Limpar tudo",
            onConfirm = actions.onClear,
            onDismiss = actions.onCancelClear,
            destructive = true,
        )
    }
}

@Composable
private fun Figure(value: Int, label: String) {
    Column {
        Text("$value", style = RostroType.Figure, color = RostroColors.Ink)
        SectionLabel(label)
    }
}

@Composable
private fun EntryRow(entry: RecognitionEntry) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(TimeLabels.clock(entry.at), style = RostroType.BodyStrong, color = RostroColors.InkSoft, modifier = Modifier.widthIn(min = 64.dp))
        Spacer(Modifier.width(12.dp))
        Avatar(entry.avatar, entry.name, 48.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.name ?: "Rosto desconhecido", style = RostroType.Title, color = RostroColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (entry.known && entry.personId == null) Text("cadastro apagado", style = RostroType.Small, color = RostroColors.InkFaint)
        }
        Box {
            when {
                entry.confidence != null -> Tag("${entry.confidence}% confiança", TagTone.Good)
                else -> Tag("Não cadastrado", TagTone.Bad)
            }
        }
    }
}
