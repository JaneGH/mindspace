package com.example.mindspace.domain

import kotlinx.coroutines.flow.Flow

interface AiRepository {

    suspend fun generateResponse(
        prompt: String,
        config: AiGenerationConfig
    ): String

    fun generateResponseStream(
        prompt: String,
        config: AiGenerationConfig
    ): Flow<String>
}
