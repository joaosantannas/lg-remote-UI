package com.github.heroslender.lgtvcontroller.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSaveable
import com.github.heroslender.lgtvcontroller.ui.theme.AppColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.heroslender.lgtvcontroller.R.string
import com.github.heroslender.lgtvcontroller.ui.snackbar.Snackbar
import com.github.heroslender.lgtvcontroller.ui.snackbar.StackedSnackbarHost
import com.github.heroslender.lgtvcontroller.ui.snackbar.rememberStackedSnackbarHostState
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectedDeviceScaffold(
    errorFlow: Flow<Snackbar>,
    textInputState: TvTextInputState,
    topBar: @Composable () -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.background,
    /** Mostra o botão flutuante "Teclado" quando a TV abre o teclado dela. */
    showKeyboardButton: Boolean = true,
    content: @Composable () -> Unit,
) {
    val stackedSnackbarHostState = rememberStackedSnackbarHostState()

    LaunchedEffect(errorFlow) {
        errorFlow.collect { snackbar ->
            stackedSnackbarHostState.showSnackbar(snackbar)
        }
    }

    // Teclado do celular para digitar na TV
    var showKeyboard by rememberSaveable { mutableStateOf(false) }
    var wasKeyboardOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(textInputState.isKeyboardOpen) {
        val open = textInputState.isKeyboardOpen
        when {
            // A TV abriu o teclado dela: abre o do celular automaticamente.
            open && !wasKeyboardOpen -> showKeyboard = true
            // A TV fechou o teclado (busca enviada, saiu do campo): fecha o painel.
            !open && wasKeyboardOpen -> showKeyboard = false
        }
        wasKeyboardOpen = open
    }
    if (showKeyboard) {
        TvKeyboardSheet(
            textInputState = textInputState,
            onDismiss = { showKeyboard = false },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = topBar,
        containerColor = containerColor,
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            AnimatedVisibility(showKeyboardButton && textInputState.isKeyboardOpen && !showKeyboard) {
                TextInputBottomBar(onClick = { showKeyboard = true })
            }
        },
        snackbarHost = { StackedSnackbarHost(hostState = stackedSnackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            CompositionLocalProvider(LocalOpenTvKeyboard provides { showKeyboard = true }) {
                content()
            }
        }
    }
}

@Composable
fun TextInputBottomBar(
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(AppColors.Accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Keyboard, null, tint = AppColors.Content)
        Text(
            stringResource(string.tv_keyboard_button),
            color = AppColors.Content,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
