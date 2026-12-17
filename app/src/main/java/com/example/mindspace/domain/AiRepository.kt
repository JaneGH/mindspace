package com.example.mindspace.domain

import kotlinx.coroutines.flow.Flow

interface AiRepository {

        suspend fun generateResponse(
            prompt: String
        ): String


    fun generateResponseStream(
        prompt: String
    ): Flow<String>
}
