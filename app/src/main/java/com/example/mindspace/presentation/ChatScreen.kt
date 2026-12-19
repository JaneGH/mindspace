package com.example.mindspace.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindspace.data.mapper.toMessage
import com.itclimb.mindspace.ui.theme.MindSpaceTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    uiState: ChatUiState,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onTemperatureChange: (Float) -> Unit,
    onTopKChange: (Int) -> Unit,
    onTopPChange: (Float) -> Unit,
    onMaxOutputTokensChange: (Int) -> Unit,
    onResetGenerationConfig: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var showSettings by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(uiState.messages.size, uiState.isLoading) {
        val lastIndex = listState.layoutInfo.totalItemsCount - 1
        if (lastIndex >= 0) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("MindSpace")
                },
                actions = {
                    IconButton(
                        onClick = { showSettings = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "AI Settings"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                MessageInput(
                    prompt = uiState.prompt,
                    isLoading = uiState.isLoading,
                    error = uiState.error?.toMessage(),
                    onInputChange = onInputChange,
                    onSend = onSend,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.messages.isEmpty() && !uiState.isLoading) {
                Text(
                    text = "Start conversation",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = uiState.messages,
                    key = { it.id }
                ) { message ->
                    MessageBubble(message)
                }

                uiState.streamingMessage?.let { message ->
                    item(key = message.id) {
                        if (message.text.isEmpty()) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(8.dp)
                            )
                        } else {
                            MessageBubble(message)
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        GenerationSettingsSheet(
            config = uiState.generationConfig,
            onTemperatureChange = onTemperatureChange,
            onTopKChange = onTopKChange,
            onTopPChange = onTopPChange,
            onMaxOutputTokensChange = onMaxOutputTokensChange,
            onReset = onResetGenerationConfig,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val fromUser = message.role == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start,
    ) {
        val containerColor = when (message.role) {
            ChatRole.USER -> MaterialTheme.colorScheme.primaryContainer
            ChatRole.ASSISTANT -> MaterialTheme.colorScheme.surfaceVariant
            ChatRole.SYSTEM -> MaterialTheme.colorScheme.tertiaryContainer
        }
        val contentColor = when (message.role) {
            ChatRole.USER -> MaterialTheme.colorScheme.onPrimaryContainer
            ChatRole.ASSISTANT -> MaterialTheme.colorScheme.onSurfaceVariant
            ChatRole.SYSTEM -> MaterialTheme.colorScheme.onTertiaryContainer
        }
        Text(
            text = message.text,
            color = contentColor,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(containerColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun MessageInput(
    prompt: String,
    isLoading: Boolean,
    error: String?,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    val canSend = prompt.isNotBlank() && !isLoading
    Column(modifier = Modifier.fillMaxWidth()) {
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Message") },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = { if (canSend) onSend() },
                ),
            )
            Button(
                onClick = onSend,
                enabled = canSend,
            ) {
                Text("Send")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenPreview() {
    MindSpaceTheme {
        ChatScreen(
            uiState = ChatUiState(
                messages = listOf(
                    ChatMessage("1", "Hello", ChatRole.USER),
                    ChatMessage("2", "Hi! How can I help?", ChatRole.ASSISTANT),
                ),
            ),
            onInputChange = {},
            onSend = {},
            onTemperatureChange = {},
            onTopKChange = {},
            onTopPChange = {},
            onMaxOutputTokensChange = {},
            onResetGenerationConfig = {},
        )
    }
}
