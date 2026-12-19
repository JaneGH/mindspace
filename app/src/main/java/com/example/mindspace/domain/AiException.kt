package com.example.mindspace.domain

class AiException(
    val error: AiError,
    cause: Throwable? = null,
) : Exception(cause)