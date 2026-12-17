package com.example.mindspace.data

import com.example.mindspace.domain.AiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GeminiAiRepository : AiRepository {
    override suspend fun generateResponse(prompt: String): String {
        delay(400)
        return "This is a Gemini placeholder. You wrote: $prompt"
    }

    override fun generateResponseStream(
        prompt: String
    ): Flow<String> = flow {

        val chunks = listOf(
            "Kotlin ",
            "is ",
            "a modern ",
            "programming ",
            "language ",
            "for Android ",
            "development."
        )

        chunks.forEach { chunk ->
            delay(300)
            emit(chunk)
        }
    }

//    override fun generateResponseStream(
//        prompt: String
//    ): Flow<String> {
//        return model.generateContentStream(prompt)
//            .mapNotNull { response ->
//                response.text
//            }
//    }
}