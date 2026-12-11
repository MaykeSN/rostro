package app.rostro.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.rostro.core.designsystem.theme.RostroColors
import app.rostro.core.designsystem.theme.RostroType

@Composable
fun RostroField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
) {
    // O texto vive aqui (síncrono). Repassar cada tecla por um StateFlow e ler de volta
    // atrasa um quadro e o IME descarta letras digitadas nesse intervalo.
    var text by remember { mutableStateOf(value) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(label)
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                onValueChange(it)
            },
            singleLine = singleLine,
            textStyle = RostroType.Title,
            placeholder = placeholder?.let { { Text(it, style = RostroType.Title, color = RostroColors.InkFaint) } },
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RostroColors.Ink,
                unfocusedBorderColor = RostroColors.Line,
                focusedContainerColor = RostroColors.Card,
                unfocusedContainerColor = RostroColors.Card,
                cursorColor = RostroColors.Vermilion,
                focusedTextColor = RostroColors.Ink,
                unfocusedTextColor = RostroColors.Ink,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Confirmação de ação destrutiva ou importante. */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RostroColors.Card,
        shape = RoundedCornerShape(32.dp),
        title = { Text(title, style = RostroType.Headline.copy(fontSize = RostroType.Title.fontSize * 1.4f), color = RostroColors.Ink) },
        text = { Text(body, style = RostroType.Body, color = RostroColors.InkSoft) },
        confirmButton = {
            RostroButton(confirm, onConfirm, tone = if (destructive) ButtonTone.Accent else ButtonTone.Ink)
        },
        dismissButton = { RostroButton("Cancelar", onDismiss, tone = ButtonTone.Quiet) },
    )
}
