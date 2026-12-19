package com.example.mindspace.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.os.SystemClock
import com.example.mindspace.domain.AiGenerationConfig
import com.example.mindspace.domain.AiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val repository: AiRepository,
) : ViewModel() {
    private var generationJob: Job? = null

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChange(value: String) {
        _uiState.update { it.copy(prompt = value, error = null) }
    }

    fun stopGeneration() {
        generationJob?.cancel()
    }

    fun onTemperatureChange(value: Float) {
        _uiState.update { state ->
            state.copy(
                generationConfig = state.generationConfig.copy(
                    temperature = value
                )
            )
        }
    }

    fun onTopKChange(value: Int) {
        _uiState.update { state ->
            state.copy(
                generationConfig = state.generationConfig.copy(
                    topK = value
                )
            )
        }
    }

    fun onTopPChange(value: Float) {
        _uiState.update { state ->
            state.copy(
                generationConfig = state.generationConfig.copy(
                    topP = value
                )
            )
        }
    }

    fun onMaxOutputTokensChange(value: Int) {
        _uiState.update { state ->
            state.copy(
                generationConfig = state.generationConfig.copy(
                    maxOutputTokens = value
                )
            )
        }
    }

    fun resetGenerationConfig() {
        _uiState.update { state ->
            state.copy(
                generationConfig = AiGenerationConfig()
            )
        }
    }

    fun sendMessage() {
        val state = _uiState.value
        val prompt = state.prompt.trim()

        if (prompt.isEmpty() || state.isLoading) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = prompt,
            role = ChatRole.USER,
        )

        val assistantMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = "",
            role = ChatRole.ASSISTANT,
        )

        _uiState.update {
            it.copy(
                prompt = "",
                error = null,
                ttftMs = null,
                totalTimeMs = null,
                messages = it.messages + userMessage,
                streamingMessage = assistantMessage,
            )
        }

        generationJob = viewModelScope.launch {
            val startTime = SystemClock.elapsedRealtime()
            val response = StringBuilder()

            try {
                repository.generateResponseStream(
                    prompt,
                    config = _uiState.value.generationConfig,
                )
                    .filter { it.isNotEmpty() }
                    .collect { chunk ->

                        if (response.isEmpty()) {
                            val ttft = SystemClock.elapsedRealtime() - startTime

                            _uiState.update {
                                it.copy(ttftMs = ttft)
                            }
                        }

                        response.append(chunk)
                        updateAssistantMessage(
                            text = response.toString()
                        )
                    }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {
                _uiState.update { state ->
                    state.copy(
                        error = exception.message?:"Can't receive answer"
                    )
                }
            } finally {
                val totalTimeMs = SystemClock.elapsedRealtime() - startTime

                _uiState.update { state ->
                    val message = state.streamingMessage

                    state.copy(
                        streamingMessage = null,
                        totalTimeMs = totalTimeMs,
                        messages = if (message != null && message.text.isNotEmpty()) {
                            state.messages + message
                        } else {
                            state.messages
                        }
                    )
                }
            }
        }
    }

    private fun updateAssistantMessage(text: String) {
        _uiState.update { state ->
            state.copy(
                streamingMessage = state.streamingMessage?.copy(
                    text = text
                )
            )
        }
    }
}
