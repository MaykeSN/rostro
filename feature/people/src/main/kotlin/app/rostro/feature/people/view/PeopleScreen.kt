package app.rostro.feature.people.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.rostro.core.data.model.Person
import app.rostro.core.designsystem.component.Avatar
import app.rostro.core.designsystem.component.ButtonTone
import app.rostro.core.designsystem.component.ConfirmDialog
import app.rostro.core.designsystem.component.EmptyState
import app.rostro.core.designsystem.component.RostroButton
import app.rostro.core.designsystem.component.RostroCard
import app.rostro.core.designsystem.component.RostroField
import app.rostro.core.designsystem.component.ScreenHeader
import app.rostro.core.designsystem.component.SectionLabel
import app.rostro.core.designsystem.component.Tag
import app.rostro.core.designsystem.component.TagTone
import app.rostro.core.designsystem.format.TimeLabels
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType
import app.rostro.feature.people.viewmodel.PeopleUiState
import app.rostro.feature.people.viewmodel.PersonEdit

data class PeopleActions(
    val onBack: () -> Unit,
    val onEnroll: () -> Unit,
    val onSearch: (String) -> Unit,
    val onOpen: (Person) -> Unit,
    val onClose: () -> Unit,
    val onEdit: (name: String, note: String) -> Unit,
    val onSave: () -> Unit,
    val onAskDelete: () -> Unit,
    val onCancelDelete: () -> Unit,
    val onDelete: () -> Unit,
)

@Composable
fun PeopleScreen(state: PeopleUiState, actions: PeopleActions) {
    Column(Modifier.fillMaxSize().background(RostroColors.Paper).windowInsetsPadding(WindowInsets.safeDrawing)) {
        ScreenHeader(kicker = "${state.people.size} no banco local", title = "Pessoas", onBack = actions.onBack) {
            RostroButton("+ Cadastrar", actions.onEnroll, tone = ButtonTone.Ink)
        }
        if (state.people.isNotEmpty()) {
            RostroField(
                label = "Buscar",
                value = state.query,
                onValueChange = actions.onSearch,
                placeholder = "Nome",
                modifier = Modifier.padding(horizontal = 28.dp).fillMaxWidth(0.5f),
            )
            Spacer(Modifier.height(16.dp))
        }
        when {
            state.loading -> Unit
            state.people.isEmpty() -> EmptyState(
                title = "Ninguém por aqui",
                body = "Cadastre um rosto para que ele possa ser reconhecido.",
                action = { RostroButton("Cadastrar primeira pessoa", actions.onEnroll) },
            )
            state.visible.isEmpty() -> EmptyState("Nada encontrado", "Nenhum nome contém \"${state.query}\".")
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(220.dp),
                contentPadding = PaddingValues(start = 28.dp, end = 28.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.visible, key = { it.id }) { person -> PersonCard(person) { actions.onOpen(person) } }
            }
        }
    }
    state.editing?.let { PersonDialog(it, actions) }
}

@Composable
private fun PersonCard(person: Person, onClick: () -> Unit) {
    RostroCard(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).clickable(onClick = onClick)) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Avatar(person.avatar, person.name, 88.dp)
            Column {
                Text(person.name, style = RostroType.Title, color = RostroColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    person.note ?: "Desde ${TimeLabels.date(person.createdAt)}",
                    style = RostroType.Small,
                    color = RostroColors.InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Tag("${person.faceCount} fotos", TagTone.Neutral)
        }
    }
}

@Composable
private fun PersonDialog(edit: PersonEdit, actions: PeopleActions) {
    if (edit.confirmDelete) {
        ConfirmDialog(
            title = "Apagar ${edit.person.name}?",
            body = "O cadastro e as ${edit.person.faceCount} fotos saem do banco local. O histórico mantém o nome, sem a foto. Não dá para desfazer.",
            confirm = "Apagar",
            onConfirm = actions.onDelete,
            onDismiss = actions.onCancelDelete,
            destructive = true,
        )
        return
    }
    Dialog(onDismissRequest = actions.onClose) {
        Column(
            Modifier
                .clip(RoundedCornerShape(36.dp))
                .background(RostroColors.Paper)
                .padding(32.dp)
                .width(420.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(edit.person.avatar, edit.person.name, 84.dp)
                Spacer(Modifier.width(18.dp))
                Column {
                    SectionLabel("Cadastro")
                    Text(edit.person.name, style = RostroType.HeadlineItalic.copy(fontSize = RostroType.Title.fontSize * 1.4f), color = RostroColors.Ink)
                    Text("${edit.person.faceCount} fotos · desde ${TimeLabels.date(edit.person.createdAt)}", style = RostroType.Small, color = RostroColors.InkSoft)
                }
            }
            RostroField("Nome", edit.name, { actions.onEdit(it, edit.note) })
            RostroField("Observação", edit.note, { actions.onEdit(edit.name, it) })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RostroButton("Salvar", actions.onSave, tone = ButtonTone.Ink, enabled = edit.name.trim().length >= 2)
                RostroButton("Fechar", actions.onClose, tone = ButtonTone.Quiet)
                Box(Modifier.weight(1f))
                RostroButton("Apagar", actions.onAskDelete, tone = ButtonTone.Quiet)
            }
        }
    }
}
