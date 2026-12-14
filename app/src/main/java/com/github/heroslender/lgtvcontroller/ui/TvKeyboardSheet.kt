package com.github.heroslender.lgtvcontroller.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.github.heroslender.lgtvcontroller.R.string
import com.github.heroslender.lgtvcontroller.ui.theme.AppColors

/**
 * Abre o teclado do celular para digitar na TV. Fornecido pelo
 * [ConnectedDeviceScaffold] para que qualquer tela possa ter um botão de teclado.
 */
val LocalOpenTvKeyboard = compositionLocalOf<() -> Unit> { {} }

/**
 * Painel com um campo de texto que espelha na TV, letra por letra, tudo o que é
 * digitado no celular. O cursor da TV fica sempre no fim do texto, então cada
 * mudança vira "apagar o trecho que mudou" + "digitar o trecho novo".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvKeyboardSheet(
    textInputState: TvTextInputState,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue("")) }

    fun applyChange(new: TextFieldValue) {
        val old = field.text
        val text = new.text
        if (text != old) {
            val common = old.commonPrefixWith(text).length
            repeat(old.length - common) { textInputState.sendBackspace() }
            val added = text.substring(common)
            if (added.isNotEmpty()) textInputState.sendText(added)
        }
        field = new
    }

    fun backspace() {
        if (field.text.isEmpty()) {
            // Nada digitado aqui: apaga o que já estava no campo da TV.
            textInputState.sendBackspace()
        } else {
            val text = field.text.dropLast(1)
            applyChange(TextFieldValue(text, TextRange(text.length)))
        }
    }

    fun enter() {
        textInputState.sendEnter()
        // A TV costuma enviar a busca e fechar o teclado; recomeça com o campo vazio.
        field = TextFieldValue("")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.Surface,
        contentColor = AppColors.Content,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.ContentTertiary) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Icon(
                Icons.Rounded.Keyboard,
                contentDescription = null,
                tint = AppColors.ContentSecondary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(string.tv_keyboard_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Text(
            text = stringResource(string.tv_keyboard_hint),
            style = MaterialTheme.typography.bodySmall,
            color = AppColors.ContentSecondary,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .imePadding()
                .padding(bottom = 16.dp),
        ) {
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.SurfaceHigh)
                    .padding(horizontal = 16.dp),
            ) {
                if (field.text.isEmpty()) {
                    Text(
                        text = stringResource(string.tv_keyboard_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AppColors.ContentSecondary,
                    )
                }
                BasicTextField(
                    value = field,
                    onValueChange = ::applyChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = AppColors.Content),
                    cursorBrush = SolidColor(AppColors.Accent),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = { enter() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
            }

            val buttonColors = IconButtonDefaults.iconButtonColors(
                containerColor = AppColors.SurfaceHigh,
                contentColor = AppColors.Content,
            )
            IconButton(
                onClick = ::backspace,
                colors = buttonColors,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Backspace,
                    stringResource(string.tv_keyboard_backspace),
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = ::enter,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = AppColors.Accent,
                    contentColor = AppColors.Content,
                ),
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardReturn,
                    stringResource(string.tv_keyboard_enter),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    // Abre o teclado do celular assim que o painel aparece.
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}
