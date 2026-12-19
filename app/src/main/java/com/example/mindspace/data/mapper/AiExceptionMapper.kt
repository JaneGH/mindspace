package com.example.mindspace.data.mapper

import com.example.mindspace.domain.AiError
import com.example.mindspace.domain.AiException
import com.google.firebase.ai.type.APINotConfiguredException
import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.SocketTimeoutException

internal fun Exception.toAiException(): AiException {
    if (this is CancellationException) throw this
    if (this is AiException) return this

    val error = when (this) {
        is QuotaExceededException ->
            AiError.RateLimit

        is RequestTimeoutException,
        is SocketTimeoutException ->
            AiError.Timeout

        is ContentBlockedException,
        is PromptBlockedException ->
            AiError.ContentBlocked

        is InvalidAPIKeyException,
        is APINotConfiguredException ->
            AiError.Configuration

        is IOException ->
            AiError.Network

        else -> AiError.Unknown(this)
    }

    return AiException(
        error = error,
        cause = this
    )
}