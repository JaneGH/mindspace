package com.example.mindspace.presentation

import com.example.mindspace.domain.AiError
import com.example.mindspace.domain.AiGenerationConfig

data class ChatMessage(
    val id: String,
    val text: String,
    val role: ChatRole,
)

enum class ChatRole {
    USER,
    ASSISTANT,
    SYSTEM,
}

data class ChatUiState(
    val prompt: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val streamingMessage: ChatMessage? = null,
    val error: AiError? = null,
    val ttftMs: Long? = null,
    val totalTimeMs: Long? = null,
    val generationConfig: AiGenerationConfig =
        AiGenerationConfig(),
) {
    val isLoading: Boolean
        get() = streamingMessage != null

    val canSend: Boolean
        get() = prompt.isNotBlank() && !isLoading
}