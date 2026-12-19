package com.example.mindspace.data

import com.example.mindspace.domain.AiGenerationConfig
import com.example.mindspace.domain.AiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration.Companion.milliseconds

class GeminiAiRepository : AiRepository {

    override suspend fun generateResponse(
        prompt: String,
        config: AiGenerationConfig,
    ): String {
        delay(400.milliseconds)
        return "This is a Gemini placeholder. You wrote: $prompt"
    }

    override fun generateResponseStream(
        prompt: String,
        config: AiGenerationConfig,
    ): Flow<String> = flow {

        val chunks = listOf(
            "Kotlin ",
            "is ",
            "a modern ",
            "programming ",
            "language ",
            "for Android ",
            "development.",
        )

        chunks.forEach { chunk ->
            delay(300)
            emit(chunk)
        }
    }
}