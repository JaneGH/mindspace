package com.example.mindspace.domain


sealed interface AiError {

    data object Network : AiError

    data object RateLimit : AiError

    data object Timeout : AiError

    data object ContentBlocked : AiError

    data object Configuration : AiError

    data object EmptyResponse : AiError

    data class Unknown(
        val cause: Throwable
    ) : AiError
}