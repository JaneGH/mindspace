package com.example.mindspace.data

import com.example.mindspace.domain.AiError
import com.example.mindspace.domain.AiException
import com.example.mindspace.domain.AiGenerationConfig
import com.example.mindspace.domain.AiRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import com.example.mindspace.data.mapper.toAiException

class GeminiAiRepository(
    private val modelName: String = "gemini-3.8-flash",
    private val supportsSampling: Boolean = false,
) : AiRepository {

    private val ai by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI()
        )
    }

    override suspend fun generateResponse(
        prompt: String,
        config: AiGenerationConfig,
    ): String {
        return try {
            val model = createModel(config)

            val response = model.generateContent(prompt)

            response.text
                ?.takeIf { it.isNotEmpty() }
                ?: throw AiException(AiError.EmptyResponse)

        } catch (exception: CancellationException) {
            throw exception

        } catch (exception: Exception) {
            throw exception.toAiException()
        }
    }

    override fun generateResponseStream(
        prompt: String,
        config: AiGenerationConfig,
    ): Flow<String> = flow<String> {

        val model = createModel(config)

        var receivedText = false

        model.generateContentStream(prompt)
            .collect { response ->

                val text = response.text

                if (!text.isNullOrEmpty()) {
                    receivedText = true
                    emit(text)
                }
            }

        if (!receivedText) {
            throw AiException(AiError.EmptyResponse)
        }

    }.catch { exception ->

        if (exception is CancellationException) {
            throw exception
        }

        if (exception is Exception) {
            throw exception.toAiException()
        }

        throw exception
    }

    private fun createModel(
        config: AiGenerationConfig,
    ): GenerativeModel {

        val settings = generationConfig {

            config.maxOutputTokens?.let {
                maxOutputTokens = it
            }

            if (supportsSampling) {

                config.temperature?.let {
                    temperature = it
                }

                config.topK?.let {
                    topK = it
                }

                config.topP?.let {
                    topP = it
                }
            }
        }

        return ai.generativeModel(
            modelName = modelName,
            generationConfig = settings,
        )
    }

}