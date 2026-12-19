package com.example.mindspace.domain

sealed interface AiError {

    data object Network : AiError

    data object RateLimit : AiError

    data object EmptyResponse : AiError

    data class Unknown(
        val cause: Throwable
    ) : AiError

}